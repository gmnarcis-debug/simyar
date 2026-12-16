package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.AutoAwesomeMosaic
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FitScreen
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.RotateRight
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canvas.CircuitCanvasView
import com.example.canvas.CircuitComponentDrawer
import com.example.model.CircuitComponent
import com.example.model.ComponentType
import com.example.ui.components.ComponentQuickActionMenu
import com.example.ui.components.IndustrialLibraryBottomSheet
import com.example.ui.components.LoadProjectDialog
import com.example.ui.components.VipUpgradeDialog
import com.example.ui.designsystem.SimYarButton
import com.example.ui.designsystem.SimYarButtonVariant
import com.example.ui.designsystem.SimYarCard
import com.example.simulation.CircuitDiagnosticReport
import com.example.ui.theme.SimYarBlueDark
import com.example.ui.theme.SimYarGoldVip
import com.example.ui.theme.SimYarSemanticError
import com.example.ui.theme.SimYarSemanticRunning
import com.example.ui.theme.SimYarSemanticWarning
import com.example.util.PersianUtils
import com.example.viewmodel.SimYarViewModel

@Composable
fun CircuitDesignerScreen(
    viewModel: SimYarViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val components by viewModel.components.collectAsState()
    val wires by viewModel.wires.collectAsState()
    val selectedId by viewModel.selectedComponentId.collectAsState()
    val isSimRunning by viewModel.isCircuitSimRunning.collectAsState()
    val statusMsg by viewModel.simulationStatusMessage.collectAsState()
    val diagnosticReport by viewModel.circuitDiagnosticReport.collectAsState()
    val showDiagnosticBanner by viewModel.showDiagnosticBanner.collectAsState()
    val projectTitle by viewModel.currentProjectTitle.collectAsState()
    val projectDescription by viewModel.currentProjectDescription.collectAsState()
    val currentProjectId by viewModel.currentProjectId.collectAsState()
    val savedProjects by viewModel.savedProjects.collectAsState()
    val isVipUnlocked by viewModel.billingRepository.isVipUnlocked.collectAsState()

    val canUndo by viewModel.canUndo.collectAsState()
    val canRedo by viewModel.canRedo.collectAsState()
    val canvasScale by viewModel.canvasScale.collectAsState()
    val canvasPanX by viewModel.canvasPanX.collectAsState()
    val canvasPanY by viewModel.canvasPanY.collectAsState()
    val isSnapToGrid by viewModel.isSnapToGrid.collectAsState()
    val isHapticEnabled by viewModel.isHapticEnabled.collectAsState()
    val simSpeed by viewModel.simulationSpeedMultiplier.collectAsState()

    var isInspectorExpanded by remember { mutableStateOf(false) }
    var showTemplatesMenu by remember { mutableStateOf(false) }
    var showLibrarySheet by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var showLoadDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showVipDialog by remember { mutableStateOf(false) }
    var showQuickContextMenu by remember { mutableStateOf(false) }
    var isPanMode by remember { mutableStateOf(false) }

    var saveTitleInput by remember { mutableStateOf(projectTitle) }
    var saveDescInput by remember { mutableStateOf("") }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    val selectedComponent = components.find { it.id == selectedId }
    val goldAccent = if (isDarkTheme) SimYarGoldVip else Color(0xFFB45309)

    val zoomAroundCenter: (Float) -> Unit = { multiplier ->
        val newScale = (canvasScale * multiplier).coerceIn(0.12f, 8.0f)
        val actualRatio = newScale / canvasScale
        val cx = if (canvasSize.width > 0) canvasSize.width / 2f else 500f
        val cy = if (canvasSize.height > 0) canvasSize.height / 2f else 350f
        val newPanX = cx - (cx - canvasPanX) * actualRatio
        val newPanY = cy - (cy - canvasPanY) * actualRatio
        viewModel.updateTransform(newScale, newPanX, newPanY)
    }

    LaunchedEffect(selectedId) {
        if (selectedId == null) {
            isInspectorExpanded = false
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isTabletLandscape = maxWidth > 680.dp

        Column(modifier = Modifier.fillMaxSize()) {
            // نوار بالای استودیو طراحی — مینیمال، تمیز و تک‌ردیفی
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // عنوان پروژه و آمار مدار
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(
                                    if (isSimRunning) SimYarSemanticRunning else MaterialTheme.colorScheme.primary,
                                    CircleShape
                                )
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = projectTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${PersianUtils.toPersianDigits(components.size)} قطعه • ${PersianUtils.toPersianDigits(wires.size)} سیم",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // اکشن‌های فایل و خروجی
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box {
                            StudioHeaderIconButton(
                                icon = Icons.Outlined.AutoAwesomeMosaic,
                                contentDesc = "قالب‌های آماده مدار",
                                tint = goldAccent,
                                onClick = { showTemplatesMenu = true }
                            )
                            DropdownMenu(
                                expanded = showTemplatesMenu,
                                onDismissRequest = { showTemplatesMenu = false },
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text("مدار راه‌اندازی مستقیم (DOL)", style = MaterialTheme.typography.bodySmall)
                                    },
                                    onClick = {
                                        showTemplatesMenu = false
                                        viewModel.loadTemplateDol()
                                        if (canvasSize.width > 0 && canvasSize.height > 0) {
                                            viewModel.fitToScreen(canvasSize.width.toFloat(), canvasSize.height.toFloat())
                                        }
                                    }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text("مدار ستاره-مثلث (Star-Delta)", style = MaterialTheme.typography.bodySmall)
                                    },
                                    onClick = {
                                        showTemplatesMenu = false
                                        viewModel.loadTemplateStarDelta()
                                        if (canvasSize.width > 0 && canvasSize.height > 0) {
                                            viewModel.fitToScreen(canvasSize.width.toFloat(), canvasSize.height.toFloat())
                                        }
                                    }
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            "بوم خالی جدید",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SimYarSemanticError
                                        )
                                    },
                                    onClick = {
                                        showTemplatesMenu = false
                                        viewModel.clearCircuit()
                                    }
                                )
                            }
                        }

                        StudioHeaderIconButton(
                            icon = Icons.Outlined.PictureAsPdf,
                            contentDesc = "خروجی نقشه PDF و PNG",
                            tint = MaterialTheme.colorScheme.onSurface,
                            onClick = { showExportDialog = true },
                            modifier = Modifier.testTag("export_project_button")
                        )

                        StudioHeaderIconButton(
                            icon = Icons.Outlined.FolderOpen,
                            contentDesc = "بارگذاری پروژه",
                            tint = MaterialTheme.colorScheme.onSurface,
                            onClick = { showLoadDialog = true },
                            modifier = Modifier.testTag("load_project_button")
                        )

                        // دکمه ذخیره با گرادیان کبالت مدرن
                        Surface(
                            onClick = {
                                // بروزرسانی پروژه‌ای که قبلاً ذخیره شده «پروژه جدید» حساب نمی‌شود
                                val isExistingProject = savedProjects.any { it.id == currentProjectId }
                                if (!isVipUnlocked && !isExistingProject &&
                                    !viewModel.billingRepository.canCreateNewProject(savedProjects.size)
                                ) {
                                    showVipDialog = true
                                } else {
                                    saveTitleInput = projectTitle
                                    saveDescInput = projectDescription
                                    showSaveDialog = true
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Transparent,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(MaterialTheme.colorScheme.primary, SimYarBlueDark)
                                    )
                                )
                                .testTag("save_project_button")
                                .semantics { contentDescription = "ذخیره پروژه" }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Save,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "ذخیره",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // فضای بوم طراحی تمام‌صفحه با ابزارهای شناور سبک و غیرمزاحم
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .onSizeChanged { canvasSize = it }
            ) {
                CircuitCanvasView(
                    components = components,
                    wires = wires,
                    selectedComponentId = selectedId,
                    isSimulationRunning = isSimRunning,
                    isSnapToGridEnabled = isSnapToGrid,
                    isHapticEnabled = isHapticEnabled,
                    scaleFactor = canvasScale,
                    panOffsetX = canvasPanX,
                    panOffsetY = canvasPanY,
                    onTransformChange = { s, px, py -> viewModel.updateTransform(s, px, py) },
                    onSelectComponent = { id -> viewModel.selectComponent(id) },
                    onLongPressComponent = { showQuickContextMenu = true },
                    onMoveComponent = { id, x, y -> viewModel.moveComponent(id, x, y) },
                    onMoveStart = { id -> viewModel.beginComponentMove(id) },
                    onToggleComponentState = { id -> viewModel.toggleComponentInteractiveState(id) },
                    onAddWire = { fc, ft, tc, tt -> viewModel.addWire(fc, ft, tc, tt) },
                    isPanMode = isPanMode,
                    onResetView = {
                        if (canvasSize.width > 0 && canvasSize.height > 0) {
                            viewModel.fitToScreen(canvasSize.width.toFloat(), canvasSize.height.toFloat())
                        } else {
                            viewModel.fitToScreen()
                        }
                    }
                )

                // ریل عمودی ظریف ابزارهای CAD در لبه شروع بوم (بدون اشغال مرکز صفحه)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 12.dp, top = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        RailToolButton(
                            icon = Icons.Outlined.PanTool,
                            label = "حالت جابجایی آزاد بوم",
                            isActive = isPanMode,
                            tint = if (isPanMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            onClick = { isPanMode = !isPanMode }
                        )
                        HorizontalDivider(
                            modifier = Modifier.width(24.dp).padding(vertical = 2.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        RailToolButton(
                            icon = Icons.AutoMirrored.Outlined.Undo,
                            label = "بازگشت",
                            enabled = canUndo,
                            onClick = { viewModel.undo() }
                        )
                        RailToolButton(
                            icon = Icons.AutoMirrored.Outlined.Redo,
                            label = "تکرار",
                            enabled = canRedo,
                            onClick = { viewModel.redo() }
                        )
                        HorizontalDivider(
                            modifier = Modifier.width(24.dp).padding(vertical = 2.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        RailToolButton(
                            icon = Icons.Outlined.FitScreen,
                            label = "تنظیم کادر دید",
                            tint = MaterialTheme.colorScheme.primary,
                            onClick = {
                                if (canvasSize.width > 0 && canvasSize.height > 0) {
                                    viewModel.fitToScreen(canvasSize.width.toFloat(), canvasSize.height.toFloat())
                                } else {
                                    viewModel.fitToScreen()
                                }
                            }
                        )
                        RailToolButton(
                            icon = Icons.Outlined.ZoomIn,
                            label = "بزرگنمایی",
                            onClick = { zoomAroundCenter(1.25f) }
                        )
                        RailToolButton(
                            icon = Icons.Outlined.ZoomOut,
                            label = "کوچکنمایی",
                            onClick = { zoomAroundCenter(0.8f) }
                        )
                        RailToolButton(
                            icon = Icons.Outlined.GridOn,
                            label = "شبکه هوشمند Snap-to-Grid",
                            isActive = isSnapToGrid,
                            tint = if (isSnapToGrid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            onClick = { viewModel.toggleSnapToGrid() }
                        )
                        if (!isSimRunning) {
                            HorizontalDivider(
                                modifier = Modifier.width(24.dp).padding(vertical = 2.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            RailToolButton(
                                icon = Icons.Outlined.ContentPaste,
                                label = "چسباندن قطعه",
                                tint = SimYarSemanticRunning,
                                onClick = { viewModel.pasteComponent() }
                            )
                        }
                    }
                }

                // کارت عیب‌یابی و تشخیص صحت مدار (نمایش وضعیت صحیح یا علت و راهکار دقیق خطاها)
                androidx.compose.animation.AnimatedVisibility(
                    visible = showDiagnosticBanner && diagnosticReport != null,
                    enter = slideInVertically(initialOffsetY = { -it / 2 }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { -it / 2 }) + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(start = 70.dp, top = 12.dp, end = 12.dp)
                ) {
                    diagnosticReport?.let { report ->
                        CircuitDiagnosticCard(
                            report = report,
                            isDarkTheme = isDarkTheme,
                            onDismiss = { viewModel.dismissDiagnosticBanner() }
                        )
                    }
                }

                // منوی شناور عملیات سریع (با لمس طولانی روی قطعه)
                if (showQuickContextMenu && selectedComponent != null) {
                    ComponentQuickActionMenu(
                        component = selectedComponent,
                        onCopy = {
                            viewModel.copySelectedComponent()
                            showQuickContextMenu = false
                        },
                        onRotate = {
                            viewModel.rotateSelectedComponent()
                            showQuickContextMenu = false
                        },
                        onToggleLock = {
                            viewModel.toggleLockSelectedComponent()
                            showQuickContextMenu = false
                        },
                        onDelete = {
                            viewModel.deleteSelectedComponent()
                            showQuickContextMenu = false
                        },
                        onShowSpecs = {
                            showQuickContextMenu = false
                            isInspectorExpanded = true
                        },
                        onDismiss = { showQuickContextMenu = false },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                // کپسول وضعیت شبیه‌سازی یا نوار عملیات قطعه انتخاب‌شده در پایین بوم
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 12.dp, bottom = 12.dp, end = 124.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // پنل بازشوی تنظیمات تگ و زمان
                    AnimatedVisibility(
                        visible = !isTabletLandscape && selectedComponent != null && !isSimRunning && !showQuickContextMenu && isInspectorExpanded,
                        enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut()
                    ) {
                        selectedComponent?.let { comp ->
                            ComponentInspectorCard(
                                component = comp,
                                onClose = { isInspectorExpanded = false },
                                onDelete = { viewModel.deleteSelectedComponent() },
                                onUpdateTag = { viewModel.updateSelectedComponentTag(it) },
                                onUpdatePlcTag = { viewModel.updateSelectedComponentPlcTag(it) },
                                onUpdateTimerDelay = { viewModel.updateSelectedComponentTimerDelay(it) }
                            )
                        }
                    }

                    if (selectedComponent != null && !isSimRunning && !showQuickContextMenu) {
                        // نوار عملیات متنی قطعه انتخاب‌شده (Contextual Selection Pill)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                            shadowElevation = 8.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                                        .padding(horizontal = 8.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = selectedComponent.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1
                                    )
                                }

                                ContextPillAction(
                                    icon = Icons.Outlined.RotateRight,
                                    label = "چرخش",
                                    tint = goldAccent,
                                    onClick = { viewModel.rotateSelectedComponent() }
                                )
                                ContextPillAction(
                                    icon = Icons.Outlined.ContentCopy,
                                    label = "کپی",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    onClick = { viewModel.copySelectedComponent() }
                                )
                                ContextPillAction(
                                    icon = if (selectedComponent.isLocked) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                                    label = if (selectedComponent.isLocked) "باز کردن قفل" else "قفل",
                                    tint = if (selectedComponent.isLocked) SimYarSemanticError else MaterialTheme.colorScheme.onSurface,
                                    onClick = { viewModel.toggleLockSelectedComponent() }
                                )
                                ContextPillAction(
                                    icon = Icons.Outlined.Tune,
                                    label = "تگ و زمان",
                                    tint = MaterialTheme.colorScheme.primary,
                                    onClick = { isInspectorExpanded = !isInspectorExpanded }
                                )
                                ContextPillAction(
                                    icon = Icons.Outlined.Delete,
                                    label = "حذف",
                                    tint = SimYarSemanticError,
                                    onClick = { viewModel.deleteSelectedComponent() }
                                )
                            }
                        }
                    } else {
                        // ردیف کپسول وضعیت + کنترل سرعت و تک‌گام
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            val isErrorReport = diagnosticReport?.isCircuitValid == false
                            val isValidReport = diagnosticReport?.isCircuitValid == true
                            val pillBg = when {
                                isErrorReport -> SimYarSemanticError.copy(alpha = if (isDarkTheme) 0.18f else 0.12f)
                                isValidReport || isSimRunning -> SimYarSemanticRunning.copy(alpha = if (isDarkTheme) 0.16f else 0.12f)
                                else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                            }
                            val pillBorder = when {
                                isErrorReport -> SimYarSemanticError.copy(alpha = 0.65f)
                                isValidReport || isSimRunning -> SimYarSemanticRunning.copy(alpha = 0.55f)
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                            val pillDot = when {
                                isErrorReport -> SimYarSemanticError
                                isValidReport || isSimRunning -> SimYarSemanticRunning
                                else -> SimYarSemanticWarning
                            }
                            val pillTextColor = when {
                                isErrorReport -> SimYarSemanticError
                                isValidReport || isSimRunning -> SimYarSemanticRunning
                                else -> MaterialTheme.colorScheme.onSurface
                            }

                            Surface(
                                onClick = { viewModel.openDiagnosticReport() },
                                shape = RoundedCornerShape(99.dp),
                                color = pillBg,
                                border = BorderStroke(1.dp, pillBorder),
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .testTag("simulation_status_pill")
                                    .semantics { contentDescription = "وضعیت تحلیل مدار: $statusMsg" }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .background(pillDot, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = statusMsg,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = pillTextColor,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // کنترل‌های تک‌گام و سرعت به‌صورت فشرده
                            Surface(
                                onClick = { viewModel.executeSingleStepSimulation() },
                                shape = RoundedCornerShape(99.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                                shadowElevation = 3.dp,
                                modifier = Modifier.semantics { contentDescription = "اجرای تک‌گام" }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.SkipNext,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "گام",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            val nextSpeed = when (simSpeed) {
                                1f -> 2f
                                2f -> 0.5f
                                else -> 1f
                            }
                            Surface(
                                onClick = { viewModel.setSimulationSpeed(nextSpeed) },
                                shape = RoundedCornerShape(99.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                                shadowElevation = 3.dp,
                                modifier = Modifier.semantics { contentDescription = "سرعت: ${simSpeed}x" }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Speed,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "${simSpeed}x",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // دکمه اصلی شناور شبیه‌سازی (Primary Simulation FAB)
                val ctaBgColor by animateColorAsState(
                    targetValue = if (isSimRunning) SimYarSemanticError else SimYarSemanticRunning,
                    label = "sim_cta_bg"
                )
                Surface(
                    onClick = { viewModel.toggleCircuitSimulation() },
                    shape = RoundedCornerShape(16.dp),
                    color = ctaBgColor,
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 12.dp, bottom = 12.dp)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("toggle_simulation_button")
                        .semantics { contentDescription = if (isSimRunning) "توقف شبیه‌سازی" else "شروع شبیه‌سازی" }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isSimRunning) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isSimRunning) "توقف" else "اجرا",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            // داک فشرده و یک‌ردیفی افزودن قطعات در پایین صفحه
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // دکمه برجسته کتابخانه قطعات
                    Surface(
                        onClick = { showLibrarySheet = true },
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(MaterialTheme.colorScheme.primary, SimYarBlueDark)
                                )
                            )
                            .testTag("open_library_button")
                            .semantics { contentDescription = "کتابخانه قطعات" }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "قطعه",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(28.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        val quickComponents = listOf(
                            ComponentType.AC_PHASE to "فاز L",
                            ComponentType.AC_NEUTRAL to "نول N",
                            ComponentType.CIRCUIT_BREAKER_MCB to "مینیاتوری",
                            ComponentType.EMERGENCY_STOP to "اضطراری",
                            ComponentType.BIMETAL_OVERLOAD to "بی‌متال",
                            ComponentType.PUSH_BUTTON_NC to "استپ NC",
                            ComponentType.PUSH_BUTTON_NO to "استارت NO",
                            ComponentType.CONTACTOR_COIL to "بوبین KM",
                            ComponentType.CONTACTOR_NO_AUX to "تیغه NO",
                            ComponentType.CONTACTOR_NC_AUX to "تیغه NC",
                            ComponentType.MAIN_POWER_CONTACTS_3P to "قدرت ۳پل",
                            ComponentType.TIMER_ON_DELAY_COIL to "تایمر TON",
                            ComponentType.PILOT_LAMP_GREEN to "سیگنال سبز",
                            ComponentType.PILOT_LAMP_RED to "سیگنال قرمز",
                            ComponentType.MOTOR_3PHASE to "موتور ۳فاز"
                        )

                        items(quickComponents) { (cType, shortName) ->
                            val isFree = viewModel.billingRepository.isComponentTypeFree(cType)
                            QuickAddChip(
                                type = cType,
                                shortName = shortName,
                                isFree = isFree,
                                isDarkTheme = isDarkTheme,
                                onAdd = {
                                    if (isFree) {
                                        viewModel.addComponent(cType)
                                    } else {
                                        showVipDialog = true
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLibrarySheet) {
        IndustrialLibraryBottomSheet(
            onDismissRequest = { showLibrarySheet = false },
            onComponentSelected = { type, specs ->
                if (viewModel.billingRepository.isComponentTypeFree(type)) {
                    viewModel.addComponent(type, specs)
                    Toast.makeText(context, "${type.persianName} اضافه شد", Toast.LENGTH_SHORT).show()
                } else {
                    showVipDialog = true
                }
            }
        )
    }

    if (showLoadDialog) {
        LoadProjectDialog(
            projects = savedProjects,
            onSelectProject = { proj ->
                viewModel.loadProject(proj)
                Toast.makeText(context, "پروژه بارگذاری شد", Toast.LENGTH_SHORT).show()
            },
            onDeleteProject = { id ->
                viewModel.deleteProject(id)
                Toast.makeText(context, "پروژه حذف شد", Toast.LENGTH_SHORT).show()
            },
            onDismissRequest = { showLoadDialog = false }
        )
    }

    if (showVipDialog) {
        VipUpgradeDialog(
            billingRepository = viewModel.billingRepository,
            onDismissRequest = { showVipDialog = false }
        )
    }

    if (showExportDialog) {
        ExportMapDialog(
            onDismissRequest = { showExportDialog = false },
            onExportPdf = {
                viewModel.shareExport(context, isPdf = true) { e ->
                    Toast.makeText(context, "خطا در تهیه PDF: ${e.message}", Toast.LENGTH_SHORT).show()
                }
                showExportDialog = false
            },
            onExportPng = {
                viewModel.shareExport(context, isPdf = false) { e ->
                    Toast.makeText(context, "خطا در تهیه PNG: ${e.message}", Toast.LENGTH_SHORT).show()
                }
                showExportDialog = false
            }
        )
    }

    if (showSaveDialog) {
        SaveProjectDialog(
            initialTitle = saveTitleInput,
            initialDesc = saveDescInput,
            onDismissRequest = { showSaveDialog = false },
            onSave = { title, desc ->
                viewModel.saveCurrentProject(
                    title = title,
                    desc = desc,
                    onLimitReached = { showVipDialog = true },
                    onFinished = {
                        Toast.makeText(context, "پروژه در دیتابیس ذخیره شد", Toast.LENGTH_SHORT).show()
                    }
                )
                showSaveDialog = false
            }
        )
    }
}

@Composable
private fun StudioHeaderIconButton(
    icon: ImageVector,
    contentDesc: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(11.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
            .size(40.dp)
            .semantics { contentDescription = contentDesc }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun RailToolButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean = true,
    isActive: Boolean = false,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(11.dp),
        color = if (isActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else Color.Transparent,
        modifier = Modifier
            .size(38.dp)
            .semantics { contentDescription = label }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) tint else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun ContextPillAction(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        modifier = Modifier
            .size(34.dp)
            .semantics { contentDescription = label }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

/**
 * چیپ فشرده و تمیز برای افزودن سریع قطعه با نماد واقعی IEC
 */
@Composable
private fun QuickAddChip(
    type: ComponentType,
    shortName: String,
    isFree: Boolean,
    isDarkTheme: Boolean,
    onAdd: () -> Unit
) {
    val accent = if (isFree) MaterialTheme.colorScheme.primary else SimYarGoldVip
    Surface(
        onClick = onAdd,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
        border = BorderStroke(
            0.75.dp,
            if (isFree) MaterialTheme.colorScheme.outlineVariant else SimYarGoldVip.copy(alpha = 0.45f)
        ),
        modifier = Modifier
            .defaultMinSize(minHeight = 42.dp)
            .semantics { contentDescription = "افزودن ${type.persianName} به بوم" }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                    CircuitComponentDrawer.drawMiniSymbol(
                        scope = this,
                        type = type,
                        accentColor = accent,
                        isDarkTheme = isDarkTheme
                    )
                }
            }

            Text(
                text = shortName,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )

            if (!isFree) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(SimYarGoldVip)
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "VIP",
                        color = Color.Black,
                        fontSize = 7.5.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
private fun ComponentInspectorCard(
    component: CircuitComponent,
    onClose: () -> Unit,
    onDelete: () -> Unit,
    onUpdateTag: (String) -> Unit,
    onUpdatePlcTag: (String) -> Unit,
    onUpdateTimerDelay: (Float) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val goldAccent = if (isDark) SimYarGoldVip else Color(0xFFB45309)

    SimYarCard(
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
        modifier = Modifier.widthIn(min = 240.dp, max = 300.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = component.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        Icons.Outlined.Delete,
                        contentDescription = "حذف قطعه",
                        tint = SimYarSemanticError,
                        modifier = Modifier.size(17.dp)
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        Icons.Outlined.Close,
                        contentDescription = "بستن پنل",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (component.type in listOf(
                ComponentType.CONTACTOR_COIL,
                ComponentType.CONTACTOR_NO_AUX,
                ComponentType.CONTACTOR_NC_AUX,
                ComponentType.MAIN_POWER_CONTACTS_3P,
                ComponentType.TIMER_ON_DELAY_COIL,
                ComponentType.TIMER_OFF_DELAY_COIL,
                ComponentType.TIMER_NO_CONTACT,
                ComponentType.TIMER_NC_CONTACT,
                ComponentType.MOTOR_3PHASE
            )
        ) {
            Text(
                text = "تگ بوبین مرتبط (KM1, KM2, KT1):",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(3.dp))
            OutlinedTextField(
                value = component.tagBinding,
                onValueChange = onUpdateTag,
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        Text(
            text = "تگ پی‌ال‌سی PLC (مثل I0.0 یا Q0.0):",
            style = MaterialTheme.typography.labelSmall,
            color = SimYarSemanticRunning
        )
        Spacer(modifier = Modifier.height(3.dp))
        OutlinedTextField(
            value = component.plcTagBinding,
            onValueChange = onUpdatePlcTag,
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SimYarSemanticRunning,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        )

        if (component.type in listOf(ComponentType.TIMER_ON_DELAY_COIL, ComponentType.TIMER_OFF_DELAY_COIL)) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "زمان تاخیر رله:",
                    style = MaterialTheme.typography.labelSmall,
                    color = goldAccent
                )
                Text(
                    text = "${PersianUtils.toPersianDigits(component.delaySeconds.toInt())} ثانیه",
                    style = MaterialTheme.typography.labelSmall,
                    color = goldAccent,
                    fontWeight = FontWeight.Bold
                )
            }
            Slider(
                value = component.delaySeconds,
                onValueChange = onUpdateTimerDelay,
                valueRange = 1f..15f,
                steps = 14,
                colors = SliderDefaults.colors(
                    thumbColor = goldAccent,
                    activeTrackColor = goldAccent,
                    inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }
    }
}

@Composable
private fun ExportMapDialog(
    onDismissRequest: () -> Unit,
    onExportPdf: () -> Unit,
    onExportPng: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PictureAsPdf,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "خروجی نقشه مهندسی",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column {
                Text(
                    text = "نقشه استاندارد IEC به همراه جدول مشخصات (Title Block) و فهرست قطعات (BOM) تهیه می‌شود.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SimYarButton(
                        text = "خروجی PDF",
                        icon = Icons.Outlined.PictureAsPdf,
                        variant = SimYarButtonVariant.PRIMARY,
                        onClick = onExportPdf,
                        modifier = Modifier.weight(1f)
                    )
                    SimYarButton(
                        text = "تصویر PNG",
                        icon = Icons.Outlined.Share,
                        variant = SimYarButtonVariant.SECONDARY,
                        onClick = onExportPng,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("انصراف", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

@Composable
private fun SaveProjectDialog(
    initialTitle: String,
    initialDesc: String,
    onDismissRequest: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var title by remember { mutableStateOf(initialTitle) }
    var desc by remember { mutableStateOf(initialDesc) }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Save,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "ذخیره پروژه در دستگاه",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("نام پروژه") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("توضیحات مدار") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            SimYarButton(
                text = "ذخیره",
                icon = Icons.Outlined.Check,
                variant = SimYarButtonVariant.PRIMARY,
                onClick = { onSave(title, desc) }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("انصراف", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

@Composable
private fun CircuitDiagnosticCard(
    report: CircuitDiagnosticReport,
    isDarkTheme: Boolean,
    onDismiss: () -> Unit
) {
    val accentColor = if (report.isCircuitValid) {
        if (isDarkTheme) SimYarSemanticRunning else Color(0xFF059669)
    } else {
        SimYarSemanticError
    }
    val headerBg = accentColor.copy(alpha = if (isDarkTheme) 0.16f else 0.10f)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.65f)),
        shadowElevation = 10.dp,
        modifier = Modifier
            .widthIn(min = 240.dp, max = 440.dp)
            .testTag("circuit_diagnostic_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBg)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (report.isCircuitValid) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = report.headline,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        fontSize = 13.sp
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("dismiss_diagnostic_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "بستن گزارش تحلیل مدار",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (report.isCircuitValid) {
                Text(
                    text = report.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 310.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    report.issues.forEachIndexed { idx, issue ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            border = BorderStroke(0.75.dp, accentColor.copy(alpha = 0.30f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${PersianUtils.toPersianDigits(idx + 1)}. ${issue.title}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor
                                )

                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Build,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(14.dp)
                                    )
                                    Text(
                                        text = "علت مشکل: ${issue.cause}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 19.sp
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Lightbulb,
                                        contentDescription = null,
                                        tint = if (isDarkTheme) SimYarGoldVip else Color(0xFFB45309),
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(14.dp)
                                    )
                                    Text(
                                        text = "راهکار دقیق: ${issue.solution}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.primary,
                                        lineHeight = 19.sp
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
