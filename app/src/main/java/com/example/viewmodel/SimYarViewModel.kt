package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.billing.BillingRepository
import com.example.billing.MyketBillingRepository
import com.example.data.AppCircuitDatabase
import com.example.data.CircuitProjectEntity
import com.example.model.AcademyLesson
import com.example.model.CircuitComponent
import com.example.model.CircuitProject
import com.example.model.ComponentType
import com.example.model.DefaultCircuitTemplates
import com.example.model.IndustrialComponentLibrary
import com.example.model.LadderBranch
import com.example.model.LadderElement
import com.example.model.LadderElementType
import com.example.model.LadderRung
import com.example.model.PlcMemory
import com.example.model.TechnicalSpecs
import com.example.model.WireConnection
import com.example.simulation.CircuitSimulationEngine
import com.example.simulation.PlcLadderEngine
import com.example.util.ExportUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

enum class AppNavScreen {
    SPLASH,           // شروع
    ONBOARDING,       // راهنمای اولیه
    CIRCUIT_DESIGNER, // ویرایشگر مدار
    LADDER_PLC,       // برنامه‌نویسی PLC
    PROJECTS_LIST,    // پروژه‌ها
    KNOWLEDGE_BASE,   // بانک اطلاعات قطعات
    ACADEMY,          // آموزشگاه
    SETTINGS,         // تنظیمات
    ABOUT_US,         // درباره ما
    DESIGN_GALLERY    // سیستم طراحی و گالری کامپوننت‌ها (مخصوص بررسی و دیباگ)
}

class SimYarViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        AppCircuitDatabase::class.java,
        "simyar_circuits.db"
    ).build()

    private val projectDao = db.circuitProjectDao()
    private val circuitEngine = CircuitSimulationEngine()
    private val plcEngine = PlcLadderEngine()

    val billingRepository: BillingRepository = MyketBillingRepository(application)

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        prettyPrint = true
        encodeDefaults = true
    }

    private val PREF_THEME = "simyar_theme_pref"
    private val KEY_DARK_THEME = "is_dark_theme"
    private val KEY_HAPTIC_ENABLED = "is_haptic_enabled"

    private val _isDarkTheme = MutableStateFlow(true)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _isHapticEnabled = MutableStateFlow(true)
    val isHapticEnabled: StateFlow<Boolean> = _isHapticEnabled.asStateFlow()

    private val _currentScreen = MutableStateFlow(AppNavScreen.SPLASH)
    val currentScreen: StateFlow<AppNavScreen> = _currentScreen.asStateFlow()

    // استک تاریخچه عملیات Undo / Redo
    private val undoStack = mutableListOf<Pair<List<CircuitComponent>, List<WireConnection>>>()
    private val redoStack = mutableListOf<Pair<List<CircuitComponent>, List<WireConnection>>>()

    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()

    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    // بزرگنمایی و پیمایش بوم
    private val _canvasScale = MutableStateFlow(1f)
    val canvasScale: StateFlow<Float> = _canvasScale.asStateFlow()

    private val _canvasPanX = MutableStateFlow(0f)
    val canvasPanX: StateFlow<Float> = _canvasPanX.asStateFlow()

    private val _canvasPanY = MutableStateFlow(0f)
    val canvasPanY: StateFlow<Float> = _canvasPanY.asStateFlow()

    private val _isSnapToGrid = MutableStateFlow(true)
    val isSnapToGrid: StateFlow<Boolean> = _isSnapToGrid.asStateFlow()

    private val _usePersianDigits = MutableStateFlow(true)
    val usePersianDigits: StateFlow<Boolean> = _usePersianDigits.asStateFlow()

    private var clipboardComponent: CircuitComponent? = null

    // داده‌های مدار جاری
    private val _components = MutableStateFlow<List<CircuitComponent>>(emptyList())
    val components: StateFlow<List<CircuitComponent>> = _components.asStateFlow()

    private val _wires = MutableStateFlow<List<WireConnection>>(emptyList())
    val wires: StateFlow<List<WireConnection>> = _wires.asStateFlow()

    private val _selectedComponentId = MutableStateFlow<String?>(null)
    val selectedComponentId: StateFlow<String?> = _selectedComponentId.asStateFlow()

    // وضعیت شبیه‌سازی
    private val _isCircuitSimRunning = MutableStateFlow(false)
    val isCircuitSimRunning: StateFlow<Boolean> = _isCircuitSimRunning.asStateFlow()

    private val _simulationSpeedMultiplier = MutableStateFlow(1f)
    val simulationSpeedMultiplier: StateFlow<Float> = _simulationSpeedMultiplier.asStateFlow()

    private val _simulationStatusMessage = MutableStateFlow("مدار آماده اجرا")
    val simulationStatusMessage: StateFlow<String> = _simulationStatusMessage.asStateFlow()

    private val _activeCoils = MutableStateFlow<Set<String>>(emptySet())
    val activeCoils: StateFlow<Set<String>> = _activeCoils.asStateFlow()

    // داده‌های شبیه‌ساز PLC
    private val _ladderRungs = MutableStateFlow<List<LadderRung>>(emptyList())
    val ladderRungs: StateFlow<List<LadderRung>> = _ladderRungs.asStateFlow()

    private val _plcMemory = MutableStateFlow(PlcMemory())
    val plcMemory: StateFlow<PlcMemory> = _plcMemory.asStateFlow()

    private val _isPlcRunning = MutableStateFlow(false)
    val isPlcRunning: StateFlow<Boolean> = _isPlcRunning.asStateFlow()

    private val _plcScanTimeMs = MutableStateFlow(0L)
    val plcScanTimeMs: StateFlow<Long> = _plcScanTimeMs.asStateFlow()

    // مدیریت پروژه‌های ذخیره‌شده
    private val _savedProjects = MutableStateFlow<List<CircuitProjectEntity>>(emptyList())
    val savedProjects: StateFlow<List<CircuitProjectEntity>> = _savedProjects.asStateFlow()

    private val _currentProjectId = MutableStateFlow(UUID.randomUUID().toString())
    val currentProjectId: StateFlow<String> = _currentProjectId.asStateFlow()

    private val _currentProjectTitle = MutableStateFlow("راه‌اندازی مستقیم موتور (DOL)")
    val currentProjectTitle: StateFlow<String> = _currentProjectTitle.asStateFlow()

    private val _currentProjectDescription = MutableStateFlow("")
    val currentProjectDescription: StateFlow<String> = _currentProjectDescription.asStateFlow()

    private val _currentProjectDesignerName = MutableStateFlow("طراح مدار برق")
    val currentProjectDesignerName: StateFlow<String> = _currentProjectDesignerName.asStateFlow()

    private var circuitLoopJob: Job? = null
    private var plcLoopJob: Job? = null

    init {
        val themePrefs = application.getSharedPreferences(PREF_THEME, Context.MODE_PRIVATE)
        _isDarkTheme.value = themePrefs.getBoolean(KEY_DARK_THEME, true)
        _isHapticEnabled.value = themePrefs.getBoolean(KEY_HAPTIC_ENABLED, true)

        billingRepository.checkVipStatusOnAppStart(application)
        loadTemplateDol()
        _ladderRungs.value = DefaultCircuitTemplates.createDefaultLadderProgram()

        viewModelScope.launch {
            projectDao.getAllProjects().collect { list ->
                _savedProjects.value = list
            }
        }
    }

    fun toggleDarkTheme() {
        val next = !_isDarkTheme.value
        setDarkTheme(next)
    }

    fun setDarkTheme(isDark: Boolean) {
        _isDarkTheme.value = isDark
        val prefs = getApplication<Application>().getSharedPreferences(PREF_THEME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_DARK_THEME, isDark).apply()
    }

    fun setHapticEnabled(enabled: Boolean) {
        _isHapticEnabled.value = enabled
        val prefs = getApplication<Application>().getSharedPreferences(PREF_THEME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_HAPTIC_ENABLED, enabled).apply()
    }

    private fun pushHistoryState() {
        undoStack.add(Pair(_components.value, _wires.value))
        redoStack.clear()
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = false
    }

    fun undo() {
        if (undoStack.isNotEmpty()) {
            val currentState = Pair(_components.value, _wires.value)
            redoStack.add(currentState)
            val previous = undoStack.removeAt(undoStack.lastIndex)
            _components.value = previous.first
            _wires.value = previous.second
            _canUndo.value = undoStack.isNotEmpty()
            _canRedo.value = true
        }
    }

    fun redo() {
        if (redoStack.isNotEmpty()) {
            val currentState = Pair(_components.value, _wires.value)
            undoStack.add(currentState)
            val next = redoStack.removeAt(redoStack.lastIndex)
            _components.value = next.first
            _wires.value = next.second
            _canUndo.value = true
            _canRedo.value = redoStack.isNotEmpty()
        }
    }

    fun updateTransform(scale: Float, panX: Float, panY: Float) {
        _canvasScale.value = scale
        _canvasPanX.value = panX
        _canvasPanY.value = panY
    }

    fun resetCanvasView() {
        _canvasScale.value = 1f
        _canvasPanX.value = 0f
        _canvasPanY.value = 0f
    }

    fun zoomIn() {
        _canvasScale.value = (_canvasScale.value * 1.25f).coerceAtMost(3.0f)
    }

    fun zoomOut() {
        _canvasScale.value = (_canvasScale.value * 0.8f).coerceAtLeast(0.4f)
    }

    /**
     * تنظیم کادر دید روی کل مدار (Fit-to-Screen)
     */
    fun fitToScreen(viewportWidth: Float = 1000f, viewportHeight: Float = 700f) {
        val comps = _components.value
        if (comps.isEmpty()) {
            resetCanvasView()
            return
        }
        val minX = comps.minOf { it.x }
        val maxX = comps.maxOf { it.x + 100f }
        val minY = comps.minOf { it.y }
        val maxY = comps.maxOf { it.y + 80f }

        val circuitW = (maxX - minX + 120f).coerceAtLeast(150f)
        val circuitH = (maxY - minY + 120f).coerceAtLeast(150f)

        val scaleX = viewportWidth / circuitW
        val scaleY = viewportHeight / circuitH
        val fittedScale = kotlin.math.min(scaleX, scaleY).coerceIn(0.5f, 1.6f)

        val centerX = (minX + maxX) / 2f
        val centerY = (minY + maxY) / 2f

        val panX = (viewportWidth / 2f) - (centerX * fittedScale)
        val panY = (viewportHeight / 2f) - (centerY * fittedScale)

        _canvasScale.value = fittedScale
        _canvasPanX.value = panX
        _canvasPanY.value = panY
    }

    fun toggleSnapToGrid() {
        _isSnapToGrid.value = !_isSnapToGrid.value
    }

    fun togglePersianDigits() {
        _usePersianDigits.value = !_usePersianDigits.value
    }

    fun setSimulationSpeed(speed: Float) {
        _simulationSpeedMultiplier.value = speed
    }

    fun finishSplash() {
        _currentScreen.value = AppNavScreen.CIRCUIT_DESIGNER
    }

    fun finishOnboarding() {
        _currentScreen.value = AppNavScreen.CIRCUIT_DESIGNER
    }

    fun navigateTo(screen: AppNavScreen) {
        _currentScreen.value = screen
    }

    fun loadTemplateDol() {
        stopCircuitSimulation()
        pushHistoryState()
        val template = DefaultCircuitTemplates.createDirectOnlineStarter()
        _components.value = template.components
        _wires.value = template.wires
        _currentProjectTitle.value = template.title
        _currentProjectDescription.value = template.description
        _currentProjectDesignerName.value = template.designerName
        _currentProjectId.value = template.id
        _selectedComponentId.value = null
        fitToScreen()
    }

    fun loadTemplateStarDelta() {
        stopCircuitSimulation()
        pushHistoryState()
        val template = DefaultCircuitTemplates.createStarDeltaStarter()
        _components.value = template.components
        _wires.value = template.wires
        _currentProjectTitle.value = template.title
        _currentProjectDescription.value = template.description
        _currentProjectDesignerName.value = template.designerName
        _currentProjectId.value = template.id
        _selectedComponentId.value = null
        fitToScreen()
    }

    fun loadProjectFromLesson(lesson: AcademyLesson) {
        stopCircuitSimulation()
        pushHistoryState()
        _components.value = lesson.initialProject.components
        _wires.value = lesson.initialProject.wires
        _currentProjectTitle.value = lesson.initialProject.title
        _currentProjectDescription.value = lesson.initialProject.description
        _currentProjectDesignerName.value = lesson.initialProject.designerName
        _currentProjectId.value = lesson.initialProject.id
        _selectedComponentId.value = null
        fitToScreen()
    }

    fun clearCircuit() {
        stopCircuitSimulation()
        pushHistoryState()
        _components.value = emptyList()
        _wires.value = emptyList()
        _selectedComponentId.value = null
        _currentProjectId.value = UUID.randomUUID().toString()
        _currentProjectTitle.value = "پروژه جدید"
        _currentProjectDescription.value = ""
        _currentProjectDesignerName.value = "طراح مدار برق"
        resetCanvasView()
    }

    fun addComponent(type: ComponentType, customSpecs: TechnicalSpecs? = null) {
        pushHistoryState()
        val count = _components.value.count { it.type == type } + 1
        val prefix = type.defaultPrefix
        val label = "$prefix$count"
        val tag = when (type) {
            ComponentType.CONTACTOR_COIL, ComponentType.CONTACTOR_NO_AUX, ComponentType.CONTACTOR_NC_AUX -> "KM1"
            ComponentType.TIMER_ON_DELAY_COIL, ComponentType.TIMER_OFF_DELAY_COIL,
            ComponentType.TIMER_NO_CONTACT, ComponentType.TIMER_NC_CONTACT -> "KT1"
            else -> ""
        }
        val libItem = IndustrialComponentLibrary.items.find { it.type == type }
        val specs = customSpecs ?: libItem?.defaultSpecs ?: TechnicalSpecs()

        val newComp = CircuitComponent(
            id = "c_${UUID.randomUUID().toString().take(6)}",
            type = type,
            label = label,
            x = 120f + ((_components.value.size % 4) * 85f),
            y = 120f + ((_components.value.size / 4) * 95f),
            tagBinding = tag,
            specs = specs
        )
        _components.value = _components.value + newComp
        _selectedComponentId.value = newComp.id
    }

    fun copySelectedComponent() {
        val sel = _components.value.find { it.id == _selectedComponentId.value }
        clipboardComponent = sel
    }

    fun pasteComponent() {
        val clip = clipboardComponent ?: return
        pushHistoryState()
        val newComp = clip.copy(
            id = "c_${UUID.randomUUID().toString().take(6)}",
            x = clip.x + 35f,
            y = clip.y + 35f
        )
        _components.value = _components.value + newComp
        _selectedComponentId.value = newComp.id
    }

    fun rotateSelectedComponent() {
        val selId = _selectedComponentId.value ?: return
        pushHistoryState()
        _components.value = _components.value.map {
            if (it.id == selId) {
                val nextRot = (it.rotation + 90f) % 360f
                it.copy(rotation = nextRot)
            } else it
        }
    }

    fun toggleLockSelectedComponent() {
        val selId = _selectedComponentId.value ?: return
        _components.value = _components.value.map {
            if (it.id == selId) it.copy(isLocked = !it.isLocked) else it
        }
    }

    fun selectComponent(id: String?) {
        _selectedComponentId.value = id
    }

    fun moveComponent(id: String, newX: Float, newY: Float) {
        _components.value = _components.value.map {
            if (it.id == id && !it.isLocked) it.copy(x = newX, y = newY) else it
        }
    }

    fun updateSelectedComponentTag(tag: String) {
        val selectedId = _selectedComponentId.value ?: return
        _components.value = _components.value.map {
            if (it.id == selectedId) it.copy(tagBinding = tag) else it
        }
    }

    fun updateSelectedComponentPlcTag(plcTag: String) {
        val selectedId = _selectedComponentId.value ?: return
        _components.value = _components.value.map {
            if (it.id == selectedId) it.copy(plcTagBinding = plcTag) else it
        }
    }

    fun updateSelectedComponentTimerDelay(seconds: Float) {
        val selectedId = _selectedComponentId.value ?: return
        _components.value = _components.value.map {
            if (it.id == selectedId) it.copy(delaySeconds = seconds) else it
        }
    }

    fun deleteSelectedComponent() {
        val id = _selectedComponentId.value ?: return
        pushHistoryState()
        _components.value = _components.value.filter { it.id != id }
        _wires.value = _wires.value.filter { it.fromComponentId != id && it.toComponentId != id }
        _selectedComponentId.value = null
    }

    fun addWire(fromComp: String, fromTerm: String, toComp: String, toTerm: String) {
        val exists = _wires.value.any {
            (it.fromComponentId == fromComp && it.fromTerminalId == fromTerm && it.toComponentId == toComp && it.toTerminalId == toTerm) ||
                    (it.fromComponentId == toComp && it.fromTerminalId == toTerm && it.toComponentId == fromComp && it.toTerminalId == fromTerm)
        }
        if (!exists) {
            pushHistoryState()
            val wire = WireConnection(
                id = "w_${UUID.randomUUID().toString().take(6)}",
                fromComponentId = fromComp,
                fromTerminalId = fromTerm,
                toComponentId = toComp,
                toTerminalId = toTerm
            )
            _wires.value = _wires.value + wire
        }
    }

    fun toggleComponentInteractiveState(compId: String) {
        _components.value = _components.value.map { comp ->
            if (comp.id == compId) {
                val toggled = !comp.isClosedOrPressed
                if (comp.plcTagBinding.startsWith("I")) {
                    val mem = _plcMemory.value
                    val updatedInputs = mem.inputs.toMutableMap().apply {
                        this[comp.plcTagBinding] = toggled
                    }
                    _plcMemory.value = mem.copy(inputs = updatedInputs)
                }
                comp.copy(isClosedOrPressed = toggled)
            } else comp
        }
    }

    fun toggleCircuitSimulation() {
        if (_isCircuitSimRunning.value) {
            stopCircuitSimulation()
        } else {
            startCircuitSimulation()
        }
    }

    fun executeSingleStepSimulation() {
        val result = circuitEngine.stepSimulation(_components.value, _wires.value, deltaSeconds = 0.05f)
        _components.value = result.updatedComponents
        _wires.value = result.updatedWires
        _activeCoils.value = result.energizedCoilTags
        _simulationStatusMessage.value = result.logMessage
    }

    private fun startCircuitSimulation() {
        _isCircuitSimRunning.value = true
        circuitLoopJob?.cancel()
        circuitLoopJob = viewModelScope.launch {
            while (isActive && _isCircuitSimRunning.value) {
                val delta = 0.05f * _simulationSpeedMultiplier.value
                val result = circuitEngine.stepSimulation(_components.value, _wires.value, deltaSeconds = delta)
                _components.value = result.updatedComponents
                _wires.value = result.updatedWires
                _activeCoils.value = result.energizedCoilTags
                _simulationStatusMessage.value = result.logMessage

                if (_isPlcRunning.value && plcLoopJob?.isActive != true) {
                    val plcResult = plcEngine.executeCycle(_ladderRungs.value, _plcMemory.value, cycleDeltaSeconds = delta)
                    _ladderRungs.value = plcResult.first
                    _plcMemory.value = plcResult.second
                }

                delay((50 / _simulationSpeedMultiplier.value).toLong().coerceAtLeast(10L))
            }
        }
    }

    private fun stopCircuitSimulation() {
        _isCircuitSimRunning.value = false
        circuitLoopJob?.cancel()
        _activeCoils.value = emptySet()
        _simulationStatusMessage.value = "شبیه‌سازی متوقف شد"
        _wires.value = _wires.value.map { it.copy(isEnergized = false) }
        _components.value = _components.value.map { comp ->
            val resetContact = when (comp.type) {
                ComponentType.CONTACTOR_NO_AUX,
                ComponentType.CONTACTOR_NC_AUX,
                ComponentType.TIMER_NO_CONTACT,
                ComponentType.TIMER_NC_CONTACT,
                ComponentType.MAIN_POWER_CONTACTS_3P -> false
                else -> comp.isClosedOrPressed
            }
            comp.copy(
                isEnergized = false,
                isClosedOrPressed = resetContact,
                currentTimerProgress = 0f,
                motorRotationDirection = com.example.model.MotorDirection.STOPPED
            )
        }
    }

    fun saveCurrentProject(title: String, desc: String, onLimitReached: (() -> Unit)? = null, onFinished: (() -> Unit)? = null) {
        val finalId = _currentProjectId.value.ifBlank { UUID.randomUUID().toString() }
        val isExisting = _savedProjects.value.any { it.id == finalId }
        if (!isExisting && !billingRepository.canCreateNewProject(_savedProjects.value.size)) {
            onLimitReached?.invoke()
            return
        }
        viewModelScope.launch {
            val compsJson = json.encodeToString(_components.value)
            val wiresJson = json.encodeToString(_wires.value)
            val finalTitle = title.ifBlank { _currentProjectTitle.value }
            val entity = CircuitProjectEntity(
                id = finalId,
                title = finalTitle,
                description = desc,
                componentsJson = compsJson,
                wiresJson = wiresJson,
                updatedAt = System.currentTimeMillis()
            )
            projectDao.insertOrUpdateProject(entity)
            _currentProjectId.value = finalId
            _currentProjectTitle.value = finalTitle
            _currentProjectDescription.value = desc
            onFinished?.invoke()
        }
    }

    fun duplicateProject(entity: CircuitProjectEntity, onLimitReached: (() -> Unit)? = null): Boolean {
        if (!billingRepository.canCreateNewProject(_savedProjects.value.size)) {
            onLimitReached?.invoke()
            return false
        }
        viewModelScope.launch {
            val newId = UUID.randomUUID().toString()
            val dup = entity.copy(
                id = newId,
                title = "${entity.title} (کپی)",
                updatedAt = System.currentTimeMillis()
            )
            projectDao.insertOrUpdateProject(dup)
        }
        return true
    }

    fun loadProject(entity: CircuitProjectEntity) {
        stopCircuitSimulation()
        pushHistoryState()
        val comps: List<CircuitComponent> = try {
            json.decodeFromString(entity.componentsJson)
        } catch (e: Exception) {
            emptyList()
        }
        val wiresList: List<WireConnection> = try {
            json.decodeFromString(entity.wiresJson)
        } catch (e: Exception) {
            emptyList()
        }
        _components.value = comps
        _wires.value = wiresList
        _currentProjectId.value = entity.id
        _currentProjectTitle.value = entity.title
        _currentProjectDescription.value = entity.description
        _selectedComponentId.value = null
        _currentScreen.value = AppNavScreen.CIRCUIT_DESIGNER
        fitToScreen()
    }

    fun deleteProject(id: String) {
        viewModelScope.launch {
            projectDao.deleteProject(id)
        }
    }

    fun exportProjectAsJson(): String {
        val project = CircuitProject(
            id = _currentProjectId.value,
            title = _currentProjectTitle.value,
            description = _currentProjectDescription.value,
            components = _components.value,
            wires = _wires.value,
            designerName = _currentProjectDesignerName.value
        )
        return json.encodeToString(project)
    }

    fun importProjectFromJson(jsonStr: String, onLimitReached: (() -> Unit)? = null): Boolean {
        if (!billingRepository.canCreateNewProject(_savedProjects.value.size)) {
            onLimitReached?.invoke()
            return false
        }
        return try {
            val proj = json.decodeFromString<CircuitProject>(jsonStr)
            stopCircuitSimulation()
            pushHistoryState()
            _components.value = proj.components
            _wires.value = proj.wires
            _currentProjectId.value = proj.id
            _currentProjectTitle.value = proj.title
            _currentProjectDescription.value = proj.description
            _currentProjectDesignerName.value = proj.designerName
            _selectedComponentId.value = null
            fitToScreen()
            true
        } catch (e: Exception) {
            false
        }
    }

    // خروجی PDF و PNG
    fun exportToPdf(context: Context): File {
        return ExportUtils.exportToPdf(
            context = context,
            components = _components.value,
            wires = _wires.value,
            projectTitle = _currentProjectTitle.value,
            designerName = _currentProjectDesignerName.value
        )
    }

    fun exportToPng(context: Context): File {
        return ExportUtils.exportToPng(
            context = context,
            components = _components.value,
            wires = _wires.value,
            projectTitle = _currentProjectTitle.value,
            designerName = _currentProjectDesignerName.value
        )
    }

    fun shareExport(context: Context, isPdf: Boolean, onError: ((Throwable) -> Unit)? = null) {
        viewModelScope.launch {
            try {
                val file = withContext(Dispatchers.IO) {
                    if (isPdf) exportToPdf(context) else exportToPng(context)
                }
                val mime = if (isPdf) "application/pdf" else "image/png"
                withContext(Dispatchers.Main) {
                    ExportUtils.shareExportedFile(context, file, mime)
                }
            } catch (t: Throwable) {
                withContext(Dispatchers.Main) {
                    onError?.invoke(t)
                }
            }
        }
    }

    // کنترل و ویرایش کامل PLC
    fun togglePlcSimulation() {
        if (_isPlcRunning.value) {
            _isPlcRunning.value = false
            plcLoopJob?.cancel()
            plcLoopJob = null
            _plcScanTimeMs.value = 0L
        } else {
            _isPlcRunning.value = true
            plcLoopJob?.cancel()
            plcLoopJob = viewModelScope.launch {
                while (isActive && _isPlcRunning.value) {
                    val start = System.currentTimeMillis()
                    val result = plcEngine.executeCycle(_ladderRungs.value, _plcMemory.value, cycleDeltaSeconds = 0.05f)
                    _ladderRungs.value = result.first
                    _plcMemory.value = result.second
                    _plcScanTimeMs.value = (System.currentTimeMillis() - start).coerceAtLeast(1L)
                    delay(50)
                }
            }
        }
    }

    fun stepPlcOnce() {
        val start = System.currentTimeMillis()
        val result = plcEngine.executeCycle(_ladderRungs.value, _plcMemory.value, cycleDeltaSeconds = 0.05f)
        _ladderRungs.value = result.first
        _plcMemory.value = result.second
        _plcScanTimeMs.value = (System.currentTimeMillis() - start).coerceAtLeast(1L)
    }

    fun resetPlcMemory() {
        plcEngine.resetState()
        _plcMemory.value = PlcMemory()
        _ladderRungs.value = _ladderRungs.value.map { rung ->
            rung.copy(
                contacts = rung.contacts.map { it.copy(isActive = false, currentValue = 0) },
                coils = rung.coils.map { it.copy(isActive = false, currentValue = 0) },
                parallelBranches = rung.parallelBranches.map { branch ->
                    branch.copy(
                        contacts = branch.contacts.map { it.copy(isActive = false, currentValue = 0) },
                        isPowerFlowing = false
                    )
                },
                isPowerFlowing = false
            )
        }
    }

    fun loadPlcTemplate(templateRungs: List<LadderRung>) {
        plcEngine.resetState()
        _plcMemory.value = PlcMemory()
        _ladderRungs.value = templateRungs
    }

    fun togglePlcInput(address: String) {
        val key = address.trim().uppercase()
        val mem = _plcMemory.value.copyDeep()
        val cur = mem.inputs[key] ?: false
        mem.inputs[key] = !cur
        _plcMemory.value = mem
    }

    fun setPlcInput(address: String, value: Boolean) {
        val key = address.trim().uppercase()
        val mem = _plcMemory.value.copyDeep()
        if ((mem.inputs[key] ?: false) != value) {
            mem.inputs[key] = value
            _plcMemory.value = mem
        }
    }

    fun togglePlcMarker(address: String) {
        val key = address.trim().uppercase()
        val mem = _plcMemory.value.copyDeep()
        mem.markers[key] = !(mem.markers[key] ?: false)
        _plcMemory.value = mem
    }

    fun resetPlcCounterOrTimer(address: String) {
        val key = address.trim().uppercase()
        plcEngine.resetAddress(key)
        val mem = _plcMemory.value.copyDeep()
        when {
            key.startsWith("T") -> mem.timers[key] = 0
            key.startsWith("C") -> mem.counters[key] = 0
        }
        _plcMemory.value = mem
        _ladderRungs.value = _ladderRungs.value.map { rung ->
            rung.copy(
                coils = rung.coils.map { elem ->
                    if (elem.address.equals(key, ignoreCase = true)) elem.copy(currentValue = 0, isActive = false)
                    else elem
                },
                contacts = rung.contacts.map { elem ->
                    if (elem.address.equals(key, ignoreCase = true)) elem.copy(isActive = false)
                    else elem
                }
            )
        }
    }

    fun addLadderRung() {
        val nextNum = _ladderRungs.value.size + 1
        val newRung = LadderRung(
            id = "rung_${UUID.randomUUID().toString().take(6)}",
            rungNumber = nextNum,
            comment = "رانگ شماره $nextNum",
            contacts = listOf(
                LadderElement("c_${UUID.randomUUID().toString().take(6)}", LadderElementType.NO_CONTACT, "I0.0", comment = "ورودی")
            ),
            coils = listOf(
                LadderElement("q_${UUID.randomUUID().toString().take(6)}", LadderElementType.NORMAL_COIL, "Q0.0", comment = "خروجی")
            )
        )
        _ladderRungs.value = (_ladderRungs.value + newRung).mapIndexed { idx, r -> r.copy(rungNumber = idx + 1) }
    }

    fun deleteLadderRung(rungId: String) {
        _ladderRungs.value = _ladderRungs.value
            .filter { it.id != rungId }
            .mapIndexed { idx, rung -> rung.copy(rungNumber = idx + 1) }
    }

    fun moveLadderRung(rungId: String, moveUp: Boolean) {
        val list = _ladderRungs.value.toMutableList()
        val idx = list.indexOfFirst { it.id == rungId }
        if (idx == -1) return
        val targetIdx = if (moveUp) idx - 1 else idx + 1
        if (targetIdx !in list.indices) return
        val item = list.removeAt(idx)
        list.add(targetIdx, item)
        _ladderRungs.value = list.mapIndexed { i, r -> r.copy(rungNumber = i + 1) }
    }

    fun duplicateLadderRung(rungId: String) {
        val list = _ladderRungs.value.toMutableList()
        val idx = list.indexOfFirst { it.id == rungId }
        if (idx == -1) return
        val orig = list[idx]
        val clone = orig.copy(
            id = "rung_${UUID.randomUUID().toString().take(6)}",
            comment = if (orig.comment.isNotBlank()) "${orig.comment} (کپی)" else "کپی رانگ",
            contacts = orig.contacts.map { it.copy(id = "el_${UUID.randomUUID().toString().take(6)}", isActive = false) },
            coils = orig.coils.map { it.copy(id = "el_${UUID.randomUUID().toString().take(6)}", isActive = false, currentValue = 0) },
            parallelBranches = orig.parallelBranches.map { br ->
                br.copy(
                    id = "br_${UUID.randomUUID().toString().take(6)}",
                    contacts = br.contacts.map { it.copy(id = "el_${UUID.randomUUID().toString().take(6)}", isActive = false) },
                    isPowerFlowing = false
                )
            },
            isPowerFlowing = false
        )
        list.add(idx + 1, clone)
        _ladderRungs.value = list.mapIndexed { i, r -> r.copy(rungNumber = i + 1) }
    }

    fun updateLadderRungComment(rungId: String, comment: String) {
        _ladderRungs.value = _ladderRungs.value.map { rung ->
            if (rung.id == rungId) rung.copy(comment = comment.trim()) else rung
        }
    }

    fun addElementToLadderRung(
        rungId: String,
        type: LadderElementType,
        address: String,
        isContact: Boolean,
        presetValue: Int = 5,
        comment: String = type.persianTitle
    ) {
        val cleanAddress = address.trim().uppercase().ifBlank { if (isContact) "I0.0" else "Q0.0" }
        _ladderRungs.value = _ladderRungs.value.map { rung ->
            if (rung.id == rungId) {
                val element = LadderElement(
                    id = "elem_${UUID.randomUUID().toString().take(6)}",
                    type = type,
                    address = cleanAddress,
                    comment = comment.ifBlank { type.persianTitle },
                    presetValue = presetValue.coerceIn(1, 999)
                )
                if (isContact) {
                    rung.copy(contacts = rung.contacts + element)
                } else {
                    rung.copy(coils = rung.coils + element)
                }
            } else rung
        }
    }

    fun updateLadderElement(
        rungId: String,
        elementId: String,
        branchId: String? = null,
        type: LadderElementType,
        address: String,
        presetValue: Int,
        comment: String
    ) {
        val cleanAddress = address.trim().uppercase()
        if (cleanAddress.isBlank()) return
        val safePreset = presetValue.coerceIn(1, 999)
        _ladderRungs.value = _ladderRungs.value.map { rung ->
            if (rung.id != rungId) {
                rung
            } else if (branchId != null) {
                rung.copy(
                    parallelBranches = rung.parallelBranches.map { br ->
                        if (br.id == branchId) {
                            br.copy(
                                contacts = br.contacts.map { el ->
                                    if (el.id == elementId) {
                                        el.copy(type = type, address = cleanAddress, presetValue = safePreset, comment = comment.trim())
                                    } else el
                                }
                            )
                        } else br
                    }
                )
            } else {
                rung.copy(
                    contacts = rung.contacts.map { el ->
                        if (el.id == elementId) {
                            el.copy(type = type, address = cleanAddress, presetValue = safePreset, comment = comment.trim())
                        } else el
                    },
                    coils = rung.coils.map { el ->
                        if (el.id == elementId) {
                            el.copy(type = type, address = cleanAddress, presetValue = safePreset, comment = comment.trim())
                        } else el
                    }
                )
            }
        }
    }

    fun deleteLadderElement(
        rungId: String,
        elementId: String,
        branchId: String? = null
    ) {
        _ladderRungs.value = _ladderRungs.value.map { rung ->
            if (rung.id != rungId) {
                rung
            } else if (branchId != null) {
                val updatedBranches = rung.parallelBranches.mapNotNull { br ->
                    if (br.id == branchId) {
                        val remaining = br.contacts.filter { it.id != elementId }
                        if (remaining.isEmpty()) null else br.copy(contacts = remaining)
                    } else br
                }
                rung.copy(parallelBranches = updatedBranches)
            } else {
                val remainingContacts = rung.contacts.filter { it.id != elementId }
                val maxIdx = (remainingContacts.size - 1).coerceAtLeast(0)
                val adjustedBranches = if (remainingContacts.isEmpty()) {
                    emptyList()
                } else {
                    rung.parallelBranches.map { br ->
                        val s = br.startIndex.coerceIn(0, maxIdx)
                        val e = (if (br.endIndex < 0) maxIdx else br.endIndex).coerceIn(s, maxIdx)
                        br.copy(startIndex = s, endIndex = e)
                    }
                }
                rung.copy(
                    contacts = remainingContacts,
                    coils = rung.coils.filter { it.id != elementId },
                    parallelBranches = adjustedBranches
                )
            }
        }
    }

    fun addParallelBranch(
        rungId: String,
        startIndex: Int,
        endIndex: Int,
        type: LadderElementType,
        address: String,
        comment: String = ""
    ) {
        val cleanAddress = address.trim().uppercase().ifBlank { "Q0.0" }
        _ladderRungs.value = _ladderRungs.value.map { rung ->
            if (rung.id == rungId) {
                val maxIdx = (rung.contacts.size - 1).coerceAtLeast(0)
                val s = startIndex.coerceIn(0, maxIdx)
                val e = endIndex.coerceIn(s, maxIdx)
                val branch = LadderBranch(
                    id = "br_${UUID.randomUUID().toString().take(6)}",
                    contacts = listOf(
                        LadderElement(
                            id = "el_${UUID.randomUUID().toString().take(6)}",
                            type = type,
                            address = cleanAddress,
                            comment = comment.ifBlank { "شاخه موازی" }
                        )
                    ),
                    startIndex = s,
                    endIndex = e
                )
                rung.copy(parallelBranches = rung.parallelBranches + branch)
            } else rung
        }
    }

    fun deleteParallelBranch(rungId: String, branchId: String) {
        _ladderRungs.value = _ladderRungs.value.map { rung ->
            if (rung.id == rungId) {
                rung.copy(parallelBranches = rung.parallelBranches.filter { it.id != branchId })
            } else rung
        }
    }

    override fun onCleared() {
        super.onCleared()
        billingRepository.unbind(getApplication())
    }
}
