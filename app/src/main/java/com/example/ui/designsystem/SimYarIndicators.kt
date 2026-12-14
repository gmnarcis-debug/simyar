package com.example.ui.designsystem

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.SimYarCyanPrimary
import com.example.ui.theme.SimYarGoldVip
import com.example.ui.theme.SimYarSemanticError
import com.example.ui.theme.SimYarSemanticRunning
import com.example.ui.theme.SimYarSemanticWarning
import com.example.ui.theme.SimYarTheme

enum class CircuitStatusType {
    READY,
    RUNNING,
    WARNING,
    ERROR
}

@Composable
fun StatusPill(
    text: String,
    statusType: CircuitStatusType = CircuitStatusType.READY,
    modifier: Modifier = Modifier
) {
    val (dotColor, textColor, bgColor, borderColor) = when (statusType) {
        CircuitStatusType.READY -> Quadruple(
            SimYarCyanPrimary,
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
            MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
        )
        CircuitStatusType.RUNNING -> Quadruple(
            SimYarSemanticRunning,
            SimYarSemanticRunning,
            SimYarSemanticRunning.copy(alpha = 0.12f),
            SimYarSemanticRunning.copy(alpha = 0.30f)
        )
        CircuitStatusType.WARNING -> Quadruple(
            SimYarSemanticWarning,
            SimYarSemanticWarning,
            SimYarSemanticWarning.copy(alpha = 0.12f),
            SimYarSemanticWarning.copy(alpha = 0.30f)
        )
        CircuitStatusType.ERROR -> Quadruple(
            SimYarSemanticError,
            SimYarSemanticError,
            SimYarSemanticError.copy(alpha = 0.14f),
            SimYarSemanticError.copy(alpha = 0.38f)
        )
    }

    Surface(
        shape = RoundedCornerShape(99.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.semantics {
            contentDescription = "وضعیت: $text"
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LedIndicator(color = dotColor, isActive = true, size = 8.dp)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                color = textColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
fun LedIndicator(
    color: Color,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 10.dp,
    pulseAnimation: Boolean = false
) {
    val pulseAlpha by if (pulseAnimation && isActive) {
        val transition = rememberInfiniteTransition(label = "led_pulse")
        transition.animateFloat(
            initialValue = 0.4f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse_alpha"
        )
    } else {
        rememberUpdatedState(1.0f)
    }

    Box(
        modifier = modifier
            .size(size)
            .then(
                if (isActive) {
                    Modifier.background(color.copy(alpha = 0.28f * pulseAlpha), CircleShape)
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size * 0.72f)
                .background(
                    if (isActive) color else color.copy(alpha = 0.25f),
                    CircleShape
                )
                .border(
                    width = 0.5.dp,
                    color = if (isActive) Color.White.copy(alpha = 0.55f) else Color.Transparent,
                    shape = CircleShape
                )
        )
    }
}

@Composable
fun VipBadge(
    modifier: Modifier = Modifier,
    text: String = "VIP",
    icon: ImageVector? = Icons.Default.Star,
    onClick: (() -> Unit)? = null
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val goldText = if (isDark) SimYarGoldVip else Color(0xFFB45309)
    val clickModifier = if (onClick != null) {
        Modifier.clickable { onClick() }
    } else Modifier

    Surface(
        shape = RoundedCornerShape(99.dp),
        color = goldText.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, goldText.copy(alpha = 0.45f)),
        modifier = modifier
            .then(clickModifier)
            .semantics { contentDescription = "نشان اشتراک طلایی VIP" }
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(goldText.copy(alpha = 0.12f), Color.Transparent)
                    )
                )
                .padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = goldText,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                color = goldText,
                fontWeight = FontWeight.Black,
                fontSize = 10.sp,
                letterSpacing = 0.5.sp
            )
        }
    }
}

@Composable
fun SimYarChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingDotColor: Color? = null,
    isVipLocked: Boolean = false
) {
    val containerColor = if (isSelected) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    }

    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .defaultMinSize(minHeight = 36.dp)
            .semantics {
                role = Role.Tab
                contentDescription = "$text ${if (isSelected) "انتخاب شده" else ""}"
            }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingDotColor != null) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(leadingDotColor, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (isVipLocked) {
                Spacer(modifier = Modifier.width(6.dp))
                VipBadge(text = "VIP", icon = null)
            }
        }
    }
}

@Composable
fun ProgressMeter(
    current: Int,
    max: Int,
    label: String,
    modifier: Modifier = Modifier,
    barColor: Color = MaterialTheme.colorScheme.primary
) {
    val progressRatio = (current.toFloat() / max.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "$current / $max",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressRatio)
                        .height(6.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(barColor)
                )
            }
        }
    }
}

@Preview(name = "Indicators Dark Preview", showBackground = true, backgroundColor = 0xFF0B0E14)
@Composable
private fun SimYarIndicatorsDarkPreview() {
    SimYarTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill(text = "مدار آماده اجرا", statusType = CircuitStatusType.READY)
                StatusPill(text = "اتصال کوتاه!", statusType = CircuitStatusType.ERROR)
                VipBadge()
            }
        }
    }
}
