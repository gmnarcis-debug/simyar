package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.FormatListNumbered
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.ui.components.BeginnerGuideDialog
import com.example.ui.components.VipUpgradeDialog
import com.example.util.HapticUtils
import com.example.util.PersianUtils
import com.example.ui.designsystem.SectionHeader
import com.example.ui.designsystem.SettingsRow
import com.example.ui.designsystem.SimYarCard
import com.example.ui.designsystem.SimYarTopBar
import com.example.ui.theme.SimYarGoldVip
import com.example.ui.theme.SimYarGoldVipEnd
import com.example.ui.theme.SimYarSemanticRunning
import com.example.viewmodel.AppNavScreen
import com.example.viewmodel.SimYarViewModel

@Composable
fun SettingsScreen(
    viewModel: SimYarViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val usePersianDigits by viewModel.usePersianDigits.collectAsState()
    val isSnapToGrid by viewModel.isSnapToGrid.collectAsState()
    val isVipUnlocked by viewModel.billingRepository.isVipUnlocked.collectAsState()
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()
    val isHapticEnabled by viewModel.isHapticEnabled.collectAsState()
    var showVipDialog by remember { mutableStateOf(false) }
    var showBeginnerGuide by remember { mutableStateOf(false) }

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val vipAccent = if (isDark) SimYarGoldVip else Color(0xFFB45309)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SimYarTopBar(
            title = "تنظیمات سیمیار",
            subtitle = "شخصی‌سازی محیط طراحی، ظاهر و امکانات مهندسی",
            actions = {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "تنظیمات",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // کارت وضعیت اشتراک VIP
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isVipUnlocked) SimYarGoldVip.copy(alpha = 0.55f) else vipAccent.copy(alpha = 0.35f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    vipAccent.copy(alpha = if (isDark) 0.14f else 0.10f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(vipAccent.copy(alpha = 0.16f))
                                    .border(1.dp, vipAccent.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isVipUnlocked) Icons.Outlined.AutoAwesome else Icons.Outlined.Diamond,
                                    contentDescription = null,
                                    tint = vipAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isVipUnlocked) "نسخه حرفه‌ای VIP فعال است" else "نسخه پایه رایگان",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isVipUnlocked) vipAccent else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (isVipUnlocked) {
                                        "دسترسی نامحدود به تمام پروژه‌ها و آموزش‌ها"
                                    } else {
                                        PersianUtils.toPersianDigits(
                                            if (usePersianDigits) "محدودیت ذخیره ۳ پروژه و ۵ درس اول"
                                            else "محدودیت ذخیره 3 پروژه و 5 درس اول"
                                        )
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (!isVipUnlocked) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { showVipDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SimYarGoldVip,
                                    contentColor = Color.Black
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = "ارتقا VIP",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(SimYarSemanticRunning.copy(alpha = 0.16f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "فعال",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SimYarSemanticRunning,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            SectionHeader(title = "ظاهر و محیط مهندسی")

            // کارت گزینه‌های تنظیمی
            SimYarCard(shape = RoundedCornerShape(16.dp)) {
                SettingsRow(
                    icon = Icons.Outlined.ColorLens,
                    title = "حالت تیره (Dark Mode)",
                    subtitle = "پوسته تیره مهندسی جهت تمرکز بالا و کاهش خستگی چشم",
                    checked = isDarkTheme,
                    onCheckedChange = {
                        HapticUtils.tap(context, view, isHapticEnabled)
                        viewModel.setDarkTheme(it)
                    }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SettingsRow(
                    icon = Icons.Outlined.FormatListNumbered,
                    title = "اعداد فارسی",
                    subtitle = "نمایش مقادیر تایمرها، تاریخ و شمارنده‌ها با ارقام فارسی",
                    checked = usePersianDigits,
                    onCheckedChange = {
                        HapticUtils.tap(context, view, isHapticEnabled)
                        viewModel.togglePersianDigits()
                    }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SettingsRow(
                    icon = Icons.Outlined.GridOn,
                    title = "شبکه شطرنجی (Snap to Grid)",
                    subtitle = "چسبیدن خودکار قطعات و سیم‌ها به گره‌های مهندسی بوم",
                    checked = isSnapToGrid,
                    onCheckedChange = {
                        HapticUtils.tap(context, view, isHapticEnabled)
                        viewModel.toggleSnapToGrid()
                    }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SettingsRow(
                    icon = Icons.Outlined.Vibration,
                    title = "لرزش لمسی (Haptic)",
                    subtitle = "بازخورد لرزشی ظریف هنگام سیم‌بندی و تغییر وضعیت کلیدها",
                    checked = isHapticEnabled,
                    onCheckedChange = {
                        viewModel.setHapticEnabled(it)
                        HapticUtils.tap(context, view, it)
                    }
                )
            }

            SectionHeader(title = "منابع و راهنما")

            // راهنمای جامع کاربران مبتدی
            SettingsNavCard(
                icon = Icons.Outlined.HelpOutline,
                iconTint = SimYarSemanticRunning,
                title = "راهنمای جامع کاربران مبتدی (شروع از صفر)",
                subtitle = "آموزش کامل بوم طراحی مدار، شبیه‌ساز PLC، آموزشگاه، پروژه‌ها و رفع خطا",
                contentDesc = "باز کردن راهنمای جامع کاربران مبتدی",
                onClick = { showBeginnerGuide = true }
            )

            // بانک اطلاعات قطعات صنعتی
            SettingsNavCard(
                icon = Icons.Outlined.MenuBook,
                iconTint = MaterialTheme.colorScheme.primary,
                title = "بانک اطلاعات و استاندارد قطعات (IEC)",
                subtitle = "مرجع ترمینال‌ها، کدهای فنی و عملکرد کنتاکتور، رله و PLC",
                contentDesc = "باز کردن بانک اطلاعات تجهیزات صنعتی",
                onClick = { viewModel.navigateTo(AppNavScreen.KNOWLEDGE_BASE) }
            )

            // دسترسی به گالری سیستم طراحی (Design System Gallery) - فقط در حالت دیباگ
            if (BuildConfig.DEBUG) {
                SettingsNavCard(
                    icon = Icons.Outlined.Palette,
                    iconTint = MaterialTheme.colorScheme.secondary,
                    title = "سیستم طراحی سیمیار (Design Gallery)",
                    subtitle = "مشاهده توکن‌ها، کامپوننت‌ها و دکمه‌های استاندارد (حالت توسعه)",
                    contentDesc = "مشاهده سیستم طراحی و کامپوننت‌های سیمیار",
                    onClick = { viewModel.navigateTo(AppNavScreen.DESIGN_GALLERY) }
                )
            }

            // درباره سازندگان
            SettingsNavCard(
                icon = Icons.Outlined.Info,
                iconTint = SimYarGoldVipEnd,
                title = "درباره توسعه‌دهنده و پشتیبانی",
                subtitle = "تیم مهندسی ردلاین سافت البرز • امتیاز در بازار و ارتباط با ما",
                contentDesc = "درباره تیم ردلاین البرز",
                onClick = { viewModel.navigateTo(AppNavScreen.ABOUT_US) }
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showVipDialog) {
        VipUpgradeDialog(
            billingRepository = viewModel.billingRepository,
            onDismissRequest = { showVipDialog = false }
        )
    }

    if (showBeginnerGuide) {
        BeginnerGuideDialog(
            onDismiss = { showBeginnerGuide = false },
            onNavigateToSection = { targetScreen ->
                viewModel.navigateTo(targetScreen)
            }
        )
    }
}

@Composable
private fun SettingsNavCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    contentDesc: String,
    onClick: () -> Unit
) {
    SimYarCard(
        shape = RoundedCornerShape(16.dp),
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = contentDesc }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(iconTint.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
