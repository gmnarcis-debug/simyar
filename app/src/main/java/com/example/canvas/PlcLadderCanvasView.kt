package com.example.canvas

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.AltRoute
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ElectricBolt
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LadderElement
import com.example.model.LadderElementType
import com.example.model.LadderRung
import com.example.ui.theme.SimYarGoldVip
import com.example.ui.theme.SimYarSemanticError
import com.example.ui.theme.SimYarSemanticInfo
import com.example.ui.theme.SimYarSemanticRunning
import com.example.ui.theme.SimYarSemanticRunningGlow
import com.example.ui.theme.SimYarSemanticWarning
import com.example.util.PersianUtils

private val SlotWidth: Dp = 100.dp
private val SlotGap: Dp = 16.dp
private val SlotStep: Dp = 116.dp
private val LeftRailPad: Dp = 26.dp
private val RightRailPad: Dp = 26.dp
private val CenterGap: Dp = 36.dp
private val MainRowHeight: Dp = 80.dp
private val BranchRowHeight: Dp = 74.dp
private val BranchRowGap: Dp = 12.dp
private val TopRailPad: Dp = 10.dp
private val BottomRailPad: Dp = 12.dp

@Composable
fun PlcLadderCanvasView(
    rungs: List<LadderRung>,
    isPlcRunning: Boolean,
    isEditMode: Boolean,
    onContactToggled: (String) -> Unit,
    onEditElement: (rungId: String, element: LadderElement, branchId: String?) -> Unit,
    onAddContact: (rungId: String) -> Unit,
    onAddParallelBranch: (rungId: String) -> Unit,
    onAddCoilOrBlock: (rungId: String) -> Unit,
    onEditRungComment: (rungId: String, currentComment: String) -> Unit,
    onMoveRung: (rungId: String, moveUp: Boolean) -> Unit,
    onDuplicateRung: (rungId: String) -> Unit,
    onDeleteRung: (rungId: String) -> Unit,
    onDeleteBranch: (rungId: String, branchId: String) -> Unit,
    onAddFirstRung: () -> Unit,
    onOpenTemplates: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .semantics { contentDescription = "بوم لدر دیاگرام PLC Ladder" }
    ) {
        // پس‌زمینه نقطه‌ای مهندسی (Dot-Matrix Grid)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridSpacing = 22.dp.toPx()
            val dotColor = if (isDark) Color(0xFF1E2636) else Color(0xFFCBD5E1)
            var x = gridSpacing / 2f
            while (x < size.width) {
                var y = gridSpacing / 2f
                while (y < size.height) {
                    drawCircle(
                        color = dotColor,
                        radius = 1.4f,
                        center = Offset(x, y)
                    )
                    y += gridSpacing
                }
                x += gridSpacing
            }
        }

        if (rungs.isEmpty()) {
            EmptyLadderState(
                onAddFirstRung = onAddFirstRung,
                onOpenTemplates = onOpenTemplates,
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                itemsIndexed(rungs, key = { _, r -> r.id }) { index, rung ->
                    LadderRungCard(
                        rung = rung,
                        isFirst = index == 0,
                        isLast = index == rungs.lastIndex,
                        isPlcRunning = isPlcRunning,
                        isEditMode = isEditMode,
                        isDark = isDark,
                        onContactToggled = onContactToggled,
                        onEditElement = { elem, branchId -> onEditElement(rung.id, elem, branchId) },
                        onAddContact = { onAddContact(rung.id) },
                        onAddParallelBranch = { onAddParallelBranch(rung.id) },
                        onAddCoilOrBlock = { onAddCoilOrBlock(rung.id) },
                        onEditRungComment = { onEditRungComment(rung.id, rung.comment) },
                        onMoveUp = { onMoveRung(rung.id, true) },
                        onMoveDown = { onMoveRung(rung.id, false) },
                        onDuplicate = { onDuplicateRung(rung.id) },
                        onDeleteRung = { onDeleteRung(rung.id) },
                        onDeleteBranch = { brId -> onDeleteBranch(rung.id, brId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyLadderState(
    onAddFirstRung: () -> Unit,
    onOpenTemplates: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.padding(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Memory,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "برنامه لدر هنوز خالی است",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "یک رانگ جدید اضافه کنید یا از قالب‌های آماده صنعتی شروع کنید.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onOpenTemplates,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("قالب‌های آماده")
                }
                OutlinedButton(
                    onClick = onAddFirstRung,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    )
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("افزودن رانگ")
                }
            }
        }
    }
}

@Composable
private fun LadderRungCard(
    rung: LadderRung,
    isFirst: Boolean,
    isLast: Boolean,
    isPlcRunning: Boolean,
    isEditMode: Boolean,
    isDark: Boolean,
    onContactToggled: (String) -> Unit,
    onEditElement: (LadderElement, String?) -> Unit,
    onAddContact: () -> Unit,
    onAddParallelBranch: () -> Unit,
    onAddCoilOrBlock: () -> Unit,
    onEditRungComment: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDuplicate: () -> Unit,
    onDeleteRung: () -> Unit,
    onDeleteBranch: (String) -> Unit
) {
    val isEnergized = rung.isPowerFlowing && isPlcRunning
    val runningGreen = if (isDark) SimYarSemanticRunning else Color(0xFF059669)
    val animatedBorderColor by animateColorAsState(
        targetValue = if (isEnergized) runningGreen.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = tween(220),
        label = "rung_border"
    )

    val railBoxBg = if (isDark) Color(0xFF090D14) else Color(0xFFF6F8FC)
    val railBoxBorder = if (isDark) Color(0xFF232C3F) else Color(0xFFDCE3EF)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(if (isEnergized) 1.5.dp else 1.dp, animatedBorderColor),
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ladder_rung_${rung.rungNumber}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // سربرگ رانگ: شماره رانگ، وضعیت جریان، توضیح قابل ویرایش و دکمه‌های چیدمان
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "شبکه ${PersianUtils.toPersianDigits(rung.rungNumber)}",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }

                    if (isEnergized) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(SimYarSemanticRunningGlow)
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ElectricBolt,
                                contentDescription = null,
                                tint = runningGreen,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "برق‌دار",
                                color = runningGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onEditRungComment() }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = rung.comment.ifBlank { "افزودن توضیح..." },
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "ویرایش توضیح رانگ",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }

                // کنترل‌های رانگ: بالا/پایین، کپی، حذف
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (!isFirst) {
                        SmallIconAction(
                            icon = Icons.Outlined.ArrowUpward,
                            description = "انتقال رانگ به بالا",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            onClick = onMoveUp
                        )
                    }
                    if (!isLast) {
                        SmallIconAction(
                            icon = Icons.Outlined.ArrowDownward,
                            description = "انتقال رانگ به پایین",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            onClick = onMoveDown
                        )
                    }
                    SmallIconAction(
                        icon = Icons.Outlined.ContentCopy,
                        description = "تکثیر رانگ",
                        tint = MaterialTheme.colorScheme.primary,
                        onClick = onDuplicate
                    )
                    SmallIconAction(
                        icon = Icons.Outlined.DeleteOutline,
                        description = "حذف رانگ ${rung.rungNumber}",
                        tint = SimYarSemanticError,
                        onClick = onDeleteRung
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // بوم ریل‌های استاندارد IEC (جهت چپ به راست مهندسی + اسکرول افقی بدون محدودیت)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(railBoxBg)
                        .border(1.dp, railBoxBorder, RoundedCornerShape(12.dp))
                ) {
                    val containerWidth = maxWidth
                    val contactSlots = rung.contacts.size.coerceAtLeast(1)
                    val coilSlots = rung.coils.size.coerceAtLeast(1)

                    val contactsAreaWidth = (contactSlots * 100 + (contactSlots - 1) * 16).dp
                    val coilsAreaWidth = (coilSlots * 100 + (coilSlots - 1) * 16).dp
                    val neededWidth = LeftRailPad + contactsAreaWidth + CenterGap + coilsAreaWidth + RightRailPad
                    val canvasWidth = if (neededWidth > containerWidth) neededWidth else containerWidth

                    val branchesCount = rung.parallelBranches.size
                    val branchesTotalHeight = if (branchesCount == 0) 0.dp else (branchesCount * 74 + branchesCount * 12).dp
                    val canvasHeight = TopRailPad + MainRowHeight + branchesTotalHeight + BottomRailPad

                    val hScroll = rememberScrollState()

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(hScroll)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(canvasWidth)
                                .height(canvasHeight)
                        ) {
                            // ترسیم ریل‌های برق، خط اصلی و سیم‌های شاخه موازی OR
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height
                                val railXLeft = 10.dp.toPx()
                                val railXRight = w - 10.dp.toPx()
                                val mainY = (TopRailPad + MainRowHeight / 2f).toPx()

                                val inactiveWire = if (isDark) Color(0xFF334155) else Color(0xFF94A3B8)
                                val leftRailColor = if (isPlcRunning) runningGreen else inactiveWire
                                val neutralRailColor = if (isDark) Color(0xFF475569) else Color(0xFF64748B)

                                // ریل چپ (+24V)
                                if (isPlcRunning) {
                                    drawLine(
                                        color = runningGreen.copy(alpha = 0.25f),
                                        start = Offset(railXLeft, 6.dp.toPx()),
                                        end = Offset(railXLeft, h - 6.dp.toPx()),
                                        strokeWidth = 9.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                }
                                drawLine(
                                    color = leftRailColor,
                                    start = Offset(railXLeft, 6.dp.toPx()),
                                    end = Offset(railXLeft, h - 6.dp.toPx()),
                                    strokeWidth = 3.5.dp.toPx(),
                                    cap = StrokeCap.Round
                                )

                                // ریل راست (0V)
                                drawLine(
                                    color = neutralRailColor,
                                    start = Offset(railXRight, 6.dp.toPx()),
                                    end = Offset(railXRight, h - 6.dp.toPx()),
                                    strokeWidth = 3.5.dp.toPx(),
                                    cap = StrokeCap.Round
                                )

                                // سیم اصلی رانگ
                                val mainWireActive = rung.isPowerFlowing && isPlcRunning
                                if (mainWireActive) {
                                    drawLine(
                                        color = runningGreen.copy(alpha = 0.26f),
                                        start = Offset(railXLeft, mainY),
                                        end = Offset(railXRight, mainY),
                                        strokeWidth = 7.dp.toPx()
                                    )
                                }
                                drawLine(
                                    color = if (mainWireActive) runningGreen else inactiveWire,
                                    start = Offset(railXLeft, mainY),
                                    end = Offset(railXRight, mainY),
                                    strokeWidth = 2.2.dp.toPx()
                                )

                                // سیم‌کشی شاخه‌های موازی OR
                                rung.parallelBranches.forEachIndexed { bIdx, branch ->
                                    val sIdx = branch.startIndex.coerceIn(0, (contactSlots - 1).coerceAtLeast(0))
                                    val rawEnd = if (branch.endIndex < 0) contactSlots - 1 else branch.endIndex
                                    val eIdx = rawEnd.coerceIn(sIdx, (contactSlots - 1).coerceAtLeast(0))

                                    val startTapX = (LeftRailPad - SlotGap / 2f + SlotStep * sIdx).toPx()
                                    val endTapX = (LeftRailPad + SlotStep * eIdx + SlotWidth + SlotGap / 2f).toPx()
                                    val branchCenterY = (TopRailPad + MainRowHeight + BranchRowGap +
                                        (BranchRowHeight + BranchRowGap) * bIdx + BranchRowHeight / 2f).toPx()

                                    val brActive = branch.isPowerFlowing && isPlcRunning
                                    val brColor = if (brActive) runningGreen else inactiveWire

                                    if (brActive) {
                                        val glowW = 6.dp.toPx()
                                        val glowC = runningGreen.copy(alpha = 0.24f)
                                        drawLine(glowC, Offset(startTapX, mainY), Offset(startTapX, branchCenterY), strokeWidth = glowW)
                                        drawLine(glowC, Offset(startTapX, branchCenterY), Offset(endTapX, branchCenterY), strokeWidth = glowW)
                                        drawLine(glowC, Offset(endTapX, branchCenterY), Offset(endTapX, mainY), strokeWidth = glowW)
                                    }

                                    val wireW = 2.dp.toPx()
                                    drawLine(brColor, Offset(startTapX, mainY), Offset(startTapX, branchCenterY), strokeWidth = wireW)
                                    drawLine(brColor, Offset(startTapX, branchCenterY), Offset(endTapX, branchCenterY), strokeWidth = wireW)
                                    drawLine(brColor, Offset(endTapX, branchCenterY), Offset(endTapX, mainY), strokeWidth = wireW)

                                    // نقاط اتصال روی خط اصلی
                                    drawCircle(brColor, radius = 3.5.dp.toPx(), center = Offset(startTapX, mainY))
                                    drawCircle(brColor, radius = 3.5.dp.toPx(), center = Offset(endTapX, mainY))
                                }
                            }

                            // ردیف اصلی کنتاکت‌ها (سمت چپ)
                            Row(
                                modifier = Modifier
                                    .offset(x = LeftRailPad, y = TopRailPad)
                                    .height(MainRowHeight),
                                horizontalArrangement = Arrangement.spacedBy(SlotGap),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (rung.contacts.isEmpty()) {
                                    EmptySlotPlaceholder(
                                        label = "+ شرط",
                                        onClick = onAddContact
                                    )
                                } else {
                                    rung.contacts.forEach { contact ->
                                        LadderElementTile(
                                            element = contact,
                                            isRunning = isPlcRunning,
                                            isEditMode = isEditMode,
                                            isDark = isDark,
                                            onClick = {
                                                if (!isEditMode && contact.address.startsWith("I")) {
                                                    onContactToggled(contact.address)
                                                } else {
                                                    onEditElement(contact, null)
                                                }
                                            },
                                            onLongClick = { onEditElement(contact, null) }
                                        )
                                    }
                                }
                            }

                            // ردیف بوبین‌ها و بلوک‌های تابع (سمت راست)
                            val coilsStartX = canvasWidth - RightRailPad - coilsAreaWidth
                            Row(
                                modifier = Modifier
                                    .offset(x = coilsStartX, y = TopRailPad)
                                    .height(MainRowHeight),
                                horizontalArrangement = Arrangement.spacedBy(SlotGap),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (rung.coils.isEmpty()) {
                                    EmptySlotPlaceholder(
                                        label = "+ خروجی",
                                        onClick = onAddCoilOrBlock
                                    )
                                } else {
                                    rung.coils.forEach { coil ->
                                        LadderElementTile(
                                            element = coil,
                                            isRunning = isPlcRunning,
                                            isEditMode = isEditMode,
                                            isDark = isDark,
                                            onClick = { onEditElement(coil, null) },
                                            onLongClick = { onEditElement(coil, null) }
                                        )
                                    }
                                }
                            }

                            // شاخه‌های موازی OR زیر کنتاکت‌های متناظر
                            rung.parallelBranches.forEachIndexed { bIdx, branch ->
                                val sIdx = branch.startIndex.coerceIn(0, (contactSlots - 1).coerceAtLeast(0))
                                val rawEnd = if (branch.endIndex < 0) contactSlots - 1 else branch.endIndex
                                val eIdx = rawEnd.coerceIn(sIdx, (contactSlots - 1).coerceAtLeast(0))
                                val spanCount = eIdx - sIdx + 1
                                val spanWidth = (spanCount * 100 + (spanCount - 1) * 16).dp
                                val branchX = LeftRailPad + SlotStep * sIdx
                                val branchY = TopRailPad + MainRowHeight + BranchRowGap + (BranchRowHeight + BranchRowGap) * bIdx

                                Row(
                                    modifier = Modifier
                                        .offset(x = branchX, y = branchY)
                                        .width(spanWidth)
                                        .height(BranchRowHeight),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    branch.contacts.forEach { bContact ->
                                        LadderElementTile(
                                            element = bContact,
                                            isRunning = isPlcRunning,
                                            isEditMode = isEditMode,
                                            isDark = isDark,
                                            compact = branch.contacts.size > spanCount,
                                            onClick = {
                                                if (!isEditMode && bContact.address.startsWith("I")) {
                                                    onContactToggled(bContact.address)
                                                } else {
                                                    onEditElement(bContact, branch.id)
                                                }
                                            },
                                            onLongClick = { onEditElement(bContact, branch.id) }
                                        )
                                    }
                                    if (isEditMode) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(SimYarSemanticError.copy(alpha = 0.14f))
                                                .border(1.dp, SimYarSemanticError.copy(alpha = 0.4f), CircleShape)
                                                .clickable { onDeleteBranch(branch.id) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.DeleteOutline,
                                                contentDescription = "حذف شاخه موازی",
                                                tint = SimYarSemanticError,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // نوار ابزار سریع پایین هر رانگ برای افزودن شرط، شاخه موازی OR و خروجی/تایمر
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RungQuickChip(
                    label = "شرط",
                    icon = Icons.Outlined.Add,
                    accent = MaterialTheme.colorScheme.primary,
                    onClick = onAddContact,
                    modifier = Modifier.weight(1f)
                )
                RungQuickChip(
                    label = "شاخه OR",
                    icon = Icons.AutoMirrored.Outlined.AltRoute,
                    accent = SimYarSemanticInfo,
                    enabled = rung.contacts.isNotEmpty(),
                    onClick = onAddParallelBranch,
                    modifier = Modifier.weight(1f)
                )
                RungQuickChip(
                    label = "خروجی / تایمر",
                    icon = Icons.Outlined.Add,
                    accent = SimYarSemanticWarning,
                    onClick = onAddCoilOrBlock,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SmallIconAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    tint: Color,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(34.dp)
            .semantics { contentDescription = description }
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(17.dp)
        )
    }
}

@Composable
private fun RungQuickChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        color = accent.copy(alpha = if (enabled) 0.11f else 0.04f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = if (enabled) 0.35f else 0.14f)),
        modifier = modifier.height(36.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent.copy(alpha = if (enabled) 1f else 0.45f),
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                color = accent.copy(alpha = if (enabled) 1f else 0.45f),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EmptySlotPlaceholder(
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(SlotWidth)
            .height(68.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.primary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LadderElementTile(
    element: LadderElement,
    isRunning: Boolean,
    isEditMode: Boolean,
    isDark: Boolean,
    compact: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val active = element.isActive && isRunning
    val runningGreen = if (isDark) SimYarSemanticRunning else Color(0xFF059669)
    val outputRed = if (isDark) Color(0xFFFB7185) else Color(0xFFE11D48)

    val activeColor = when {
        element.address.startsWith("Q") && !element.type.isContact -> outputRed
        element.type.hasPreset -> if (isDark) SimYarGoldVip else Color(0xFFD97706)
        else -> runningGreen
    }
    val activeBg = when {
        element.address.startsWith("Q") && !element.type.isContact -> outputRed.copy(alpha = 0.16f)
        element.type.hasPreset -> SimYarSemanticWarning.copy(alpha = 0.16f)
        else -> SimYarSemanticRunningGlow
    }

    val borderColor = when {
        active -> activeColor
        isEditMode -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val bgColor = if (active) activeBg else MaterialTheme.colorScheme.surface
    val tileWidth = if (compact) 84.dp else SlotWidth

    Box(
        modifier = Modifier
            .width(tileWidth)
            .height(74.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(bgColor)
            .border(if (active) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(11.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .semantics {
                contentDescription = "${element.type.persianTitle} آدرس ${element.address}"
            }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxSize()
        ) {
            // آدرس و نشانگر ویرایش / وضعیت
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(
                            if (active) activeColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                            CircleShape
                        )
                )
                Text(
                    text = element.address,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = if (active) activeColor else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                if (isEditMode) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(10.dp)
                    )
                } else {
                    Spacer(modifier = Modifier.size(6.dp))
                }
            }

            // نماد مهندسی IEC رسم‌شده روی Canvas
            if (element.type.hasPreset) {
                val badgeTag = when (element.type) {
                    LadderElementType.TIMER_TON -> "TON"
                    LadderElementType.TIMER_TOF -> "TOF"
                    LadderElementType.COUNTER_CTU -> "CTU"
                    LadderElementType.COUNTER_CTD -> "CTD"
                    else -> "FB"
                }
                val unit = if (element.type == LadderElementType.TIMER_TON || element.type == LadderElementType.TIMER_TOF) "s" else ""
                val progress = if (element.presetValue > 0) {
                    (element.currentValue.toFloat() / element.presetValue.toFloat()).coerceIn(0f, 1f)
                } else 0f

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = badgeTag,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${PersianUtils.toPersianDigits(element.currentValue)}/${PersianUtils.toPersianDigits(element.presetValue)}$unit",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = if (active) activeColor else (if (isDark) SimYarGoldVip else Color(0xFFB45309))
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(if (active) activeColor else MaterialTheme.colorScheme.primary)
                        )
                    }
                }
            } else {
                val symbolColor = if (active) activeColor else MaterialTheme.colorScheme.primary
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(26.dp)
                ) {
                    val midY = size.height / 2f
                    val midX = size.width / 2f
                    val strokeW = 2.1.dp.toPx()

                    when (element.type) {
                        LadderElementType.NO_CONTACT,
                        LadderElementType.NC_CONTACT -> {
                            val barGap = 8.dp.toPx()
                            val barH = 9.dp.toPx()
                            drawLine(symbolColor, Offset(2f, midY), Offset(midX - barGap, midY), strokeWidth = strokeW)
                            drawLine(symbolColor, Offset(midX + barGap, midY), Offset(size.width - 2f, midY), strokeWidth = strokeW)
                            drawLine(symbolColor, Offset(midX - barGap, midY - barH), Offset(midX - barGap, midY + barH), strokeWidth = strokeW, cap = StrokeCap.Round)
                            drawLine(symbolColor, Offset(midX + barGap, midY - barH), Offset(midX + barGap, midY + barH), strokeWidth = strokeW, cap = StrokeCap.Round)
                            if (element.type == LadderElementType.NC_CONTACT) {
                                drawLine(
                                    symbolColor,
                                    Offset(midX - barGap + 2.dp.toPx(), midY + barH - 1.dp.toPx()),
                                    Offset(midX + barGap - 2.dp.toPx(), midY - barH + 1.dp.toPx()),
                                    strokeWidth = strokeW,
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        LadderElementType.NORMAL_COIL,
                        LadderElementType.SET_COIL,
                        LadderElementType.RESET_COIL -> {
                            val radius = 9.5.dp.toPx()
                            drawLine(symbolColor, Offset(2f, midY), Offset(midX - radius, midY), strokeWidth = strokeW)
                            drawLine(symbolColor, Offset(midX + radius, midY), Offset(size.width - 2f, midY), strokeWidth = strokeW)
                            drawArc(
                                color = symbolColor,
                                startAngle = 115f,
                                sweepAngle = 130f,
                                useCenter = false,
                                topLeft = Offset(midX - radius - 2.dp.toPx(), midY - radius),
                                size = Size(radius * 2f, radius * 2f),
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = symbolColor,
                                startAngle = -65f,
                                sweepAngle = 130f,
                                useCenter = false,
                                topLeft = Offset(midX - radius + 2.dp.toPx(), midY - radius),
                                size = Size(radius * 2f, radius * 2f),
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                            if (element.type == LadderElementType.SET_COIL) {
                                drawRoundRect(
                                    color = symbolColor,
                                    topLeft = Offset(midX - 3.dp.toPx(), midY - 3.dp.toPx()),
                                    size = Size(6.dp.toPx(), 6.dp.toPx()),
                                    cornerRadius = CornerRadius(2f, 2f)
                                )
                            } else if (element.type == LadderElementType.RESET_COIL) {
                                drawLine(
                                    symbolColor,
                                    Offset(midX - 3.5.dp.toPx(), midY - 3.5.dp.toPx()),
                                    Offset(midX + 3.5.dp.toPx(), midY + 3.5.dp.toPx()),
                                    strokeWidth = 1.8.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    symbolColor,
                                    Offset(midX + 3.5.dp.toPx(), midY - 3.5.dp.toPx()),
                                    Offset(midX - 3.5.dp.toPx(), midY + 3.5.dp.toPx()),
                                    strokeWidth = 1.8.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        else -> Unit
                    }
                }
            }

            // برچسب فارسی پایین کارت
            Text(
                text = element.comment.ifBlank { element.type.persianTitle.substringBefore(" (") },
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
