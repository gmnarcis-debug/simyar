package com.example.ui.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ElectricalServices
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.SimYarCyanPrimary
import com.example.ui.theme.SimYarGoldVip
import com.example.ui.theme.SimYarSemanticError
import com.example.ui.theme.SimYarSemanticRunning
import com.example.ui.theme.SimYarSemanticWarning
import com.example.ui.theme.SimYarTheme

/**
 * صفحه گالری سیستم طراحی سیمیار (Design System Gallery)
 * نمایش جامع توکن‌ها و کامپوننت‌های قابل استفاده مجدد
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DesignGalleryScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDialog by remember { mutableStateOf(false) }
    var showBottomSheet by remember { mutableStateOf(false) }
    var selectedChipIndex by remember { mutableIntStateOf(0) }
    var isSwitchOn by remember { mutableStateOf(true) }
    var showSnackbar by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SimYarTopBar(
            title = "سیستم طراحی سیمیار (Design System)",
            subtitle = "توکن‌ها و کامپوننت‌های پریمیوم Material 3",
            onBackClick = onBackClick
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // ۱. نشانگرها و برچسب‌های وضعیت
            SectionHeader(title = "۱. نشانگرها و برچسب‌های وضعیت (Status & Badges)")
            SimYarCard {
                Text(
                    text = "پیل‌های وضعیت مدار (Status Pills):",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusPill(text = "مدار آماده اجرا", statusType = CircuitStatusType.READY)
                    StatusPill(text = "در حال کارکرد (۶۰ fps)", statusType = CircuitStatusType.RUNNING)
                    StatusPill(text = "هشدار تریپ بی‌متال", statusType = CircuitStatusType.WARNING)
                    StatusPill(text = "اتصال کوتاه فاز-نول!", statusType = CircuitStatusType.ERROR)
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "دیودهای نوری و نشان VIP:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LedIndicator(color = SimYarSemanticRunning, isActive = true, pulseAnimation = true)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("سبز (پالس)", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LedIndicator(color = SimYarSemanticError, isActive = true)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("قرمز (خطا)", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LedIndicator(color = SimYarCyanPrimary, isActive = true)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("فیروزه‌ای (سیگنال)", style = MaterialTheme.typography.bodySmall)
                    }
                    VipBadge(text = "VIP PRO")
                }
            }

            // ۲. دکمه‌های استاندارد
            SectionHeader(title = "۲. دکمه‌ها و اکشن‌ها (SimYarButton & IconButton)")
            SimYarCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SimYarButton(
                            text = "دکمه اصلی",
                            onClick = {},
                            variant = SimYarButtonVariant.PRIMARY,
                            icon = Icons.Outlined.PlayArrow,
                            modifier = Modifier.weight(1f)
                        )
                        SimYarButton(
                            text = "دکمه ثانویه",
                            onClick = {},
                            variant = SimYarButtonVariant.SECONDARY,
                            icon = Icons.Outlined.Save,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SimYarButton(
                            text = "دکمه شیشه‌ای (Ghost)",
                            onClick = {},
                            variant = SimYarButtonVariant.GHOST,
                            modifier = Modifier.weight(1f)
                        )
                        SimYarButton(
                            text = "دکمه خطر (Danger)",
                            onClick = {},
                            variant = SimYarButtonVariant.DANGER,
                            icon = Icons.Outlined.Delete,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "دکمه‌های آیکونی با تاچ‌تارگت ≥ ۴۸dp:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SimYarIconButton(
                            icon = Icons.Outlined.ElectricalServices,
                            contentDescription = "کتابخانه",
                            onClick = {},
                            tint = SimYarCyanPrimary,
                            backgroundColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        SimYarIconButton(
                            icon = Icons.Outlined.Memory,
                            contentDescription = "پی‌ال‌سی",
                            onClick = {},
                            tint = SimYarSemanticRunning,
                            backgroundColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        SimYarIconButton(
                            icon = Icons.Outlined.Security,
                            contentDescription = "امنیت",
                            onClick = {},
                            tint = SimYarGoldVip,
                            backgroundColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        SimYarIconButton(
                            icon = Icons.Outlined.Warning,
                            contentDescription = "هشدار",
                            onClick = {},
                            tint = SimYarSemanticError,
                            backgroundColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }

            // ۳. چیپ‌ها و نوار پیشرفت
            SectionHeader(title = "۳. چیپ‌ها و نوار ظرفیت (Chips & Progress)")
            SimYarCard {
                Text(
                    text = "چیپ‌های فیلتر و انتخاب:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("تغذیه", "حفاظت", "فرمان", "VIP").forEachIndexed { index, title ->
                        SimYarChip(
                            text = title,
                            isSelected = selectedChipIndex == index,
                            onClick = { selectedChipIndex = index },
                            leadingDotColor = if (index == 3) SimYarGoldVip else SimYarCyanPrimary,
                            isVipLocked = index == 3
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                ProgressMeter(
                    current = 2,
                    max = 3,
                    label = "ظرفیت پروژه‌های کاربر رایگان (۲ از ۳)",
                    barColor = SimYarCyanPrimary
                )
            }

            // ۴. سطوح شناور، دیالوگ و باتم شیت
            SectionHeader(title = "۴. پنجره‌ها و شیت‌های تعاملی (Dialogs & Sheets)")
            SimYarCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SimYarButton(
                        text = "نمایش دیالوگ تست",
                        onClick = { showDialog = true },
                        variant = SimYarButtonVariant.SECONDARY,
                        modifier = Modifier.weight(1f)
                    )
                    SimYarButton(
                        text = "نمایش باتم‌شیت تست",
                        onClick = { showBottomSheet = true },
                        variant = SimYarButtonVariant.SECONDARY,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                SimYarButton(
                    text = "نمایش بنر / اسنک‌بار پیام",
                    onClick = { showSnackbar = !showSnackbar },
                    variant = SimYarButtonVariant.GHOST,
                    modifier = Modifier.fillMaxWidth()
                )

                if (showSnackbar) {
                    Spacer(modifier = Modifier.height(8.dp))
                    SimYarSnackbar(
                        message = "پیام تستی سیستم طراحی: تغییرات ذخیره شد.",
                        actionLabel = "بستن",
                        onActionClick = { showSnackbar = false },
                        accentColor = SimYarSemanticRunning
                    )
                }
            }

            // ۵. ردیف تنظیمات و لودینگ اسکلتی
            SectionHeader(title = "۵. ردیف تنظیمات و اسکلت لودینگ (Settings & Skeleton)")
            SimYarCard {
                SettingsRow(
                    icon = Icons.Outlined.ColorLens,
                    title = "سوئیچ تست تنظیمات",
                    subtitle = "توضیح کوتاه نمونه ردیف با حداقل ارتفاع ۴۸dp",
                    checked = isSwitchOn,
                    onCheckedChange = { isSwitchOn = it }
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "لودینگ اسکلتی (Skeleton Loading):",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                SkeletonBox(height = 16.dp, modifier = Modifier.fillMaxWidth(0.9f))
                Spacer(modifier = Modifier.height(6.dp))
                SkeletonBox(height = 14.dp, modifier = Modifier.fillMaxWidth(0.6f))
            }
        }
    }

    if (showDialog) {
        SimYarDialog(
            onDismissRequest = { showDialog = false },
            title = "دیالوگ سیستم طراحی سیمیار",
            confirmButtonText = "تایید و ثبت",
            onConfirm = { showDialog = false },
            dismissButtonText = "انصراف",
            onDismiss = { showDialog = false },
            icon = Icons.Outlined.CheckCircle
        ) {
            Text(
                text = "این دیالوگ استاندارد با رنگ‌بندی و تایپوگرافی سازگار Material 3 طراحی شده است.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (showBottomSheet) {
        SimYarBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            title = "باتم‌شیت نمونه سیمیار",
            subtitle = "تست کامپوننت شیت با گوشه‌های گرد ۲۴dp"
        ) {
            Text(
                text = "محتوای نمونه داخل باتم شیت مهندسی سیمیار.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(14.dp))
            SimYarButton(
                text = "بستن شیت",
                onClick = { showBottomSheet = false },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(name = "Design Gallery Dark Preview", showBackground = true, backgroundColor = 0xFF0B0E14)
@Composable
private fun DesignGalleryDarkPreview() {
    SimYarTheme(darkTheme = true) {
        DesignGalleryScreen(onBackClick = {})
    }
}

@Preview(name = "Design Gallery Light Preview (Font 1.3)", fontScale = 1.3f, showBackground = true, backgroundColor = 0xFFF3F5F9)
@Composable
private fun DesignGalleryLightPreview() {
    SimYarTheme(darkTheme = false) {
        DesignGalleryScreen(onBackClick = {})
    }
}
