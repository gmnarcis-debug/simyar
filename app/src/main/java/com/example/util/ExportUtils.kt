package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.model.CircuitComponent
import com.example.model.ComponentType
import com.example.model.WireConnection
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs

object ExportUtils {

    private val INVALID_FILENAME_CHARS = Regex("[/\\\\:*?\"<>|\\s]+")

    fun sanitizeFileName(projectTitle: String): String {
        val cleaned = projectTitle
            .trim()
            .replace(INVALID_FILENAME_CHARS, "_")
            .trim('_')
            .take(60)
            .trim('_')
        return cleaned.ifBlank { "Circuit" }
    }

    /**
     * رندر دقیق نقشه مدار بر روی یک Bitmap سفید با نمادهای استاندارد IEC، جدول مشخصات و فهرست کامل تجهیزات
     */
    fun renderCircuitToBitmap(
        components: List<CircuitComponent>,
        wires: List<WireConnection>,
        projectTitle: String,
        designerName: String = "طراح مدار برق",
        width: Int = 1600,
        height: Int = 1100
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // پس‌زمینه سفید نقشه کشی
        canvas.drawColor(android.graphics.Color.WHITE)

        val borderPaint = Paint().apply {
            color = android.graphics.Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 3f
            isAntiAlias = true
        }

        val thinPaint = Paint().apply {
            color = android.graphics.Color.DKGRAY
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
            isAntiAlias = true
        }

        val textPaint = Paint().apply {
            color = android.graphics.Color.BLACK
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }

        val smallTextPaint = Paint().apply {
            color = android.graphics.Color.DKGRAY
            textSize = 14f
            typeface = Typeface.DEFAULT
            isAntiAlias = true
        }

        val panelBgPaint = Paint().apply {
            color = android.graphics.Color.parseColor("#F8FAFC")
            style = Paint.Style.FILL
        }

        // کادر پیرامونی نقشه مهندسی IEC
        val margin = 30f
        val innerMargin = margin + 10f
        canvas.drawRect(margin, margin, width - margin, height - margin, borderPaint)
        canvas.drawRect(innerMargin, innerMargin, width - innerMargin, height - innerMargin, thinPaint)

        // جدول مشخصات نقشه (Title Block) در گوشه پایین-راست
        val sidePanelWidth = 460f
        val titleBlockHeight = 165f
        val tbRight = width - innerMargin
        val tbLeft = tbRight - sidePanelWidth
        val tbBottom = height - innerMargin
        val tbTop = tbBottom - titleBlockHeight

        canvas.drawRect(tbLeft, tbTop, tbRight, tbBottom, panelBgPaint)
        canvas.drawRect(tbLeft, tbTop, tbRight, tbBottom, borderPaint)

        canvas.drawLine(tbLeft, tbTop + 45f, tbRight, tbTop + 45f, thinPaint)
        canvas.drawLine(tbLeft, tbTop + 85f, tbRight, tbTop + 85f, thinPaint)
        canvas.drawLine(tbLeft, tbTop + 125f, tbRight, tbTop + 125f, thinPaint)
        canvas.drawLine(tbLeft + 150f, tbTop + 45f, tbLeft + 150f, tbBottom, thinPaint)

        val dateStr = PersianUtils.getPersianDateString()
        val resolvedDesigner = designerName.ifBlank { "طراح مدار برق" }

        canvas.drawText("عنوان پروژه: $projectTitle", tbLeft + 14f, tbTop + 30f, textPaint)
        canvas.drawText("طراح مدار:", tbLeft + 14f, tbTop + 70f, smallTextPaint)
        canvas.drawText(resolvedDesigner, tbLeft + 160f, tbTop + 70f, textPaint)
        canvas.drawText("تاریخ ترسیم:", tbLeft + 14f, tbTop + 110f, smallTextPaint)
        canvas.drawText(dateStr, tbLeft + 160f, tbTop + 110f, textPaint)
        canvas.drawText("استاندارد نقشه:", tbLeft + 14f, tbTop + 150f, smallTextPaint)
        canvas.drawText("IEC 60947 | نرم‌افزار سیمیار (SimYar)", tbLeft + 160f, tbTop + 150f, smallTextPaint)

        // جدول کامل فهرست قطعات (Bill of Materials) در گوشه بالا-راست بدون برش تعداد
        val groupedComps = components.groupBy { it.type.persianName }.entries.toList()
        val bomLeft = tbLeft
        val bomTop = innerMargin
        val maxBomBottom = tbTop - 16f
        val bomHeaderHeight = 56f
        val availRowsHeight = (maxBomBottom - bomTop - bomHeaderHeight - 16f).coerceAtLeast(100f)
        val rowCount = groupedComps.size.coerceAtLeast(1)
        val rowHeight = (availRowsHeight / rowCount).coerceIn(18f, 24f)
        val bomHeight = (bomHeaderHeight + rowCount * rowHeight + 16f).coerceAtMost(maxBomBottom - bomTop)

        canvas.drawRect(bomLeft, bomTop, tbRight, bomTop + bomHeight, panelBgPaint)
        canvas.drawRect(bomLeft, bomTop, tbRight, bomTop + bomHeight, borderPaint)
        canvas.drawLine(bomLeft, bomTop + bomHeaderHeight, tbRight, bomTop + bomHeaderHeight, thinPaint)

        val totalCompsStr = PersianUtils.toPersianDigits(components.size)
        val totalWiresStr = PersianUtils.toPersianDigits(wires.size)
        canvas.drawText("فهرست کامل تجهیزات (BOM)", bomLeft + 14f, bomTop + 26f, textPaint)
        canvas.drawText(
            "مجموع قطعات: $totalCompsStr عدد  |  اتصالات سیم: $totalWiresStr رشته",
            bomLeft + 14f,
            bomTop + 47f,
            smallTextPaint
        )

        val bomRowPaint = Paint(smallTextPaint).apply {
            textSize = if (rowHeight < 21f) 12f else 13.5f
        }
        var bomCurrentY = bomTop + bomHeaderHeight + rowHeight - 2f
        groupedComps.forEachIndexed { index, (name, list) ->
            if (bomCurrentY <= bomTop + bomHeight - 6f) {
                val idxStr = PersianUtils.toPersianDigits(index + 1)
                val countStr = PersianUtils.toPersianDigits(list.size)
                canvas.drawText("$idxStr. $name", bomLeft + 14f, bomCurrentY, bomRowPaint)
                canvas.drawText("$countStr عدد", tbRight - 78f, bomCurrentY, bomRowPaint)
                bomCurrentY += rowHeight
            }
        }

        // محاسبه محدوده واقعی ترسیم نقشه (سمت چپ پنل BOM/Title Block) بدون همپوشانی
        val viewportLeft = innerMargin + 24f
        val viewportTop = innerMargin + 24f
        val viewportRight = tbLeft - 24f
        val viewportBottom = height - innerMargin - 24f
        val availW = (viewportRight - viewportLeft).coerceAtLeast(200f)
        val availH = (viewportBottom - viewportTop).coerceAtLeast(200f)

        val minX = if (components.isEmpty()) 0f else components.minOf { c ->
            minOf(c.x, c.getTerminals().minOfOrNull { c.x + it.relX } ?: c.x)
        }
        val maxX = if (components.isEmpty()) 100f else components.maxOf { c ->
            maxOf(c.x + 108f, c.getTerminals().maxOfOrNull { c.x + it.relX } ?: (c.x + 100f))
        }
        val minY = if (components.isEmpty()) 0f else components.minOf { c ->
            minOf(c.y - 16f, c.getTerminals().minOfOrNull { c.y + it.relY } ?: c.y)
        }
        val maxY = if (components.isEmpty()) 80f else components.maxOf { c ->
            maxOf(c.y + 92f, c.getTerminals().maxOfOrNull { c.y + it.relY } ?: (c.y + 80f))
        }

        val cW = (maxX - minX).coerceAtLeast(120f)
        val cH = (maxY - minY).coerceAtLeast(100f)
        val scale = (availW / cW).coerceAtMost(availH / cH).coerceIn(0.2f, 1.5f)
        val drawOffsetX = viewportLeft + (availW - cW * scale) / 2f - minX * scale
        val drawOffsetY = viewportTop + (availH - cH * scale) / 2f - minY * scale

        fun toMapX(x: Float) = x * scale + drawOffsetX
        fun toMapY(y: Float) = y * scale + drawOffsetY

        // رسم سیم‌های مدار با مسیریابی ارتوگونال استاندارد
        val wirePaint = Paint().apply {
            color = android.graphics.Color.parseColor("#0284C7")
            style = Paint.Style.STROKE
            strokeWidth = (2.6f * scale).coerceIn(1.6f, 3.6f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            isAntiAlias = true
        }

        val wireNodePaint = Paint().apply {
            color = android.graphics.Color.parseColor("#0284C7")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        for (wire in wires) {
            val fromComp = components.find { it.id == wire.fromComponentId }
            val toComp = components.find { it.id == wire.toComponentId }
            if (fromComp != null && toComp != null) {
                val fromTerm = fromComp.getTerminals().find { it.id == wire.fromTerminalId }
                val toTerm = toComp.getTerminals().find { it.id == wire.toTerminalId }
                if (fromTerm != null && toTerm != null) {
                    val sx = toMapX(fromComp.x + fromTerm.relX)
                    val sy = toMapY(fromComp.y + fromTerm.relY)
                    val ex = toMapX(toComp.x + toTerm.relX)
                    val ey = toMapY(toComp.y + toTerm.relY)
                    val path = Path().apply {
                        moveTo(sx, sy)
                        if (abs(sx - ex) < 8f) {
                            lineTo(ex, ey)
                        } else if (abs(sy - ey) > abs(sx - ex) * 1.4f) {
                            val midY = (sy + ey) / 2f
                            lineTo(sx, midY)
                            lineTo(ex, midY)
                            lineTo(ex, ey)
                        } else {
                            val midX = (sx + ex) / 2f
                            lineTo(midX, sy)
                            lineTo(midX, ey)
                            lineTo(ex, ey)
                        }
                    }
                    canvas.drawPath(path, wirePaint)
                    canvas.drawCircle(sx, sy, 3.8f, wireNodePaint)
                    canvas.drawCircle(ex, ey, 3.8f, wireNodePaint)
                }
            }
        }

        // رسم قطعات الکتریکی با نمادهای استاندارد IEC
        val compPaint = Paint().apply {
            color = android.graphics.Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = (2.4f * scale).coerceIn(1.5f, 3.2f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            isAntiAlias = true
        }

        val compFillPaint = Paint().apply {
            color = android.graphics.Color.WHITE
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val accentFillPaint = Paint().apply {
            color = android.graphics.Color.parseColor("#E2E8F0")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val tagPaint = Paint().apply {
            color = android.graphics.Color.parseColor("#0F172A")
            textSize = (13.5f * scale).coerceIn(10f, 16f)
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }

        val pinTextPaint = Paint().apply {
            color = android.graphics.Color.DKGRAY
            textSize = (11f * scale).coerceIn(8.5f, 13f)
            typeface = Typeface.DEFAULT
            isAntiAlias = true
        }

        for (comp in components) {
            val pivotX = toMapX(comp.x + 50f)
            val pivotY = toMapY(comp.y + 40f)
            canvas.save()
            if (comp.rotation != 0f) {
                canvas.rotate(comp.rotation, pivotX, pivotY)
            }
            drawIecSymbolOnCanvas(
                canvas = canvas,
                comp = comp,
                toX = ::toMapX,
                toY = ::toMapY,
                scale = scale,
                strokePaint = compPaint,
                fillPaint = compFillPaint,
                accentPaint = accentFillPaint,
                tagPaint = tagPaint
            )
            canvas.restore()

            val headerTitle = buildString {
                append(comp.label)
                if (comp.tagBinding.isNotBlank() && comp.tagBinding != comp.label) {
                    append(" [${comp.tagBinding}]")
                }
            }
            canvas.drawText(headerTitle, toMapX(comp.x + 6f), toMapY(comp.y - 6f), tagPaint)
            if (comp.plcTagBinding.isNotBlank()) {
                canvas.drawText(comp.plcTagBinding, toMapX(comp.x + 6f), toMapY(comp.y + 92f), pinTextPaint)
            }

            for (term in comp.getTerminals()) {
                val tx = toMapX(comp.x + term.relX)
                val ty = toMapY(comp.y + term.relY)
                canvas.drawCircle(tx, ty, 3.6f, compFillPaint)
                canvas.drawCircle(tx, ty, 3.6f, borderPaint)
                canvas.drawText(term.name, tx + 5f, ty - 4f, pinTextPaint)
            }
        }

        return bitmap
    }

    private fun drawIecSymbolOnCanvas(
        canvas: Canvas,
        comp: CircuitComponent,
        toX: (Float) -> Float,
        toY: (Float) -> Float,
        scale: Float,
        strokePaint: Paint,
        fillPaint: Paint,
        accentPaint: Paint,
        tagPaint: Paint
    ) {
        val bx = comp.x
        val by = comp.y
        when (comp.type) {
            ComponentType.AC_PHASE, ComponentType.DC_PLUS,
            ComponentType.AC_NEUTRAL, ComponentType.DC_MINUS, ComponentType.EARTH -> {
                val cx = toX(bx + 40f)
                val cy = toY(by + 34f)
                val r = 18f * scale
                canvas.drawCircle(cx, cy, r, accentPaint)
                canvas.drawCircle(cx, cy, r, strokePaint)
                canvas.drawLine(cx, cy + r, toX(bx + 40f), toY(by + 60f), strokePaint)
                val symbolText = when (comp.type) {
                    ComponentType.AC_PHASE -> "L"
                    ComponentType.AC_NEUTRAL -> "N"
                    ComponentType.DC_PLUS -> "+"
                    ComponentType.DC_MINUS -> "-"
                    else -> "PE"
                }
                canvas.drawText(symbolText, cx - 6f * scale, cy + 5f * scale, tagPaint)
            }

            ComponentType.CIRCUIT_BREAKER_MCB -> {
                canvas.drawLine(toX(bx + 20f), toY(by + 40f), toX(bx + 36f), toY(by + 40f), strokePaint)
                canvas.drawLine(toX(bx + 64f), toY(by + 40f), toX(bx + 80f), toY(by + 40f), strokePaint)
                canvas.drawLine(toX(bx + 36f), toY(by + 40f), toX(bx + 62f), toY(by + 24f), strokePaint)
                canvas.drawLine(toX(bx + 32f), toY(by + 36f), toX(bx + 40f), toY(by + 44f), strokePaint)
                canvas.drawLine(toX(bx + 40f), toY(by + 36f), toX(bx + 32f), toY(by + 44f), strokePaint)
            }

            ComponentType.FUSE -> {
                canvas.drawLine(toX(bx + 20f), toY(by + 40f), toX(bx + 80f), toY(by + 40f), strokePaint)
                canvas.drawRect(toX(bx + 34f), toY(by + 30f), toX(bx + 66f), toY(by + 50f), strokePaint)
            }

            ComponentType.BIMETAL_OVERLOAD -> {
                canvas.drawLine(toX(bx + 20f), toY(by + 40f), toX(bx + 34f), toY(by + 40f), strokePaint)
                canvas.drawLine(toX(bx + 66f), toY(by + 40f), toX(bx + 80f), toY(by + 40f), strokePaint)
                canvas.drawLine(toX(bx + 34f), toY(by + 44f), toX(bx + 66f), toY(by + 44f), strokePaint)
                canvas.drawRect(toX(bx + 38f), toY(by + 24f), toX(bx + 62f), toY(by + 36f), strokePaint)
            }

            ComponentType.EMERGENCY_STOP -> {
                canvas.drawLine(toX(bx + 20f), toY(by + 40f), toX(bx + 36f), toY(by + 40f), strokePaint)
                canvas.drawLine(toX(bx + 64f), toY(by + 40f), toX(bx + 80f), toY(by + 40f), strokePaint)
                canvas.drawLine(toX(bx + 36f), toY(by + 44f), toX(bx + 66f), toY(by + 44f), strokePaint)
                canvas.drawLine(toX(bx + 50f), toY(by + 44f), toX(bx + 50f), toY(by + 25f), strokePaint)
                canvas.drawArc(
                    RectF(toX(bx + 36f), toY(by + 16f), toX(bx + 64f), toY(by + 34f)),
                    180f, 180f, false, strokePaint
                )
            }

            ComponentType.PUSH_BUTTON_NO, ComponentType.CONTACTOR_NO_AUX,
            ComponentType.TIMER_NO_CONTACT, ComponentType.LIMIT_SWITCH_NO -> {
                canvas.drawLine(toX(bx + 20f), toY(by + 40f), toX(bx + 36f), toY(by + 40f), strokePaint)
                canvas.drawLine(toX(bx + 64f), toY(by + 40f), toX(bx + 80f), toY(by + 40f), strokePaint)
                canvas.drawLine(toX(bx + 36f), toY(by + 40f), toX(bx + 62f), toY(by + 24f), strokePaint)
                if (comp.type == ComponentType.TIMER_NO_CONTACT) {
                    canvas.drawArc(
                        RectF(toX(bx + 42f), toY(by + 18f), toX(bx + 58f), toY(by + 30f)),
                        0f, 180f, false, strokePaint
                    )
                }
            }

            ComponentType.PUSH_BUTTON_NC, ComponentType.CONTACTOR_NC_AUX,
            ComponentType.TIMER_NC_CONTACT, ComponentType.LIMIT_SWITCH_NC -> {
                canvas.drawLine(toX(bx + 20f), toY(by + 40f), toX(bx + 36f), toY(by + 40f), strokePaint)
                canvas.drawLine(toX(bx + 64f), toY(by + 40f), toX(bx + 80f), toY(by + 40f), strokePaint)
                canvas.drawLine(toX(bx + 36f), toY(by + 44f), toX(bx + 66f), toY(by + 36f), strokePaint)
                canvas.drawLine(toX(bx + 64f), toY(by + 32f), toX(bx + 64f), toY(by + 44f), strokePaint)
            }

            ComponentType.SELECTOR_SWITCH_2POS -> {
                canvas.drawLine(toX(bx + 20f), toY(by + 40f), toX(bx + 36f), toY(by + 40f), strokePaint)
                canvas.drawLine(toX(bx + 64f), toY(by + 40f), toX(bx + 80f), toY(by + 40f), strokePaint)
                canvas.drawLine(toX(bx + 36f), toY(by + 40f), toX(bx + 62f), toY(by + 26f), strokePaint)
                canvas.drawCircle(toX(bx + 50f), toY(by + 22f), 5f * scale, strokePaint)
            }

            ComponentType.PROXIMITY_SENSOR -> {
                canvas.drawRect(toX(bx + 28f), toY(by + 18f), toX(bx + 72f), toY(by + 62f), fillPaint)
                canvas.drawRect(toX(bx + 28f), toY(by + 18f), toX(bx + 72f), toY(by + 62f), strokePaint)
                canvas.drawLine(toX(bx + 20f), toY(by + 25f), toX(bx + 28f), toY(by + 25f), strokePaint)
                canvas.drawLine(toX(bx + 20f), toY(by + 55f), toX(bx + 28f), toY(by + 55f), strokePaint)
                canvas.drawLine(toX(bx + 72f), toY(by + 40f), toX(bx + 80f), toY(by + 40f), strokePaint)
                canvas.drawText("BK", toX(bx + 38f), toY(by + 45f), tagPaint)
            }

            ComponentType.CONTACTOR_COIL, ComponentType.TIMER_ON_DELAY_COIL, ComponentType.TIMER_OFF_DELAY_COIL -> {
                canvas.drawLine(toX(bx + 20f), toY(by + 40f), toX(bx + 34f), toY(by + 40f), strokePaint)
                canvas.drawLine(toX(bx + 66f), toY(by + 40f), toX(bx + 80f), toY(by + 40f), strokePaint)
                canvas.drawRect(toX(bx + 34f), toY(by + 24f), toX(bx + 66f), toY(by + 56f), fillPaint)
                canvas.drawRect(toX(bx + 34f), toY(by + 24f), toX(bx + 66f), toY(by + 56f), strokePaint)
                if (comp.type == ComponentType.TIMER_ON_DELAY_COIL) {
                    canvas.drawLine(toX(bx + 34f), toY(by + 24f), toX(bx + 44f), toY(by + 56f), strokePaint)
                    canvas.drawLine(toX(bx + 44f), toY(by + 24f), toX(bx + 34f), toY(by + 56f), strokePaint)
                } else if (comp.type == ComponentType.TIMER_OFF_DELAY_COIL) {
                    canvas.drawRect(toX(bx + 34f), toY(by + 24f), toX(bx + 44f), toY(by + 56f), accentPaint)
                    canvas.drawRect(toX(bx + 34f), toY(by + 24f), toX(bx + 44f), toY(by + 56f), strokePaint)
                }
            }

            ComponentType.MAIN_POWER_CONTACTS_3P -> {
                for (ry in listOf(20f, 40f, 60f)) {
                    canvas.drawLine(toX(bx + 20f), toY(by + ry), toX(bx + 38f), toY(by + ry), strokePaint)
                    canvas.drawLine(toX(bx + 62f), toY(by + ry), toX(bx + 80f), toY(by + ry), strokePaint)
                    canvas.drawLine(toX(bx + 38f), toY(by + ry), toX(bx + 60f), toY(by + ry - 10f), strokePaint)
                }
                val dashPaint = Paint(strokePaint).apply {
                    strokeWidth = (1.5f * scale).coerceAtLeast(1f)
                }
                canvas.drawLine(toX(bx + 50f), toY(by + 16f), toX(bx + 50f), toY(by + 56f), dashPaint)
            }

            ComponentType.PILOT_LAMP_GREEN, ComponentType.PILOT_LAMP_RED, ComponentType.PILOT_LAMP_YELLOW -> {
                val cx = toX(bx + 50f)
                val cy = toY(by + 40f)
                val r = 16f * scale
                canvas.drawLine(toX(bx + 20f), cy, cx - r, cy, strokePaint)
                canvas.drawLine(cx + r, cy, toX(bx + 80f), cy, strokePaint)
                canvas.drawCircle(cx, cy, r, fillPaint)
                canvas.drawCircle(cx, cy, r, strokePaint)
                val d = r * 0.7f
                canvas.drawLine(cx - d, cy - d, cx + d, cy + d, strokePaint)
                canvas.drawLine(cx - d, cy + d, cx + d, cy - d, strokePaint)
            }

            ComponentType.ALARM_BUZZER -> {
                canvas.drawLine(toX(bx + 20f), toY(by + 40f), toX(bx + 34f), toY(by + 40f), strokePaint)
                canvas.drawLine(toX(bx + 66f), toY(by + 40f), toX(bx + 80f), toY(by + 40f), strokePaint)
                canvas.drawArc(
                    RectF(toX(bx + 34f), toY(by + 20f), toX(bx + 66f), toY(by + 56f)),
                    180f, 180f, true, strokePaint
                )
            }

            ComponentType.MOTOR_3PHASE -> {
                val cx = toX(bx + 58f)
                val cy = toY(by + 44f)
                val r = 24f * scale
                canvas.drawLine(toX(bx + 20f), toY(by + 25f), cx - r * 0.85f, toY(by + 25f), strokePaint)
                canvas.drawLine(toX(bx + 20f), toY(by + 45f), cx - r, toY(by + 45f), strokePaint)
                canvas.drawLine(toX(bx + 20f), toY(by + 65f), cx - r * 0.85f, toY(by + 65f), strokePaint)
                canvas.drawLine(toX(bx + 50f), toY(by + 75f), cx, cy + r, strokePaint)
                canvas.drawCircle(cx, cy, r, accentPaint)
                canvas.drawCircle(cx, cy, r, strokePaint)
                canvas.drawText("M 3~", cx - 14f * scale, cy + 5f * scale, tagPaint)
            }

            ComponentType.MOTOR_1PHASE -> {
                val cx = toX(bx + 55f)
                val cy = toY(by + 44f)
                val r = 22f * scale
                canvas.drawLine(toX(bx + 20f), toY(by + 30f), cx - r * 0.85f, toY(by + 30f), strokePaint)
                canvas.drawLine(toX(bx + 20f), toY(by + 60f), cx - r * 0.85f, toY(by + 60f), strokePaint)
                canvas.drawCircle(cx, cy, r, accentPaint)
                canvas.drawCircle(cx, cy, r, strokePaint)
                canvas.drawText("M 1~", cx - 14f * scale, cy + 5f * scale, tagPaint)
            }
        }
    }

    fun exportToPng(
        context: Context,
        components: List<CircuitComponent>,
        wires: List<WireConnection>,
        projectTitle: String,
        designerName: String = "طراح مدار برق"
    ): File {
        val bitmap = renderCircuitToBitmap(
            components = components,
            wires = wires,
            projectTitle = projectTitle,
            designerName = designerName
        )
        val safeTitle = sanitizeFileName(projectTitle)
        val file = File(context.cacheDir, "SimYar_${safeTitle}.png")
        try {
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
        } finally {
            bitmap.recycle()
        }
        return file
    }

    fun exportToPdf(
        context: Context,
        components: List<CircuitComponent>,
        wires: List<WireConnection>,
        projectTitle: String,
        designerName: String = "طراح مدار برق"
    ): File {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(1600, 1100, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val bitmap = renderCircuitToBitmap(
            components = components,
            wires = wires,
            projectTitle = projectTitle,
            designerName = designerName,
            width = 1600,
            height = 1100
        )
        val safeTitle = sanitizeFileName(projectTitle)
        val file = File(context.cacheDir, "SimYar_${safeTitle}.pdf")
        try {
            page.canvas.drawBitmap(bitmap, 0f, 0f, null)
            pdfDocument.finishPage(page)
            FileOutputStream(file).use { out ->
                pdfDocument.writeTo(out)
            }
        } finally {
            bitmap.recycle()
            pdfDocument.close()
        }
        return file
    }

    fun shareExportedFile(context: Context, file: File, mimeType: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری نقشه مهندسی"))
    }
}
