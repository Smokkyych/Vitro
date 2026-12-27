package com.smokkych.glassdocs

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.smokkych.glassdocs.core.files.CoreLocale
import com.smokkych.glassdocs.core.files.DocumentFormat
import com.smokkych.glassdocs.core.files.DocumentItem
import com.smokkych.glassdocs.core.files.FileSafetyUtils
import com.smokkych.glassdocs.core.ui.GlassDocsTheme
import com.smokkych.glassdocs.core.ui.LocalIsDarkTheme
import com.smokkych.glassdocs.core.ui.PageReadingMode
import com.smokkych.glassdocs.engine.pdf.PdfInkStroke
import com.smokkych.glassdocs.ui.GlassDocsRoot
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class ViewerRetainedState(
    val documentId: String,
    val isEditing: Boolean = false,
    val isDirty: Boolean = false,
    val textContent: String? = null,
    val largeTextChunkIndex: Int = 0,
    val currentPdfPage: Int = 0,
    val pdfPassword: String? = null,
    val pdfPendingInkPage: Int? = null,
    val pdfPendingInkStrokes: List<PdfInkStroke> = emptyList(),
    val officeActivePart: Int = 0,
    val officeVisibleIndex: Int = 0,
    val officePassword: String? = null
)

sealed class StudioLaunchRequest {
    data class OpenPdfTool(val toolId: String, val document: DocumentItem? = null) : StudioLaunchRequest()
    data class ConvertDocument(val document: DocumentItem) : StudioLaunchRequest()
}

data class StudioConversionState(
    val isConverting: Boolean = false,
    val convertingLabel: String? = null,
    val conversionError: String? = null,
    val convertedResultPath: String? = null,
    val convertedResultFormatName: String? = null,
    val savedMessage: String? = null,
    val pendingPasswordSource: Pair<DocumentItem, DocumentFormat>? = null,
    val wrongPassword: Boolean = false
)

data class ToolkitRunState(
    val toolId: String? = null,
    val isBusy: Boolean = false,
    val busyLabel: String? = null,
    val errorMsg: String? = null,
    val statusMsg: String? = null,
    val singlePdfResult: Pair<File, String>? = null,
    val exportedImages: List<File> = emptyList(),
    val exportedImgAlbum: String = "PDF",
    val splitPdfFiles: List<File> = emptyList()
)

/**
 * Activity-scoped ViewModel surviving configuration changes (rotation, font scale, night mode)
 * so the active tab, open document, Studio conversions, PDF toolkit jobs, and in-progress edits are never lost.
 */
class MainNavViewModel : ViewModel() {
    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _activeDocument = MutableStateFlow<DocumentItem?>(null)
    val activeDocument: StateFlow<DocumentItem?> = _activeDocument.asStateFlow()

    private val _pendingStudioRequest = MutableStateFlow<StudioLaunchRequest?>(null)
    val pendingStudioRequest: StateFlow<StudioLaunchRequest?> = _pendingStudioRequest.asStateFlow()

    private val _studioConversionState = MutableStateFlow(StudioConversionState())
    val studioConversionState: StateFlow<StudioConversionState> = _studioConversionState.asStateFlow()

    private val _toolkitRunState = MutableStateFlow(ToolkitRunState())
    val toolkitRunState: StateFlow<ToolkitRunState> = _toolkitRunState.asStateFlow()

    private var studioConversionJob: Job? = null
    private var toolkitJob: Job? = null

    @Volatile
    var retainedViewerState: ViewerRetainedState? = null

    @Volatile
    var pendingRotationBackupJob: Job? = null

    fun selectTab(index: Int) {
        _selectedTab.value = index.coerceIn(0, 2)
    }

    fun openPdfTool(toolId: String, document: DocumentItem? = null) {
        retainedViewerState = null
        _activeDocument.value = null
        _selectedTab.value = 1
        _pendingStudioRequest.value = StudioLaunchRequest.OpenPdfTool(toolId, document)
    }

    fun openConverterForDocument(document: DocumentItem) {
        retainedViewerState = null
        _activeDocument.value = null
        _selectedTab.value = 1
        _pendingStudioRequest.value = StudioLaunchRequest.ConvertDocument(document)
    }

    fun consumePendingStudioRequest() {
        _pendingStudioRequest.value = null
    }

    fun updateStudioConversion(transform: (StudioConversionState) -> StudioConversionState) {
        _studioConversionState.update(transform)
    }

    fun cancelStudioConversion(clearAll: Boolean = true) {
        studioConversionJob?.cancel()
        studioConversionJob = null
        if (clearAll) {
            _studioConversionState.value = StudioConversionState()
        } else {
            _studioConversionState.update { it.copy(isConverting = false, convertingLabel = null) }
        }
    }

    fun launchStudioConversion(label: String, block: suspend () -> Unit) {
        if (_studioConversionState.value.isConverting) return
        studioConversionJob?.cancel()
        var jobRef: Job? = null
        jobRef = viewModelScope.launch {
            _studioConversionState.update {
                it.copy(
                    isConverting = true,
                    convertingLabel = label,
                    conversionError = null,
                    savedMessage = null,
                    convertedResultPath = null,
                    convertedResultFormatName = null
                )
            }
            try {
                block()
            } finally {
                if (studioConversionJob === jobRef) {
                    studioConversionJob = null
                    _studioConversionState.update { it.copy(isConverting = false, convertingLabel = null) }
                }
            }
        }
        studioConversionJob = jobRef
    }

    fun updateToolkitState(toolId: String, transform: (ToolkitRunState) -> ToolkitRunState) {
        _toolkitRunState.update { current ->
            val base = if (current.toolId == toolId) current else ToolkitRunState(toolId = toolId)
            transform(base).copy(toolId = toolId)
        }
    }

    fun resetToolkitState(toolId: String, cancelRunning: Boolean = false) {
        if (cancelRunning && _toolkitRunState.value.toolId == toolId) {
            toolkitJob?.cancel()
            toolkitJob = null
        }
        if (_toolkitRunState.value.toolId == toolId || cancelRunning) {
            _toolkitRunState.value = ToolkitRunState(toolId = toolId)
        }
    }

    fun launchToolkitTask(
        toolId: String,
        busyLabel: String,
        clearResults: Boolean = true,
        block: suspend () -> Unit
    ) {
        if (_toolkitRunState.value.isBusy) return
        toolkitJob?.cancel()
        var jobRef: Job? = null
        jobRef = viewModelScope.launch {
            _toolkitRunState.update { current ->
                val base = if (current.toolId == toolId) current else ToolkitRunState(toolId = toolId)
                if (clearResults) {
                    ToolkitRunState(
                        toolId = toolId,
                        isBusy = true,
                        busyLabel = busyLabel
                    )
                } else {
                    base.copy(
                        toolId = toolId,
                        isBusy = true,
                        busyLabel = busyLabel,
                        errorMsg = null,
                        statusMsg = null
                    )
                }
            }
            try {
                block()
            } finally {
                if (toolkitJob === jobRef) {
                    toolkitJob = null
                    _toolkitRunState.update { current ->
                        if (current.toolId == toolId) current.copy(isBusy = false, busyLabel = null) else current
                    }
                }
            }
        }
        toolkitJob = jobRef
    }

    fun launchStudioWork(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }

    fun openDocument(item: DocumentItem) {
        if (_activeDocument.value?.id != item.id) {
            retainedViewerState = null
        }
        _activeDocument.value = item
    }

    fun closeDocument() {
        retainedViewerState = null
        _activeDocument.value = null
    }
}

class MainActivity : ComponentActivity() {

    private val incomingUriFlow = MutableStateFlow<Uri?>(null)
    private val blockedUriWarningFlow = MutableStateFlow(false)
    private lateinit var navViewModel: MainNavViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        navViewModel = ViewModelProvider(this)[MainNavViewModel::class.java]
        if (savedInstanceState == null) {
            handleViewIntent(intent)
        }

        val container = (application as GlassDocsApp).container

        setContent {
            val themeConfig by container.themeRepository.config.collectAsState()
            val activeDocument by navViewModel.activeDocument.collectAsState()
            val incomingUri by incomingUriFlow.collectAsState()
            val blockedUriWarning by blockedUriWarningFlow.collectAsState()

            LaunchedEffect(themeConfig.appLanguage) {
                CoreLocale.isEnglish = themeConfig.appLanguage.isEnglish()
            }

            GlassDocsTheme(
                config = themeConfig,
                customFontManager = container.customFontManager
            ) {
                val isDark = LocalIsDarkTheme.current
                // Match status/nav bar icon polarity to the open document page mode when viewing a file
                val systemBarsDark = if (activeDocument != null) {
                    themeConfig.pageMode == PageReadingMode.SMART_DARK
                } else {
                    isDark
                }
                LaunchedEffect(systemBarsDark) {
                    enableEdgeToEdge(
                        statusBarStyle = if (systemBarsDark) {
                            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(
                                android.graphics.Color.TRANSPARENT,
                                android.graphics.Color.TRANSPARENT
                            )
                        },
                        navigationBarStyle = if (systemBarsDark) {
                            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(
                                android.graphics.Color.TRANSPARENT,
                                android.graphics.Color.TRANSPARENT
                            )
                        }
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        window.isNavigationBarContrastEnforced = false
                    }
                }

                GlassDocsRoot(
                    container = container,
                    navViewModel = navViewModel,
                    incomingUri = incomingUri,
                    blockedUriWarning = blockedUriWarning,
                    onIncomingUriConsumed = { incomingUriFlow.value = null },
                    onBlockedWarningConsumed = { blockedUriWarningFlow.value = false }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleViewIntent(intent)
    }

    private fun handleViewIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_VIEW) {
            intent.data?.let { uri ->
                if (FileSafetyUtils.isSafeIncomingUri(this, uri)) {
                    incomingUriFlow.value = uri
                } else {
                    blockedUriWarningFlow.value = true
                }
            }
        }
    }
}
