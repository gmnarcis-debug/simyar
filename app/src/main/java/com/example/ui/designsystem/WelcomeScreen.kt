package com.example.ui.designsystem

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ElectricalServices
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.SimYarCyanPrimary
import com.example.ui.theme.SimYarGoldVip
import com.example.ui.theme.SimYarSemanticRunning
import com.example.ui.theme.SimYarTheme

/**
 * صفحه خوش‌آمدگویی و معرفی سیمیار (Welcome Screen)
 * معرفی امکانات کلیدی (طراحی مدار، شبیه‌سازی زنده، شبیه‌ساز PLC)
 * به همراه راهنمای قدم به قدم برای ساخت اولین مدار
 */
@Composable
fun WelcomeScreen(
    onStartFirstProject: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    val infiniteTransition = rememberInfiniteTransition(label = "pulse_circuit")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "circuit_pulse"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // نشان گرافیکی مدار در حال کار با Canvas
        Box(
            modifier = Modifier
                .size(110.dp)
                .semantics { contentDescription = "نشان متحرک سیمیار" },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(SimYarCyanPrimary.copy(alpha = 0.25f), Color.Transparent),
                        center = center,
                        radius = size.width / 2f * pulseScale
                    ),
                    radius = size.width / 2f * pulseScale
                )
                drawCircle(
                    color = SimYarCyanPrimary.copy(alpha = 0.4f),
                    radius = 42f * pulseScale,
                    center = center,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
                drawCircle(
                    color = SimYarCyanPrimary,
                    radius = 28f,
                    center = center,
                    style = Stroke(width = 3.dp.toPx())
                )
            }
            Icon(
                imageVector = Icons.Outlined.Bolt,
                contentDescription = null,
                tint = SimYarGoldVip,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // سلام و خوش‌آمدگویی
        Text(
            text = "به «سیمیار» خوش آمدید",
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "سامانه تخصصی طراحی مدار فرمان و قدرت و شبیه‌ساز PLC لدر",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        // ۳ قابلیت اصلی
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FeaturePillCard(
                icon = Icons.Outlined.AccountTree,
                title = "طراحی مدار",
                desc = "المان‌های IEC",
                tint = SimYarCyanPrimary,
                modifier = Modifier.weight(1f)
            )
            FeaturePillCard(
                icon = Icons.Outlined.PlayCircle,
                title = "شبیه‌سازی زنده",
                desc = "پایش جریان با BFS",
                tint = SimYarSemanticRunning,
                modifier = Modifier.weight(1f)
            )
            FeaturePillCard(
                icon = Icons.Outlined.Memory,
                title = "شبیه‌ساز PLC",
                desc = "زبان نردبانی Ladder",
                tint = SimYarGoldVip,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // راهنمای ۳ مرحله‌ای ساخت اولین پروژه
        SectionHeader(title = "راهنمای گام‌به‌گام ساخت اولین مدار")

        Spacer(modifier = Modifier.height(8.dp))

        StepGuideItem(
            stepNumber = "۱",
            title = "انتخاب و قرار دادن قطعات",
            description = "از نوار پایین یا کتابخانه کامل، فاز (L)، کلید مینیاتوری (MCB)، شستی‌ها و کنتاکتور (KM1) را روی بوم قرار دهید.",
            icon = Icons.Outlined.ElectricalServices
        )

        Spacer(modifier = Modifier.height(8.dp))

        StepGuideItem(
            stepNumber = "۲",
            title = "اتصال سیم‌ها بین ترمینال‌ها",
            description = "با لمس پایانه خروجی هر قطعه (مانند L یا 14) و سپس لمس پایانه ورودی قطعه بعدی، سیم‌بندی را انجام دهید.",
            icon = Icons.Outlined.TouchApp
        )

        Spacer(modifier = Modifier.height(8.dp))

        StepGuideItem(
            stepNumber = "۳",
            title = "اجرای شبیه‌سازی و فشردن شستی‌ها",
            description = "کلید سبز شناور Run را بزنید، شستی استارت را فشار دهید و روشن شدن بوبین و خودنگهدار را به صورت زنده تماشا کنید.",
            icon = Icons.Outlined.CheckCircle
        )

        Spacer(modifier = Modifier.height(28.dp))

        // دکمه شروع اولین پروژه
        SimYarButton(
            text = "شروع و ایجاد اولین مدار",
            onClick = onStartFirstProject,
            variant = SimYarButtonVariant.PRIMARY,
            icon = Icons.Outlined.ArrowForward,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun FeaturePillCard(
    icon: ImageVector,
    title: String,
    desc: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    SimYarCard(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun StepGuideItem(
    stepNumber: String,
    title: String,
    description: String,
    icon: ImageVector
) {
    SimYarCard(
        shape = RoundedCornerShape(12.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stepNumber,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 17.sp
                )
            }
        }
    }
}

@Preview(name = "Welcome Screen Dark Preview", showBackground = true, backgroundColor = 0xFF0B0E14)
@Composable
private fun WelcomeScreenPreview() {
    SimYarTheme(darkTheme = true) {
        WelcomeScreen(onStartFirstProject = {})
    }
}
