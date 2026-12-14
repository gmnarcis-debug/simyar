package com.example.canvas

import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import com.example.model.CircuitComponent
import com.example.model.ComponentType
import com.example.model.MotorDirection

/**
 * موتور رسم استاندارد IEC 60617 برای تمامی قطعات مدار فرمان و قدرت صنعتی
 * دارای حالت رسم کامل روی بوم و رسم مینیاتوری برای کتابخانه و داک قطعات
 */
object CircuitComponentDrawer {

    fun drawComponent(
        scope: DrawScope,
        comp: CircuitComponent,
        isSelected: Boolean = false,
        activeTerminalId: String? = null,
        isSimulationRunning: Boolean = false,
        isDarkTheme: Boolean = true,
        pulsePhase: Float = 0f
    ) {
        with(scope) {
            val ox = comp.x
            val oy = comp.y

            val baseStrokeColor = when {
                comp.isEnergized && isSimulationRunning -> Color(0xFF10B981)
                isSelected -> if (isDarkTheme) Color(0xFF60A5FA) else Color(0xFF2563EB)
                isDarkTheme -> Color(0xFFE2E8F0)
                else -> Color(0xFF1E293B)
            }
            val secondaryStrokeColor = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
            val activeGreen = Color(0xFF10B981)
            val errorRed = Color(0xFFEF4444)
            val warningAmber = Color(0xFFF59E0B)
            val cyanAccent = if (isDarkTheme) Color(0xFF60A5FA) else Color(0xFF2563EB)

            val normalStroke = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val boldStroke = Stroke(width = 4.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val thinStroke = Stroke(width = 2.0f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val dashedStroke = Stroke(
                width = 2.0f,
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f), 0f)
            )

            val boxWidth = if (comp.type == ComponentType.MOTOR_3PHASE) 108f else 100f
            val boxHeight = if (comp.type == ComponentType.MOTOR_3PHASE) 88f else 80f

            // تنها در حالت انتخاب یا برق‌دار بودن، هاله ظریف پشت قطعه رسم شود تا شماتیک مثل نقشه مهندسی واقعی تمیز بماند
            if (isSelected || (comp.isEnergized && isSimulationRunning)) {
                val glowFill = when {
                    comp.isEnergized && isSimulationRunning ->
                        if (isDarkTheme) Color(0x1810B981) else Color(0x14059669)
                    else ->
                        if (isDarkTheme) Color(0x1E3B82F6) else Color(0x142563EB)
                }
                drawRoundRect(
                    color = glowFill,
                    topLeft = Offset(ox - 6f, oy - 6f),
                    size = Size(boxWidth + 12f, boxHeight + 12f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
            }

            // کادر انتخاب گوشه‌دار CAD هنگام انتخاب قطعه
            if (isSelected) {
                val left = ox - 10f
                val top = oy - 10f
                val right = ox + boxWidth + 10f
                val bottom = oy + boxHeight + 10f
                val cornerLen = 14f

                drawRoundRect(
                    color = cyanAccent.copy(alpha = 0.25f),
                    topLeft = Offset(left, top),
                    size = Size(right - left, bottom - top),
                    cornerRadius = CornerRadius(14f, 14f),
                    style = Stroke(width = 1.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f))
                )

                // گوشه بالا-چپ
                drawLine(cyanAccent, Offset(left, top + cornerLen), Offset(left, top), strokeWidth = 3f, cap = StrokeCap.Round)
                drawLine(cyanAccent, Offset(left, top), Offset(left + cornerLen, top), strokeWidth = 3f, cap = StrokeCap.Round)
                // گوشه بالا-راست
                drawLine(cyanAccent, Offset(right - cornerLen, top), Offset(right, top), strokeWidth = 3f, cap = StrokeCap.Round)
                drawLine(cyanAccent, Offset(right, top), Offset(right, top + cornerLen), strokeWidth = 3f, cap = StrokeCap.Round)
                // گوشه پایین-چپ
                drawLine(cyanAccent, Offset(left, bottom - cornerLen), Offset(left, bottom), strokeWidth = 3f, cap = StrokeCap.Round)
                drawLine(cyanAccent, Offset(left, bottom), Offset(left + cornerLen, bottom), strokeWidth = 3f, cap = StrokeCap.Round)
                // گوشه پایین-راست
                drawLine(cyanAccent, Offset(right - cornerLen, bottom), Offset(right, bottom), strokeWidth = 3f, cap = StrokeCap.Round)
                drawLine(cyanAccent, Offset(right, bottom - cornerLen), Offset(right, bottom), strokeWidth = 3f, cap = StrokeCap.Round)
            }

            // نشانگر قفل بودن قطعه
            if (comp.isLocked) {
                drawCircle(
                    color = warningAmber,
                    radius = 5.5f,
                    center = Offset(ox + boxWidth - 2f, oy + 2f)
                )
                drawCircle(
                    color = Color(0xFF0B0E14),
                    radius = 2.2f,
                    center = Offset(ox + boxWidth - 2f, oy + 2f)
                )
            }

            // برچسب تمیز و خوانای نام قطعه (KM1, SB1, QF1)
            val shortLabel = comp.label.take(18)
            drawIntoCanvas { canvas ->
                val textPaint = Paint().apply {
                    color = if (isSelected) {
                        android.graphics.Color.parseColor(if (isDarkTheme) "#60A5FA" else "#2563EB")
                    } else if (comp.isEnergized && isSimulationRunning) {
                        android.graphics.Color.parseColor("#10B981")
                    } else if (isDarkTheme) {
                        android.graphics.Color.parseColor("#CBD5E1")
                    } else {
                        android.graphics.Color.parseColor("#1E293B")
                    }
                    textSize = 15.5f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    isAntiAlias = true
                }
                val textWidth = textPaint.measureText(shortLabel)
                val pillLeft = ox + (boxWidth / 2f) - (textWidth / 2f) - 9f
                val pillTop = oy - 29f
                val pillRight = pillLeft + textWidth + 18f
                val pillBottom = oy - 8f

                if (isSelected) {
                    val bgPaint = Paint().apply {
                        color = android.graphics.Color.parseColor(if (isDarkTheme) "#E6172554" else "#F0DBEAFE")
                        style = Paint.Style.FILL
                        isAntiAlias = true
                    }
                    val borderPaint = Paint().apply {
                        color = android.graphics.Color.parseColor(if (isDarkTheme) "#60A5FA" else "#2563EB")
                        style = Paint.Style.STROKE
                        strokeWidth = 1.4f
                        isAntiAlias = true
                    }
                    val rect = RectF(pillLeft, pillTop, pillRight, pillBottom)
                    canvas.nativeCanvas.drawRoundRect(rect, 7f, 7f, bgPaint)
                    canvas.nativeCanvas.drawRoundRect(rect, 7f, 7f, borderPaint)
                }
                canvas.nativeCanvas.drawText(shortLabel, pillLeft + 9f, pillBottom - 5f, textPaint)

                // نمایش تگ بوبین یا تگ PLC زیر قطعه در صورت تنظیم
                val subTag = buildString {
                    if (comp.tagBinding.isNotBlank()) append("[${comp.tagBinding}]")
                    if (comp.plcTagBinding.isNotBlank()) {
                        if (isNotEmpty()) append(" ")
                        append(comp.plcTagBinding)
                    }
                }
                if (subTag.isNotBlank()) {
                    val subPaint = Paint().apply {
                        color = android.graphics.Color.parseColor(
                            if (comp.plcTagBinding.isNotBlank()) "#10B981" else "#60A5FA"
                        )
                        textSize = 13f
                        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                        isAntiAlias = true
                    }
                    val subW = subPaint.measureText(subTag)
                    canvas.nativeCanvas.drawText(
                        subTag,
                        ox + (boxWidth / 2f) - (subW / 2f),
                        oy + boxHeight + 20f,
                        subPaint
                    )
                }
            }

            // رسم سمبل استاندارد IEC قطعه با در نظر گرفتن زاویه دوران
            rotate(degrees = comp.rotation, pivot = Offset(ox + 50f, oy + 40f)) {
                drawSymbolGeometry(
                    type = comp.type,
                    ox = ox,
                    oy = oy,
                    isClosedOrPressed = comp.isClosedOrPressed,
                    isEnergized = comp.isEnergized,
                    isSimulationRunning = isSimulationRunning,
                    isDarkTheme = isDarkTheme,
                    delaySeconds = comp.delaySeconds,
                    currentTimerProgress = comp.currentTimerProgress,
                    motorRotationDirection = comp.motorRotationDirection,
                    baseStrokeColor = baseStrokeColor,
                    secondaryStrokeColor = secondaryStrokeColor,
                    activeGreen = activeGreen,
                    errorRed = errorRed,
                    warningAmber = warningAmber,
                    cyanAccent = cyanAccent,
                    normalStroke = normalStroke,
                    boldStroke = boldStroke,
                    thinStroke = thinStroke,
                    dashedStroke = dashedStroke,
                    pulsePhase = pulsePhase
                )
            }

            // رسم پایه‌ها و ترمینال‌های اتصال ظریف مهندسی
            for (term in comp.getTerminals()) {
                val tx = comp.x + term.relX
                val ty = comp.y + term.relY
                val isActive = activeTerminalId == term.id

                val pinColor = when {
                    isActive -> Color(0xFFFBBF24)
                    term.isSource -> errorRed
                    term.voltageType == com.example.model.VoltageType.NEUTRAL -> Color(0xFF60A5FA)
                    term.voltageType == com.example.model.VoltageType.GROUND -> activeGreen
                    else -> warningAmber
                }

                if (isActive) {
                    drawCircle(
                        color = Color(0x44FBBF24),
                        radius = 16f,
                        center = Offset(tx, ty)
                    )
                    drawCircle(
                        color = Color(0xFFFBBF24),
                        radius = 11.5f,
                        center = Offset(tx, ty),
                        style = Stroke(
                            width = 2.4f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f), pulsePhase)
                        )
                    )
                }

                drawCircle(
                    color = if (isDarkTheme) Color(0xFF0B0E14) else Color.White,
                    radius = 6.0f,
                    center = Offset(tx, ty)
                )
                drawCircle(
                    color = pinColor,
                    radius = 5.4f,
                    center = Offset(tx, ty),
                    style = Stroke(width = 2.2f)
                )
                drawCircle(
                    color = if (isActive) Color(0xFFFBBF24) else pinColor,
                    radius = 2.2f,
                    center = Offset(tx, ty)
                )

                // شماره استاندارد پایه (13, 14, A1, A2, ...)
                drawIntoCanvas { canvas ->
                    val termTextPaint = Paint().apply {
                        color = if (isActive) {
                            android.graphics.Color.parseColor("#FBBF24")
                        } else if (isDarkTheme) {
                            android.graphics.Color.parseColor("#94A3B8")
                        } else {
                            android.graphics.Color.parseColor("#475569")
                        }
                        textSize = 12.5f
                        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                        isAntiAlias = true
                    }
                    val labelW = termTextPaint.measureText(term.name)
                    val labelOffsetX = when {
                        term.relX < 30f -> -labelW - 10f
                        term.relX > 65f -> 10f
                        else -> -labelW / 2f
                    }
                    val labelOffsetY = when {
                        term.relY < 30f -> -8f
                        term.relY > 60f -> 18f
                        else -> 4f
                    }
                    canvas.nativeCanvas.drawText(
                        term.name,
                        tx + labelOffsetX,
                        ty + labelOffsetY,
                        termTextPaint
                    )
                }
            }
        }
    }

    /**
     * رسم نسخه مینیاتوری سمبل IEC برای کارت‌های داک پایین، کتابخانه و دانشنامه
     */
    fun drawMiniSymbol(
        scope: DrawScope,
        type: ComponentType,
        accentColor: Color,
        isDarkTheme: Boolean = true
    ) {
        with(scope) {
            val scaleX = size.width / 100f
            val scaleY = size.height / 80f
            val s = kotlin.math.min(scaleX, scaleY) * 0.86f
            val dx = (size.width - 100f * s) / 2f
            val dy = (size.height - 80f * s) / 2f

            val strokeCol = if (isDarkTheme) Color(0xFFE2E8F0) else Color(0xFF1E293B)
            val secCol = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)

            withTransform({
                translate(left = dx, top = dy)
                scale(scaleX = s, scaleY = s, pivot = Offset.Zero)
            }) {
                drawSymbolGeometry(
                    type = type,
                    ox = 0f,
                    oy = 0f,
                    isClosedOrPressed = false,
                    isEnergized = false,
                    isSimulationRunning = false,
                    isDarkTheme = isDarkTheme,
                    delaySeconds = 3f,
                    currentTimerProgress = 0f,
                    motorRotationDirection = MotorDirection.STOPPED,
                    baseStrokeColor = strokeCol,
                    secondaryStrokeColor = secCol,
                    activeGreen = Color(0xFF00E676),
                    errorRed = Color(0xFFFF3D57),
                    warningAmber = Color(0xFFFFB300),
                    cyanAccent = accentColor,
                    normalStroke = Stroke(width = 4.2f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    boldStroke = Stroke(width = 5.0f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    thinStroke = Stroke(width = 2.8f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    dashedStroke = Stroke(
                        width = 2.4f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f), 0f)
                    ),
                    pulsePhase = 0f
                )
            }
        }
    }

    private fun DrawScope.drawSymbolGeometry(
        type: ComponentType,
        ox: Float,
        oy: Float,
        isClosedOrPressed: Boolean,
        isEnergized: Boolean,
        isSimulationRunning: Boolean,
        isDarkTheme: Boolean,
        delaySeconds: Float,
        currentTimerProgress: Float,
        motorRotationDirection: MotorDirection,
        baseStrokeColor: Color,
        secondaryStrokeColor: Color,
        activeGreen: Color,
        errorRed: Color,
        warningAmber: Color,
        cyanAccent: Color,
        normalStroke: Stroke,
        boldStroke: Stroke,
        thinStroke: Stroke,
        dashedStroke: Stroke,
        pulsePhase: Float
    ) {
        when (type) {
            ComponentType.AC_PHASE -> {
                val col = Color(0xFFFF4D6D)
                drawCircle(col.copy(alpha = 0.2f), radius = 21f, center = Offset(ox + 40f, oy + 32f))
                drawCircle(col, radius = 19f, center = Offset(ox + 40f, oy + 32f), style = boldStroke)
                drawLine(col, Offset(ox + 40f, oy + 51f), Offset(ox + 40f, oy + 60f), strokeWidth = 3.5f, cap = StrokeCap.Round)
                val wave = Path().apply {
                    moveTo(ox + 30f, oy + 36f)
                    cubicTo(ox + 35f, oy + 26f, ox + 40f, oy + 44f, ox + 45f, oy + 34f)
                    cubicTo(ox + 47f, oy + 30f, ox + 49f, oy + 32f, ox + 51f, oy + 34f)
                }
                drawPath(wave, col, style = thinStroke)
                drawSymbolText("L~", ox + 40f, oy + 27f, 13f, android.graphics.Color.parseColor("#FF4D6D"))
            }

            ComponentType.AC_NEUTRAL -> {
                val col = Color(0xFF0EA5E9)
                drawCircle(col.copy(alpha = 0.2f), radius = 21f, center = Offset(ox + 40f, oy + 32f))
                drawCircle(col, radius = 19f, center = Offset(ox + 40f, oy + 32f), style = boldStroke)
                drawLine(col, Offset(ox + 40f, oy + 51f), Offset(ox + 40f, oy + 60f), strokeWidth = 3.5f, cap = StrokeCap.Round)
                drawSymbolText("N", ox + 40f, oy + 37f, 17f, android.graphics.Color.parseColor("#38BDF8"))
            }

            ComponentType.DC_PLUS -> {
                val col = Color(0xFFFF3D57)
                drawRoundRect(
                    color = col.copy(alpha = 0.22f),
                    topLeft = Offset(ox + 22f, oy + 14f),
                    size = Size(36f, 36f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawRoundRect(
                    color = col,
                    topLeft = Offset(ox + 22f, oy + 14f),
                    size = Size(36f, 36f),
                    cornerRadius = CornerRadius(8f, 8f),
                    style = boldStroke
                )
                drawLine(col, Offset(ox + 32f, oy + 32f), Offset(ox + 48f, oy + 32f), strokeWidth = 3.5f, cap = StrokeCap.Round)
                drawLine(col, Offset(ox + 40f, oy + 24f), Offset(ox + 40f, oy + 40f), strokeWidth = 3.5f, cap = StrokeCap.Round)
                drawLine(col, Offset(ox + 40f, oy + 50f), Offset(ox + 40f, oy + 60f), strokeWidth = 3.5f, cap = StrokeCap.Round)
            }

            ComponentType.DC_MINUS -> {
                val col = Color(0xFF64748B)
                drawRoundRect(
                    color = col.copy(alpha = 0.22f),
                    topLeft = Offset(ox + 22f, oy + 14f),
                    size = Size(36f, 36f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawRoundRect(
                    color = Color(0xFF94A3B8),
                    topLeft = Offset(ox + 22f, oy + 14f),
                    size = Size(36f, 36f),
                    cornerRadius = CornerRadius(8f, 8f),
                    style = boldStroke
                )
                drawLine(baseStrokeColor, Offset(ox + 32f, oy + 32f), Offset(ox + 48f, oy + 32f), strokeWidth = 3.5f, cap = StrokeCap.Round)
                drawLine(Color(0xFF94A3B8), Offset(ox + 40f, oy + 50f), Offset(ox + 40f, oy + 60f), strokeWidth = 3.5f, cap = StrokeCap.Round)
            }

            ComponentType.EARTH -> {
                val col = activeGreen
                drawLine(col, Offset(ox + 40f, oy + 60f), Offset(ox + 40f, oy + 42f), strokeWidth = 3.5f, cap = StrokeCap.Round)
                drawLine(col, Offset(ox + 22f, oy + 42f), Offset(ox + 58f, oy + 42f), strokeWidth = 3.8f, cap = StrokeCap.Round)
                drawLine(col, Offset(ox + 28f, oy + 34f), Offset(ox + 52f, oy + 34f), strokeWidth = 3.2f, cap = StrokeCap.Round)
                drawLine(col, Offset(ox + 34f, oy + 26f), Offset(ox + 46f, oy + 26f), strokeWidth = 2.8f, cap = StrokeCap.Round)
            }

            ComponentType.PUSH_BUTTON_NO,
            ComponentType.CONTACTOR_NO_AUX,
            ComponentType.TIMER_NO_CONTACT -> {
                drawLine(baseStrokeColor, Offset(ox + 20f, oy + 40f), Offset(ox + 36f, oy + 40f), strokeWidth = 3.4f, cap = StrokeCap.Round)
                drawLine(baseStrokeColor, Offset(ox + 64f, oy + 40f), Offset(ox + 80f, oy + 40f), strokeWidth = 3.4f, cap = StrokeCap.Round)
                drawCircle(baseStrokeColor, radius = 3.8f, center = Offset(ox + 36f, oy + 40f), style = thinStroke)
                drawCircle(baseStrokeColor, radius = 3.8f, center = Offset(ox + 64f, oy + 40f), style = thinStroke)

                val isClosed = isClosedOrPressed
                val bladeColor = if (isClosed) activeGreen else baseStrokeColor
                if (isClosed) {
                    drawLine(bladeColor, Offset(ox + 36f, oy + 40f), Offset(ox + 64f, oy + 40f), strokeWidth = 4.2f, cap = StrokeCap.Round)
                } else {
                    drawLine(bladeColor, Offset(ox + 36f, oy + 40f), Offset(ox + 62f, oy + 22f), strokeWidth = 4f, cap = StrokeCap.Round)
                }

                if (type == ComponentType.PUSH_BUTTON_NO) {
                    val bladeMidY = if (isClosed) 40f else 31f
                    drawLine(secondaryStrokeColor, Offset(ox + 50f, oy + bladeMidY), Offset(ox + 50f, oy + 12f), strokeWidth = 2.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 3f), 0f))
                    drawLine(activeGreen, Offset(ox + 38f, oy + 12f), Offset(ox + 62f, oy + 12f), strokeWidth = 4f, cap = StrokeCap.Round)
                    drawLine(activeGreen, Offset(ox + 38f, oy + 12f), Offset(ox + 38f, oy + 17f), strokeWidth = 3f, cap = StrokeCap.Round)
                    drawLine(activeGreen, Offset(ox + 62f, oy + 12f), Offset(ox + 62f, oy + 17f), strokeWidth = 3f, cap = StrokeCap.Round)
                } else if (type == ComponentType.TIMER_NO_CONTACT) {
                    val bladeMidY = if (isClosed) 40f else 31f
                    drawLine(warningAmber, Offset(ox + 50f, oy + bladeMidY), Offset(ox + 50f, oy + 18f), strokeWidth = 2.2f)
                    drawArc(
                        color = warningAmber,
                        startAngle = 190f,
                        sweepAngle = 160f,
                        useCenter = false,
                        topLeft = Offset(ox + 39f, oy + 10f),
                        size = Size(22f, 14f),
                        style = thinStroke
                    )
                }
            }

            ComponentType.PUSH_BUTTON_NC,
            ComponentType.CONTACTOR_NC_AUX,
            ComponentType.TIMER_NC_CONTACT -> {
                drawLine(baseStrokeColor, Offset(ox + 20f, oy + 40f), Offset(ox + 36f, oy + 40f), strokeWidth = 3.4f, cap = StrokeCap.Round)
                drawLine(baseStrokeColor, Offset(ox + 64f, oy + 40f), Offset(ox + 80f, oy + 40f), strokeWidth = 3.4f, cap = StrokeCap.Round)
                drawCircle(baseStrokeColor, radius = 3.8f, center = Offset(ox + 36f, oy + 40f), style = thinStroke)
                drawCircle(baseStrokeColor, radius = 3.8f, center = Offset(ox + 64f, oy + 40f), style = thinStroke)
                drawLine(baseStrokeColor, Offset(ox + 64f, oy + 40f), Offset(ox + 64f, oy + 26f), strokeWidth = 3f, cap = StrokeCap.Round)

                val contactClosed = !isClosedOrPressed
                val bladeColor = if (contactClosed) activeGreen else errorRed
                if (contactClosed) {
                    drawLine(bladeColor, Offset(ox + 36f, oy + 40f), Offset(ox + 67f, oy + 28f), strokeWidth = 4f, cap = StrokeCap.Round)
                } else {
                    drawLine(bladeColor, Offset(ox + 36f, oy + 40f), Offset(ox + 62f, oy + 18f), strokeWidth = 4f, cap = StrokeCap.Round)
                }

                if (type == ComponentType.PUSH_BUTTON_NC) {
                    val bladeMidY = if (contactClosed) 34f else 29f
                    drawLine(secondaryStrokeColor, Offset(ox + 50f, oy + bladeMidY), Offset(ox + 50f, oy + 10f), strokeWidth = 2.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 3f), 0f))
                    drawLine(errorRed, Offset(ox + 38f, oy + 10f), Offset(ox + 62f, oy + 10f), strokeWidth = 4f, cap = StrokeCap.Round)
                    drawLine(errorRed, Offset(ox + 38f, oy + 10f), Offset(ox + 38f, oy + 15f), strokeWidth = 3f, cap = StrokeCap.Round)
                    drawLine(errorRed, Offset(ox + 62f, oy + 10f), Offset(ox + 62f, oy + 15f), strokeWidth = 3f, cap = StrokeCap.Round)
                } else if (type == ComponentType.TIMER_NC_CONTACT) {
                    val bladeMidY = if (contactClosed) 34f else 29f
                    drawLine(warningAmber, Offset(ox + 50f, oy + bladeMidY), Offset(ox + 50f, oy + 16f), strokeWidth = 2.2f)
                    drawArc(
                        color = warningAmber,
                        startAngle = 10f,
                        sweepAngle = 160f,
                        useCenter = false,
                        topLeft = Offset(ox + 39f, oy + 8f),
                        size = Size(22f, 14f),
                        style = thinStroke
                    )
                }
            }

            ComponentType.EMERGENCY_STOP -> {
                drawLine(baseStrokeColor, Offset(ox + 20f, oy + 40f), Offset(ox + 36f, oy + 40f), strokeWidth = 3.4f, cap = StrokeCap.Round)
                drawLine(baseStrokeColor, Offset(ox + 64f, oy + 40f), Offset(ox + 80f, oy + 40f), strokeWidth = 3.4f, cap = StrokeCap.Round)
                drawLine(baseStrokeColor, Offset(ox + 64f, oy + 40f), Offset(ox + 64f, oy + 26f), strokeWidth = 3f, cap = StrokeCap.Round)

                val contactClosed = !isClosedOrPressed
                val bladeColor = if (contactClosed) activeGreen else errorRed
                if (contactClosed) {
                    drawLine(bladeColor, Offset(ox + 36f, oy + 40f), Offset(ox + 67f, oy + 28f), strokeWidth = 4f, cap = StrokeCap.Round)
                } else {
                    drawLine(bladeColor, Offset(ox + 36f, oy + 40f), Offset(ox + 62f, oy + 19f), strokeWidth = 4f, cap = StrokeCap.Round)
                }

                drawLine(secondaryStrokeColor, Offset(ox + 50f, oy + 32f), Offset(ox + 50f, oy + 15f), strokeWidth = 2.5f)
                drawArc(
                    color = errorRed,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(ox + 34f, oy + 5f),
                    size = Size(32f, 20f)
                )
                drawArc(
                    color = Color(0xFFFF8A80),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(ox + 34f, oy + 5f),
                    size = Size(32f, 20f),
                    style = Stroke(width = 1.6f)
                )
            }

            ComponentType.SELECTOR_SWITCH_2POS -> {
                drawLine(baseStrokeColor, Offset(ox + 20f, oy + 40f), Offset(ox + 36f, oy + 40f), strokeWidth = 3.4f, cap = StrokeCap.Round)
                drawLine(baseStrokeColor, Offset(ox + 64f, oy + 40f), Offset(ox + 80f, oy + 40f), strokeWidth = 3.4f, cap = StrokeCap.Round)
                drawCircle(baseStrokeColor, radius = 3.8f, center = Offset(ox + 36f, oy + 40f), style = thinStroke)
                drawCircle(baseStrokeColor, radius = 3.8f, center = Offset(ox + 64f, oy + 40f), style = thinStroke)

                val col = if (isClosedOrPressed) activeGreen else baseStrokeColor
                if (isClosedOrPressed) {
                    drawLine(col, Offset(ox + 36f, oy + 40f), Offset(ox + 64f, oy + 40f), strokeWidth = 4.2f, cap = StrokeCap.Round)
                } else {
                    drawLine(col, Offset(ox + 36f, oy + 40f), Offset(ox + 62f, oy + 22f), strokeWidth = 4f, cap = StrokeCap.Round)
                }

                drawLine(secondaryStrokeColor, Offset(ox + 50f, oy + 32f), Offset(ox + 50f, oy + 17f), strokeWidth = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 3f), 0f))
                drawCircle(cyanAccent.copy(alpha = 0.2f), radius = 9f, center = Offset(ox + 50f, oy + 12f))
                drawCircle(cyanAccent, radius = 9f, center = Offset(ox + 50f, oy + 12f), style = thinStroke)
                val knobEnd = if (isClosedOrPressed) Offset(ox + 57f, oy + 7f) else Offset(ox + 43f, oy + 7f)
                drawLine(cyanAccent, Offset(ox + 50f, oy + 12f), knobEnd, strokeWidth = 3f, cap = StrokeCap.Round)
            }

            ComponentType.LIMIT_SWITCH_NO,
            ComponentType.LIMIT_SWITCH_NC -> {
                val isNo = type == ComponentType.LIMIT_SWITCH_NO
                val isClosed = if (isNo) isClosedOrPressed else !isClosedOrPressed
                val bladeColor = if (isClosed) activeGreen else if (isNo) baseStrokeColor else errorRed

                drawLine(baseStrokeColor, Offset(ox + 20f, oy + 40f), Offset(ox + 36f, oy + 40f), strokeWidth = 3.4f, cap = StrokeCap.Round)
                drawLine(baseStrokeColor, Offset(ox + 64f, oy + 40f), Offset(ox + 80f, oy + 40f), strokeWidth = 3.4f, cap = StrokeCap.Round)
                drawCircle(baseStrokeColor, radius = 3.8f, center = Offset(ox + 36f, oy + 40f), style = thinStroke)
                drawCircle(baseStrokeColor, radius = 3.8f, center = Offset(ox + 64f, oy + 40f), style = thinStroke)

                if (!isNo) {
                    drawLine(baseStrokeColor, Offset(ox + 64f, oy + 40f), Offset(ox + 64f, oy + 26f), strokeWidth = 3f, cap = StrokeCap.Round)
                }

                if (isClosed) {
                    if (isNo) {
                        drawLine(bladeColor, Offset(ox + 36f, oy + 40f), Offset(ox + 64f, oy + 40f), strokeWidth = 4.2f, cap = StrokeCap.Round)
                    } else {
                        drawLine(bladeColor, Offset(ox + 36f, oy + 40f), Offset(ox + 67f, oy + 28f), strokeWidth = 4f, cap = StrokeCap.Round)
                    }
                } else {
                    drawLine(bladeColor, Offset(ox + 36f, oy + 40f), Offset(ox + 62f, oy + 20f), strokeWidth = 4f, cap = StrokeCap.Round)
                }

                drawLine(warningAmber, Offset(ox + 50f, oy + 30f), Offset(ox + 38f, oy + 14f), strokeWidth = 2.5f, cap = StrokeCap.Round)
                drawCircle(warningAmber, radius = 5f, center = Offset(ox + 36f, oy + 12f), style = thinStroke)
            }

            ComponentType.PROXIMITY_SENSOR -> {
                val diamond = Path().apply {
                    moveTo(ox + 50f, oy + 14f)
                    lineTo(ox + 72f, oy + 40f)
                    lineTo(ox + 50f, oy + 66f)
                    lineTo(ox + 28f, oy + 40f)
                    close()
                }
                val sensorCol = if (isClosedOrPressed || isEnergized) activeGreen else cyanAccent
                drawPath(diamond, sensorCol.copy(alpha = 0.16f))
                drawPath(diamond, sensorCol, style = normalStroke)

                drawLine(errorRed, Offset(ox + 20f, oy + 25f), Offset(ox + 39f, oy + 25f), strokeWidth = 2.8f, cap = StrokeCap.Round)
                drawLine(Color(0xFF38BDF8), Offset(ox + 20f, oy + 55f), Offset(ox + 39f, oy + 55f), strokeWidth = 2.8f, cap = StrokeCap.Round)
                drawLine(sensorCol, Offset(ox + 72f, oy + 40f), Offset(ox + 80f, oy + 40f), strokeWidth = 3f, cap = StrokeCap.Round)

                drawRect(
                    color = sensorCol,
                    topLeft = Offset(ox + 44f, oy + 34f),
                    size = Size(12f, 12f),
                    style = thinStroke
                )
            }

            ComponentType.CIRCUIT_BREAKER_MCB -> {
                drawLine(baseStrokeColor, Offset(ox + 20f, oy + 40f), Offset(ox + 36f, oy + 40f), strokeWidth = 3.5f, cap = StrokeCap.Round)
                drawLine(baseStrokeColor, Offset(ox + 64f, oy + 40f), Offset(ox + 80f, oy + 40f), strokeWidth = 3.5f, cap = StrokeCap.Round)
                val mcbClosed = isClosedOrPressed
                val mcbColor = if (mcbClosed) activeGreen else errorRed
                val endY = if (mcbClosed) 40f else 19f
                drawLine(mcbColor, Offset(ox + 36f, oy + 40f), Offset(ox + 64f, oy + endY), strokeWidth = 4.2f, cap = StrokeCap.Round)
                drawLine(warningAmber, Offset(ox + 32f, oy + 36f), Offset(ox + 40f, oy + 44f), strokeWidth = 2.2f, cap = StrokeCap.Round)
                drawLine(warningAmber, Offset(ox + 40f, oy + 36f), Offset(ox + 32f, oy + 44f), strokeWidth = 2.2f, cap = StrokeCap.Round)
                drawLine(secondaryStrokeColor, Offset(ox + 50f, oy + (40f + endY) / 2f), Offset(ox + 50f, oy + 14f), strokeWidth = 1.8f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 3f), 0f))
                drawRect(
                    color = warningAmber,
                    topLeft = Offset(ox + 44f, oy + 8f),
                    size = Size(12f, 8f),
                    style = thinStroke
                )
            }

            ComponentType.FUSE -> {
                drawLine(baseStrokeColor, Offset(ox + 20f, oy + 40f), Offset(ox + 80f, oy + 40f), strokeWidth = 3f, cap = StrokeCap.Round)
                drawRoundRect(
                    color = if (isEnergized && isSimulationRunning) activeGreen.copy(alpha = 0.16f) else Color(0x1AFFFFFF),
                    topLeft = Offset(ox + 30f, oy + 29f),
                    size = Size(40f, 22f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawRoundRect(
                    color = baseStrokeColor,
                    topLeft = Offset(ox + 30f, oy + 29f),
                    size = Size(40f, 22f),
                    cornerRadius = CornerRadius(4f, 4f),
                    style = normalStroke
                )
            }

            ComponentType.BIMETAL_OVERLOAD -> {
                drawLine(baseStrokeColor, Offset(ox + 20f, oy + 40f), Offset(ox + 34f, oy + 40f), strokeWidth = 3.4f, cap = StrokeCap.Round)
                drawLine(baseStrokeColor, Offset(ox + 66f, oy + 40f), Offset(ox + 80f, oy + 40f), strokeWidth = 3.4f, cap = StrokeCap.Round)
                val isTripped = isClosedOrPressed
                val bimColor = if (!isTripped) activeGreen else errorRed
                val path = Path().apply {
                    moveTo(ox + 34f, oy + 40f)
                    lineTo(ox + 42f, oy + 40f)
                    lineTo(ox + 42f, oy + 28f)
                    lineTo(ox + 58f, oy + 28f)
                    lineTo(ox + 58f, oy + 40f)
                    lineTo(ox + 66f, oy + 40f)
                }
                drawPath(path, bimColor, style = boldStroke)
                if (isTripped) {
                    drawCircle(errorRed.copy(alpha = 0.35f), radius = 12f, center = Offset(ox + 50f, oy + 58f))
                    drawSymbolText("TRIP", ox + 50f, oy + 62f, 11f, android.graphics.Color.parseColor("#FF5252"))
                } else {
                    drawLine(warningAmber, Offset(ox + 36f, oy + 53f), Offset(ox + 64f, oy + 53f), strokeWidth = 2f, cap = StrokeCap.Round)
                }
            }

            ComponentType.CONTACTOR_COIL,
            ComponentType.TIMER_ON_DELAY_COIL,
            ComponentType.TIMER_OFF_DELAY_COIL -> {
                drawLine(baseStrokeColor, Offset(ox + 20f, oy + 40f), Offset(ox + 29f, oy + 40f), strokeWidth = 3.4f, cap = StrokeCap.Round)
                drawLine(baseStrokeColor, Offset(ox + 71f, oy + 40f), Offset(ox + 80f, oy + 40f), strokeWidth = 3.4f, cap = StrokeCap.Round)

                val coilBg = if (isEnergized) activeGreen.copy(alpha = 0.28f) else cyanAccent.copy(alpha = 0.08f)
                val coilBorder = if (isEnergized) activeGreen else baseStrokeColor

                if (isEnergized) {
                    drawRoundRect(
                        color = activeGreen.copy(alpha = 0.22f),
                        topLeft = Offset(ox + 25f, oy + 17f),
                        size = Size(50f, 46f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                }

                drawRoundRect(
                    color = coilBg,
                    topLeft = Offset(ox + 29f, oy + 21f),
                    size = Size(42f, 38f),
                    cornerRadius = CornerRadius(5f, 5f)
                )
                drawRoundRect(
                    color = coilBorder,
                    topLeft = Offset(ox + 29f, oy + 21f),
                    size = Size(42f, 38f),
                    cornerRadius = CornerRadius(5f, 5f),
                    style = normalStroke
                )

                when (type) {
                    ComponentType.CONTACTOR_COIL -> {
                        drawSymbolText(
                            "KM",
                            ox + 50f,
                            oy + 45f,
                            14f,
                            if (isEnergized) android.graphics.Color.parseColor("#00E676") else if (isDarkTheme) android.graphics.Color.parseColor("#94A3B8") else android.graphics.Color.parseColor("#334155")
                        )
                    }
                    ComponentType.TIMER_ON_DELAY_COIL -> {
                        drawLine(coilBorder, Offset(ox + 42f, oy + 21f), Offset(ox + 42f, oy + 59f), strokeWidth = 2.2f)
                        drawLine(coilBorder, Offset(ox + 29f, oy + 21f), Offset(ox + 42f, oy + 59f), strokeWidth = 2.0f)
                        drawLine(coilBorder, Offset(ox + 42f, oy + 21f), Offset(ox + 29f, oy + 59f), strokeWidth = 2.0f)
                        drawSymbolText("TON", ox + 57f, oy + 44f, 11f, android.graphics.Color.parseColor("#FFB300"))
                    }
                    ComponentType.TIMER_OFF_DELAY_COIL -> {
                        drawRect(color = coilBorder.copy(alpha = 0.85f), topLeft = Offset(ox + 29f, oy + 21f), size = Size(13f, 38f))
                        drawSymbolText("TOF", ox + 57f, oy + 44f, 11f, android.graphics.Color.parseColor("#FFB300"))
                    }
                    else -> {}
                }

                if ((type == ComponentType.TIMER_ON_DELAY_COIL || type == ComponentType.TIMER_OFF_DELAY_COIL) &&
                    isSimulationRunning && delaySeconds > 0f && currentTimerProgress > 0f
                ) {
                    val ratio = (currentTimerProgress / delaySeconds).coerceIn(0f, 1f)
                    drawRoundRect(
                        color = Color(0xFF0F172A),
                        topLeft = Offset(ox + 29f, oy + 63f),
                        size = Size(42f, 5f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                    drawRoundRect(
                        color = warningAmber,
                        topLeft = Offset(ox + 29f, oy + 63f),
                        size = Size(42f * ratio, 5f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                }
            }

            ComponentType.MAIN_POWER_CONTACTS_3P -> {
                val ys = listOf(20f, 40f, 60f)
                val closed = isClosedOrPressed || isEnergized
                val contactCol = if (closed) activeGreen else baseStrokeColor

                drawLine(
                    color = secondaryStrokeColor,
                    start = Offset(ox + 50f, oy + 14f),
                    end = Offset(ox + 50f, oy + 64f),
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 3f), 0f)
                )

                for (py in ys) {
                    drawLine(baseStrokeColor, Offset(ox + 20f, oy + py), Offset(ox + 36f, oy + py), strokeWidth = 3.2f, cap = StrokeCap.Round)
                    drawLine(baseStrokeColor, Offset(ox + 64f, oy + py), Offset(ox + 80f, oy + py), strokeWidth = 3.2f, cap = StrokeCap.Round)
                    drawCircle(baseStrokeColor, radius = 3.2f, center = Offset(ox + 36f, oy + py), style = thinStroke)
                    drawCircle(baseStrokeColor, radius = 3.2f, center = Offset(ox + 64f, oy + py), style = thinStroke)
                    if (closed) {
                        drawLine(contactCol, Offset(ox + 36f, oy + py), Offset(ox + 64f, oy + py), strokeWidth = 4f, cap = StrokeCap.Round)
                    } else {
                        drawLine(contactCol, Offset(ox + 36f, oy + py), Offset(ox + 61f, oy + py - 10f), strokeWidth = 3.6f, cap = StrokeCap.Round)
                    }
                }
            }

            ComponentType.PILOT_LAMP_GREEN,
            ComponentType.PILOT_LAMP_RED,
            ComponentType.PILOT_LAMP_YELLOW -> {
                val lampColor = when (type) {
                    ComponentType.PILOT_LAMP_GREEN -> Color(0xFF00E676)
                    ComponentType.PILOT_LAMP_RED -> Color(0xFFFF3D57)
                    else -> Color(0xFFFFEA00)
                }
                val center = Offset(ox + 50f, oy + 40f)
                drawLine(baseStrokeColor, Offset(ox + 20f, oy + 40f), Offset(ox + 30f, oy + 40f), strokeWidth = 3.2f, cap = StrokeCap.Round)
                drawLine(baseStrokeColor, Offset(ox + 70f, oy + 40f), Offset(ox + 80f, oy + 40f), strokeWidth = 3.2f, cap = StrokeCap.Round)

                if (isEnergized) {
                    drawCircle(lampColor.copy(alpha = 0.35f), radius = 32f, center = center)
                    drawCircle(lampColor.copy(alpha = 0.85f), radius = 19f, center = center)
                } else {
                    drawCircle(lampColor.copy(alpha = 0.14f), radius = 19f, center = center)
                }

                drawCircle(if (isEnergized) lampColor else baseStrokeColor, radius = 20f, center = center, style = normalStroke)
                val crossCol = if (isEnergized) Color(0xFF061426) else baseStrokeColor
                drawLine(crossCol, Offset(center.x - 13f, center.y - 13f), Offset(center.x + 13f, center.y + 13f), strokeWidth = 2.8f, cap = StrokeCap.Round)
                drawLine(crossCol, Offset(center.x + 13f, center.y - 13f), Offset(center.x - 13f, center.y + 13f), strokeWidth = 2.8f, cap = StrokeCap.Round)
            }

            ComponentType.ALARM_BUZZER -> {
                drawLine(baseStrokeColor, Offset(ox + 20f, oy + 40f), Offset(ox + 34f, oy + 40f), strokeWidth = 3.2f, cap = StrokeCap.Round)
                drawLine(baseStrokeColor, Offset(ox + 66f, oy + 40f), Offset(ox + 80f, oy + 40f), strokeWidth = 3.2f, cap = StrokeCap.Round)

                val col = if (isEnergized) warningAmber else baseStrokeColor
                drawArc(
                    color = col.copy(alpha = if (isEnergized) 0.35f else 0.12f),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(ox + 30f, oy + 22f),
                    size = Size(40f, 36f)
                )
                drawArc(
                    color = col,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(ox + 30f, oy + 22f),
                    size = Size(40f, 36f),
                    style = normalStroke
                )
                if (isEnergized) {
                    drawArc(warningAmber, startAngle = 210f, sweepAngle = 120f, useCenter = false, topLeft = Offset(ox + 24f, oy + 12f), size = Size(52f, 24f), style = thinStroke)
                }
            }

            ComponentType.MOTOR_3PHASE,
            ComponentType.MOTOR_1PHASE -> {
                val motorCenter = Offset(ox + 60f, oy + 45f)
                val motorColor = if (isEnergized) activeGreen else baseStrokeColor

                if (type == ComponentType.MOTOR_3PHASE) {
                    drawLine(baseStrokeColor, Offset(ox + 20f, oy + 25f), Offset(ox + 41f, oy + 25f), strokeWidth = 3f, cap = StrokeCap.Round)
                    drawLine(baseStrokeColor, Offset(ox + 20f, oy + 45f), Offset(ox + 34f, oy + 45f), strokeWidth = 3f, cap = StrokeCap.Round)
                    drawLine(baseStrokeColor, Offset(ox + 20f, oy + 65f), Offset(ox + 41f, oy + 65f), strokeWidth = 3f, cap = StrokeCap.Round)
                    drawLine(activeGreen.copy(alpha = 0.8f), Offset(ox + 50f, oy + 75f), Offset(ox + 55f, oy + 70f), strokeWidth = 2.6f, cap = StrokeCap.Round)
                } else {
                    drawLine(baseStrokeColor, Offset(ox + 20f, oy + 30f), Offset(ox + 38f, oy + 30f), strokeWidth = 3f, cap = StrokeCap.Round)
                    drawLine(baseStrokeColor, Offset(ox + 20f, oy + 60f), Offset(ox + 38f, oy + 60f), strokeWidth = 3f, cap = StrokeCap.Round)
                }

                if (isEnergized) {
                    drawCircle(activeGreen.copy(alpha = 0.24f), radius = 35f, center = motorCenter)
                }
                drawCircle(
                    color = if (isEnergized) activeGreen.copy(alpha = 0.14f) else Color(0x14FFFFFF),
                    radius = 26f,
                    center = motorCenter
                )
                drawCircle(motorColor, radius = 26f, center = motorCenter, style = boldStroke)

                val subText = if (type == ComponentType.MOTOR_3PHASE) "M 3~" else "M 1~"
                drawSymbolText(
                    subText,
                    motorCenter.x,
                    motorCenter.y + 6f,
                    15f,
                    if (isEnergized) android.graphics.Color.parseColor("#00E676") else if (isDarkTheme) android.graphics.Color.parseColor("#E2E8F0") else android.graphics.Color.parseColor("#0F172A")
                )

                if (isEnergized) {
                    val rotDir = motorRotationDirection
                    if (rotDir == MotorDirection.CLOCKWISE || rotDir == MotorDirection.COUNTER_CLOCKWISE) {
                        val arrowColor = if (rotDir == MotorDirection.CLOCKWISE) activeGreen else warningAmber
                        val sweep = if (rotDir == MotorDirection.CLOCKWISE) 240f else -240f
                        val startAngle = if (rotDir == MotorDirection.CLOCKWISE) -60f + (pulsePhase * 18f) else 240f - (pulsePhase * 18f)
                        drawArc(
                            color = arrowColor,
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = Offset(motorCenter.x - 19f, motorCenter.y - 19f),
                            size = Size(38f, 38f),
                            style = Stroke(width = 2.6f, cap = StrokeCap.Round)
                        )
                    }
                }
            }
        }
    }

    private fun DrawScope.drawSymbolText(
        text: String,
        centerX: Float,
        baselineY: Float,
        textSizePx: Float,
        colorInt: Int
    ) {
        drawIntoCanvas { canvas ->
            val p = Paint().apply {
                color = colorInt
                textSize = textSizePx
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                isAntiAlias = true
            }
            val w = p.measureText(text)
            canvas.nativeCanvas.drawText(text, centerX - w / 2f, baselineY, p)
        }
    }
}
