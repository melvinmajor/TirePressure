> [!IMPORTANT]
> **Safety Disclaimer:** Calculated pressures are intended as practical starting-point recommendations. Always verify and respect the minimum and maximum inflation limits printed on your tire sidewall and rim manufacturer specifications—especially on hookless (straight-side) rims.

# TirePressure Calculation Engine (v2)

TirePressure uses an independent, open-source **SI-metric pneumatic tire volume engine (v2)** implemented in [`PneumaticTirePressureCalculator.kt`](app/src/main/java/com/tirepressure/app/domain/calculator/PneumaticTirePressureCalculator.kt). All calculations run 100% offline on the device in metric units (`bar`, `mbar`, `kg`, `mm`) before converting to the user's display units (`bar`, `psi`, `kPa`).

---

## 1. Per-Axle Dynamic Load & Pneumatic Volume Core

Front and rear wheels are calculated independently from their actual dynamic axle load $L_{\text{wheel}}$ (`kg`) rather than a fixed global ratio:

$$L_{\text{front}} = f_{\text{dyn}}(d) \cdot (M_{\text{rider}} + M_{\text{bike}}) + 0.25 \cdot M_{\text{luggage}}$$

$$L_{\text{rear}} = \big(1 - f_{\text{dyn}}(d)\big) \cdot (M_{\text{rider}} + M_{\text{bike}}) + 0.75 \cdot M_{\text{luggage}}$$

Base pressure in **bar** scales from enclosed toroidal volume and wheel load:

$$P_{\text{base}} = 4.24 \cdot \left(\frac{W_{\text{eff}}}{30\text{ mm}}\right)^{-1.30} \cdot \left(\frac{D_{\text{rim}} + W_{\text{eff}}}{652\text{ mm}}\right)^{-1.30} \cdot \left(\frac{L_{\text{wheel}}}{42.56\text{ kg}}\right)^{0.58}$$

Where:

| Symbol | Meaning | Notes |
|---|---|---|
| $4.24\text{ bar}$ | Reference pressure | Baseline at $W_{\text{eff}} = 30\text{ mm}$, $D_{\text{rim}} = 622\text{ mm}$ ($652\text{ mm}$ sum), $L_{\text{wheel}} = 42.56\text{ kg}$ (`80 kg` road rear load) |
| $W_{\text{eff}}$ | Effective inflated tire width (`mm`) | Accounts for actual inner rim width via ETRTO 2024 curve (see §2) |
| $D_{\text{rim}}$ | Bead-seat diameter (`mm`) | `559` (26″), `571` (650c), `584` (650b / 27.5″), `622` (700c / 29″), `686` (32″) |
| $L_{\text{wheel}}$ | Per-axle wheel load (`kg`) | Combines riding posture, braking/cornering transfer, and rear-biased luggage (`25% / 75%`) |
| $0.58$ | Load-deflection exponent | Better supports heavy riders, E-MTBs, and cargo rigs while softening ultralight riders |

Equipment, discipline-aware surface, and optional personal feel bias multipliers then yield raw demand:

$$P_{\text{raw}} = P_{\text{base}} \cdot K_{\text{discipline}} \cdot K_{\text{rim}} \cdot K_{\text{casing}} \cdot K_{\text{surface}}(d, s) \cdot \left(1 + \frac{\operatorname{clamp}(b, -10, +10)}{100}\right)$$

Where $b \in [-10, +10]$ (`%`) is the optional per-setup feel bias slider (Plush to Firm), applied *before* the surface-impedance knee, minimum safe floor, ETRTO hookless ceiling, and printed tire sidewall limits so safety guards are never bypassed.

### Surface-Impedance Soft Knee & Minimum Safe Floor
- **High-pressure road soft knee (`> 5.5 bar`):** Above `5.5 bar`, micro-rough asphalt causes hysteretic bounce losses. Raw demand above `5.5 bar` is smoothly damped:
  $$P_{\text{damped}} = 5.5 + \frac{P_{\text{raw}} - 5.5}{1 + 0.12 \cdot (P_{\text{raw}} - 5.5)}$$
  capped structurally at `8.5 bar` (clincher/tubeless) or `10.0 bar` (tubular).
- **Physical bead-retention minimum floor:** Prevents ultra-light riders or Mud conditions from dropping into rim-strike or burping territory:
  $$P_{\min} = \max\!\left(0.35,\; 2.60 \cdot \left(\frac{\max(18, W_{\text{eff}})}{28}\right)^{-1.35} \cdot F_{\text{rim}} \cdot F_{\text{discipline}}\right)$$
  where $F_{\text{rim}}$ is `1.12` (`TUBES`), `0.85` (`TUBULAR`), `1.00` (tubeless); and $F_{\text{discipline}}$ is `0.68` (`CYCLOCROSS`), `0.82` (`FAT_BIKE`), `1.00` (others).

---

## 2. Continuous ISO/ETRTO 2024 Rim Width Calibration

$$W_{\text{eff}} = \max\!\Big(10.0,\; W_{\text{tire}} + 0.38 \cdot \operatorname{clamp}\big(W_{\text{rim,inner}} - W_{\text{rim,nom}}(W_{\text{tire}}),\; -15,\; +15\big)\Big)$$

$W_{\text{rim,nom}}(W_{\text{tire}})$ uses continuous piecewise-linear interpolation across modern ISO/ETRTO 2024 measuring-rim anchors (repaired across `58–82 mm` for modern XC, Trail/Enduro, and Plus MTB tires):

| Tire Width (`mm`) | Nominal Inner Rim Width (`mm`) | Typical Segment |
|---:|---:|---|
| `≤ 18.0` | `15.0` | Narrow track / vintage road (15C) |
| `23.0` | `17.0` | Classic road (17C) |
| `28.0` | `19.0` | ISO 28 mm road (19C) |
| `32.0` | `21.0` | Endurance / all-road (21C) |
| `40.0` | `23.0` | Gravel standard (23C) |
| `50.0` | `25.0` | Wide gravel / 2.0″ XC (25C) |
| `58.0` | `28.0` | Modern XC 2.25″–2.3″ (28C) |
| `64.0` | `30.0` | Trail / Enduro / DH 2.4″–2.5″ (30C) |
| `72.0` | `36.0` | Plus MTB 2.8″ (35–36C) |
| `78.0` | `42.0` | Plus MTB 3.0″ (40–45C) |
| `96.0` | `65.0` | Fat Bike 3.8″ (65C) |
| `115.0` | `82.0` | Fat Bike 4.5″ (80–85C) |
| `≥ 130.0` | `95.0` | XXL Snow Fat Bike 5.05″ (95C) |

---

## 3. Discipline, Axle Load, Surface, Rim & Casing Multipliers

### Discipline Profiles (`RideStyle`)

| Discipline | $K_{\text{discipline}}$ | Front Load $f_{\text{dyn}}$ | `DRY` | `WET` | `MUD / SNOW` |
|---|---:|---:|---:|---:|---:|
| Road (`ROAD`) | `1.00` | `0.468` (`46.8 / 53.2%`) | `1.00` | `0.90` | `0.85` |
| Gravel (`GRAVEL`) | `0.90` | `0.458` (`45.8 / 54.2%`) | `1.00` | `0.90` | `0.82` |
| Cyclocross (`CYCLOCROSS`) | `0.58` | `0.458` (`45.8 / 54.2%`) | `1.00` | `0.92` | `0.82` |
| Cross-Country MTB (`XC_MTB`) | `0.92` | `0.452` (`45.2 / 54.8%`) | `1.00` | `0.90` | `0.84` |
| Trail MTB (`TRAIL_MTB`) | `1.03` | `0.445` (`44.5 / 55.5%`) | `1.00` | `0.92` | `0.85` |
| Enduro MTB (`ENDURO_MTB`) | `1.09` | `0.440` (`44.0 / 56.0%`) | `1.00` | `0.92` | `0.85` |
| Downhill MTB (`DOWNHILL_MTB`) | `1.16` | `0.438` (`43.8 / 56.2%`) | `1.00` | `0.92` | `0.86` |
| Fat Bike (`FAT_BIKE`) | `0.94` | `0.458` (`45.8 / 54.2%`) | `1.00` | `0.88` | `0.55` |
| Urban / Commute (`COMMUTE`) | `0.96` | `0.435` (`43.5 / 56.5%`) | `1.00` | `0.90` | `0.85` |

### Rim Bed (`RimType`) & Tire Casing (`TireCasing`)

| Rim Type | Multiplier | Casing | Multiplier |
|---|---:|---|---:|
| Tubeless Hookless (Straight Side) | `0.96` | Thin / Supple | `1.025` |
| Wide Aero Hookless (32mm+) | `0.96` | Standard | `1.00` |
| Tubeless Crocheted | `1.03` | Reinforced (EXO, Grid) | `0.95` |
| Clincher (Tubes) | `1.05` (`1.06` in CX) | Double Casing (DH, DoubleDown) | `0.90` |
| Tubular | `1.08` (`0.82` in CX) | | |

---

## 4. Safety Guards & Option A Hookless Capping (ETRTO 2024)

### Option A Hookless Maximum Pressure Ceiling (Cap + Warn)
When a wheel uses a hookless rim (`TUBELESS_STRAIGHT_SIDE` or `WIDE_AERO_HOOKLESS`) and raw calculated demand reaches or exceeds the ETRTO ceiling ($P_{\text{uncapped}} \ge P_{\max}$), TirePressure **caps the displayed recommended pressure at $P_{\max}$**, preserves `uncappedPressureMbar` for transparency, and sets `isHooklessExceeded = true` so Overview, Edit Setup, Workshop Mode, Home Screen widgets, and Wear OS all display a warning alert:

| Tire Width Range | Max Hookless Ceiling |
|---|---:|
| `< 25.0 mm` | `5.5 bar` (`79.8 psi`) |
| `25.0 – 29.9 mm` | `5.0 bar` (`72.5 psi`) |
| `30.0 – 34.9 mm` | `4.5 bar` (`65.3 psi`) |
| `35.0 – 39.9 mm` | `4.0 bar` (`58.0 psi`) |
| `40.0 – 44.9 mm` | `3.5 bar` (`50.8 psi`) |
| `45.0 – 54.9 mm` | `3.0 bar` (`43.5 psi`) |
| `55.0 – 64.9 mm` | `2.5 bar` (`36.3 psi`) |
| `65.0 – 74.9 mm` | `2.0 bar` (`29.0 psi`) |
| `≥ 75.0 mm` | `1.5 bar` (`21.8 psi`) |

### Optional Printed Tire Sidewall Min / Max Clamping (Option A)
Users may optionally enter the printed `Min` and `Max` sidewall pressure on either wheel (shared when Front/Rear are identical, independent otherwise). After ETRTO hookless capping:
- If demand exceeds the printed tire `Max`, recommended pressure is clamped to `Max` and `isSidewallMaxExceeded` is raised.
- If demand falls below the printed tire `Min`, recommended pressure is raised to `min(Min, activeSafetyCeiling)` and `isSidewallMinUnderflow` is raised — ensuring the **ETRTO hookless ceiling is strictly respected even if a user enters a higher tire minimum**.

### Gap-Free Continuous ETRTO 2024 Compatibility Envelope (`13–110 mm`)
Replaces discrete integer buckets with piecewise-linear `[minTireMm, maxTireMm]` anchors across `13 mm` to `110 mm` internal rims (zero `.5 mm` blind spots), plus hookless minimum tire safety rules:
- Standard hookless (`isHookless`): `minTireMm ≥ max(25.0, innerRimWidthMm + 4.0)` (e.g., `25C` hookless requires `≥ 29 mm` tires).
- `WIDE_AERO_HOOKLESS` (or hookless `≥ 30 mm`): `minTireMm ≥ max(38.0, innerRimWidthMm + 6.0)` and flags `innerRimWidthMm < 25.0`.

| Inner Rim (`mm`) | Compatible Tire Range (`mm`) | Inner Rim (`mm`) | Compatible Tire Range (`mm`) |
|---:|---:|---:|---:|
| `13.0` | `18 – 35` | `30.0` | `35 – 76` |
| `15.0` | `20 – 40` | `35.0` | `50 – 85` |
| `17.0` | `22 – 50` | `45.0` | `60 – 102` |
| `19.0` | `23 – 57` | `65.0` | `85 – 122` |
| `21.0` | `25 – 62` | `80.0` | `94 – 132` |
| `23.0` | `28 – 65` | `110.0` | `115 – 150` |
| `25.0` | `29 – 71` | | |

---

## 5. Worked Real-World Examples (Dry / Mud)

| Setup | Diameter | Tire / Inner Rim | Rim Type | Dry (F / R) | Mud / Snow (F / R) |
|---|---|---|---|---:|---:|
| **Road** (`75 kg + 7.5 kg`) | `622 mm` (700c) | `28 mm` / `21 mm` | Tubeless Hooked | `4.37 / 4.71 bar` (`63.4 / 68.3 psi`) | `3.72 / 4.00 bar` (`53.9 / 58.0 psi`) |
| **Gravel** (`75 kg + 9.0 kg`) | `622 mm` (700c) | `40 mm` / `25 mm` | Tubeless Hookless | `2.27 / 2.50 bar` (`32.9 / 36.3 psi`) | `1.86 / 2.05 bar` (`27.0 / 29.8 psi`) |
| **Cyclocross** (`72 kg + 7.8 kg`) | `622 mm` (700c) | `33 mm` / `21 mm` | Tubular | `1.63 / 1.79 bar` (`23.6 / 26.0 psi`) | `1.33 / 1.47 bar` (`19.4 / 21.3 psi`) |
| **XC MTB** (`75 kg + 10.5 kg`) | `622 mm` (29″) | `2.35″ (59.7 mm)` / `30 mm` | Tubeless Hookless | `1.35 / 1.51 bar` (`19.6 / 21.9 psi`) | `1.13 / 1.27 bar` (`16.4 / 18.4 psi`) |
| **Trail MTB** (`78 kg + 13.5 kg`, EXO) | `622 mm` (29″) | `2.4″ (61.0 mm)` / `30 mm` | Tubeless Hookless | `1.44 / 1.64 bar` (`20.9 / 23.8 psi`) | `1.22 / 1.39 bar` (`17.8 / 20.2 psi`) |
| **Enduro MTB** (`80 kg + 15.0 kg`, EXO+) | `622 mm` (29″) | `2.4″ (61.0 mm)` / `30 mm` | Tubeless Hookless | `1.55 / 1.78 bar` (`22.5 / 25.8 psi`) | `1.32 / 1.51 bar` (`19.1 / 22.0 psi`) |
| **Downhill MTB** (`82 kg + 16.5 kg`, DH) | `622 mm` (29″) | `2.5″ (63.5 mm)` / `30 mm` | Tubeless Hooked | `1.62 / 1.87 bar` (`23.5 / 27.2 psi`) | `1.40 / 1.61 bar` (`20.2 / 23.4 psi`) |
| **Plus MTB** (`78 kg + 14.0 kg`, EXO) | `584 mm` (27.5″) | `3.0″ (76.2 mm)` / `40 mm` | Tubeless Hookless | `1.14 / 1.30 bar` (`16.6 / 18.8 psi`) | `0.97 / 1.10 bar` (`14.1 / 16.0 psi`) |
| **Fat Bike** (`80 kg + 16.0 kg`) | `559 mm` (26″) | `4.5″ (114.3 mm)` / `85 mm` | Tubeless Hooked | `0.69 / 0.76 bar` (`10.0 / 11.1 psi`) | `0.38 / 0.42 bar` (`5.5 / 6.1 psi`) |
| **Commute + 12 kg** (`75 + 14 + 12 kg`, EXO) | `622 mm` (700c) | `40 mm` / `21 mm` | Clincher (Tubes) | `2.78 / 3.41 bar` (`40.3 / 49.4 psi`) | `2.36 / 2.90 bar` (`34.3 / 42.0 psi`) |
