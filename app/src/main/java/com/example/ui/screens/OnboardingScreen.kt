package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.designsystem.SimYarButton
import com.example.ui.designsystem.SimYarButtonVariant
import com.example.ui.theme.SimYarCyanPrimary
import com.example.ui.theme.SimYarGoldVip
import com.example.ui.theme.SimYarSemanticRunning

data class OnboardingStep(
    val title: String,
    val subtitle: String,
    val description: String,
    val icon: ImageVector,
    val accentColor: Color
)

@Composable
fun OnboardingScreen(
    onFinishOnboarding: () -> Unit
) {
    val steps = listOf(
        OnboardingStep(
            title = "طراحی آسان مدارات فرمان و قدرت",
            subtitle = "کتابخانه کامل المان‌های استاندارد IEC",
            description = "کنتاکتورها، رله‌های حرارتی، کلیدهای مینیاتوری، شستی‌ها و تایمرها را با چند لمس روی بوم قرار دهید و سیم‌بندی کنید.",
            icon = Icons.Outlined.AccountTree,
            accentColor = SimYarCyanPrimary
        ),
        OnboardingStep(
            title = "شبیه‌سازی زنده و پویای جریان",
            subtitle = "تحلیل دقیق گره‌ها و ترتیب فاز",
            description = "حرکت روان جریان الکتریکی، عملکرد واقعی خودنگهدار کنتاکتور، تایمرهای تاخیری و تشخیص آنی اتصالی و خطای اینترلاک حفاظتی.",
            icon = Icons.Outlined.Memory,
            accentColor = SimYarSemanticRunning
        ),
        OnboardingStep(
            title = "برنامه‌نویسی و شبیه‌ساز PLC لدر",
            subtitle = "پشتیبانی از دستورات استاندارد IEC 61131-3",
            description = "رانگ‌های نردبانی بسازید و آدرس‌های ورودی و خروجی I0.0 تا Q0.0 را به صورت دوطرفه با قطعات مدار واقعی همگام کنید.",
            icon = Icons.Outlined.School,
            accentColor = SimYarGoldVip
        )
    )

    var currentStepIndex by remember { mutableIntStateOf(0) }
    val currentStep = steps[currentStepIndex]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        currentStep.accentColor.copy(alpha = 0.12f),
                        Color.Transparent,
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        // دکمه رد کردن در گوشه بالا
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = onFinishOnboarding,
                modifier = Modifier.height(48.dp)
            ) {
                Text(
                    text = "رد شدن",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        AnimatedContent(
            targetState = currentStepIndex,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "onboarding_step",
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(bottom = 84.dp)
        ) { index ->
            val step = steps[index]
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(124.dp)
                        .clip(CircleShape)
                        .background(step.accentColor.copy(alpha = 0.12f))
                        .border(1.5.dp, step.accentColor.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(86.dp)
                            .clip(CircleShape)
                            .background(step.accentColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = step.icon,
                            contentDescription = null,
                            tint = step.accentColor,
                            modifier = Modifier.size(46.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = step.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(step.accentColor.copy(alpha = 0.14f))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = step.subtitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = step.accentColor,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = step.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 23.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }

        // نشانگرهای صفحات + دکمه‌های پایین
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                steps.indices.forEach { index ->
                    val width by animateDpAsState(
                        targetValue = if (index == currentStepIndex) 28.dp else 8.dp,
                        label = "dot_width"
                    )
                    Box(
                        modifier = Modifier
                            .size(width = width, height = 8.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(
                                if (index == currentStepIndex) currentStep.accentColor
                                else MaterialTheme.colorScheme.outlineVariant
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentStepIndex > 0) {
                    SimYarButton(
                        text = "مرحله قبل",
                        variant = SimYarButtonVariant.SECONDARY,
                        onClick = { currentStepIndex-- }
                    )
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                SimYarButton(
                    text = if (currentStepIndex == steps.lastIndex) "شروع کار با سیمیار" else "ادامه",
                    variant = SimYarButtonVariant.PRIMARY,
                    onClick = {
                        if (currentStepIndex < steps.lastIndex) {
                            currentStepIndex++
                        } else {
                            onFinishOnboarding()
                        }
                    }
                )
            }
        }
    }
}
