package com.example.ui.designsystem

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.SimYarBlueDark
import com.example.ui.theme.SimYarSemanticError
import com.example.ui.theme.SimYarTheme

enum class SimYarButtonVariant {
    PRIMARY,
    SECONDARY,
    GHOST,
    DANGER
}

/**
 * دکمه‌های مدرن سیمیار با حس لمسی (Spring Scale)، گرادیان کبالت و سطوح تونال
 */
@Composable
fun SimYarButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: SimYarButtonVariant = SimYarButtonVariant.PRIMARY,
    icon: ImageVector? = null,
    isLoading: Boolean = false,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
) {
    val shape = RoundedCornerShape(14.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = spring(stiffness = 600f),
        label = "btn_press_scale"
    )

    when (variant) {
        SimYarButtonVariant.PRIMARY -> {
            val primaryColor = MaterialTheme.colorScheme.primary
            val brush = if (enabled && !isLoading) {
                Brush.horizontalGradient(listOf(primaryColor, SimYarBlueDark))
            } else {
                Brush.horizontalGradient(
                    listOf(
                        MaterialTheme.colorScheme.surfaceVariant,
                        MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            }
            val contentCol = if (enabled && !isLoading) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            }

            Button(
                onClick = onClick,
                enabled = enabled && !isLoading,
                shape = shape,
                interactionSource = interactionSource,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = contentCol,
                    disabledContainerColor = Color.Transparent,
                    disabledContentColor = contentCol
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 2.dp,
                    pressedElevation = 0.dp
                ),
                contentPadding = PaddingValues(0.dp),
                modifier = modifier
                    .scale(scale)
                    .defaultMinSize(minWidth = 64.dp, minHeight = 48.dp)
                    .clip(shape)
                    .background(brush)
                    .semantics { role = Role.Button }
            ) {
                Box(
                    modifier = Modifier.padding(contentPadding),
                    contentAlignment = Alignment.Center
                ) {
                    ButtonContent(
                        text = text,
                        icon = icon,
                        isLoading = isLoading,
                        contentColor = contentCol
                    )
                }
            }
        }

        SimYarButtonVariant.SECONDARY -> {
            val containerCol = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            val borderCol = if (enabled) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
            val contentCol = if (enabled) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            }

            Surface(
                onClick = onClick,
                enabled = enabled && !isLoading,
                shape = shape,
                color = containerCol,
                border = BorderStroke(1.dp, borderCol),
                interactionSource = interactionSource,
                modifier = modifier
                    .scale(scale)
                    .defaultMinSize(minWidth = 64.dp, minHeight = 48.dp)
                    .semantics { role = Role.Button }
            ) {
                Box(
                    modifier = Modifier.padding(contentPadding),
                    contentAlignment = Alignment.Center
                ) {
                    ButtonContent(
                        text = text,
                        icon = icon,
                        isLoading = isLoading,
                        contentColor = contentCol
                    )
                }
            }
        }

        SimYarButtonVariant.GHOST -> {
            TextButton(
                onClick = onClick,
                enabled = enabled && !isLoading,
                shape = shape,
                interactionSource = interactionSource,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                ),
                contentPadding = contentPadding,
                modifier = modifier
                    .scale(scale)
                    .defaultMinSize(minWidth = 56.dp, minHeight = 48.dp)
                    .semantics { role = Role.Button }
            ) {
                ButtonContent(
                    text = text,
                    icon = icon,
                    isLoading = isLoading,
                    contentColor = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            }
        }

        SimYarButtonVariant.DANGER -> {
            Button(
                onClick = onClick,
                enabled = enabled && !isLoading,
                shape = shape,
                interactionSource = interactionSource,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SimYarSemanticError,
                    contentColor = Color.White,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                ),
                contentPadding = contentPadding,
                modifier = modifier
                    .scale(scale)
                    .defaultMinSize(minWidth = 64.dp, minHeight = 48.dp)
                    .semantics { role = Role.Button }
            ) {
                ButtonContent(
                    text = text,
                    icon = icon,
                    isLoading = isLoading,
                    contentColor = Color.White
                )
            }
        }
    }
}

@Composable
private fun ButtonContent(
    text: String,
    icon: ImageVector?,
    isLoading: Boolean,
    contentColor: Color
) {
    if (isLoading) {
        CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            strokeWidth = 2.dp,
            color = contentColor
        )
    } else {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = contentColor
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
        }
    }
}

/**
 * دکمه آیکونی مدرن با حداقل اندازه ۴۸dp
 */
@Composable
fun SimYarIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    backgroundColor: Color = Color.Transparent,
    borderColor: Color? = null,
    size: Dp = 48.dp,
    iconSize: Dp = 21.dp,
    enabled: Boolean = true
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(13.dp),
        color = backgroundColor,
        border = borderColor?.let { BorderStroke(1.dp, it) },
        modifier = modifier
            .defaultMinSize(minWidth = size, minHeight = size)
            .semantics {
                this.contentDescription = contentDescription
                this.role = Role.Button
            }
    ) {
        Box(
            modifier = Modifier.size(size),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) tint else tint.copy(alpha = 0.35f),
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Preview(name = "Buttons Dark Mode", showBackground = true, backgroundColor = 0xFF0B0E14)
@Composable
private fun SimYarButtonDarkPreview() {
    SimYarTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Row(modifier = Modifier.defaultMinSize(minWidth = 300.dp)) {
                SimYarButton(text = "دکمه اصلی", onClick = {}, variant = SimYarButtonVariant.PRIMARY)
                Spacer(modifier = Modifier.width(8.dp))
                SimYarButton(text = "دکمه ثانویه", onClick = {}, variant = SimYarButtonVariant.SECONDARY)
            }
        }
    }
}
