package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ElegantBorder
import com.example.ui.theme.ElegantBorderLavender
import com.example.ui.theme.ElegantContainerPurple
import com.example.ui.theme.ElegantDeepPurple
import com.example.ui.theme.ElegantLavender
import com.example.ui.theme.ElegantLavenderLight
import com.example.ui.theme.ElegantSurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun PowerSwitchButton(
    title: String,
    subtitle: String,
    isOn: Boolean,
    activeColor: Color,
    activeIcon: ImageVector,
    inactiveIcon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val haptic = LocalHapticFeedback.current

    val buttonScale by animateFloatAsState(
        targetValue = if (isOn) 1.02f else 1.0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "btnScale"
    )

    val elevation by animateDpAsState(
        targetValue = if (isOn) 6.dp else 0.dp,
        label = "btnElevation"
    )

    val animatedBorderColor by animateColorAsState(
        targetValue = if (isOn) activeColor.copy(alpha = 0.6f) else ElegantBorder,
        animationSpec = tween(200),
        label = "borderColor"
    )

    val animatedCardBg by animateColorAsState(
        targetValue = if (isOn) activeColor else ElegantContainerPurple.copy(alpha = 0.55f),
        animationSpec = tween(200),
        label = "cardBg"
    )

    val contentColor = if (isOn) ElegantDeepPurple else TextPrimary
    val subContentColor = if (isOn) ElegantDeepPurple.copy(alpha = 0.8f) else TextMuted

    Card(
        modifier = modifier
            .scale(buttonScale)
            .testTag(testTag)
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = activeColor),
                enabled = enabled,
                onClick = {
                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                    onClick()
                }
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = animatedCardBg),
        border = BorderStroke(1.dp, animatedBorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Icon Container
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            if (isOn) {
                                ElegantDeepPurple.copy(alpha = 0.15f)
                            } else {
                                Color(0xFF1C1B1F)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isOn) activeIcon else inactiveIcon,
                        contentDescription = "$title switch icon",
                        tint = if (isOn) ElegantDeepPurple else TextMuted,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Status Badge (ВКЛ / ВЫКЛ)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isOn) ElegantDeepPurple.copy(alpha = 0.18f) else Color(0xFF1C1B1F),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isOn) ElegantDeepPurple.copy(alpha = 0.3f) else ElegantBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (isOn) ElegantDeepPurple else TextMuted)
                        )
                        Text(
                            text = if (isOn) stringResource(R.string.state_on) else stringResource(R.string.state_off),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isOn) ElegantDeepPurple else TextMuted,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = subContentColor,
                    maxLines = 1
                )
            }
        }
    }
}
