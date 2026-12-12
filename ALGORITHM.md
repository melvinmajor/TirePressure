> [!IMPORTANT]
> **Safety Disclaimer:** Calculated pressures are intended as practical starting-point recommendations. Always verify and respect the minimum and maximum inflation limits printed on your tire sidewall and rim manufacturer specifications—especially on hookless (straight-side) rims.
> 
# TirePressure Calculation Engine

TirePressure uses an independent, open-source **SI-metric pneumatic tire volume engine** implemented in [`PneumaticTirePressureCalculator.kt`](app/src/main/java/com/tirepressure/app/domain/calculator/PneumaticTirePressureCalculator.kt). All calculations run 100% offline on the device in metric units (`bar`, `mbar`, `kg`, `mm`) before converting to the user's display units (`bar`, `psi`, `kPa`).

---

## 1. Core Pneumatic Model

For each wheel (front and rear calculated independently), the base pressure in **bar** is computed from the tire's enclosed pneumatic volume geometry and total system mass:

$$P_{\text{base}} = 4.24 \cdot \left(\frac{W_{\text{eff}}}{30\text{ mm}}\right)^{-1.30} \cdot \left(\frac{D_{\text{rim}} + W_{\text{eff}}}{652\text{ mm}}\right)^{-1.30} \cdot \left(\frac{M_{\text{total}}}{80\text{ kg}}\right)^{0.48} \cdot K_{\text{axle}}$$

Where:

| Symbol | Meaning | Notes |
|---|---|---|
| $4.24\text{ bar}$ | Reference pressure | Baseline at $W_{\text{eff}} = 30\text{ mm}$, $D_{\text{rim}} = 622\text{ mm}$ ($652\text{ mm}$ sum), $M_{\text{total}} = 80\text{ kg}$ |
| $W_{\text{eff}}$ | Effective inflated tire width (`mm`) | Accounts for actual inner rim width (see §2) |
| $D_{\text{rim}}$ | Bead-seat diameter (`mm`) | `559` (26″), `571` (650c), `584` (650b / 27.5″), `622` (700c / 29″), `686` (32″) |
| $M_{\text{total}}$ | Total system mass (`kg`) | $\text{Rider} + \text{Bike} + \text{Luggage}$ |
| $K_{\text{axle}}$ | Front / rear load factor | `0.94` for front wheel, `1.00` for rear wheel |

The final recommended pressure applies the four equipment and terrain modifiers:

$$P_{\text{final}} = P_{\text{base}} \cdot K_{\text{discipline}} \cdot K_{\text{rim}} \cdot K_{\text{casing}} \cdot K_{\text{surface}}$$

---

## 2. Continuous ISO/ETRTO Rim Width Calibration

Mounting a tire on a wider internal rim expands its real casing volume and lowers the pressure needed to support the same load; mounting it on a narrower rim reduces volume and requires slightly higher pressure:

$$W_{\text{eff}} = \max\!\Big(1.0,\; W_{\text{tire}} + 0.38 \cdot \big(W_{\text{rim,inner}} - W_{\text{rim,nom}}(W_{\text{tire}})\big)\Big)$$

Instead of discrete step tables that cause sudden pressure jumps at arbitrary tire sizes, $W_{\text{rim,nom}}(W_{\text{tire}})$ uses **continuous piecewise-linear interpolation** across standard ISO/ETRTO measuring-rim anchors:

| Tire Width (`mm`) | Nominal Inner Rim Width (`mm`) |
|---:|---:|
| `≤ 18.0` | `15.0` |
| `23.0` | `17.0` |
| `27.0` | `19.0` |
| `32.0` | `21.0` |
| `40.0` | `23.0` |
| `52.0` | `25.0` |
| `59.0` | `33.0` |
| `64.0` | `36.0` |
| `70.0` | `46.0` |
| `82.0` | `72.0` |
| `98.0` | `84.0` |
| `116.0` | `93.0` |
| `≥ 130.0` | `96.0` |

Because the curve is continuous and monotonic, increasing tire width for any fixed rim always reduces recommended pressure smoothly without artificial cliffs.

---

## 3. Discipline, Rim, Casing & Surface Multipliers

### Riding Discipline (`RideStyle`)

| Discipline | Multiplier |
|---|---:|
| Road | `1.00` |
| Gravel | `0.90` |
| Cyclocross | `0.60` |
| Cross-Country MTB (`XC_MTB`) | `0.90` |
| Trail MTB (`TRAIL_MTB`) | `1.05` |
| Enduro MTB (`ENDURO_MTB`) | `1.05` |
| Downhill MTB (`DOWNHILL_MTB`) | `1.10` |
| Fat Bike (`FAT_BIKE`) | `1.00` |
| Urban / Commute (`COMMUTE`) | `1.05` |

### Rim Bed Architecture (`RimType`)

| Rim Type | Multiplier | Notes |
|---|---:|---|
| Wide Aero Hookless (32mm+) | `1.00` | Subject to hookless ceiling check |
| Tubeless Hookless (Straight Side) | `0.96` | Subject to hookless ceiling check |
| Tubeless Crocheted | `1.03` | — |
| Clincher (Tubes) | `1.05` | Pinch-flat margin |
| Tubular | `1.10` (`0.90` in Cyclocross) | Cyclocross tubulars safely run lower pressures without pinch or burp risk |

### Tire Casing (`TireCasing`) & Surface (`SurfaceCondition`)

| Casing | Multiplier | Surface | Multiplier |
|---|---:|---|---:|
| Thin / Supple | `1.025` | Dry | `1.00` |
| Standard | `1.00` | Rain / Wet | `0.90` |
| Reinforced (EXO, Grid, etc.) | `0.95` | Snow / Mud | `0.50` |
| Double Casing (DH, DoubleDown) | `0.90` | | |

---

## 4. Safety Guards (ETRTO / ISO 5775)

### Hookless Maximum Pressure Ceilings
When either wheel uses a hookless rim (`TUBELESS_STRAIGHT_SIDE` or `WIDE_AERO_HOOKLESS`), TirePressure enforces contiguous, gap-free ceilings across all tire widths and flags a warning whenever recommended pressure reaches or exceeds the threshold ($P \ge P_{\max}$):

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

### ISO 5775 Rim-to-Tire Compatibility
A compatibility alert is raised if `innerRimWidth >= tireWidth` or if the pairing falls outside standard ISO 5775 inner-rim-to-tire width ranges:

| Inner Rim Width | Recommended Tire Width Range |
|---|---:|
| `19 – 21 mm` | `25 – 50 mm` |
| `22 – 25 mm` | `28 – 65 mm` |
| `26 – 30 mm` | `35 – 75 mm` |
| `31 – 35 mm` | `50 – 85 mm` |
| `36 – 45 mm` | `60 – 100 mm` |
| `46 – 100 mm` | `80 – 135 mm` |

---

## 5. Worked Real-World Examples (75 kg Rider, Dry, Standard Casing)

| Setup | Diameter | Tire / Inner Rim | Rim Type | Front / Rear |
|---|---|---|---|---:|
| **Road** (`6.8 kg` bike) | `622 mm` (700c) | `25 mm` / `23 mm` | Tubeless Hookless | `4.48 / 4.77 bar` (`65.0 / 69.2 psi`) |
| **Endurance Road** (`7.5 kg` bike) | `622 mm` (700c) | `28 mm` / `21 mm` | Tubeless Hooked | `4.44 / 4.73 bar` (`64.5 / 68.6 psi`) |
| **Gravel** (`9.0 kg` bike) | `622 mm` (700c) | `38 mm` / `23 mm` | Tubeless Hooked | `2.72 / 2.89 bar` (`39.4 / 42.0 psi`) |
| **Cyclocross** (`7.7 kg` bike) | `622 mm` (700c) | `32 mm` / `21 mm` | Tubular | `2.00 / 2.13 bar` (`29.0 / 30.8 psi`) |
| **Enduro MTB** (`12.7 kg` bike) | `622 mm` (29″) | `2.4″ (61.0 mm)` / `30 mm` | Tubeless Hooked | `1.75 / 1.86 bar` (`25.4 / 27.0 psi`) |
| **Commute + 8 kg Bag** (`14.0 kg`, Reinforced) | `622 mm` (700c) | `40 mm` / `21 mm` | Clincher (Tubes) | `3.17 / 3.37 bar` (`46.0 / 48.9 psi`) |
| **Fat Bike** (`16.0 kg` bike, `80 kg` rider) | `559 mm` (26″) | `4.5″ (114.3 mm)` / `85 mm` | Tubeless Hooked | `0.78 / 0.83 bar` (`11.4 / 12.1 psi`) |
