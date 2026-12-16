package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.AutoAwesomeMotion
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DeveloperBoard
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canvas.PlcLadderCanvasView
import com.example.model.DefaultCircuitTemplates
import com.example.model.LadderElement
import com.example.model.LadderElementType
import com.example.model.LadderRung
import com.example.model.PlcMemory
import com.example.ui.designsystem.SimYarButton
import com.example.ui.designsystem.SimYarButtonVariant
import com.example.ui.theme.SimYarGoldVip
import com.example.ui.theme.SimYarSemanticError
import com.example.ui.theme.SimYarSemanticInfo
import com.example.ui.theme.SimYarSemanticRunning
import com.example.ui.theme.SimYarSemanticRunningGlow
import com.example.ui.theme.SimYarSemanticWarning
import com.example.util.HapticUtils
import com.example.util.PersianUtils
import com.example.viewmodel.SimYarViewModel

private data class ElementDialogRequest(
    val rungId: String,
    val existingElement: LadderElement? = null,
    val branchId: String? = null,
    val isContactGroup: Boolean = true
)

@Composable
fun PlcLadderScreen(
    viewModel: SimYarViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val rungs by viewModel.ladderRungs.collectAsState()
    val isPlcRunning by viewModel.isPlcRunning.collectAsState()
    val plcMemory by viewModel.plcMemory.collectAsState()
    val scanTimeMs by viewModel.plcScanTimeMs.collectAsState()
    val isHapticEnabled by viewModel.isHapticEnabled.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) } // 0: لدر دیاگرام، 1: کنسول I/O و حافظه
    var isEditMode by remember { mutableStateOf(false) }
    var isMomentaryInputMode by remember { mutableStateOf(false) }

    var elementDialogReq by remember { mutableStateOf<ElementDialogRequest?>(null) }
    var branchDialogRung by remember { mutableStateOf<LadderRung?>(null) }
    var commentDialogTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showTemplatesDialog by remember { mutableStateOf(false) }

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val runningGreen = if (isDark) SimYarSemanticRunning else Color(0xFF059669)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // نوار بالای استودیو شبیه‌ساز PLC
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Memory,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "شبیه‌ساز PLC صنعتی",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${PersianUtils.toPersianDigits(rungs.size)} رانگ",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text("•", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                                Icon(
                                    imageVector = Icons.Outlined.Speed,
                                    contentDescription = null,
                                    tint = if (isPlcRunning) runningGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "${PersianUtils.toPersianDigits(scanTimeMs)} ms",
                                    color = if (isPlcRunning) runningGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // دکمه اصلی RUN / STOP
                    Button(
                        onClick = {
                            HapticUtils.strong(context, view, isHapticEnabled)
                            viewModel.togglePlcSimulation()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isPlcRunning) SimYarSemanticError else runningGreen,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(42.dp)
                            .testTag("toggle_plc_button")
                            .semantics {
                                contentDescription = if (isPlcRunning) "توقف شبیه‌ساز PLC" else "اجرای شبیه‌ساز PLC"
                            }
                    ) {
                        Icon(
                            imageVector = if (isPlcRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isPlcRunning) "توقف STOP" else "اجرا RUN",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // ردیف کنترل‌های مهندسی: تغییر حالت ویرایش/تست، گام تکی، ریست حافظه، قالب‌ها
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        ModeSegmentedToggle(
                            isEditMode = isEditMode,
                            onChange = { isEditMode = it },
                            runningGreen = runningGreen
                        )
                    }

                    item {
                        HeaderActionPill(
                            label = "گام تکی",
                            icon = Icons.Outlined.SkipNext,
                            enabled = !isPlcRunning,
                            onClick = { viewModel.stepPlcOnce() },
                            testTag = "plc_step_button"
                        )
                    }

                    item {
                        HeaderActionPill(
                            label = "ریست حافظه",
                            icon = Icons.Outlined.RestartAlt,
                            onClick = {
                                viewModel.resetPlcMemory()
                                Toast.makeText(context, "حافظه I/O، تایمرها و شمارنده‌ها ریست شد", Toast.LENGTH_SHORT).show()
                            },
                            testTag = "plc_reset_button"
                        )
                    }

                    item {
                        HeaderActionPill(
                            label = "قالب‌های آماده",
                            icon = Icons.Outlined.FolderOpen,
                            accent = SimYarSemanticWarning,
                            onClick = { showTemplatesDialog = true },
                            testTag = "plc_templates_button"
                        )
                    }
                }
            }

            // تب‌های جابجایی سریع بین بوم لدر و کنسول کامل I/O
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Outlined.AutoAwesomeMotion, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("برنامه لدر", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    },
                    modifier = Modifier.testTag("plc_tab_ladder")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Outlined.DeveloperBoard, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("کنسول I/O و حافظه", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    },
                    modifier = Modifier.testTag("plc_tab_io")
                )
            }
            }
        }

        if (selectedTab == 0) {
            // فضای کار بوم لدر + نوار پایینی تست سریع I/O
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                PlcLadderCanvasView(
                    rungs = rungs,
                    isPlcRunning = isPlcRunning,
                    isEditMode = isEditMode,
                    onContactToggled = { address ->
                        HapticUtils.tap(context, view, isHapticEnabled)
                        viewModel.togglePlcInput(address)
                    },
                    onEditElement = { rungId, elem, branchId ->
                        elementDialogReq = ElementDialogRequest(
                            rungId = rungId,
                            existingElement = elem,
                            branchId = branchId,
                            isContactGroup = elem.type.isContact
                        )
                    },
                    onAddContact = { rungId ->
                        elementDialogReq = ElementDialogRequest(
                            rungId = rungId,
                            isContactGroup = true
                        )
                    },
                    onAddParallelBranch = { rungId ->
                        branchDialogRung = rungs.find { it.id == rungId }
                    },
                    onAddCoilOrBlock = { rungId ->
                        elementDialogReq = ElementDialogRequest(
                            rungId = rungId,
                            isContactGroup = false
                        )
                    },
                    onEditRungComment = { rungId, cur ->
                        commentDialogTarget = rungId to cur
                    },
                    onMoveRung = { rungId, up -> viewModel.moveLadderRung(rungId, up) },
                    onDuplicateRung = { rungId ->
                        viewModel.duplicateLadderRung(rungId)
                        Toast.makeText(context, "رانگ تکثیر شد", Toast.LENGTH_SHORT).show()
                    },
                    onDeleteRung = { rungId ->
                        viewModel.deleteLadderRung(rungId)
                        Toast.makeText(context, "رانگ حذف شد", Toast.LENGTH_SHORT).show()
                    },
                    onDeleteBranch = { rungId, brId ->
                        viewModel.deleteParallelBranch(rungId, brId)
                    },
                    onAddFirstRung = { viewModel.addLadderRung() },
                    onOpenTemplates = { showTemplatesDialog = true },
                    modifier = Modifier.fillMaxSize()
                )

                ExtendedFloatingActionButton(
                    onClick = {
                        HapticUtils.tap(context, view, isHapticEnabled)
                        viewModel.addLadderRung()
                        Toast.makeText(context, "رانگ جدید اضافه شد", Toast.LENGTH_SHORT).show()
                    },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("رانگ جدید", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                        .testTag("add_rung_fab")
                )
            }

            // داک پایین تست سریع ورودی/خروجی هنگام مشاهده لدر
            QuickIoSimulationDock(
                plcMemory = plcMemory,
                isMomentaryMode = isMomentaryInputMode,
                runningGreen = runningGreen,
                onToggleMomentaryMode = { isMomentaryInputMode = !isMomentaryInputMode },
                onToggleInput = {
                    HapticUtils.tap(context, view, isHapticEnabled)
                    viewModel.togglePlcInput(it)
                },
                onSetInput = { addr, state ->
                    if (state) HapticUtils.tap(context, view, isHapticEnabled)
                    viewModel.setPlcInput(addr, state)
                },
                onOpenFullRack = { selectedTab = 1 }
            )
        } else {
            // کنسول کامل I/O، حافظه‌های M و تایمر/شمارنده
            PlcIoRackConsole(
                rungs = rungs,
                plcMemory = plcMemory,
                isMomentaryMode = isMomentaryInputMode,
                runningGreen = runningGreen,
                isDark = isDark,
                onToggleMomentaryMode = { isMomentaryInputMode = !isMomentaryInputMode },
                onToggleInput = {
                    HapticUtils.tap(context, view, isHapticEnabled)
                    viewModel.togglePlcInput(it)
                },
                onSetInput = { addr, state ->
                    if (state) HapticUtils.tap(context, view, isHapticEnabled)
                    viewModel.setPlcInput(addr, state)
                },
                onToggleMarker = {
                    HapticUtils.tap(context, view, isHapticEnabled)
                    viewModel.togglePlcMarker(it)
                },
                onResetTimerOrCounter = { addr ->
                    viewModel.resetPlcCounterOrTimer(addr)
                    Toast.makeText(context, "$addr ریست شد", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.weight(1f)
            )
        }
    }

    // دیالوگ افزودن یا ویرایش المان لدر (کنتاکت، بوبین، تایمر، شمارنده)
    elementDialogReq?.let { req ->
        LadderElementEditorDialog(
            request = req,
            onDismiss = { elementDialogReq = null },
            onSave = { type, address, preset, comment ->
                if (req.existingElement == null) {
                    viewModel.addElementToLadderRung(
                        rungId = req.rungId,
                        type = type,
                        address = address,
                        isContact = req.isContactGroup,
                        presetValue = preset,
                        comment = comment
                    )
                } else {
                    viewModel.updateLadderElement(
                        rungId = req.rungId,
                        elementId = req.existingElement.id,
                        branchId = req.branchId,
                        type = type,
                        address = address,
                        presetValue = preset,
                        comment = comment
                    )
                }
                elementDialogReq = null
            },
            onDelete = if (req.existingElement != null) {
                {
                    viewModel.deleteLadderElement(req.rungId, req.existingElement.id, req.branchId)
                    elementDialogReq = null
                }
            } else null
        )
    }

    // دیالوگ افزودن شاخه موازی OR (برای خودنگهدار و شرط‌های موازی)
    branchDialogRung?.let { rung ->
        AddParallelBranchDialog(
            rung = rung,
            onDismiss = { branchDialogRung = null },
            onConfirm = { startIdx, endIdx, type, addr, comment ->
                viewModel.addParallelBranch(rung.id, startIdx, endIdx, type, addr, comment)
                branchDialogRung = null
                Toast.makeText(context, "شاخه موازی OR اضافه شد", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // دیالوگ ویرایش توضیح رانگ
    commentDialogTarget?.let { (rungId, currentComment) ->
        var text by remember(rungId) { mutableStateOf(currentComment) }
        AlertDialog(
            onDismissRequest = { commentDialogTarget = null },
            title = { Text("توضیح رانگ", fontWeight = FontWeight.Bold, fontSize = 15.sp) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("شرح عملکرد این شبکه") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
            },
            confirmButton = {
                SimYarButton(
                    text = "ذخیره",
                    variant = SimYarButtonVariant.PRIMARY,
                    onClick = {
                        viewModel.updateLadderRungComment(rungId, text)
                        commentDialogTarget = null
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { commentDialogTarget = null }) {
                    Text("انصراف")
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // دیالوگ انتخاب قالب‌های آماده PLC
    if (showTemplatesDialog) {
        val templates = remember { DefaultCircuitTemplates.createPlcTemplates() }
        AlertDialog(
            onDismissRequest = { showTemplatesDialog = false },
            title = {
                Text(
                    text = "قالب‌های آماده برنامه PLC",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    templates.forEach { tpl ->
                        Surface(
                            onClick = {
                                viewModel.loadPlcTemplate(tpl.rungs)
                                showTemplatesDialog = false
                                Toast.makeText(context, "قالب «${tpl.title}» بارگذاری شد", Toast.LENGTH_SHORT).show()
                            },
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = tpl.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${PersianUtils.toPersianDigits(tpl.rungs.size)} رانگ",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = tpl.subtitle,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTemplatesDialog = false }) {
                    Text("بستن")
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
private fun ModeSegmentedToggle(
    isEditMode: Boolean,
    onChange: (Boolean) -> Unit,
    runningGreen: Color
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(modifier = Modifier.padding(3.dp)) {
            val testSelected = !isEditMode
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (testSelected) runningGreen else Color.Transparent)
                    .clickable { onChange(false) }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("plc_mode_test")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PlayCircle,
                        contentDescription = null,
                        tint = if (testSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "تست",
                        color = if (testSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isEditMode) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .clickable { onChange(true) }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("plc_mode_edit")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        tint = if (isEditMode) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "ویرایش",
                        color = if (isEditMode) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderActionPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean = true,
    accent: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (enabled) 0.9f else 0.45f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .height(34.dp)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
private fun QuickIoSimulationDock(
    plcMemory: PlcMemory,
    isMomentaryMode: Boolean,
    runningGreen: Color,
    onToggleMomentaryMode: () -> Unit,
    onToggleInput: (String) -> Unit,
    onSetInput: (String, Boolean) -> Unit,
    onOpenFullRack: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Sensors,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "تحریک سریع ورودی / خروجی",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = onToggleMomentaryMode,
                        color = if (isMomentaryMode) SimYarSemanticInfo.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isMomentaryMode) SimYarSemanticInfo else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.TouchApp,
                                contentDescription = null,
                                tint = if (isMomentaryMode) SimYarSemanticInfo else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = if (isMomentaryMode) "شستی لحظه‌ای" else "کلید ماندگار",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isMomentaryMode) SimYarSemanticInfo else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = "همه I/O >",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onOpenFullRack() }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val quickInputs = listOf("I0.0", "I0.1", "I0.2", "I0.3")
                items(quickInputs) { inp ->
                    val active = plcMemory.inputs[inp] ?: false
                    IoInputChip(
                        address = inp,
                        active = active,
                        isMomentaryMode = isMomentaryMode,
                        runningGreen = runningGreen,
                        onToggle = { onToggleInput(inp) },
                        onSet = { state -> onSetInput(inp, state) }
                    )
                }

                val quickOutputs = listOf("Q0.0", "Q0.1", "Q0.2")
                items(quickOutputs) { out ->
                    val active = plcMemory.outputs[out] ?: false
                    IoOutputChip(address = out, active = active)
                }
            }
        }
    }
}

@Composable
private fun IoInputChip(
    address: String,
    active: Boolean,
    isMomentaryMode: Boolean,
    runningGreen: Color,
    onToggle: () -> Unit,
    onSet: (Boolean) -> Unit
) {
    val animatedBorder by animateColorAsState(
        targetValue = if (active) runningGreen else MaterialTheme.colorScheme.outlineVariant,
        label = "io_in_border"
    )
    val animatedBg by animateColorAsState(
        targetValue = if (active) SimYarSemanticRunningGlow else MaterialTheme.colorScheme.surfaceVariant,
        label = "io_in_bg"
    )

    val interactionModifier = if (isMomentaryMode) {
        Modifier.pointerInput(address) {
            detectTapGestures(
                onPress = {
                    onSet(true)
                    try {
                        tryAwaitRelease()
                    } finally {
                        onSet(false)
                    }
                }
            )
        }
    } else {
        Modifier.clickable { onToggle() }
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(animatedBg)
            .border(1.2.dp, animatedBorder, RoundedCornerShape(9.dp))
            .then(interactionModifier)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .semantics { contentDescription = "ورودی $address: ${if (active) "وصل" else "قطع"}" }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(
                        if (active) runningGreen else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                        CircleShape
                    )
            )
            Text(
                text = "$address (${if (active) "۱" else "۰"})",
                color = if (active) runningGreen else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
private fun IoOutputChip(
    address: String,
    active: Boolean
) {
    val outColor = Color(0xFFFF5252)
    val bg = if (active) Color(0x28FF5252) else MaterialTheme.colorScheme.surfaceVariant
    val border = if (active) outColor else MaterialTheme.colorScheme.outlineVariant

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(9.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .semantics { contentDescription = "خروجی $address: ${if (active) "روشن" else "خاموش"}" }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(
                        if (active) outColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        CircleShape
                    )
            )
            Text(
                text = "$address (${if (active) "۱" else "۰"})",
                color = if (active) outColor else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlcIoRackConsole(
    rungs: List<LadderRung>,
    plcMemory: PlcMemory,
    isMomentaryMode: Boolean,
    runningGreen: Color,
    isDark: Boolean,
    onToggleMomentaryMode: () -> Unit,
    onToggleInput: (String) -> Unit,
    onSetInput: (String, Boolean) -> Unit,
    onToggleMarker: (String) -> Unit,
    onResetTimerOrCounter: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val allInputs = remember { (0..7).map { "I0.$it" } }
    val allOutputs = remember { (0..7).map { "Q0.$it" } }
    val allMarkers = remember { (0..7).map { "M0.$it" } }

    // جمع‌آوری تمام تایمرها و شمارنده‌های استفاده‌شده در برنامه یا فعال در حافظه
    val timerBlocks = remember(rungs, plcMemory) {
        val fromRungs = rungs.flatMap { it.coils }.filter {
            it.type == LadderElementType.TIMER_TON || it.type == LadderElementType.TIMER_TOF
        }
        val extraKeys = plcMemory.timers.keys.filter { k -> fromRungs.none { it.address == k } }
        fromRungs.map { Triple(it.address, it.currentValue, it.presetValue) } +
            extraKeys.map { Triple(it, plcMemory.timers[it] ?: 0, 5) }
    }

    val counterBlocks = remember(rungs, plcMemory) {
        val fromRungs = rungs.flatMap { it.coils }.filter {
            it.type == LadderElementType.COUNTER_CTU || it.type == LadderElementType.COUNTER_CTD
        }
        val extraKeys = plcMemory.counters.keys.filter { k -> fromRungs.none { it.address == k } }
        fromRungs.map { Triple(it.address, it.currentValue, it.presetValue) } +
            extraKeys.map { Triple(it, plcMemory.counters[it] ?: 0, 5) }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // کارت ورودی‌های دیجیتال I0.0..I0.7
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "ماژول ورودی‌های دیجیتال (DI)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isMomentaryMode) "حالت شستی: با نگه داشتن وصل می‌شود" else "حالت کلید: با لمس تغییر وضعیت می‌دهد",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilterChip(
                            selected = isMomentaryMode,
                            onClick = onToggleMomentaryMode,
                            label = {
                                Text(
                                    text = if (isMomentaryMode) "شستی لحظه‌ای" else "کلید ماندگار",
                                    fontSize = 11.sp
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Outlined.TouchApp, contentDescription = null, modifier = Modifier.size(14.dp))
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        allInputs.forEach { addr ->
                            IoInputChip(
                                address = addr,
                                active = plcMemory.inputs[addr] ?: false,
                                isMomentaryMode = isMomentaryMode,
                                runningGreen = runningGreen,
                                onToggle = { onToggleInput(addr) },
                                onSet = { state -> onSetInput(addr, state) }
                            )
                        }
                    }
                }
            }
        }

        // کارت خروجی‌های دیجیتال Q0.0..Q0.7
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "ماژول خروجی‌های دیجیتال (DO)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        allOutputs.forEach { addr ->
                            IoOutputChip(
                                address = addr,
                                active = plcMemory.outputs[addr] ?: false
                            )
                        }
                    }
                }
            }
        }

        // کارت حافظه‌های میانی M0.0..M0.7
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "حافظه‌های کمکی داخلی (Markers M)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "برای تست سریع فلگ‌های داخلی می‌توانید بیت‌های M را لمس کنید.",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        allMarkers.forEach { addr ->
                            val active = plcMemory.markers[addr] ?: false
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (active) SimYarSemanticInfo.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant)
                                    .border(1.dp, if (active) SimYarSemanticInfo else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(9.dp))
                                    .clickable { onToggleMarker(addr) }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = "$addr (${if (active) "۱" else "۰"})",
                                    color = if (active) SimYarSemanticInfo else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }

        // جدول پایش زنده تایمرها و شمارنده‌ها
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Timer,
                            contentDescription = null,
                            tint = if (isDark) SimYarGoldVip else Color(0xFFD97706),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "جدول وضعیت تایمرها و شمارنده‌ها",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val combined = timerBlocks + counterBlocks
                    if (combined.isEmpty()) {
                        Text(
                            text = "هنوز تایمر (TON/TOF) یا شمارنده‌ای (CTU/CTD) در برنامه تعریف نشده است.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            combined.distinctBy { it.first }.forEach { (addr, current, preset) ->
                                val progress = if (preset > 0) (current.toFloat() / preset.toFloat()).coerceIn(0f, 1f) else 0f
                                val done = current >= preset && preset > 0
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = addr,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp,
                                        color = if (done) runningGreen else MaterialTheme.colorScheme.primary
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = if (addr.startsWith("T")) "تایمر" else "شمارنده",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = "${PersianUtils.toPersianDigits(current)} / ${PersianUtils.toPersianDigits(preset)}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        LinearProgressIndicator(
                                            progress = { progress },
                                            color = if (done) runningGreen else MaterialTheme.colorScheme.primary,
                                            trackColor = MaterialTheme.colorScheme.outlineVariant,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(5.dp)
                                                .clip(RoundedCornerShape(3.dp))
                                        )
                                    }
                                    IconButton(
                                        onClick = { onResetTimerOrCounter(addr) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.RestartAlt,
                                            contentDescription = "ریست $addr",
                                            tint = SimYarSemanticWarning,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LadderElementEditorDialog(
    request: ElementDialogRequest,
    onDismiss: () -> Unit,
    onSave: (type: LadderElementType, address: String, preset: Int, comment: String) -> Unit,
    onDelete: (() -> Unit)?
) {
    val existing = request.existingElement
    val availableTypes = if (request.isContactGroup) {
        listOf(LadderElementType.NO_CONTACT, LadderElementType.NC_CONTACT)
    } else {
        listOf(
            LadderElementType.NORMAL_COIL,
            LadderElementType.SET_COIL,
            LadderElementType.RESET_COIL,
            LadderElementType.TIMER_TON,
            LadderElementType.TIMER_TOF,
            LadderElementType.COUNTER_CTU,
            LadderElementType.COUNTER_CTD
        )
    }

    var selectedType by remember(request) {
        mutableStateOf(
            existing?.type ?: if (request.isContactGroup) LadderElementType.NO_CONTACT else LadderElementType.NORMAL_COIL
        )
    }
    var address by remember(request) {
        mutableStateOf(
            existing?.address ?: if (request.isContactGroup) "I0.0" else "Q0.0"
        )
    }
    var preset by remember(request) {
        mutableIntStateOf(existing?.presetValue ?: 5)
    }
    var comment by remember(request) {
        mutableStateOf(existing?.comment ?: "")
    }

    val quickAddresses = remember(selectedType) {
        when (selectedType) {
            LadderElementType.NO_CONTACT, LadderElementType.NC_CONTACT ->
                listOf("I0.0", "I0.1", "I0.2", "I0.3", "Q0.0", "Q0.1", "M0.0", "T1", "C1")
            LadderElementType.NORMAL_COIL, LadderElementType.SET_COIL ->
                listOf("Q0.0", "Q0.1", "Q0.2", "Q0.3", "M0.0", "M0.1")
            LadderElementType.RESET_COIL ->
                listOf("Q0.0", "Q0.1", "M0.0", "C1", "T1")
            LadderElementType.TIMER_TON, LadderElementType.TIMER_TOF ->
                listOf("T1", "T2", "T3", "T4")
            LadderElementType.COUNTER_CTU, LadderElementType.COUNTER_CTD ->
                listOf("C1", "C2", "C3", "C4")
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (existing == null) "افزودن المان لدر" else "ویرایش المان ${existing.address}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (onDelete != null) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "حذف المان",
                            tint = SimYarSemanticError,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "نوع المان:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availableTypes.forEach { t ->
                        val shortLabel = when (t) {
                            LadderElementType.NO_CONTACT -> "کنتاکت باز [ ]"
                            LadderElementType.NC_CONTACT -> "کنتاکت بسته [/]"
                            LadderElementType.NORMAL_COIL -> "بوبین ( )"
                            LadderElementType.SET_COIL -> "ست (S)"
                            LadderElementType.RESET_COIL -> "ریست (R)"
                            LadderElementType.TIMER_TON -> "تایمر TON"
                            LadderElementType.TIMER_TOF -> "تایمر TOF"
                            LadderElementType.COUNTER_CTU -> "شمارنده CTU"
                            LadderElementType.COUNTER_CTD -> "شمارنده CTD"
                        }
                        FilterChip(
                            selected = selectedType == t,
                            onClick = {
                                selectedType = t
                                if (existing == null) {
                                    address = when (t) {
                                        LadderElementType.TIMER_TON, LadderElementType.TIMER_TOF -> "T1"
                                        LadderElementType.COUNTER_CTU, LadderElementType.COUNTER_CTD -> "C1"
                                        LadderElementType.NO_CONTACT, LadderElementType.NC_CONTACT -> "I0.0"
                                        else -> "Q0.0"
                                    }
                                }
                            },
                            label = { Text(shortLabel, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }

                Text(
                    text = "انتخاب سریع آدرس:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickAddresses.forEach { chipAddr ->
                        FilterChip(
                            selected = address.equals(chipAddr, ignoreCase = true),
                            onClick = { address = chipAddr },
                            label = {
                                Text(
                                    text = chipAddr,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp
                                )
                            }
                        )
                    }
                }

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it.uppercase() },
                    label = { Text("آدرس (مثال: I0.0, Q0.1, M0.0, T1, C1)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                if (selectedType.hasPreset) {
                    val isTimer = selectedType == LadderElementType.TIMER_TON || selectedType == LadderElementType.TIMER_TOF
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isTimer) "زمان تاخیر (Preset)" else "مقدار هدف شمارش",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${PersianUtils.toPersianDigits(preset)} ${if (isTimer) "ثانیه" else "پالس"}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { if (preset > 1) preset-- },
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.size(34.dp),
                                shape = CircleShape
                            ) {
                                Text("-", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                            Text(
                                text = PersianUtils.toPersianDigits(preset),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            OutlinedButton(
                                onClick = { if (preset < 999) preset++ },
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.size(34.dp),
                                shape = CircleShape
                            ) {
                                Text("+", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("برچسب توضیح (اختیاری)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
            }
        },
        confirmButton = {
            SimYarButton(
                text = if (existing == null) "افزودن" else "ذخیره تغییرات",
                variant = SimYarButtonVariant.PRIMARY,
                onClick = { onSave(selectedType, address, preset, comment) }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddParallelBranchDialog(
    rung: LadderRung,
    onDismiss: () -> Unit,
    onConfirm: (startIndex: Int, endIndex: Int, type: LadderElementType, address: String, comment: String) -> Unit
) {
    var targetIndex by remember(rung.id) { mutableIntStateOf((rung.contacts.size - 1).coerceAtLeast(0)) }
    var branchType by remember(rung.id) { mutableStateOf(LadderElementType.NO_CONTACT) }
    var address by remember(rung.id) { mutableStateOf("Q0.0") }
    var comment by remember(rung.id) { mutableStateOf("خودنگهدار") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "افزودن شاخه موازی OR",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "شاخه موازی زیر کدام کنتاکت قرار بگیرد؟",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rung.contacts.forEachIndexed { idx, c ->
                        FilterChip(
                            selected = targetIndex == idx,
                            onClick = { targetIndex = idx },
                            label = {
                                Text(
                                    text = "${c.address} (${PersianUtils.toPersianDigits(idx + 1)})",
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = branchType == LadderElementType.NO_CONTACT,
                        onClick = { branchType = LadderElementType.NO_CONTACT },
                        label = { Text("کنتاکت باز [ ]", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = branchType == LadderElementType.NC_CONTACT,
                        onClick = { branchType = LadderElementType.NC_CONTACT },
                        label = { Text("کنتاکت بسته [/]", fontSize = 11.sp) }
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Q0.0", "Q0.1", "I0.1", "I0.2", "M0.0", "T1").forEach { chip ->
                        FilterChip(
                            selected = address.equals(chip, ignoreCase = true),
                            onClick = { address = chip },
                            label = { Text(chip, fontFamily = FontFamily.Monospace, fontSize = 11.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it.uppercase() },
                    label = { Text("آدرس کنتاکت شاخه موازی") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("توضیح شاخه (مثال: خودنگهدار)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
            }
        },
        confirmButton = {
            SimYarButton(
                text = "افزودن شاخه",
                variant = SimYarButtonVariant.PRIMARY,
                onClick = { onConfirm(targetIndex, targetIndex, branchType, address, comment) }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp)
    )
}
