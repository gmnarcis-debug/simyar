package com.example.canvas

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cable
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CircuitComponent
import com.example.model.Terminal
import com.example.model.WireConnection
import com.example.util.PersianUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt

data class SelectedTerminal(
    val componentId: String,
    val terminal: Terminal
)

@Composable
fun CircuitCanvasView(
    components: List<CircuitComponent>,
    wires: List<WireConnection>,
    selectedComponentId: String?,
    isSimulationRunning: Boolean,
    isSnapToGridEnabled: Boolean = true,
    isHapticEnabled: Boolean = true,
    scaleFactor: Float = 1f,
    panOffsetX: Float = 0f,
    panOffsetY: Float = 0f,
    onTransformChange: (scale: Float, panX: Float, panY: Float) -> Unit = { _, _, _ -> },
    onSelectComponent: (String?) -> Unit,
    onLongPressComponent: (String) -> Unit = {},
    onMoveComponent: (String, Float, Float) -> Unit,
    onToggleComponentState: (String) -> Unit,
    onAddWire: (fromComp: String, fromTerm: String, toComp: String, toTerm: String) -> Unit,
    modifier: Modifier = Modifier,
    isPanMode: Boolean = false,
    onResetView: () -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f

    var pendingTerminal by remember { mutableStateOf<SelectedTerminal?>(null) }
    var activeFlingJob by remember { mutableStateOf<Job?>(null) }

    val currentComponents by rememberUpdatedState(components)
    val currentSimRunning by rememberUpdatedState(isSimulationRunning)
    val currentSnapEnabled by rememberUpdatedState(isSnapToGridEnabled)
    val currentHapticEnabled by rememberUpdatedState(isHapticEnabled)
    val currentPanMode by rememberUpdatedState(isPanMode)
    val currentScale by rememberUpdatedState(scaleFactor)
    val currentPanX by rememberUpdatedState(panOffsetX)
    val currentPanY by rememberUpdatedState(panOffsetY)

    val currentOnTransformChange by rememberUpdatedState(onTransformChange)
    val currentOnSelectComponent by rememberUpdatedState(onSelectComponent)
    val currentOnLongPressComponent by rememberUpdatedState(onLongPressComponent)
    val currentOnMoveComponent by rememberUpdatedState(onMoveComponent)
    val currentOnToggleState by rememberUpdatedState(onToggleComponentState)
    val currentOnAddWire by rememberUpdatedState(onAddWire)

    val infiniteTransition = rememberInfiniteTransition(label = "circuit_canvas_anim")
    val flowPhase by infiniteTransition.animateFloat(
        initialValue = 28f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flow_phase"
    )

    val pulsePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 20f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_phase"
    )

    val gridSize = 20f
    fun snap(value: Float): Float {
        return if (currentSnapEnabled) {
            (value / gridSize).roundToInt() * gridSize
        } else {
            value
        }
    }

    val canvasBgColor = if (isDarkTheme) Color(0xFF0A0D12) else Color(0xFFF6F8FC)
    val wireCasingColor = if (isDarkTheme) Color(0xFF0A0D12) else Color(0xFFF6F8FC)
    val idleWireColor = if (isDarkTheme) Color(0xFF64748B) else Color(0xFF475569)
    val liveWireColor = Color(0xFF10B981)

    val terminalConnectionCounts = remember(wires) {
        val counts = HashMap<String, Int>()
        wires.forEach { w ->
            val k1 = "${w.fromComponentId}:${w.fromTerminalId}"
            val k2 = "${w.toComponentId}:${w.toTerminalId}"
            counts[k1] = (counts[k1] ?: 0) + 1
            counts[k2] = (counts[k2] ?: 0) + 1
        }
        counts
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(canvasBgColor)
            .semantics { contentDescription = "بوم طراحی مدار الکتریکی صنعتی" }
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onLongPress = { rawTapOffset ->
                            if (currentPanMode) return@detectTapGestures
                            val worldTap = Offset(
                                (rawTapOffset.x - currentPanX) / currentScale,
                                (rawTapOffset.y - currentPanY) / currentScale
                            )
                            val tapped = currentComponents.findLast { comp ->
                                worldTap.x >= comp.x - 14f && worldTap.x <= comp.x + 118f &&
                                    worldTap.y >= comp.y - 14f && worldTap.y <= comp.y + 98f
                            }
                            if (tapped != null) {
                                if (currentHapticEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                                currentOnSelectComponent(tapped.id)
                                currentOnLongPressComponent(tapped.id)
                            }
                        },
                        onTap = { rawTapOffset ->
                            val worldTap = Offset(
                                (rawTapOffset.x - currentPanX) / currentScale,
                                (rawTapOffset.y - currentPanY) / currentScale
                            )
                            if (currentSimRunning) {
                                val tapped = currentComponents.findLast { comp ->
                                    worldTap.x >= comp.x - 14f && worldTap.x <= comp.x + 118f &&
                                        worldTap.y >= comp.y - 14f && worldTap.y <= comp.y + 98f
                                }
                                if (tapped != null) {
                                    if (currentHapticEnabled) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    currentOnToggleState(tapped.id)
                                }
                            } else if (currentPanMode) {
                                val tapped = currentComponents.findLast { comp ->
                                    worldTap.x >= comp.x - 14f && worldTap.x <= comp.x + 118f &&
                                        worldTap.y >= comp.y - 14f && worldTap.y <= comp.y + 98f
                                }
                                currentOnSelectComponent(tapped?.id)
                                pendingTerminal = null
                            } else {
                                var clickedTerminal: SelectedTerminal? = null
                                var bestDistSq = Float.MAX_VALUE
                                val terminalHitRadius = max(32f, 44f / currentScale / 2f)
                                val maxDistSq = terminalHitRadius * terminalHitRadius

                                for (comp in currentComponents) {
                                    for (term in comp.getTerminals()) {
                                        val tx = comp.x + term.relX
                                        val ty = comp.y + term.relY
                                        val distSq = (worldTap.x - tx) * (worldTap.x - tx) + (worldTap.y - ty) * (worldTap.y - ty)
                                        if (distSq <= maxDistSq && distSq < bestDistSq) {
                                            bestDistSq = distSq
                                            clickedTerminal = SelectedTerminal(comp.id, term)
                                        }
                                    }
                                }

                                if (clickedTerminal != null) {
                                    val currentPending = pendingTerminal
                                    if (currentPending == null) {
                                        if (currentHapticEnabled) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        pendingTerminal = clickedTerminal
                                        currentOnSelectComponent(clickedTerminal.componentId)
                                    } else {
                                        if (currentPending.componentId != clickedTerminal.componentId ||
                                            currentPending.terminal.id != clickedTerminal.terminal.id
                                        ) {
                                            if (currentPending.componentId != clickedTerminal.componentId) {
                                                if (currentHapticEnabled) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                }
                                                currentOnAddWire(
                                                    currentPending.componentId,
                                                    currentPending.terminal.id,
                                                    clickedTerminal.componentId,
                                                    clickedTerminal.terminal.id
                                                )
                                            }
                                            pendingTerminal = null
                                        } else {
                                            pendingTerminal = null
                                        }
                                    }
                                } else {
                                    val tapped = currentComponents.findLast { comp ->
                                        worldTap.x >= comp.x - 14f && worldTap.x <= comp.x + 118f &&
                                            worldTap.y >= comp.y - 14f && worldTap.y <= comp.y + 98f
                                    }
                                    currentOnSelectComponent(tapped?.id)
                                    pendingTerminal = null
                                }
                            }
                        }
                    )
                }
                .pointerInput(Unit) {
                    val touchSlop = viewConfiguration.touchSlop
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        // توقف فوری اینرسی حرکت قبلی با لمس مجدد صفحه
                        activeFlingJob?.cancel()
                        activeFlingJob = null

                        val dragStartWorld = Offset(
                            (down.position.x - currentPanX) / currentScale,
                            (down.position.y - currentPanY) / currentScale
                        )

                        // در حالت Pan Mode یا اجرای شبیه‌سازی، لمس قطعه مانع حرکت آزاد بوم نمی‌شود
                        val hitComp = if (!currentSimRunning && !currentPanMode) {
                            currentComponents.findLast { comp ->
                                !comp.isLocked &&
                                    dragStartWorld.x >= comp.x - 12f && dragStartWorld.x <= comp.x + 116f &&
                                    dragStartWorld.y >= comp.y - 12f && dragStartWorld.y <= comp.y + 96f
                            }
                        } else {
                            null
                        }

                        var draggingCompId: String? = null
                        val compStartX = hitComp?.x ?: 0f
                        val compStartY = hitComp?.y ?: 0f
                        var totalMoved = 0f
                        var isPanningCanvas = false
                        var previousPressedCount = 1
                        var livePanX = currentPanX
                        var livePanY = currentPanY
                        var liveScale = currentScale

                        val velocityTracker = VelocityTracker()
                        velocityTracker.addPosition(down.uptimeMillis, down.position)

                        while (true) {
                            val event = awaitPointerEvent()
                            val activeChanges = event.changes.filter { it.pressed }
                            val pressedCount = activeChanges.size
                            if (pressedCount == 0) break

                            if (pressedCount >= 2) {
                                // حرکت و زوم همزمان آزاد با دو انگشت در هر نقطه‌ای از بوم
                                draggingCompId = null
                                isPanningCanvas = true
                                val zoom = event.calculateZoom()
                                val pan = event.calculatePan()
                                val centroid = event.calculateCentroid(useCurrent = false)

                                val oldScale = liveScale
                                val newScale = (oldScale * zoom).coerceIn(0.12f, 8.0f)
                                val actualZoom = newScale / oldScale

                                livePanX = centroid.x - (centroid.x - livePanX) * actualZoom + pan.x
                                livePanY = centroid.y - (centroid.y - livePanY) * actualZoom + pan.y
                                liveScale = newScale

                                currentOnTransformChange(liveScale, livePanX, livePanY)
                                event.changes.forEach { if (it.positionChanged()) it.consume() }
                            } else {
                                val change = activeChanges.first()
                                // اگر کاربر تازه از ۲ انگشت به ۱ انگشت برگشته، پرش ناگهانی رخ ندهد
                                val delta = if (previousPressedCount >= 2) {
                                    Offset.Zero
                                } else {
                                    change.positionChange()
                                }

                                totalMoved += abs(delta.x) + abs(delta.y)

                                if (!isPanningCanvas && draggingCompId == null && totalMoved > touchSlop) {
                                    if (hitComp != null) {
                                        draggingCompId = hitComp.id
                                        currentOnSelectComponent(hitComp.id)
                                        if (currentHapticEnabled) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                    } else {
                                        isPanningCanvas = true
                                    }
                                }

                                if (draggingCompId != null) {
                                    val currWorldX = (change.position.x - livePanX) / liveScale
                                    val currWorldY = (change.position.y - livePanY) / liveScale
                                    // جابجایی کاملاً آزاد قطعه در کل مختصات دوبعدی بدون محدودیت لبه
                                    val targetX = snap(compStartX + (currWorldX - dragStartWorld.x))
                                    val targetY = snap(compStartY + (currWorldY - dragStartWorld.y))
                                    currentOnMoveComponent(draggingCompId, targetX, targetY)
                                    if (change.positionChanged()) change.consume()
                                } else if (isPanningCanvas || previousPressedCount >= 2) {
                                    isPanningCanvas = true
                                    velocityTracker.addPosition(change.uptimeMillis, change.position)
                                    livePanX += delta.x
                                    livePanY += delta.y
                                    currentOnTransformChange(liveScale, livePanX, livePanY)
                                    if (change.positionChanged()) change.consume()
                                }
                            }
                            previousPressedCount = pressedCount
                        }

                        // اینرسی روان (Smooth Glide) پس از رها کردن بوم
                        if (isPanningCanvas && draggingCompId == null && previousPressedCount == 1) {
                            val rawVelocity = velocityTracker.calculateVelocity()
                            val vx = rawVelocity.x
                            val vy = rawVelocity.y
                            if (abs(vx) > 180f || abs(vy) > 180f) {
                                val startPan = Offset(livePanX, livePanY)
                                val scaleAtFling = liveScale
                                activeFlingJob = coroutineScope.launch {
                                    val anim = androidx.compose.animation.core.Animatable(
                                        initialValue = startPan,
                                        typeConverter = Offset.VectorConverter
                                    )
                                    anim.animateDecay(
                                        initialVelocity = Offset(vx, vy),
                                        animationSpec = exponentialDecay(frictionMultiplier = 2.4f)
                                    ) {
                                        currentOnTransformChange(scaleAtFling, value.x, value.y)
                                    }
                                }
                            }
                        }
                    }
                }
        ) {
            translate(panOffsetX, panOffsetY) {
                scale(scaleFactor, pivot = Offset.Zero) {
                    val viewLeft = (-panOffsetX / scaleFactor) - (200f / scaleFactor)
                    val viewTop = (-panOffsetY / scaleFactor) - (200f / scaleFactor)
                    val viewRight = ((size.width - panOffsetX) / scaleFactor) + (200f / scaleFactor)
                    val viewBottom = ((size.height - panOffsetY) / scaleFactor) + (200f / scaleFactor)

                    // تطبیق هوشمند چگالی شبکه برای حفظ نرمی ۶۰fps در هر سطح زوم و مختصات نامحدود
                    val majorStep = when {
                        scaleFactor < 0.25f -> 500f
                        scaleFactor < 0.55f -> 200f
                        else -> 100f
                    }
                    val dotStep = when {
                        scaleFactor < 0.55f -> 0f
                        scaleFactor < 0.85f -> 40f
                        else -> 20f
                    }

                    val majorLineCol = if (isDarkTheme) Color(0x14FFFFFF) else Color(0x140F172A)
                    val dotCol = if (isDarkTheme) Color(0x2894A3B8) else Color(0x3864748B)
                    val originAxisCol = if (isDarkTheme) Color(0x383B82F6) else Color(0x382563EB)

                    val startMajorX = floor(viewLeft / majorStep) * majorStep
                    val startMajorY = floor(viewTop / majorStep) * majorStep
                    var gx = startMajorX
                    while (gx <= viewRight) {
                        drawLine(
                            color = majorLineCol,
                            start = Offset(gx, viewTop),
                            end = Offset(gx, viewBottom),
                            strokeWidth = 1f / scaleFactor.coerceAtLeast(0.4f)
                        )
                        gx += majorStep
                    }
                    var gy = startMajorY
                    while (gy <= viewBottom) {
                        drawLine(
                            color = majorLineCol,
                            start = Offset(viewLeft, gy),
                            end = Offset(viewRight, gy),
                            strokeWidth = 1f / scaleFactor.coerceAtLeast(0.4f)
                        )
                        gy += majorStep
                    }

                    if (dotStep > 0f) {
                        var dx = floor(viewLeft / dotStep) * dotStep
                        while (dx <= viewRight) {
                            var dy = floor(viewTop / dotStep) * dotStep
                            while (dy <= viewBottom) {
                                drawCircle(dotCol, radius = 1.25f, center = Offset(dx, dy))
                                dy += dotStep
                            }
                            dx += dotStep
                        }
                    }

                    if (0f in viewLeft..viewRight) {
                        drawLine(originAxisCol, Offset(0f, viewTop), Offset(0f, viewBottom), strokeWidth = 1.5f)
                    }
                    if (0f in viewTop..viewBottom) {
                        drawLine(originAxisCol, Offset(viewLeft, 0f), Offset(viewRight, 0f), strokeWidth = 1.5f)
                    }

                    // مسیرهای سیم‌کشی ارتوگونال تمیز
                    val roundedCornerEffect = PathEffect.cornerPathEffect(14f)
                    val flowPathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 16f), flowPhase)

                    for (wire in wires) {
                        val fromComp = components.find { it.id == wire.fromComponentId }
                        val toComp = components.find { it.id == wire.toComponentId }
                        if (fromComp != null && toComp != null) {
                            val fromTerm = fromComp.getTerminals().find { it.id == wire.fromTerminalId }
                            val toTerm = toComp.getTerminals().find { it.id == wire.toTerminalId }
                            if (fromTerm != null && toTerm != null) {
                                val start = Offset(fromComp.x + fromTerm.relX, fromComp.y + fromTerm.relY)
                                val end = Offset(toComp.x + toTerm.relX, toComp.y + toTerm.relY)
                                val isLive = isSimulationRunning && wire.isEnergized
                                val wireColor = if (isLive) liveWireColor else idleWireColor

                                val midX = (start.x + end.x) / 2f
                                val midY = (start.y + end.y) / 2f

                                val path = Path().apply {
                                    moveTo(start.x, start.y)
                                    if (abs(start.x - end.x) < 12f) {
                                        lineTo(end.x, end.y)
                                    } else if (abs(start.y - end.y) > abs(start.x - end.x) * 1.4f) {
                                        lineTo(start.x, midY)
                                        lineTo(end.x, midY)
                                        lineTo(end.x, end.y)
                                    } else {
                                        lineTo(midX, start.y)
                                        lineTo(midX, end.y)
                                        lineTo(end.x, end.y)
                                    }
                                }

                                drawPath(
                                    path = path,
                                    color = wireCasingColor,
                                    style = Stroke(
                                        width = 6f,
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round,
                                        pathEffect = roundedCornerEffect
                                    )
                                )

                                if (isLive) {
                                    drawPath(
                                        path = path,
                                        color = liveWireColor.copy(alpha = 0.24f),
                                        style = Stroke(
                                            width = 10f,
                                            cap = StrokeCap.Round,
                                            join = StrokeJoin.Round,
                                            pathEffect = roundedCornerEffect
                                        )
                                    )
                                }

                                drawPath(
                                    path = path,
                                    color = wireColor,
                                    style = Stroke(
                                        width = if (isLive) 3.4f else 2.6f,
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round,
                                        pathEffect = roundedCornerEffect
                                    )
                                )

                                if (isLive) {
                                    drawPath(
                                        path = path,
                                        color = Color.White.copy(alpha = 0.85f),
                                        style = Stroke(
                                            width = 2.2f,
                                            cap = StrokeCap.Round,
                                            pathEffect = PathEffect.chainPathEffect(flowPathEffect, roundedCornerEffect)
                                        )
                                    )
                                }

                                val startCount = terminalConnectionCounts["${fromComp.id}:${fromTerm.id}"] ?: 1
                                val endCount = terminalConnectionCounts["${toComp.id}:${toTerm.id}"] ?: 1
                                drawCircle(
                                    color = wireColor,
                                    radius = if (startCount > 1) 6.0f else 4.0f,
                                    center = start
                                )
                                drawCircle(
                                    color = wireColor,
                                    radius = if (endCount > 1) 6.0f else 4.0f,
                                    center = end
                                )
                            }
                        }
                    }

                    // حلقه‌های راهنما روی ترمینال‌های مقصد هنگام سیم‌بندی
                    val activePending = pendingTerminal
                    if (activePending != null && !isSimulationRunning && !isPanMode) {
                        for (comp in components) {
                            if (comp.id == activePending.componentId) continue
                            for (term in comp.getTerminals()) {
                                val tx = comp.x + term.relX
                                val ty = comp.y + term.relY
                                drawCircle(
                                    color = Color(0x283B82F6),
                                    radius = 13f,
                                    center = Offset(tx, ty)
                                )
                                drawCircle(
                                    color = Color(0xAA3B82F6),
                                    radius = 9.5f,
                                    center = Offset(tx, ty),
                                    style = Stroke(width = 1.6f)
                                )
                            }
                        }
                    }

                    for (comp in components) {
                        val activeTermId = if (pendingTerminal?.componentId == comp.id) pendingTerminal?.terminal?.id else null
                        CircuitComponentDrawer.drawComponent(
                            scope = this,
                            comp = comp,
                            isSelected = comp.id == selectedComponentId,
                            activeTerminalId = activeTermId,
                            isSimulationRunning = isSimulationRunning,
                            isDarkTheme = isDarkTheme,
                            pulsePhase = pulsePhase
                        )
                    }
                }
            }
        }

        // کپسول زوم، حالت حرکت و تراز در گوشه بالا-انتها (با لمس برای فیت کردن)
        Surface(
            onClick = onResetView,
            shape = RoundedCornerShape(99.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
            border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .semantics { contentDescription = "نمایش زوم و تنظیم مجدد کادر دید" }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "${PersianUtils.toPersianDigits((scaleFactor * 100).roundToInt())}٪",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Box(
                    modifier = Modifier
                        .size(3.5.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant, CircleShape)
                )
                if (isPanMode) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.PanTool,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "جابجایی",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.GridOn,
                            contentDescription = null,
                            tint = if (isSnapToGridEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = if (isSnapToGridEnabled) "تراز" else "آزاد",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // بنر راهنمای فعال هنگام سیم‌بندی
        AnimatedVisibility(
            visible = pendingTerminal != null && !isSimulationRunning && !isPanMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp)
        ) {
            val pendingLabel = components.find { it.id == pendingTerminal?.componentId }?.label ?: ""
            val termName = pendingTerminal?.terminal?.name ?: ""
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                border = BorderStroke(1.2.dp, Color(0xFFFBBF24)),
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Cable,
                        contentDescription = null,
                        tint = Color(0xFFFBBF24),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "سیم‌بندی از $pendingLabel ($termName) — پایه مقصد را لمس کنید",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { pendingTerminal = null }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "لغو سیم‌بندی",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        // راهنمای بوم خالی
        if (components.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 22.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.TouchApp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.size(12.dp))
                    Text(
                        text = "بوم طراحی آماده است",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(
                        text = "برای افزودن تجهیز دکمه «قطعه +» را بزنید یا بوم را آزادانه حرکت دهید",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
