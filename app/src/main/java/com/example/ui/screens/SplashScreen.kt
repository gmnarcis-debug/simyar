package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.SimYarBgDark
import com.example.ui.theme.SimYarCyanGlow
import com.example.ui.theme.SimYarCyanPrimary
import com.example.ui.theme.SimYarGoldVip
import com.example.ui.theme.SimYarSemanticRunning
import com.example.ui.theme.SimYarSurfaceDark
import com.example.ui.theme.SimYarTextMutedDark
import com.example.ui.theme.SimYarTextSecondaryDark
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    val scale = remember { Animatable(0.4f) }
    val contentAlpha = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "circuit_rotation")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.10f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
        )
        contentAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800)
        )
        delay(1800)
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF06080D),
                        SimYarBgDark,
                        Color(0xFF04060A)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // پس‌زمینه نقطه‌ای مهندسی ملایم
        Canvas(modifier = Modifier.fillMaxSize().alpha(0.32f)) {
            val step = 28.dp.toPx()
            val w = size.width
            val h = size.height
            var x = step / 2f
            while (x < w) {
                var y = step / 2f
                while (y < h) {
                    drawCircle(
                        color = Color(0xFF253047),
                        radius = 1.4f,
                        center = Offset(x, y)
                    )
                    y += step
                }
                x += step
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.alpha(contentAlpha.value)
        ) {
            // لوگوی متحرک مدرن هسته مدار و رله
            Box(
                modifier = Modifier
                    .size(144.dp)
                    .scale(scale.value),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)

                    // هاله خارجی
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(SimYarCyanGlow, Color.Transparent),
                            center = center,
                            radius = 70f * pulse
                        ),
                        center = center
                    )

                    // حلقه گردان با گرادیان مهندسی
                    rotate(rotation, pivot = center) {
                        drawCircle(
                            brush = Brush.sweepGradient(
                                listOf(
                                    SimYarCyanPrimary,
                                    SimYarGoldVip,
                                    SimYarSemanticRunning,
                                    Color.Transparent
                                )
                            ),
                            radius = 60f * pulse,
                            center = center,
                            style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                        )
                    }

                    // حلقه دوم ایستا با دایره‌های ترمینال
                    drawCircle(
                        color = SimYarCyanPrimary.copy(alpha = 0.16f),
                        radius = 44f,
                        center = center
                    )
                    drawCircle(
                        color = SimYarCyanPrimary,
                        radius = 25f,
                        center = center,
                        style = Stroke(width = 2.4f)
                    )

                    // نماد صاعقه الکتریکی دقیق
                    val boltPath = androidx.compose.ui.graphics.Path().apply {
                        moveTo(center.x + 3f, center.y - 16f)
                        lineTo(center.x - 9f, center.y + 2f)
                        lineTo(center.x + 2f, center.y + 2f)
                        lineTo(center.x - 3f, center.y + 16f)
                        lineTo(center.x + 9f, center.y - 2f)
                        lineTo(center.x - 2f, center.y - 2f)
                        close()
                    }
                    drawPath(boltPath, color = SimYarGoldVip)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // عنوان برند
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Black,
                color = Color(0xFFF1F5F9),
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // برچسب نسخه مهندسی
            Box(
                modifier = Modifier
                    .background(SimYarSurfaceDark, RoundedCornerShape(20.dp))
                    .border(1.dp, SimYarCyanPrimary.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(SimYarSemanticRunning, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "طراحی مدار فرمان و قدرت و شبیه‌ساز PLC",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = SimYarTextSecondaryDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "استاندارد برق صنعتی ۲۳۰/۴۰۰ V / ۵۰ Hz",
                style = MaterialTheme.typography.labelSmall,
                color = SimYarTextMutedDark
            )
        }

        // پانوشت مشخصات تیم و استودیو
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.developer_team),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFE2E8F0)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "طراحی و شبیه‌سازی مهندسی برق صنعتی",
                style = MaterialTheme.typography.labelSmall,
                color = SimYarTextMutedDark
            )
        }
    }
}
