package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canvas.CircuitComponentDrawer
import com.example.model.ComponentType
import com.example.ui.designsystem.SimYarCard
import com.example.ui.designsystem.SimYarTopBar
import com.example.ui.theme.SimYarGoldVip

data class IndustrialComponentInfo(
    val title: String,
    val standardCode: String,
    val terminalLabels: String,
    val description: String,
    val function: String,
    val symbolType: ComponentType? = null
)

@Composable
fun KnowledgeBaseScreen(modifier: Modifier = Modifier) {
    var searchQuery by remember { mutableStateOf("") }
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val goldAccent = if (isDark) SimYarGoldVip else Color(0xFFB45309)

    val allItems = remember {
        listOf(
            IndustrialComponentInfo(
                title = "کنتاکتور مغناطیسی (Contactor)",
                standardCode = "IEC 60947-4-1 | نماد: KM",
                terminalLabels = "بوبین: A1 - A2 | قدرت: 1-2, 3-4, 5-6 | کمکی: 13-14 (NO), 21-22 (NC)",
                description = "کلید الکترومغناطیسی با مکانیزم سیم‌پیچ و هسته آهنی متحرک جهت قطع و وصل بارهای قدرت با فرمان ضعیف.",
                function = "با برق‌دار شدن بوبین (A1-A2)، میدان مغناطیسی ایجاد شده و کنتاکت‌های قدرت بسته می‌شوند.",
                symbolType = ComponentType.CONTACTOR_COIL
            ),
            IndustrialComponentInfo(
                title = "رله حرارتی بی‌متال (Overload Relay)",
                standardCode = "IEC 60947 | نماد: F یا OL",
                terminalLabels = "قدرت: 1, 3, 5 | خروجی: 2, 4, 6 | فرمان: 95-96 (NC), 97-98 (NO)",
                description = "محافظت از موتور الکتریکی در برابر افزایش جریان ناشی از اضافه‌بار مکانیکی با خم شدن دو فلز غیرهم‌جنس.",
                function = "کنتاکت فرمان 95-96 سر راه بوبین کنتاکتور قرار گرفته و در صورت تریپ، مدار را قطع می‌کند.",
                symbolType = ComponentType.BIMETAL_OVERLOAD
            ),
            IndustrialComponentInfo(
                title = "شستی‌های صنعتی (Push Buttons)",
                standardCode = "IEC 60947-5-1 | نماد: SB",
                terminalLabels = "استارت (سبز): 13-14 (NO) | استپ (قرمز): 21-22 (NC)",
                description = "کلیدهای لحظه‌ای برای اعمال دستور شروع یا توقف دستی توسط اپراتور با قطر استاندارد ۲۲ میلی‌متر.",
                function = "استارت با فشردن وصل می‌شود (13-14) و استپ با فشردن مدار را باز می‌کند (21-22).",
                symbolType = ComponentType.PUSH_BUTTON_NO
            ),
            IndustrialComponentInfo(
                title = "شستی اضطراری قارچی (E-Stop)",
                standardCode = "ISO 13850 | نماد: S0",
                terminalLabels = "کنتاکت حفاظتی: 1-2 (NC زرد/قرمز)",
                description = "شستی ایمنی برای قطع اضطراری تمام بخش‌های خطرناک دستگاه در زمان خطر جانی یا خرابی مکانیکی.",
                function = "با فشرده شدن قفل می‌شود و برای آزاد کردن نیاز به چرخش در جهت عقربه‌های ساعت دارد.",
                symbolType = ComponentType.EMERGENCY_STOP
            ),
            IndustrialComponentInfo(
                title = "تایمر تاخیر در وصل (On-Delay Timer TON)",
                standardCode = "IEC 61812-1 | نماد: KT",
                terminalLabels = "بوبین: A1 - A2 | استاندارد ماژولار: 15-18 (NO) و 15-16 (NC) | شبیه‌ساز: 13-14 (NO) و 21-22 (NC)",
                description = "رله زمان‌سنج برای کنترل ترتیبی کارکرد تجهیزات و راه‌اندازی مدارات ستاره-مثلث اتوماتیک.",
                function = "پس از دریافت ولتاژ در بوبین، شمارش زمان آغاز و در پایان زمان تنظیم‌شده کنتاکت‌ها تغییر وضعیت می‌دهند.",
                symbolType = ComponentType.TIMER_ON_DELAY_COIL
            ),
            IndustrialComponentInfo(
                title = "تایمر تاخیر در قطع (Off-Delay Timer TOF)",
                standardCode = "IEC 61812-1 | نماد: KT",
                terminalLabels = "بوبین: A1 - A2 | کنتاکت‌های تایمر: 13-14 (NO), 21-22 (NC)",
                description = "رله زمان‌سنجی که خروجی آن بلافاصله با فرمان وصل شده و تاخیر آن پس از قطع تغذیه اعمال می‌شود.",
                function = "مناسب برای فن خنک‌کننده، مکنده غبار و پمپ روغن‌کاری که باید مدتی پس از توقف دستگاه روشن بمانند.",
                symbolType = ComponentType.TIMER_OFF_DELAY_COIL
            ),
            IndustrialComponentInfo(
                title = "کلید مینیاتوری و فیوز حفاظتی (MCB & Fuse)",
                standardCode = "IEC 60898-1 / IEC 60269 | نماد: QF / FU",
                terminalLabels = "ورودی خط: 1 (IN) | خروجی بار: 2 (OUT)",
                description = "تجهیز حفاظتی اولیه سر راه فاز تغذیه مدار فرمان برای قطع سریع جریان اتصال کوتاه و اضافه‌بار.",
                function = "در مدارات فرمان معمولاً از MCB تک‌پل ۶ آمپر تیپ C یا فیوز ۲ تا ۴ آمپر gG استفاده می‌شود.",
                symbolType = ComponentType.CIRCUIT_BREAKER_MCB
            ),
            IndustrialComponentInfo(
                title = "میکروسوئیچ صنعتی (Limit Switch NO / NC)",
                standardCode = "IEC 60947-5-1 | نماد: SQ",
                terminalLabels = "ورودی: 1 (IN) | خروجی: 2 (OUT) (تیغه NO یا NC)",
                description = "کلید الکترومکانیکی با اهرم قرقره‌ای جهت تشخیص موقعیت فیزیکی درب، آسانسور یا انتهای کورس جک.",
                function = "با برخورد مکانیکی قطعه به اهرم، تیغه NO بسته یا تیغه NC باز شده و حرکت ایمن متوقف می‌شود.",
                symbolType = ComponentType.LIMIT_SWITCH_NO
            ),
            IndustrialComponentInfo(
                title = "سنسور القایی ۲۴ ولت (Inductive Proximity Sensor)",
                standardCode = "IEC 60947-5-2 | نماد: BK",
                terminalLabels = "تغذیه: +24V (V+) و 0V (GND) | سیگنال خروجی: OUT (PNP)",
                description = "سنسور بدون تماس سه‌سیمه برای تشخیص اجسام فلزی روی نوار نقاله با تغذیه ایمن ۲۴ ولت DC.",
                function = "هنگام حضور فلز در میدان القایی، خروجی OUT به ولتاژ V+ متصل شده و رله یا ورودی PLC را تحریک می‌کند.",
                symbolType = ComponentType.PROXIMITY_SENSOR
            ),
            IndustrialComponentInfo(
                title = "الکتروموتور القایی سه‌فاز (3-Phase Induction Motor)",
                standardCode = "IEC 60034-1 | نماد: M 3~",
                terminalLabels = "ورودی فازها: U1, V1, W1 | اتصال بدنه حفاظتی: PE",
                description = "موتور قفس سنجابی پرکاربردترین محرک صنعتی که با اتصال ستاره (400V) یا مثلث (230/400V) راه‌اندازی می‌شود.",
                function = "تغییر جای دو فاز ورودی (مثلاً L1 و L3) در کنتاکتور چپگرد باعث معکوس شدن جهت چرخش میدان مغناطیسی و روتور می‌شود.",
                symbolType = ComponentType.MOTOR_3PHASE
            ),
            IndustrialComponentInfo(
                title = "کنترل‌کننده منطقی PLC و زبان نردبانی (Ladder Logic)",
                standardCode = "IEC 61131-3",
                terminalLabels = "ورودی‌ها: I0.0 تا I0.7 | خروجی‌ها: Q0.0 تا Q0.7 | حافظه: M0.0",
                description = "رایانه صنعتی با قابلیت برنامه‌ریزی منطقی جایگزین سیم‌کشی‌های حجیم و سنتی رله‌ای در تابلوهای برق.",
                function = "در چرخه پویش (Scan Cycle) وضعیت ورودی‌ها خوانده شده، برنامه اجرا و خروجی‌ها به‌روزرسانی می‌شوند.",
                symbolType = null
            )
        )
    }

    val filteredItems = remember(searchQuery, allItems) {
        if (searchQuery.isBlank()) allItems
        else allItems.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.standardCode.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SimYarTopBar(
            title = "بانک اطلاعات تجهیزات صنعتی",
            subtitle = "استاندارد پایه‌ها، کدهای فنی IEC و عملکرد قطعات",
            actions = {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    text = "جستجو در نام قطعه یا کد IEC...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filteredItems, key = { it.title }) { item ->
                SimYarCard(shape = RoundedCornerShape(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                                    RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            val symbol = item.symbolType
                            if (symbol != null) {
                                val primaryColor = MaterialTheme.colorScheme.primary
                                Canvas(modifier = Modifier.size(44.dp)) {
                                    CircuitComponentDrawer.drawMiniSymbol(
                                        scope = this,
                                        type = symbol,
                                        accentColor = primaryColor,
                                        isDarkTheme = isDark
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Memory,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = item.standardCode,
                                style = MaterialTheme.typography.labelSmall,
                                color = goldAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "ترمینال‌ها: ${item.terminalLabels}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "مکانیزم عملکرد: ${item.function}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 19.sp
                    )
                }
            }
        }
    }
}
