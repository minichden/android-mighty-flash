package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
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
fun StrobeControllerCard(
    isStrobeOn: Boolean,
    frequencyHz: Float,
    isAnyLightActive: Boolean,
    onToggleStrobe: () -> Unit,
    onFrequencyChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    val cardBorderColor by animateColorAsState(
        targetValue = if (isStrobeOn) ElegantBorderLavender else ElegantBorder,
        animationSpec = tween(200),
        label = "strobeBorder"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("strobe_controller_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = ElegantSurfaceInner.copy(alpha = 0.5f)),
        border = BorderStroke(1.dp, cardBorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header Row: Strobe Switch and Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (isStrobeOn) {
                                    ElegantLavender.copy(alpha = 0.2f)
                                } else {
                                    Color(0xFF1C1B1F)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Waves,
                            contentDescription = "Strobe Icon",
                            tint = if (isStrobeOn) ElegantLavender else TextMuted,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column {
                        Text(
                            text = stringResource(R.string.strobe_mode),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = if (isStrobeOn) stringResource(R.string.strobe_active) else stringResource(R.string.strobe_inactive),
                            fontSize = 12.sp,
                            color = if (isStrobeOn) ElegantLavender else TextMuted
                        )
                    }
                }

                // Interactive Switch for Strobe Mode
                Switch(
                    checked = isStrobeOn,
                    onCheckedChange = {
                        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                        onToggleStrobe()
                    },
                    modifier = Modifier.testTag("strobe_switch"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = ElegantDeepPurple,
                        checkedTrackColor = ElegantLavender,
                        uncheckedThumbColor = TextMuted,
                        uncheckedTrackColor = ElegantContainerPurple,
                        uncheckedBorderColor = ElegantBorder
                    )
                )
            }

            // Expanded interactive controls when strobe is active or previewing
            AnimatedVisibility(
                visible = isStrobeOn,
                enter = expandVertically(animationSpec = tween(250)) + fadeIn(),
                exit = shrinkVertically(animationSpec = tween(200)) + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                ) {
                    // Frequency Readout Box
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF1C1B1F),
                        border = BorderStroke(1.dp, ElegantBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Speed,
                                    contentDescription = "Speed",
                                    tint = ElegantLavender,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.strobe_frequency),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextSecondary
                                )
                            }

                            val periodMs = (1000f / frequencyHz).toInt()
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = String.format(Locale.getDefault(), "%.1f", frequencyHz),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = ElegantLavender
                                )
                                Text(
                                    text = "Гц",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ElegantLavender
                                )
                                Text(
                                    text = "($periodMs мс)",
                                    fontSize = 12.sp,
                                    color = TextMuted
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Smooth Interactive Slider for Frequency (1.0 Hz to 25.0 Hz)
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "1.0 Гц (Медленно)",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                            Text(
                                text = "25.0 Гц (Быстро)",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }

                        Slider(
                            value = frequencyHz,
                            onValueChange = { newFreq ->
                                onFrequencyChange(newFreq)
                            },
                            valueRange = 1.0f..25.0f,
                            steps = 47,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("strobe_slider"),
                            colors = SliderDefaults.colors(
                                thumbColor = ElegantLavender,
                                activeTrackColor = ElegantLavender,
                                inactiveTrackColor = ElegantContainerPurple
                            )
                        )
                    }

                    // Quick Frequency Preset Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val presets = listOf(
                            1.0f to "1 Гц",
                            5.0f to "5 Гц",
                            10.0f to "10 Гц",
                            20.0f to "20 Гц"
                        )

                        presets.forEach { (presetFreq, label) ->
                            val isSelected = kotlin.math.abs(frequencyHz - presetFreq) < 0.3f
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) ElegantLavender.copy(alpha = 0.2f) else Color(0xFF1C1B1F),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) ElegantLavender else ElegantBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = ripple(bounded = true),
                                        onClick = {
                                             haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                                             onFrequencyChange(presetFreq)
                                        }
                                    )
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) ElegantLavender else TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    if (!isAnyLightActive) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.WarningAmber,
                                contentDescription = null,
                                tint = AmberGlow,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Включите фонарик или лампочку для мерцания",
                                fontSize = 11.sp,
                                color = AmberGlow
                            )
                        }
                    }
                }
            }
        }
    }
}
