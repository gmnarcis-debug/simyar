package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.TipsAndUpdates
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canvas.CircuitComponentDrawer
import com.example.model.AcademyLesson
import com.example.model.CircuitProject
import com.example.model.ComponentType
import com.example.ui.designsystem.SimYarButton
import com.example.ui.designsystem.SimYarButtonVariant
import com.example.ui.designsystem.VipBadge
import com.example.ui.theme.SimYarGoldVip
import com.example.ui.theme.SimYarSemanticInfo
import com.example.ui.theme.SimYarSemanticRunning
import com.example.ui.theme.SimYarSemanticWarning
import com.example.util.PersianUtils
import kotlin.math.min

/**
 * باتم‌شیت جامع جزئیات آزمایش با پیش‌نمایش شماتیک زنده و ناوبری سریع بین آزمایش‌ها
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AcademyDetailSheet(
    lesson: AcademyLesson,
    allLessons: List<AcademyLesson>,
    isVipUnlocked: Boolean,
    onDismiss: () -> Unit,
    onSelectLesson: (AcademyLesson) -> Unit,
    onLaunchLesson: (AcademyLesson) -> Unit,
    onRequestVip: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrollState = rememberScrollState()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val goldAccent = if (isDark) SimYarGoldVip else Color(0xFFB45309)
    val runningGreen = if (isDark) SimYarSemanticRunning else Color(0xFF047857)
    val isLocked = lesson.isVipOnly && !isVipUnlocked

    val currentIndex = remember(lesson.id, allLessons) {
        allLessons.indexOfFirst { it.id == lesson.id }
    }
    val prevLesson = if (currentIndex > 0) allLessons[currentIndex - 1] else null
    val nextLesson = if (currentIndex in 0 until allLessons.lastIndex) allLessons[currentIndex + 1] else null

    val chapterLessons = remember(lesson.category, allLessons) {
        allLessons.filter { it.category == lesson.category }
    }
    val chapterRowState = rememberLazyListState()

    LaunchedEffect(lesson.id) {
        scrollState.scrollTo(0)
        val chIdx = chapterLessons.indexOfFirst { it.id == lesson.id }
        if (chIdx >= 0) {
            chapterRowState.animateScrollToItem((chIdx - 1).coerceAtLeast(0))
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .size(width = 42.dp, height = 4.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 680.dp)
                .navigationBarsPadding()
        ) {
            // نوار جابجایی بین آزمایش‌ها (قبلی / شماره آزمایش / بعدی / بستن)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PagerStepButton(
                    text = "قبلی",
                    enabled = prevLesson != null,
                    isPrev = true,
                    onClick = { prevLesson?.let(onSelectLesson) }
                )

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = "آزمایش ${PersianUtils.toPersianDigits(lesson.id)} از ${PersianUtils.toPersianDigits(allLessons.size)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    PagerStepButton(
                        text = "بعدی",
                        enabled = nextLesson != null,
                        isPrev = false,
                        onClick = { nextLesson?.let(onSelectLesson) }
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(40.dp)
                            .semantics { contentDescription = "بستن پنجره آزمایش" }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // نوار پرش سریع بین آزمایش‌های همین فصل
            if (chapterLessons.size > 1) {
                LazyRow(
                    state = chapterRowState,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(chapterLessons, key = { it.id }) { item ->
                        val selected = item.id == lesson.id
                        val itemLocked = item.isVipOnly && !isVipUnlocked
                        Surface(
                            onClick = { onSelectLesson(item) },
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                selected -> MaterialTheme.colorScheme.primary
                                itemLocked -> goldAccent.copy(alpha = 0.08f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = when {
                                    selected -> MaterialTheme.colorScheme.primary
                                    itemLocked -> goldAccent.copy(alpha = 0.3f)
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (itemLocked && !selected) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = goldAccent,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                                Text(
                                    text = PersianUtils.toPersianDigits(item.id),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        selected -> MaterialTheme.colorScheme.onPrimary
                                        itemLocked -> goldAccent
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.75.dp)

            // بدنه قابل اسکرول جزئیات آزمایش
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // برچسب‌های فصل، سطح و زمان
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DetailTagChip(
                        text = lesson.category,
                        bgColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        textColor = MaterialTheme.colorScheme.primary
                    )
                    DetailTagChip(
                        text = lesson.level,
                        bgColor = runningGreen.copy(alpha = 0.14f),
                        textColor = runningGreen
                    )
                    DetailTagChip(
                        text = "${PersianUtils.toPersianDigits(lesson.durationMinutes)} دقیقه",
                        bgColor = MaterialTheme.colorScheme.surfaceVariant,
                        textColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        icon = Icons.Outlined.Schedule
                    )
                    if (lesson.isVipOnly) {
                        VipBadge(text = if (isVipUnlocked) "VIP فعال" else "VIP")
                    } else {
                        DetailTagChip(
                            text = "رایگان",
                            bgColor = runningGreen.copy(alpha = 0.14f),
                            textColor = runningGreen
                        )
                    }
                }

                // عنوان آزمایش
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // پیش‌نمایش شماتیک مدار داخل کادر مهندسی
                LessonSchematicPreview(
                    project = lesson.initialProject,
                    isDark = isDark
                )

                // باکس هدف عملی
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.09f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "هدف عملی آزمایش",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = lesson.objectiveText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 20.sp
                            )
                        }
                    }
                }

                // شرح آزمایش
                Text(
                    text = lesson.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp
                )

                // نکته تئوری مهندسی
                if (lesson.theoryNote.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SimYarSemanticInfo.copy(alpha = 0.09f),
                        border = BorderStroke(1.dp, SimYarSemanticInfo.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lightbulb,
                                contentDescription = null,
                                tint = SimYarSemanticInfo,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = "نکته فنی و استاندارد",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = SimYarSemanticInfo
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = lesson.theoryNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }
                }

                // مراحل سیم‌کشی گام‌به‌گام
                if (lesson.wiringSteps.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = runningGreen,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = "مراحل سیم‌کشی و تست",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            lesson.wiringSteps.forEachIndexed { idx, step ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = PersianUtils.toPersianDigits(idx + 1),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        text = step,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 19.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                // لیست تجهیزات موجود در مدار
                if (lesson.initialProject.components.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Memory,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "تجهیزات مدار (${PersianUtils.toPersianDigits(lesson.initialProject.components.size)} قطعه)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            lesson.initialProject.components.forEach { comp ->
                                val tagInfo = if (comp.tagBinding.isNotBlank()) " [${comp.tagBinding}]" else ""
                                val plcInfo = if (comp.plcTagBinding.isNotBlank()) " (${comp.plcTagBinding})" else ""
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Text(
                                        text = "${comp.label}$tagInfo$plcInfo",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // نکته ارزیابی و خطایابی
                if (lesson.validationHint.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SimYarSemanticWarning.copy(alpha = 0.09f),
                        border = BorderStroke(0.8.dp, SimYarSemanticWarning.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.TipsAndUpdates,
                                contentDescription = null,
                                tint = SimYarSemanticWarning,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "نکته ارزیابی: ${lesson.validationHint}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            // نوار عملیات چسبیده در پایین شیت
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isLocked) {
                        SimYarButton(
                            text = "بازگشایی نسخه کامل VIP",
                            icon = Icons.Default.Lock,
                            variant = SimYarButtonVariant.SECONDARY,
                            onClick = onRequestVip,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        SimYarButton(
                            text = "باز کردن و اجرای آزمایش روی بوم",
                            icon = Icons.Default.PlayArrow,
                            variant = SimYarButtonVariant.PRIMARY,
                            onClick = { onLaunchLesson(lesson) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PagerStepButton(
    text: String,
    enabled: Boolean,
    isPrev: Boolean,
    onClick: () -> Unit
) {
    val icon = if (isPrev) Icons.AutoMirrored.Outlined.KeyboardArrowRight else Icons.AutoMirrored.Outlined.KeyboardArrowLeft
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(10.dp),
        color = if (enabled) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f) else Color.Transparent,
        border = BorderStroke(
            width = 0.8.dp,
            color = if (enabled) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            val contentTint = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
            if (isPrev) {
                Icon(imageVector = icon, contentDescription = null, tint = contentTint, modifier = Modifier.size(16.dp))
                Text(text = text, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = contentTint)
            } else {
                Text(text = text, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = contentTint)
                Icon(imageVector = icon, contentDescription = null, tint = contentTint, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun DetailTagChip(
    text: String,
    bgColor: Color,
    textColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    Surface(
        shape = RoundedCornerShape(99.dp),
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(imageVector = icon, contentDescription = null, tint = textColor, modifier = Modifier.size(12.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * پیش‌نمایش مینیاتوری زنده شماتیک مدار در صفحه آزمایش بدون نیاز به خروج از آموزشگاه
 */
@Composable
private fun LessonSchematicPreview(
    project: CircuitProject,
    isDark: Boolean
) {
    val bgColor = if (isDark) Color(0xFF0A0F18) else Color(0xFFF8FAFC)
    val gridColor = if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0)
    val wireColor = if (isDark) Color(0xFF60A5FA) else Color(0xFF2563EB)
    val roundedEffect = remember { PathEffect.cornerPathEffect(12f) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(172.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 28f
            var gx = 0f
            while (gx < size.width) {
                var gy = 0f
                while (gy < size.height) {
                    drawCircle(color = gridColor, radius = 1.4f, center = Offset(gx, gy))
                    gy += step
                }
                gx += step
            }

            if (project.components.isNotEmpty()) {
                var minX = Float.MAX_VALUE
                var minY = Float.MAX_VALUE
                var maxX = -Float.MAX_VALUE
                var maxY = -Float.MAX_VALUE

                for (comp in project.components) {
                    val w = if (comp.type == ComponentType.MOTOR_3PHASE) 108f else 100f
                    val h = if (comp.type == ComponentType.MOTOR_3PHASE) 88f else 80f
                    if (comp.x < minX) minX = comp.x
                    if (comp.y < minY) minY = comp.y
                    if (comp.x + w > maxX) maxX = comp.x + w
                    if (comp.y + h > maxY) maxY = comp.y + h
                }

                val contentW = (maxX - minX).coerceAtLeast(120f)
                val contentH = (maxY - minY).coerceAtLeast(100f)
                val padX = size.width * 0.10f
                val padY = size.height * 0.12f
                val availW = (size.width - padX * 2f).coerceAtLeast(1f)
                val availH = (size.height - padY * 2f).coerceAtLeast(1f)
                val scale = min(availW / contentW, availH / contentH).coerceIn(0.18f, 1.05f)

                val drawW = contentW * scale
                val drawH = contentH * scale
                val offsetX = (size.width - drawW) / 2f - minX * scale
                val offsetY = (size.height - drawH) / 2f - minY * scale

                withTransform({
                    translate(left = offsetX, top = offsetY)
                    scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
                }) {
                    val compMap = project.components.associateBy { it.id }
                    for (wire in project.wires) {
                        val fc = compMap[wire.fromComponentId] ?: continue
                        val tc = compMap[wire.toComponentId] ?: continue
                        val ft = fc.getTerminals().find { it.id == wire.fromTerminalId } ?: continue
                        val tt = tc.getTerminals().find { it.id == wire.toTerminalId } ?: continue

                        val start = Offset(fc.x + ft.relX, fc.y + ft.relY)
                        val end = Offset(tc.x + tt.relX, tc.y + tt.relY)
                        val path = Path().apply {
                            moveTo(start.x, start.y)
                            val midX = (start.x + end.x) / 2f
                            if (kotlin.math.abs(start.x - end.x) < 10f) {
                                lineTo(end.x, end.y)
                            } else {
                                lineTo(midX, start.y)
                                lineTo(midX, end.y)
                                lineTo(end.x, end.y)
                            }
                        }
                        drawPath(
                            path = path,
                            color = wireColor,
                            style = Stroke(
                                width = 3f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                                pathEffect = roundedEffect
                            )
                        )
                    }

                    for (comp in project.components) {
                        CircuitComponentDrawer.drawComponent(
                            scope = this,
                            comp = comp,
                            isSelected = false,
                            activeTerminalId = null,
                            isSimulationRunning = false,
                            isDarkTheme = isDark,
                            pulsePhase = 0f
                        )
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(99.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
            border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
        ) {
            Text(
                text = "شماتیک آماده: ${PersianUtils.toPersianDigits(project.components.size)} قطعه • ${PersianUtils.toPersianDigits(project.wires.size)} سیم",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}
