package com.tirepressure.app.ui.info

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.hardware.input.InputManager
import android.net.Uri
import android.os.Build
import android.view.InputDevice
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.tirepressure.app.R
import com.tirepressure.app.core.AppVersion
import com.tirepressure.app.ui.components.AboutAndPrivacyCard
import com.tirepressure.app.ui.components.AppTooltipBox
import com.tirepressure.app.ui.components.KeyboardShortcutsDialog
import com.tirepressure.app.ui.components.LocalGlassBackdrop
import com.tirepressure.app.ui.components.LocalScreenGlassBackdrop
import com.tirepressure.app.ui.components.ScrollTopFade
import com.tirepressure.app.ui.components.ScrollBottomFade
import com.tirepressure.app.ui.components.TirePressurePulseLogo
import com.tirepressure.app.ui.components.WhatsNewDialog
import io.github.angelomarzocchi.glass.glassBackdrop
import io.github.angelomarzocchi.glass.rememberGlassBackdrop

internal fun shouldShowKeyboardShortcutsAction(
    hasFeaturePc: Boolean,
    uiModeType: Int,
    configKeyboard: Int,
    hardKeyboardHidden: Int,
    hasConnectedPhysicalAlphabeticKeyboard: Boolean
): Boolean {
    val isDesktop = hasFeaturePc || uiModeType == Configuration.UI_MODE_TYPE_DESK
    val hasActiveConfigHwKeyboard =
        configKeyboard == Configuration.KEYBOARD_QWERTY &&
            hardKeyboardHidden == Configuration.HARDKEYBOARDHIDDEN_NO
    return isDesktop || hasActiveConfigHwKeyboard || hasConnectedPhysicalAlphabeticKeyboard
}

private fun InputManager.hasConnectedPhysicalAlphabeticKeyboard(hardKeyboardHidden: Int): Boolean {
    return inputDeviceIds.any { id ->
        val dev = getInputDevice(id) ?: return@any false
        !dev.isVirtual &&
            (dev.sources and InputDevice.SOURCE_KEYBOARD) == InputDevice.SOURCE_KEYBOARD &&
            dev.keyboardType == InputDevice.KEYBOARD_TYPE_ALPHABETIC &&
            (hardKeyboardHidden != Configuration.HARDKEYBOARDHIDDEN_YES ||
                (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && dev.isExternal))
    }
}

@Composable
private fun rememberShouldShowKeyboardShortcuts(): Boolean {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val inputManager = remember(context) {
        context.getSystemService(Context.INPUT_SERVICE) as? InputManager
    }
    var deviceRevision by remember { mutableIntStateOf(0) }

    DisposableEffect(inputManager) {
        if (inputManager == null) return@DisposableEffect onDispose {}
        val listener = object : InputManager.InputDeviceListener {
            override fun onInputDeviceAdded(deviceId: Int) { deviceRevision++ }
            override fun onInputDeviceRemoved(deviceId: Int) { deviceRevision++ }
            override fun onInputDeviceChanged(deviceId: Int) { deviceRevision++ }
        }
        inputManager.registerInputDeviceListener(listener, null)
        onDispose {
            inputManager.unregisterInputDeviceListener(listener)
        }
    }

    val hasFeaturePc = remember(context) {
        context.packageManager.hasSystemFeature("android.hardware.type.pc")
    }
    val hasConnectedAlphabeticKeyboard = remember(inputManager, configuration.hardKeyboardHidden, deviceRevision) {
        inputManager?.hasConnectedPhysicalAlphabeticKeyboard(configuration.hardKeyboardHidden) == true
    }

    return shouldShowKeyboardShortcutsAction(
        hasFeaturePc = hasFeaturePc,
        uiModeType = configuration.uiMode and Configuration.UI_MODE_TYPE_MASK,
        configKeyboard = configuration.keyboard,
        hardKeyboardHidden = configuration.hardKeyboardHidden,
        hasConnectedPhysicalAlphabeticKeyboard = hasConnectedAlphabeticKeyboard
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AppInfoScreen(
    isDualPane: Boolean = false,
    onPopupActiveChanged: (Boolean) -> Unit = {},
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    var showWhatsNewDialog by rememberSaveable { mutableStateOf(false) }
    var showKeyboardShortcutsDialog by rememberSaveable { mutableStateOf(false) }
    val showKeyboardShortcutsButton = rememberShouldShowKeyboardShortcuts()
    val isAnyPopupActive = showWhatsNewDialog || showKeyboardShortcutsDialog

    LaunchedEffect(isAnyPopupActive) {
        onPopupActiveChanged(isAnyPopupActive)
    }
    DisposableEffect(Unit) {
        onDispose { onPopupActiveChanged(false) }
    }

    val parentGlassBackdrop = LocalGlassBackdrop.current
    val localGlassBackdrop = if (parentGlassBackdrop == null) rememberGlassBackdrop() else null
    val effectiveGlassBackdrop = parentGlassBackdrop ?: localGlassBackdrop!!
    val blurRadius by animateDpAsState(
        targetValue = if (isAnyPopupActive && parentGlassBackdrop == null) 14.dp else 0.dp,
        animationSpec = tween(250),
        label = "AppInfoDialogBlur"
    )

    // Unified single-piece screen background so the logo's sonic pressure waves radiate
    // freely behind the transparent header all the way to the top of the display without clipping.
    CompositionLocalProvider(
        LocalGlassBackdrop provides effectiveGlassBackdrop,
        LocalScreenGlassBackdrop provides effectiveGlassBackdrop
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (localGlassBackdrop != null) Modifier.glassBackdrop(localGlassBackdrop) else Modifier)
                    .background(MaterialTheme.colorScheme.background)
                    .blur(blurRadius),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                    Spacer(modifier = Modifier.height(52.dp))

                    // Logo avec animation héro partagée et impulsion de gonflage tactile
                    TirePressurePulseLogo(
                        size = 96.dp,
                        shape = RoundedCornerShape(22.dp),
                        contentDescription = stringResource(id = R.string.app_info_title)
                    )

                    // Nom et version avec animation héro partagée
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
                        val tireColor = if (isDark) Color.White else MaterialTheme.colorScheme.onBackground
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = tireColor)) {
                                    append("Tire")
                                }
                                withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) {
                                    append("Pressure")
                                }
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = AppVersion.DISPLAY_VERSION,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .pointerHoverIcon(PointerIcon.Hand)
                                .clickable(role = Role.Button) { showWhatsNewDialog = true }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .pointerHoverIcon(PointerIcon.Hand)
                                    .clickable(role = Role.Button) { showWhatsNewDialog = true },
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = stringResource(id = R.string.whats_new_button_open, AppVersion.DISPLAY_VERSION),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            if (showKeyboardShortcutsButton) {
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .pointerHoverIcon(PointerIcon.Hand)
                                        .clickable(role = Role.Button) { showKeyboardShortcutsDialog = true },
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Keyboard,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = stringResource(id = R.string.shortcuts_dialog_title),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

            // Lien GitHub direct sans contour de carte ni effet Lumen/Flight
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .pointerHoverIcon(PointerIcon.Hand)
                    .clickable(role = Role.Button) {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/melvinmajor/TirePressure"))
                        context.startActivity(intent)
                    }
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_github),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(id = R.string.app_info_github_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(id = R.string.app_info_github_url),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Section Adaptations Algorithme Frank Berto directe (sans contour de carte)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.app_info_algorithm_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(id = R.string.app_info_algorithm_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Section À propos & Confidentialité (identique à celle des paramètres, sans doublon de version)
            AboutAndPrivacyCard(modifier = Modifier.fillMaxWidth(), showVersion = false)

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Transparent header overlaid on the unified background
        TopAppBar(
            title = {
                Text(
                    text = stringResource(id = R.string.app_info_title),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.semantics { heading() }
                )
            },
            navigationIcon = {
                AppTooltipBox(
                    tooltip = stringResource(id = R.string.action_cancel),
                    showAbove = false
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.pointerHoverIcon(PointerIcon.Hand)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.action_cancel)
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                scrolledContainerColor = Color.Transparent
            ),
            modifier = Modifier.align(Alignment.TopCenter)
        )

        ScrollTopFade(visible = scrollState.canScrollBackward)
        ScrollBottomFade(
            visible = scrollState.canScrollForward,
            showIndicator = true,
            indicatorText = stringResource(id = R.string.settings_scroll_more)
        )
            }

            if (showWhatsNewDialog) {
                WhatsNewDialog(
                    onDismiss = { showWhatsNewDialog = false }
                )
            }
            if (showKeyboardShortcutsDialog) {
                KeyboardShortcutsDialog(
                    onDismiss = { showKeyboardShortcutsDialog = false }
                )
            }
        }
    }
}

