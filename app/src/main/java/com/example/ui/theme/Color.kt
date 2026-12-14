package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * پالت رنگی مدرن و استودیویی سیمیار (Obsidian & Cobalt Engineering System)
 * طراحی با کنتراست بالا، آرامش بصری و هویت نرم‌افزارهای مهندسی پیشرفته
 */

// --- هسته پالت تیره (Obsidian Graphite Studio) ---
val SimYarBgDark = Color(0xFF0B0E14)            // پس‌زمینه گرافیت عمیق
val SimYarSurfaceDark = Color(0xFF131822)       // سطح کارت‌ها و نوارها
val SimYarSurfaceElevatedDark = Color(0xFF1B2230) // پنل‌های شناور و المان‌های فعال
val SimYarBorderDark = Color(0x26CBD5E1)        // مرز بسیار ظریف و مدرن
val SimYarBorderSubtleDark = Color(0x18FFFFFF)  // خطوط جداکننده لطیف
val SimYarBorderFocusDark = Color(0xFF3B82F6)   // حاشیه فوکوس کبالت

// --- هسته پالت روشن (Architectural Drafting Paper) ---
val SimYarBgLight = Color(0xFFF3F5F9)           // زمینه کاغذ مهندسی روشن
val SimYarSurfaceLight = Color(0xFFFFFFFF)      // سطوح اصلی سفید شفاف
val SimYarSurfaceElevatedLight = Color(0xFFE9EDF5) // سطوح لایه ۲
val SimYarBorderLight = Color(0xFFDDE3EE)       // خطوط مرزی ملایم
val SimYarBorderSubtleLight = Color(0xFFD0D8E6)
val SimYarBorderFocusLight = Color(0xFF2563EB)

// --- رنگ‌های برند و تعاملی (Precision Cobalt Brand) ---
val SimYarCyanPrimary = Color(0xFF3B82F6)       // آبی کبالت مدرن (رنگ اصلی برند)
val SimYarBluePrimary = Color(0xFF2563EB)       // آبی کبالت عمیق برای تم روشن
val SimYarBlueDark = Color(0xFF1D4ED8)
val SimYarCyanGlow = Color(0x333B82F6)          // هاله ملایم برند

// --- رنگ‌های معنایی مهندسی (Semantic Tokens) ---
val SimYarSemanticRunning = Color(0xFF10B981)   // سبز زمردی دقیق / مدار برق‌دار
val SimYarSemanticRunningGlow = Color(0x2910B981)
val SimYarSemanticWarning = Color(0xFFF59E0B)   // کهربایی صنعتی / هشدار و تایمر
val SimYarSemanticWarningGlow = Color(0x29F59E0B)
val SimYarSemanticError = Color(0xFFEF4444)     // قرمز بحرانی / اتصال کوتاه و توقف
val SimYarSemanticErrorGlow = Color(0x29EF4444)
val SimYarSemanticInfo = Color(0xFF38BDF8)      // آبی آسمانی راهنما

// --- پالت نسخه حرفه‌ای VIP (Champagne Gold Tokens) ---
val SimYarGoldVip = Color(0xFFFBBF24)
val SimYarGoldVipEnd = Color(0xFFD97706)
val SimYarGoldVipGlow = Color(0x3DFBBF24)
val SimYarVipGradient = Brush.linearGradient(
    colors = listOf(Color(0xFFFDE68A), Color(0xFFFBBF24), Color(0xFFD97706))
)
val SimYarPrimaryGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF3B82F6), Color(0xFF2563EB))
)
val SimYarDarkHeaderGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF131822), Color(0xFF0B0E14))
)

// --- سلسله‌مراتب متون (Typography Hierarchy) ---
val SimYarTextPrimaryDark = Color(0xFFF1F5F9)
val SimYarTextSecondaryDark = Color(0xFF94A3B8)
val SimYarTextMutedDark = Color(0xFF64748B)

val SimYarTextPrimaryLight = Color(0xFF0F172A)
val SimYarTextSecondaryLight = Color(0xFF475569)
val SimYarTextMutedLight = Color(0xFF64748B)

// =========================================================================
// نام‌های سازگار برای حفظ یکپارچگی تمام فایل‌های پروژه
// =========================================================================
val SimYarDarkBackground = SimYarBgDark
val SimYarDarkSurface = SimYarSurfaceDark
val SimYarDarkCard = SimYarSurfaceElevatedDark
val SimYarDarkBorder = SimYarBorderDark
val SimYarElectricCyan = SimYarCyanPrimary
val SimYarNeonGreen = SimYarSemanticRunning
val SimYarIndustrialAmber = SimYarSemanticWarning
val SimYarCriticalRed = SimYarSemanticError
val SimYarTextPrimary = SimYarTextPrimaryDark
val SimYarTextSecondary = SimYarTextSecondaryDark
val SimYarTextMuted = SimYarTextMutedDark

val SimYarLightBackground = SimYarBgLight
val SimYarLightSurface = SimYarSurfaceLight
val SimYarLightCard = SimYarSurfaceElevatedLight
val SimYarLightBorder = SimYarBorderLight
val SimYarLightPrimary = SimYarBluePrimary
