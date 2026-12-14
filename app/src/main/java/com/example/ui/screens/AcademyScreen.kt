package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AcademyChapters
import com.example.model.AcademyLesson
import com.example.model.AcademyLessonsData
import com.example.ui.components.AcademyDetailSheet
import com.example.ui.components.EmptyStateWidget
import com.example.ui.components.VipUpgradeDialog
import com.example.ui.designsystem.SimYarButton
import com.example.ui.designsystem.SimYarButtonVariant
import com.example.ui.designsystem.SimYarCard
import com.example.ui.designsystem.SimYarChip
import com.example.ui.designsystem.SimYarIconButton
import com.example.ui.designsystem.SimYarTopBar
import com.example.ui.designsystem.VipBadge
import com.example.ui.theme.SimYarGoldVip
import com.example.ui.theme.SimYarSemanticRunning
import com.example.ui.theme.SimYarSemanticWarning
import com.example.util.PersianUtils
import com.example.viewmodel.AppNavScreen
import com.example.viewmodel.SimYarViewModel

private enum class AcademyFilterChip(val label: String) {
    ALL("همه"),
    FREE("رایگان"),
    BEGINNER("مقدماتی"),
    INTERMEDIATE("متوسط"),
    ADVANCED("پیشرفته"),
    EXPERT("فوق‌پیشرفته")
}

@Composable
fun AcademyScreen(
    viewModel: SimYarViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isVipUnlocked by viewModel.billingRepository.isVipUnlocked.collectAsState()
    val allLessons = AcademyLessonsData.lessons
    val chapters = AcademyChapters.all

    var searchQuery by remember { mutableStateOf("") }
    var selectedChapterIndex by remember { mutableIntStateOf(0) } // 0 = همه فصول
    var selectedFilter by remember { mutableStateOf(AcademyFilterChip.ALL) }
    var isGridView by remember { mutableStateOf(false) }
    var activeLesson by remember { mutableStateOf<AcademyLesson?>(null) }
    var showVipDialog by remember { mutableStateOf(false) }
    var showJumpDialog by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val gridState = rememberLazyGridState()

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val goldAccent = if (isDark) SimYarGoldVip else Color(0xFFB45309)
    val runningGreen = if (isDark) SimYarSemanticRunning else Color(0xFF047857)

    val normalizedQuery = remember(searchQuery) { normalizeDigits(searchQuery.trim()) }
    val selectedChapterTitle = if (selectedChapterIndex == 0) null else chapters.getOrNull(selectedChapterIndex - 1)?.title

    val filteredLessons = remember(allLessons, selectedChapterTitle, selectedFilter, normalizedQuery) {
        allLessons.filter { lesson ->
            val matchesChapter = selectedChapterTitle == null || lesson.category == selectedChapterTitle
            val matchesFilter = when (selectedFilter) {
                AcademyFilterChip.ALL -> true
                AcademyFilterChip.FREE -> !lesson.isVipOnly
                AcademyFilterChip.BEGINNER -> lesson.level == "مقدماتی"
                AcademyFilterChip.INTERMEDIATE -> lesson.level == "متوسط"
                AcademyFilterChip.ADVANCED -> lesson.level == "پیشرفته"
                AcademyFilterChip.EXPERT -> lesson.level == "فوق‌پیشرفته"
            }
            val matchesSearch = if (normalizedQuery.isEmpty()) {
                true
            } else {
                lesson.id.toString() == normalizedQuery ||
                    lesson.id.toString().contains(normalizedQuery) ||
                    lesson.title.contains(normalizedQuery, ignoreCase = true) ||
                    lesson.description.contains(normalizedQuery, ignoreCase = true) ||
                    lesson.objectiveText.contains(normalizedQuery, ignoreCase = true) ||
                    lesson.category.contains(normalizedQuery, ignoreCase = true)
            }
            matchesChapter && matchesFilter && matchesSearch
        }
    }

    val chapterCounts = remember(allLessons) {
        allLessons.groupingBy { it.category }.eachCount()
    }
    val freeCount = remember(allLessons) {
        allLessons.count { !it.isVipOnly }
    }

    LaunchedEffect(selectedChapterIndex, selectedFilter, normalizedQuery, isGridView) {
        if (isGridView) {
            gridState.scrollToItem(0)
        } else {
            listState.scrollToItem(0)
        }
    }

    val launchLessonOnCanvas: (AcademyLesson) -> Unit = { lesson ->
        if (lesson.isVipOnly && !isVipUnlocked) {
            showVipDialog = true
        } else {
            activeLesson = null
            viewModel.loadProjectFromLesson(lesson)
            viewModel.navigateTo(AppNavScreen.CIRCUIT_DESIGNER)
            Toast.makeText(
                context,
                "آزمایش ${PersianUtils.toPersianDigits(lesson.id)}: ${lesson.title} روی بوم بارگذاری شد",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SimYarTopBar(
            title = "آموزشگاه جامع برق صنعتی",
            subtitle = "${PersianUtils.toPersianDigits(allLessons.size)} آزمایش عملی مدار فرمان، قدرت و PLC",
            actions = {
                SimYarIconButton(
                    icon = Icons.Outlined.Tag,
                    contentDescription = "پرش سریع به شماره آزمایش",
                    onClick = { showJumpDialog = true },
                    backgroundColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                    size = 42.dp,
                    modifier = Modifier.testTag("academy_jump_button")
                )
                SimYarIconButton(
                    icon = if (isGridView) Icons.Outlined.ViewAgenda else Icons.Outlined.GridView,
                    contentDescription = if (isGridView) "نمایش فهرست کامل" else "نمایش نمای فشرده شبکه‌ای",
                    onClick = { isGridView = !isGridView },
                    tint = MaterialTheme.colorScheme.primary,
                    backgroundColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                    size = 42.dp,
                    modifier = Modifier.testTag("academy_view_toggle")
                )
            }
        )

        // پنل جستجو، انتخاب فصل و فیلتر سریع
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // نوار جستجو
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "جستجوی عنوان، موضوع یا شماره آزمایش (۱ تا ۱۰۵)...",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "پاک کردن جستجو",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    ),
                    textStyle = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .testTag("academy_search_input")
                )

                // نوار افقی فصل‌های ۸گانه
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        ChapterPill(
                            title = "همه فصل‌ها",
                            count = allLessons.size,
                            selected = selectedChapterIndex == 0,
                            onClick = { selectedChapterIndex = 0 }
                        )
                    }
                    items(chapters.size) { index ->
                        val chapter = chapters[index]
                        val count = chapterCounts[chapter.title] ?: 0
                        ChapterPill(
                            title = "${PersianUtils.toPersianDigits(index + 1)}. ${chapter.shortTitle}",
                            count = count,
                            selected = selectedChapterIndex == index + 1,
                            onClick = { selectedChapterIndex = index + 1 }
                        )
                    }
                }

                // ردیف فیلتر سطح / دسترسی + شمارنده نتایج
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LazyRow(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(AcademyFilterChip.entries) { chip ->
                            val chipLabel = when (chip) {
                                AcademyFilterChip.FREE -> "${chip.label} (${PersianUtils.toPersianDigits(freeCount)})"
                                else -> chip.label
                            }
                            SimYarChip(
                                text = chipLabel,
                                isSelected = selectedFilter == chip,
                                onClick = { selectedFilter = chip }
                            )
                        }
                    }

                    Text(
                        text = "${PersianUtils.toPersianDigits(filteredLessons.size)} مورد",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 14.dp, start = 6.dp)
                    )
                }
            }
        }

        // محتوای اصلی: حالت خالی / نمای شبکه‌ای تمام آزمایش‌ها / نمای لیستی
        when {
            filteredLessons.isEmpty() -> {
                EmptyStateWidget(
                    icon = Icons.Outlined.MenuBook,
                    title = "آزمایشی مطابق فیلتر شما پیدا نشد",
                    description = "عبارت جستجو را تغییر دهید یا فصل و سطح را روی همه قرار دهید.",
                    actionButtonText = "نمایش همه آزمایش‌ها",
                    onActionClick = {
                        searchQuery = ""
                        selectedChapterIndex = 0
                        selectedFilter = AcademyFilterChip.ALL
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            isGridView -> {
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Adaptive(minSize = 108.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredLessons, key = { it.id }) { lesson ->
                        AcademyGridTile(
                            lesson = lesson,
                            isLocked = lesson.isVipOnly && !isVipUnlocked,
                            goldAccent = goldAccent,
                            runningGreen = runningGreen,
                            onClick = { activeLesson = lesson }
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredLessons, key = { it.id }) { lesson ->
                        AcademyListCard(
                            lesson = lesson,
                            isLocked = lesson.isVipOnly && !isVipUnlocked,
                            goldAccent = goldAccent,
                            runningGreen = runningGreen,
                            onOpenDetails = { activeLesson = lesson },
                            onQuickLaunch = { launchLessonOnCanvas(lesson) },
                            onRequestVip = { showVipDialog = true }
                        )
                    }
                }
            }
        }
    }

    // شیت جزئیات آزمایش با پیش‌نمایش شماتیک و دکمه‌های قبلی/بعدی
    activeLesson?.let { lesson ->
        AcademyDetailSheet(
            lesson = lesson,
            allLessons = allLessons,
            isVipUnlocked = isVipUnlocked,
            onDismiss = { activeLesson = null },
            onSelectLesson = { nextOrPrev -> activeLesson = nextOrPrev },
            onLaunchLesson = launchLessonOnCanvas,
            onRequestVip = {
                activeLesson = null
                showVipDialog = true
            }
        )
    }

    if (showJumpDialog) {
        JumpToLessonDialog(
            maxLessonId = allLessons.size,
            onDismiss = { showJumpDialog = false },
            onJump = { targetId ->
                showJumpDialog = false
                allLessons.find { it.id == targetId }?.let { found ->
                    activeLesson = found
                }
            }
        )
    }

    if (showVipDialog) {
        VipUpgradeDialog(
            billingRepository = viewModel.billingRepository,
            onDismissRequest = { showVipDialog = false }
        )
    }
}

@Composable
private fun ChapterPill(
    title: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.defaultMinSize(minHeight = 36.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(99.dp))
                    .background(
                        if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f)
                        else MaterialTheme.colorScheme.surface
                    )
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            ) {
                Text(
                    text = PersianUtils.toPersianDigits(count),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AcademyListCard(
    lesson: AcademyLesson,
    isLocked: Boolean,
    goldAccent: Color,
    runningGreen: Color,
    onOpenDetails: () -> Unit,
    onQuickLaunch: () -> Unit,
    onRequestVip: () -> Unit
) {
    val levelColor = levelAccentColor(lesson.level, runningGreen, MaterialTheme.colorScheme.primary)
    val borderColor = if (isLocked) {
        MaterialTheme.colorScheme.outlineVariant
    } else {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.34f)
    }

    SimYarCard(
        shape = RoundedCornerShape(16.dp),
        borderColor = borderColor,
        onClick = onOpenDetails,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("academy_lesson_card_${lesson.id}")
            .semantics {
                contentDescription = "آزمایش شماره ${lesson.id}: ${lesson.title}"
            }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(
                            if (isLocked) goldAccent.copy(alpha = 0.14f)
                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = PersianUtils.toPersianDigits(lesson.id),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isLocked) goldAccent else MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = lesson.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = lesson.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (isLocked) {
                VipBadge(text = "VIP", onClick = onRequestVip)
            } else {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = runningGreen.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = if (lesson.isVipOnly) "VIP باز" else "رایگان",
                        color = runningGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = lesson.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 19.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = levelColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = lesson.level,
                        color = levelColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "${PersianUtils.toPersianDigits(lesson.durationMinutes)} د",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = "${PersianUtils.toPersianDigits(lesson.initialProject.components.size)} قطعه",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    onClick = onOpenDetails,
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(
                        text = "جزئیات",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }

                Surface(
                    onClick = if (isLocked) onRequestVip else onQuickLaunch,
                    shape = RoundedCornerShape(10.dp),
                    color = if (isLocked) goldAccent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.primary
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isLocked) Icons.Default.Lock else Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = if (isLocked) goldAccent else MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isLocked) "VIP" else "اجرا",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isLocked) goldAccent else MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AcademyGridTile(
    lesson: AcademyLesson,
    isLocked: Boolean,
    goldAccent: Color,
    runningGreen: Color,
    onClick: () -> Unit
) {
    val levelColor = levelAccentColor(lesson.level, runningGreen, MaterialTheme.colorScheme.primary)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 0.9.dp,
            color = if (isLocked) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(114.dp)
            .testTag("academy_grid_tile_${lesson.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isLocked) goldAccent.copy(alpha = 0.14f)
                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        )
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "#${PersianUtils.toPersianDigits(lesson.id)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isLocked) goldAccent else MaterialTheme.colorScheme.primary
                    )
                }

                if (isLocked) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "VIP",
                        tint = goldAccent,
                        modifier = Modifier.size(13.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(levelColor)
                    )
                }
            }

            Text(
                text = lesson.title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 15.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = lesson.level,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = levelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${PersianUtils.toPersianDigits(lesson.initialProject.components.size)} ق",
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun JumpToLessonDialog(
    maxLessonId: Int,
    onDismiss: () -> Unit,
    onJump: (Int) -> Unit
) {
    var input by remember { mutableStateOf("") }
    val parsed = normalizeDigits(input.trim()).toIntOrNull()
    val isValid = parsed != null && parsed in 1..maxLessonId

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "پرش سریع به شماره آزمایش",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "شماره آزمایش مورد نظر را بین ۱ تا ${PersianUtils.toPersianDigits(maxLessonId)} وارد کنید:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = input,
                    onValueChange = { if (it.length <= 3) input = it },
                    singleLine = true,
                    placeholder = { Text("مثلاً ۴۲") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Go
                    ),
                    keyboardActions = KeyboardActions(
                        onGo = { if (isValid && parsed != null) onJump(parsed) }
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            SimYarButton(
                text = "مشاهده آزمایش",
                enabled = isValid,
                onClick = { if (parsed != null) onJump(parsed) },
                variant = SimYarButtonVariant.PRIMARY
            )
        },
        dismissButton = {
            SimYarButton(
                text = "انصراف",
                onClick = onDismiss,
                variant = SimYarButtonVariant.GHOST
            )
        }
    )
}

private fun levelAccentColor(level: String, runningGreen: Color, primaryBlue: Color): Color {
    return when (level) {
        "مقدماتی" -> runningGreen
        "متوسط" -> primaryBlue
        "پیشرفته" -> SimYarSemanticWarning
        else -> SimYarGoldVip
    }
}

private fun normalizeDigits(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
        when (ch) {
            in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
            in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
            else -> sb.append(ch)
        }
    }
    return sb.toString()
}
