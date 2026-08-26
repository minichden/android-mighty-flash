package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.outlined.FlashlightOff
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.ripple
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.LightBulbView
import com.example.ui.components.ModeControllerCard
import com.example.ui.components.PowerSwitchButton
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.ElegantBackground
import com.example.ui.theme.ElegantBorder
import com.example.ui.theme.ElegantBorderLavender
import com.example.ui.theme.ElegantContainerPurple
import com.example.ui.theme.ElegantDeepPurple
import com.example.ui.theme.ElegantLavender
import com.example.ui.theme.ElegantLavenderLight
import com.example.ui.theme.ElegantSurface
import com.example.ui.theme.ElegantSurfaceCard
import com.example.ui.theme.ElegantSurfaceVariant
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                FlashlightApp(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResume()
    }

    override fun onPause() {
        super.onPause()
        viewModel.onPause()
    }
}

@Composable
fun FlashlightApp(viewModel: MainViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentPreset = BulbPresets[uiState.selectedColorPresetIndex]
    val haptic = LocalHapticFeedback.current

    // Camera permission request launcher
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.refreshHardwareState()
            viewModel.toggleFlashlight()
        } else {
            Toast.makeText(
                context,
                context.getString(R.string.camera_permission_required),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // Microphone permission request launcher for Disco mode
    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        viewModel.setAudioPermissionGranted(isGranted)
        if (!isGranted) {
            Toast.makeText(
                context,
                "Для режима «Диско» требуется разрешение на микрофон",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Lifecycle observer for safe flashlight shutdown and permission sync
    DisposableEffect(lifecycleOwner) {
        val hasMicPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        viewModel.setAudioPermissionGranted(hasMicPermission)

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> viewModel.onPause()
                Lifecycle.Event.ON_RESUME -> {
                    val currentMicPermission = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    viewModel.setAudioPermissionGranted(currentMicPermission)
                    viewModel.onResume()
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Dynamic background ambient illumination when screen bulb is visually lit
    val animatedBgColor by animateColorAsState(
        targetValue = if (uiState.isBulbVisuallyLit) {
            currentPreset.primaryColor.copy(alpha = 0.12f)
        } else {
            Color.Transparent
        },
        animationSpec = tween(180),
        label = "ambientBg"
    )

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("main_screen"),
        containerColor = ElegantBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { _ ->
        val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val navBarPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ElegantBackground)
        ) {
            // Ambient screen glow overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(animatedBgColor)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = statusBarPadding + 10.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.title_mighty_flashlight),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary,
                            letterSpacing = (-0.5).sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (uiState.isFlashlightOn || uiState.isBulbOn) "Питание: Активно" else "Режим ожидания",
                            fontSize = 13.sp,
                            color = TextMuted
                        )
                    }

                    // Bolt badge icon in header
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(ElegantSurface)
                            .border(1.dp, ElegantBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = "Power status",
                            tint = ElegantLavender,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Interactive Glowing Lightbulb Center Stage
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Delicate background aura ring
                    Box(
                        modifier = Modifier
                            .size(230.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        ElegantLavender.copy(alpha = 0.12f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                color = ElegantLavender.copy(alpha = 0.15f),
                                shape = CircleShape
                            )
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.widthIn(max = 380.dp)
                    ) {
                        LightBulbView(
                            isLit = uiState.isBulbVisuallyLit,
                            preset = currentPreset,
                            onClick = {
                                viewModel.toggleBulb()
                            },
                            modifier = Modifier.size(220.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Оттенок лампы: ${currentPreset.name}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = ElegantLavender
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Color selection presets for bulb
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BulbPresets.forEachIndexed { index, preset ->
                                val isSelected = index == uiState.selectedColorPresetIndex
                                Box(
                                    modifier = Modifier
                                        .size(if (isSelected) 24.dp else 18.dp)
                                        .clip(CircleShape)
                                        .background(preset.primaryColor)
                                        .border(
                                            width = if (isSelected) 2.dp else 0.dp,
                                            color = if (isSelected) ElegantLavenderLight else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = ripple(bounded = false, radius = 14.dp),
                                            onClick = {
                                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                                                viewModel.selectColorPreset(index)
                                            }
                                        )
                                )
                            }
                        }
                    }
                }

                // Bottom Controls Section (Elegant Dark Surface Sheet)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                    color = ElegantSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ElegantBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 500.dp)
                            .padding(horizontal = 20.dp, vertical = 24.dp)
                            .padding(bottom = navBarPadding),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        // TWO PRIMARY BUTTONS: 1. Flashlight On/Off, 2. Lightbulb On/Off
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Button 1: Physical Flashlight On/Off
                            PowerSwitchButton(
                                title = stringResource(R.string.btn_flashlight),
                                subtitle = if (uiState.isFlashlightOn) "Фонарик горит" else "Фонарик выключен",
                                isOn = uiState.isFlashlightOn,
                                activeColor = ElegantLavender,
                                activeIcon = Icons.Filled.FlashlightOn,
                                inactiveIcon = Icons.Outlined.FlashlightOff,
                                testTag = "flashlight_button",
                                onClick = {
                                    val hasPermission = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.CAMERA
                                    ) == PackageManager.PERMISSION_GRANTED

                                    if (hasPermission) {
                                        viewModel.toggleFlashlight()
                                    } else {
                                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )

                            // Button 2: Screen Lightbulb On/Off
                            PowerSwitchButton(
                                title = stringResource(R.string.btn_screen_bulb),
                                subtitle = if (uiState.isBulbOn) "Лампочка горит" else "Лампочка выключена",
                                isOn = uiState.isBulbOn,
                                activeColor = currentPreset.primaryColor,
                                activeIcon = Icons.Filled.Lightbulb,
                                inactiveIcon = Icons.Outlined.Lightbulb,
                                testTag = "bulb_button",
                                onClick = {
                                    viewModel.toggleBulb()
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // MODE CONTROLLER CARD: Dropdown mode selection with dynamic controls (Свет, Стробоскоп, Диско, Морзе)
                        ModeControllerCard(
                            currentMode = uiState.mode,
                            isAnyLightActive = uiState.isFlashlightOn || uiState.isBulbOn,
                            onSelectMode = { newMode ->
                                viewModel.setMode(newMode)
                                if (newMode == FlashlightMode.DISCO && !uiState.hasAudioPermission) {
                                    audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            strobeFrequencyHz = uiState.strobeFrequencyHz,
                            onStrobeFrequencyChange = { newFreq ->
                                viewModel.setStrobeFrequency(newFreq)
                            },
                            discoDurationSec = uiState.discoDurationSec,
                            onDiscoDurationChange = { newDur ->
                                viewModel.setDiscoDuration(newDur)
                            },
                            discoAudioLevel = uiState.discoAudioLevel,
                            hasAudioPermission = uiState.hasAudioPermission,
                            onRequestAudioPermission = {
                                audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            },
                            morseText = uiState.morseText,
                            morseEncodedText = uiState.morseEncodedText,
                            currentMorseIndex = uiState.currentMorseIndex,
                            onMorseTextChange = { newText ->
                                viewModel.setMorseText(newText)
                            }
                        )
                    }
                }
            }
        }
    }
}
