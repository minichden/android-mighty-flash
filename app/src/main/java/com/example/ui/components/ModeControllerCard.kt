package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.FlashlightMode
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.ElegantBorder
import com.example.ui.theme.ElegantBorderLavender
import com.example.ui.theme.ElegantContainerPurple
import com.example.ui.theme.ElegantDeepPurple
import com.example.ui.theme.ElegantLavender
import com.example.ui.theme.ElegantLavenderLight
import com.example.ui.theme.ElegantSurfaceCard
import com.example.ui.theme.ElegantSurfaceInner
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun ModeControllerCard(
    currentMode: FlashlightMode,
    isAnyLightActive: Boolean,
    onSelectMode: (FlashlightMode) -> Unit,
    // Strobe props
    strobeFrequencyHz: Float,
    onStrobeFrequencyChange: (Float) -> Unit,
    // Disco props
    discoDurationSec: Float,
    onDiscoDurationChange: (Float) -> Unit,
    discoAudioLevel: Float,
    hasAudioPermission: Boolean,
    onRequestAudioPermission: () -> Unit,
    // Morse props
    morseText: String,
    morseEncodedText: String,
    currentMorseIndex: Int,
    onMorseTextChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var isDropdownExpanded by remember { mutableStateOf(false) }

    val cardBorderColor by animateColorAsState(
        targetValue = if (isAnyLightActive && currentMode != FlashlightMode.LIGHT) {
            ElegantBorderLavender
        } else {
            ElegantBorder
        },
        animationSpec = tween(200),
        label = "modeCardBorder"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mode_controller_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = ElegantSurfaceInner.copy(alpha = 0.55f)),
        border = BorderStroke(1.dp, cardBorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Dropdown Selector Row ("Режим")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Режим работы",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = currentMode.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                // Modern Dropdown Trigger Button
                Box {
                    Surface(
                        modifier = Modifier
                            .testTag("mode_dropdown_button")
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = ElegantLavenderLight),
                                onClick = {
                                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                    isDropdownExpanded = true
                                }
                            ),
                        shape = RoundedCornerShape(14.dp),
                        color = ElegantContainerPurple,
                        border = BorderStroke(1.dp, ElegantBorderLavender.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = getModeIcon(currentMode),
                                contentDescription = null,
                                tint = ElegantLavender,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = currentMode.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Выбор режима",
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Dropdown Menu with Mode Options
                    DropdownMenu(
                        expanded = isDropdownExpanded,
                        onDismissRequest = { isDropdownExpanded = false },
                        modifier = Modifier
                            .background(ElegantSurfaceCard)
                            .testTag("mode_dropdown_menu")
                    ) {
                        FlashlightMode.values().forEach { mode ->
                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(
                                        imageVector = getModeIcon(mode),
                                        contentDescription = null,
                                        tint = if (mode == currentMode) ElegantLavender else TextMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                text = {
                                    Text(
                                        text = mode.title,
                                        color = if (mode == currentMode) ElegantLavender else TextPrimary,
                                        fontWeight = if (mode == currentMode) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 15.sp
                                    )
                                },
                                onClick = {
                                    onSelectMode(mode)
                                    isDropdownExpanded = false
                                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                                },
                                modifier = Modifier.testTag("menu_item_${mode.name}")
                            )
                        }
                    }
                }
            }

            // Animated Mode Specific Content
            AnimatedContent(
                targetState = currentMode,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                label = "modeContentTransition"
            ) { mode ->
                when (mode) {
                    FlashlightMode.LIGHT -> {
                        // Continuous Light Panel (No extra controls)
                        LightModePanel()
                    }
                    FlashlightMode.STROBE -> {
                        // Strobe Panel
                        StrobeModePanel(
                            frequencyHz = strobeFrequencyHz,
                            onFrequencyChange = onStrobeFrequencyChange
                        )
                    }
                    FlashlightMode.DISCO -> {
                        // Disco Panel (Beat reactive with microphone)
                        DiscoModePanel(
                            durationSec = discoDurationSec,
                            onDurationChange = onDiscoDurationChange,
                            audioLevel = discoAudioLevel,
                            hasPermission = hasAudioPermission,
                            onRequestPermission = onRequestAudioPermission
                        )
                    }
                    FlashlightMode.MORSE -> {
                        // Morse Code Panel (Custom text and preview)
                        MorseModePanel(
                            morseText = morseText,
                            morseEncoded = morseEncodedText,
                            currentIndex = currentMorseIndex,
                            onTextChange = onMorseTextChange
                        )
                    }
                }
            }
        }
    }
}

private fun getModeIcon(mode: FlashlightMode): ImageVector {
    return when (mode) {
        FlashlightMode.LIGHT -> Icons.Default.LightMode
        FlashlightMode.STROBE -> Icons.Default.Waves
        FlashlightMode.DISCO -> Icons.Default.GraphicEq
        FlashlightMode.MORSE -> Icons.Default.Radio
    }
}

@Composable
private fun LightModePanel() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ElegantSurfaceCard.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, ElegantBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(ElegantContainerPurple),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.LightMode,
                    contentDescription = null,
                    tint = ElegantLavender,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = "Постоянное непрерывное свечение без мерцания",
                fontSize = 13.sp,
                color = TextSecondary,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun StrobeModePanel(
    frequencyHz: Float,
    onFrequencyChange: (Float) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val presets = listOf(3.0f, 6.0f, 10.0f, 18.0f)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Speed,
                    contentDescription = null,
                    tint = ElegantLavender,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Частота стробоскопа",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ElegantDeepPurple,
                border = BorderStroke(1.dp, ElegantBorderLavender)
            ) {
                Text(
                    text = String.format(Locale.getDefault(), "%.1f Гц", frequencyHz),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = ElegantLavenderLight,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        // Frequency Slider
        Slider(
            value = frequencyHz,
            onValueChange = { newValue ->
                onFrequencyChange(newValue)
            },
            valueRange = 1.0f..25.0f,
            steps = 47,
            colors = SliderDefaults.colors(
                thumbColor = ElegantLavender,
                activeTrackColor = ElegantLavender,
                inactiveTrackColor = ElegantSurfaceCard
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("strobe_slider")
        )

        // Strobe Preset Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            presets.forEach { presetVal ->
                val isSelected = Math.abs(frequencyHz - presetVal) < 0.3f
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                            onFrequencyChange(presetVal)
                        },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) ElegantContainerPurple else ElegantSurfaceCard,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) ElegantBorderLavender else ElegantBorder
                    )
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${presetVal.toInt()} Гц",
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) ElegantLavenderLight else TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoModePanel(
    durationSec: Float,
    onDurationChange: (Float) -> Unit,
    audioLevel: Float,
    hasPermission: Boolean,
    onRequestPermission: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val presets = listOf(0.01f, 0.05f, 0.10f, 0.25f)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!hasPermission) {
            // Permission request banner for microphone
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = ElegantDeepPurple,
                border = BorderStroke(1.dp, AmberGlow.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MicOff,
                        contentDescription = null,
                        tint = AmberGlow,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Требуется доступ к микрофону",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Чтобы улавливать ритм музыки и моргать в такт",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                    Button(
                        onClick = onRequestPermission,
                        colors = ButtonDefaults.buttonColors(containerColor = AmberGlow),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("grant_mic_permission_btn")
                    ) {
                        Text(
                            text = "Разрешить",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                }
            }
        } else {
            // Dynamic Audio Level Visualizer Indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = "Микрофон активен",
                    tint = ElegantLavender,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Чувствительность к биту",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.weight(1f))
                LinearProgressIndicator(
                    progress = { audioLevel },
                    modifier = Modifier
                        .width(90.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (audioLevel > 0.4f) AmberGlow else ElegantLavender,
                    trackColor = ElegantSurfaceCard
                )
            }
        }

        // Duration Slider Row & Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = null,
                    tint = ElegantLavender,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Длительность вспышки",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ElegantDeepPurple,
                border = BorderStroke(1.dp, ElegantBorderLavender)
            ) {
                Text(
                    text = String.format(Locale.getDefault(), "%.2f сек", durationSec),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = ElegantLavenderLight,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        // Duration Slider (0.01 to 0.50 sec)
        Slider(
            value = durationSec,
            onValueChange = { onDurationChange(it) },
            valueRange = 0.01f..0.50f,
            steps = 49,
            colors = SliderDefaults.colors(
                thumbColor = ElegantLavender,
                activeTrackColor = ElegantLavender,
                inactiveTrackColor = ElegantSurfaceCard
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("disco_duration_slider")
        )

        // 4 Presets for Disco duration
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            presets.forEach { presetVal ->
                val isSelected = Math.abs(durationSec - presetVal) < 0.015f
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                            onDurationChange(presetVal)
                        },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) ElegantContainerPurple else ElegantSurfaceCard,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) ElegantBorderLavender else ElegantBorder
                    )
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${String.format(Locale.getDefault(), "%.2f", presetVal)} с",
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) ElegantLavenderLight else TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MorseModePanel(
    morseText: String,
    morseEncoded: String,
    currentIndex: Int,
    onTextChange: (String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val quickPhrases = listOf("SOS", "HELP", "HELLO", "OK")

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Text Input Field (defaults to "SOS")
        OutlinedTextField(
            value = morseText,
            onValueChange = { onTextChange(it) },
            label = { Text("Текст для передачи") },
            placeholder = { Text("SOS") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("morse_text_input"),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElegantLavender,
                unfocusedBorderColor = ElegantBorder,
                focusedLabelColor = ElegantLavenderLight,
                unfocusedLabelColor = TextMuted,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedContainerColor = ElegantSurfaceCard,
                unfocusedContainerColor = ElegantSurfaceCard
            )
        )

        // Quick Preset Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickPhrases.forEach { phrase ->
                val isSelected = morseText.equals(phrase, ignoreCase = true)
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                            onTextChange(phrase)
                        },
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) ElegantContainerPurple else ElegantSurfaceCard,
                    border = BorderStroke(1.dp, if (isSelected) ElegantBorderLavender else ElegantBorder)
                ) {
                    Text(
                        text = phrase,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) ElegantLavenderLight else TextSecondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Morse Code Pattern Preview
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = ElegantSurfaceCard.copy(alpha = 0.6f),
            border = BorderStroke(1.dp, ElegantBorder)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Код Морзе:",
                    fontSize = 11.sp,
                    color = TextMuted,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (morseEncoded.isNotEmpty()) morseEncoded else "—",
                    fontSize = 15.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    color = AmberGlow,
                    letterSpacing = 2.sp
                )
            }
        }
    }
}
