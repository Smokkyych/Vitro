package com.smokkych.glassdocs.ui

import android.net.Uri
import android.provider.DocumentsContract
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.net.toUri
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smokkych.glassdocs.AppContainer
import com.smokkych.glassdocs.MainNavViewModel
import com.smokkych.glassdocs.ToolkitRunState
import com.smokkych.glassdocs.core.files.DocumentFormat
import com.smokkych.glassdocs.core.files.DocumentItem
import com.smokkych.glassdocs.core.files.DocumentSource
import com.smokkych.glassdocs.core.files.FileRepository
import com.smokkych.glassdocs.core.files.FileSafetyUtils
import com.smokkych.glassdocs.core.files.mergeLibraryDocuments
import com.smokkych.glassdocs.core.files.suspendRunCatching
import com.smokkych.glassdocs.core.ui.AdaptiveLinearProgressIndicator
import com.smokkych.glassdocs.core.ui.AdaptiveLoadingIndicator
import com.smokkych.glassdocs.core.ui.AdaptiveSectionCard
import com.smokkych.glassdocs.core.ui.AdaptiveTextField
import com.smokkych.glassdocs.core.ui.LocalCustomFontManager
import com.smokkych.glassdocs.core.ui.LocalIsEnglish
import com.smokkych.glassdocs.core.ui.LocalModalHost
import com.smokkych.glassdocs.core.ui.LocalThemeConfig
import com.smokkych.glassdocs.core.ui.SurfaceGlassContainer
import com.smokkych.glassdocs.core.ui.adaptiveChipCornerDp
import com.smokkych.glassdocs.core.ui.adaptiveCornerDp
import com.smokkych.glassdocs.core.ui.adaptiveGroupedItems
import com.smokkych.glassdocs.core.ui.loc
import com.smokkych.glassdocs.engine.pdf.PdfCompressionLevel
import com.smokkych.glassdocs.engine.pdf.PdfDocumentSession
import com.smokkych.glassdocs.engine.pdf.PdfImageExportFormat
import com.smokkych.glassdocs.engine.pdf.PdfOpenResult
import com.smokkych.glassdocs.engine.pdf.PdfPageEditOp
import com.smokkych.glassdocs.engine.pdf.PdfToolkit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream

enum class PdfToolkitTool(
    val id: String,
    val title: String,
    val titleEn: String,
    val sourceBadge: String,
    val targetBadge: String,
    val subtitle: String,
    val subtitleEn: String,
    val sourceColor: Color,
    val targetColor: Color
) {
    IMAGES_TO_PDF(
        id = "img_to_pdf",
        title = "Фото в PDF",
        titleEn = "Images to PDF",
        sourceBadge = "IMG",
        targetBadge = "PDF",
        subtitle = "JPG, PNG, WebP → PDF",
        subtitleEn = "JPG, PNG, WebP → PDF",
        sourceColor = Color(0xFF8B5CF6),
        targetColor = Color(0xFFDC2626)
    ),
    PDF_TO_IMAGES(
        id = "pdf_to_img",
        title = "PDF в изображения",
        titleEn = "PDF to images",
        sourceBadge = "PDF",
        targetBadge = "IMG",
        subtitle = "Страницы в PNG / JPG",
        subtitleEn = "Pages to PNG / JPG",
        sourceColor = Color(0xFFDC2626),
        targetColor = Color(0xFF8B5CF6)
    ),
    MERGE_PDF(
        id = "merge_pdf",
        title = "Слияние PDF",
        titleEn = "Merge PDF",
        sourceBadge = "PDF+",
        targetBadge = "PDF",
        subtitle = "Объединить 2+ файла",
        subtitleEn = "Combine 2+ files",
        sourceColor = Color(0xFFEA580C),
        targetColor = Color(0xFFDC2626)
    ),
    SPLIT_PDF(
        id = "split_pdf",
        title = "Разделение PDF",
        titleEn = "Split PDF",
        sourceBadge = "PDF",
        targetBadge = "1,2…",
        subtitle = "Извлечь или разбить",
        subtitleEn = "Extract or split pages",
        sourceColor = Color(0xFFDC2626),
        targetColor = Color(0xFF0EA5E9)
    ),
    COMPRESS_PDF(
        id = "compress_pdf",
        title = "Сжать PDF",
        titleEn = "Compress PDF",
        sourceBadge = "PDF",
        targetBadge = "↓%",
        subtitle = "Уменьшить размер файла",
        subtitleEn = "Reduce file size",
        sourceColor = Color(0xFFDC2626),
        targetColor = Color(0xFF059669)
    ),
    ORGANIZE_PDF(
        id = "organize_pdf",
        title = "Страницы PDF",
        titleEn = "PDF pages",
        sourceBadge = "PDF",
        targetBadge = "↻⇅",
        subtitle = "Поворот и порядок",
        subtitleEn = "Rotate & reorder",
        sourceColor = Color(0xFFDC2626),
        targetColor = Color(0xFF0284C7)
    );

    fun title(en: Boolean): String = if (en) titleEn else title
    fun subtitle(en: Boolean): String = if (en) subtitleEn else subtitle
}

@Composable
internal fun PdfToolkitPresetCard(
    tool: PdfToolkitTool,
    cornerRadius: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    elevated: Boolean = false
) {
    val isEn = LocalIsEnglish.current
    SurfaceGlassContainer(
        shape = RoundedCornerShape(cornerRadius),
        lightweight = !elevated,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(tool.sourceColor)
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = tool.sourceBadge,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(tool.targetColor)
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = tool.targetBadge,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(
                text = tool.title(isEn),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = tool.subtitle(isEn),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

internal fun encodeDocItem(item: DocumentItem): List<String> = listOf(
    item.id,
    item.source.rawId,
    item.displayName,
    item.format.name,
    item.sizeBytes.toString(),
    item.lastModifiedMs.toString(),
    item.originLabel
)

internal fun decodeDocItem(fields: List<String>, offset: Int): DocumentItem? {
    if (offset + 6 >= fields.size) return null
    val fmt = runCatching { DocumentFormat.valueOf(fields[offset + 3]) }.getOrDefault(DocumentFormat.PDF)
    return DocumentItem(
        id = fields[offset],
        source = DocumentSource.parse(fields[offset + 1]),
        displayName = fields[offset + 2],
        format = fmt,
        sizeBytes = fields[offset + 4].toLongOrNull() ?: 0L,
        lastModifiedMs = fields[offset + 5].toLongOrNull() ?: 0L,
        originLabel = fields[offset + 6]
    )
}

internal val NullableDocumentItemSaver = listSaver<DocumentItem?, String>(
    save = { doc -> doc?.let(::encodeDocItem) ?: emptyList() },
    restore = { fields -> decodeDocItem(fields, 0) }
)

private fun friendlyPdfError(err: Throwable, isEn: Boolean, fallbackRu: String, fallbackEn: String): String {
    val msg = err.localizedMessage.orEmpty()
    return if (msg.contains("password", ignoreCase = true) || msg.contains("decrypt", ignoreCase = true)) {
        loc(isEn, "PDF защищён паролем", "PDF is password-protected")
    } else {
        msg.ifBlank { loc(isEn, fallbackRu, fallbackEn) }
    }
}

private data class OrganizerPageItem(
    val uid: Int,
    val originalIndex: Int,
    val extraRotation: Int = 0
)

@Composable
internal fun PdfToolkitStepScreen(
    tool: PdfToolkitTool,
    container: AppContainer,
    navViewModel: MainNavViewModel,
    initialDocument: DocumentItem? = null,
    onBack: () -> Unit,
    onOpenDocument: (DocumentItem) -> Unit,
    topExtraPadding: Dp,
    bottomExtraPadding: Dp
) {
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    val config = LocalThemeConfig.current
    val isEn = LocalIsEnglish.current
    val scope = rememberCoroutineScope()
    val recents by container.fileRepository.recents.collectAsState()
    val scanned by container.fileRepository.scannedFiles.collectAsState()
    val rawTkState by navViewModel.toolkitRunState.collectAsState()
    val tkState = if (rawTkState.toolId == tool.id) rawTkState else ToolkitRunState(toolId = tool.id)

    val modalHost = LocalModalHost.current
    BackHandler(enabled = modalHost?.isShowing != true, onBack = onBack)

    val sectionGap = config.uiDensity.listSpacingDp.dp
    val cardCorner = adaptiveCornerDp(config)
    val chipCorner = adaptiveChipCornerDp(config)

    var searchQuery by rememberSaveable(tool.id) { mutableStateOf("") }
    val isBusy = tkState.isBusy
    val busyLabel = tkState.busyLabel
    val errorMsg = tkState.errorMsg
    val statusMsg = tkState.statusMsg
    val singlePdfResult = tkState.singlePdfResult?.takeIf { it.first.exists() }
    val exportedImages = remember(tkState.exportedImages) { tkState.exportedImages.filter { it.exists() } }
    val exportedImgAlbum = tkState.exportedImgAlbum
    val splitPdfFiles = remember(tkState.splitPdfFiles) { tkState.splitPdfFiles.filter { it.exists() } }

    fun setErrorMsg(msg: String?) = navViewModel.updateToolkitState(tool.id) { it.copy(errorMsg = msg) }
    fun setStatusMsg(msg: String?) = navViewModel.updateToolkitState(tool.id) { it.copy(statusMsg = msg) }
    fun setSinglePdfResult(res: Pair<File, String>?) = navViewModel.updateToolkitState(tool.id) { it.copy(singlePdfResult = res) }

    // Tool-specific inputs (all preserved across rotation)
    val selectedImages = rememberSaveable(
        tool.id,
        saver = listSaver(
            save = { list -> list.flatMap { listOf(it.first.toString(), it.second) } },
            restore = { flat ->
                mutableStateListOf<Pair<Uri, String>>().apply {
                    var i = 0
                    while (i + 1 < flat.size) {
                        add(flat[i].toUri() to flat[i + 1])
                        i += 2
                    }
                }
            }
        )
    ) { mutableStateListOf<Pair<Uri, String>>() }
    var fitToA4 by rememberSaveable(tool.id) { mutableStateOf(false) }

    var nextMergeUid by rememberSaveable(tool.id) { mutableLongStateOf(1L) }
    val mergeQueue = rememberSaveable(
        tool.id,
        saver = listSaver(
            save = { list -> list.flatMap { (uid, doc) -> listOf(uid.toString()) + encodeDocItem(doc) } },
            restore = { flat ->
                mutableStateListOf<Pair<Long, DocumentItem>>().apply {
                    var i = 0
                    while (i + 7 < flat.size) {
                        val uid = flat[i].toLongOrNull() ?: (i.toLong() + 1L)
                        decodeDocItem(flat, i + 1)?.let { add(uid to it) }
                        i += 8
                    }
                }
            }
        )
    ) { mutableStateListOf<Pair<Long, DocumentItem>>() }

    var selectedSourcePdf by rememberSaveable(tool.id, stateSaver = NullableDocumentItemSaver) {
        mutableStateOf(null)
    }
    var sourcePdfPageCount by rememberSaveable(tool.id) { mutableIntStateOf(0) }
    var sourcePdfLoadFailed by remember(tool) { mutableStateOf(false) }
    var imgFormat by rememberSaveable(tool.id) { mutableStateOf(PdfImageExportFormat.PNG) }
    var highQualityImg by rememberSaveable(tool.id) { mutableStateOf(false) }
    var pageRangeSpec by rememberSaveable(tool.id) { mutableStateOf("") }
    var splitEveryPage by rememberSaveable(tool.id) { mutableStateOf(false) }
    var compressLevel by rememberSaveable(tool.id) { mutableStateOf(PdfCompressionLevel.BALANCED) }

    var organizerLoadedDocId by rememberSaveable(tool.id) { mutableStateOf<String?>(null) }
    val organizerPages = rememberSaveable(
        tool.id,
        saver = listSaver(
            save = { list -> list.flatMap { listOf(it.uid, it.originalIndex, it.extraRotation) } },
            restore = { flat ->
                mutableStateListOf<OrganizerPageItem>().apply {
                    var i = 0
                    while (i + 2 < flat.size) {
                        add(OrganizerPageItem(uid = flat[i], originalIndex = flat[i + 1], extraRotation = flat[i + 2]))
                        i += 3
                    }
                }
            }
        )
    ) { mutableStateListOf<OrganizerPageItem>() }
    val organizerThumbnails = remember(tool.id) { mutableStateMapOf<Int, ImageBitmap>() }
    var loadingThumbnails by remember(tool.id) { mutableStateOf(false) }
    var consumedInitialDocId by rememberSaveable(tool.id) { mutableStateOf<String?>(null) }

    fun selectSourcePdf(doc: DocumentItem?) {
        selectedSourcePdf = doc
        sourcePdfPageCount = 0
        sourcePdfLoadFailed = false
        navViewModel.resetToolkitState(tool.id)
        pageRangeSpec = ""
        organizerLoadedDocId = null
        organizerPages.clear()
        organizerThumbnails.clear()
        if (doc == null) {
            consumedInitialDocId = null
        }
    }

    // Pre-fill tool automatically when launched via "with this file" handoff from Library / Viewer
    LaunchedEffect(tool.id, initialDocument?.id) {
        val pre = initialDocument ?: return@LaunchedEffect
        if (pre.format != DocumentFormat.PDF || consumedInitialDocId == pre.id) return@LaunchedEffect
        consumedInitialDocId = pre.id
        if (tool == PdfToolkitTool.MERGE_PDF) {
            if (mergeQueue.none { it.second.id == pre.id }) {
                mergeQueue.add(nextMergeUid++ to pre)
            }
        } else if (tool != PdfToolkitTool.IMAGES_TO_PDF) {
            selectSourcePdf(pre)
        }
    }

    // Load page count (and progressive page thumbnails for ORGANIZE_PDF) when a PDF is chosen
    LaunchedEffect(selectedSourcePdf?.id, tool.id) {
        val doc = selectedSourcePdf ?: run {
            sourcePdfPageCount = 0
            sourcePdfLoadFailed = false
            organizerLoadedDocId = null
            organizerPages.clear()
            organizerThumbnails.clear()
            loadingThumbnails = false
            return@LaunchedEffect
        }
        val preserveSavedOrganizer = tool == PdfToolkitTool.ORGANIZE_PDF &&
            organizerLoadedDocId == doc.id &&
            organizerPages.isNotEmpty()
        sourcePdfLoadFailed = false
        if (!preserveSavedOrganizer) {
            sourcePdfPageCount = 0
            organizerPages.clear()
        }
        organizerThumbnails.clear()
        loadingThumbnails = tool == PdfToolkitTool.ORGANIZE_PDF
        var tempWsHash: String? = null
        try {
            suspendRunCatching {
                val ws = container.workspaceManager.openEphemeralWorkspace(doc)
                tempWsHash = ws.docHash
                if (tool == PdfToolkitTool.ORGANIZE_PDF) {
                    val opened = PdfDocumentSession.open(appContext, ws.workingFile)
                    val session = when (opened) {
                        is PdfOpenResult.Success -> opened.session
                        is PdfOpenResult.PasswordRequired -> throw SecurityException("password")
                    }
                    try {
                        val total = session.pageCount
                        withContext(Dispatchers.Main) {
                            sourcePdfPageCount = total
                            if (!preserveSavedOrganizer) {
                                organizerPages.clear()
                                for (i in 0 until total) {
                                    organizerPages.add(OrganizerPageItem(uid = i, originalIndex = i, extraRotation = 0))
                                }
                                organizerLoadedDocId = doc.id
                            } else {
                                organizerPages.removeAll { it.originalIndex !in 0 until total }
                            }
                        }
                        val thumbLimit = total.coerceAtMost(48)
                        for (i in 0 until thumbLimit) {
                            val bmp = session.renderPageForExport(i, targetWidthPx = 220, maxHeightPx = 360)
                            val img = bmp.asImageBitmap()
                            withContext(Dispatchers.Main) {
                                organizerThumbnails[i] = img
                            }
                        }
                        total
                    } finally {
                        session.close()
                    }
                } else {
                    PdfToolkit.readPageCount(appContext, ws.workingFile)
                }
            }.onSuccess { count ->
                sourcePdfPageCount = count
                if (count <= 0) {
                    sourcePdfLoadFailed = true
                    setErrorMsg(loc(isEn, "PDF не содержит страниц", "PDF has no pages"))
                }
            }.onFailure { err ->
                sourcePdfLoadFailed = true
                setErrorMsg(friendlyPdfError(err, isEn, "Не удалось прочитать PDF", "Failed to read PDF"))
            }
        } finally {
            loadingThumbnails = false
            tempWsHash?.let { hash ->
                container.applicationScope.launch {
                    container.workspaceManager.cleanWorkspace(hash)
                }
            }
        }
    }

    val pdfCandidates = remember(recents, scanned, searchQuery) {
        val merged = mergeLibraryDocuments(recents, scanned).filter { it.format == DocumentFormat.PDF }
        val q = searchQuery.trim()
        if (q.isEmpty()) merged
        else merged.filter { it.displayName.contains(q, ignoreCase = true) }
    }

    val saveSinglePdfContract = remember { PersistableCreateDocument("application/pdf") }
    val saveSinglePdfLauncher = rememberLauncherForActivityResult(
        contract = saveSinglePdfContract
    ) { targetUri: Uri? ->
        val res = singlePdfResult ?: return@rememberLauncherForActivityResult
        if (targetUri != null) {
            navViewModel.launchStudioWork {
                suspendRunCatching {
                    container.fileRepository.persistUriPermission(targetUri)
                    withContext(Dispatchers.IO) {
                        FileSafetyUtils.openWriteStream(appContext.contentResolver, targetUri)?.use { out ->
                            FileInputStream(res.first).use { inp ->
                                inp.copyTo(out)
                                out.flush()
                            }
                        } ?: error(loc(isEn, "Не удалось открыть файл для записи", "Unable to open file for writing"))
                    }
                    val resolved = container.fileRepository.resolveDocumentFromUri(targetUri, persistPermission = true)
                    container.fileRepository.recordOpened(resolved)
                    setStatusMsg(loc(isEn, "Сохранено: ${resolved.displayName}", "Saved: ${resolved.displayName}"))
                }.onFailure { err ->
                    setErrorMsg(err.localizedMessage ?: loc(isEn, "Не удалось сохранить PDF", "Failed to save PDF"))
                }
            }
        }
    }

    val saveSplitFolderContract = remember { ActivityResultContracts.OpenDocumentTree() }
    val saveSplitFolderLauncher = rememberLauncherForActivityResult(
        contract = saveSplitFolderContract
    ) { treeUri: Uri? ->
        val filesSnapshot = splitPdfFiles.toList()
        if (treeUri != null && filesSnapshot.isNotEmpty()) {
            navViewModel.launchToolkitTask(
                toolId = tool.id,
                busyLabel = loc(isEn, "Сохранение ${filesSnapshot.size} файлов...", "Saving ${filesSnapshot.size} files..."),
                clearResults = false
            ) {
                suspendRunCatching {
                    val savedCount = withContext(Dispatchers.IO) {
                        val resolver = appContext.contentResolver
                        val parentDocUri = DocumentsContract.buildDocumentUriUsingTree(
                            treeUri,
                            DocumentsContract.getTreeDocumentId(treeUri)
                        )
                        var ok = 0
                        for (file in filesSnapshot) {
                            val created = DocumentsContract.createDocument(
                                resolver,
                                parentDocUri,
                                "application/pdf",
                                file.name
                            ) ?: continue
                            val out = FileSafetyUtils.openWriteStream(resolver, created)
                            if (out == null) {
                                runCatching { DocumentsContract.deleteDocument(resolver, created) }
                                continue
                            }
                            out.use { stream ->
                                FileInputStream(file).use { inp -> inp.copyTo(stream) }
                                stream.flush()
                            }
                            ok++
                        }
                        ok
                    }
                    if (savedCount == 0) {
                        setErrorMsg(loc(isEn, "Не удалось сохранить файлы", "Failed to save files"))
                    } else {
                        setStatusMsg(
                            loc(
                                isEn,
                                "Сохранено $savedCount из ${filesSnapshot.size} файлов",
                                "Saved $savedCount of ${filesSnapshot.size} files"
                            )
                        )
                    }
                }.onFailure { err ->
                    setErrorMsg(err.localizedMessage ?: loc(isEn, "Не удалось сохранить файлы", "Failed to save files"))
                }
            }
        }
    }

    val pickImagesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            scope.launch {
                suspendRunCatching {
                    withContext(Dispatchers.IO) {
                        uris.map { uri ->
                            runCatching { container.fileRepository.persistUriPermission(uri) }
                            uri to (FileRepository.queryDisplayName(appContext, uri) ?: "image.jpg")
                        }
                    }
                }.onSuccess { resolved ->
                    resolved.forEach { pair ->
                        if (selectedImages.none { it.first == pair.first }) {
                            selectedImages.add(pair)
                        }
                    }
                    setErrorMsg(null)
                    setSinglePdfResult(null)
                }.onFailure { err ->
                    setErrorMsg(err.localizedMessage ?: loc(isEn, "Не удалось добавить изображения", "Failed to add images"))
                }
            }
        }
    }

    val pickMultiplePdfsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            scope.launch {
                suspendRunCatching {
                    var added = 0
                    for (uri in uris) {
                        val doc = container.fileRepository.resolveDocumentFromUri(uri, persistPermission = true)
                        if (doc.format == DocumentFormat.PDF) {
                            mergeQueue.add(nextMergeUid++ to doc)
                            added++
                        }
                    }
                    added
                }.onSuccess { added ->
                    if (added == 0) {
                        setErrorMsg(loc(isEn, "Среди выбранных файлов нет PDF", "No PDF files selected"))
                    } else {
                        setErrorMsg(null)
                        setSinglePdfResult(null)
                    }
                }.onFailure { err ->
                    setErrorMsg(err.localizedMessage ?: loc(isEn, "Не удалось открыть выбранные PDF", "Failed to open selected PDFs"))
                }
            }
        }
    }

    val pickSinglePdfContract = remember { PersistableOpenDocument() }
    val pickSinglePdfLauncher = rememberLauncherForActivityResult(
        contract = pickSinglePdfContract
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                suspendRunCatching {
                    container.fileRepository.resolveDocumentFromUri(uri, persistPermission = true)
                }.onSuccess { doc ->
                    if (doc.format != DocumentFormat.PDF) {
                        setErrorMsg(
                            loc(
                                isEn,
                                "Выберите PDF-файл (выбран ${doc.badgeLabel()})",
                                "Please select a PDF file (selected ${doc.badgeLabel()})"
                            )
                        )
                    } else {
                        selectSourcePdf(doc)
                    }
                }.onFailure { err ->
                    setErrorMsg(err.localizedMessage ?: loc(isEn, "Не удалось открыть PDF", "Failed to open PDF"))
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp + topExtraPadding,
            bottom = bottomExtraPadding
        ),
        verticalArrangement = Arrangement.spacedBy(sectionGap)
    ) {
        // Header with Back button
        item(key = "tk_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SurfaceGlassContainer(
                    shape = RoundedCornerShape(chipCorner),
                    lightweight = true,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .size(48.dp)
                        .clickable(role = Role.Button, onClick = onBack)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = loc("Назад", "Back"),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tool.title(isEn),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = tool.subtitle(isEn),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Busy / Error / Result status banner
        if (isBusy || errorMsg != null || singlePdfResult != null || exportedImages.isNotEmpty() || splitPdfFiles.isNotEmpty() || statusMsg != null) {
            item(key = "tk_status") {
                AdaptiveSectionCard {
                    if (isBusy) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AdaptiveLoadingIndicator(size = 20.dp, strokeWidth = 2.2.dp)
                                Text(
                                    text = busyLabel ?: loc("Обработка...", "Processing..."),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            AdaptiveLinearProgressIndicator()
                        }
                    }

                    errorMsg?.let { err ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = { setErrorMsg(null) },
                                modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                            ) {
                                Text(loc("Скрыть", "Dismiss"))
                            }
                        }
                    }

                    singlePdfResult?.let { (file, summary) ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "$summary • ${formatSize(file.length(), isEn)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { saveSinglePdfLauncher.launch(file.name) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(chipCorner)
                                ) {
                                    Icon(Icons.Rounded.SaveAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(loc("Сохранить", "Save"), fontSize = 13.sp)
                                }
                                FilledTonalButton(
                                    onClick = {
                                        val source = DocumentSource.LocalFile(file.absolutePath)
                                        val doc = DocumentItem(
                                            id = FileRepository.hashSource(source.rawId),
                                            displayName = file.name,
                                            source = source,
                                            format = DocumentFormat.PDF,
                                            sizeBytes = file.length(),
                                            lastModifiedMs = file.lastModified(),
                                            originLabel = "PDF"
                                        )
                                        onOpenDocument(doc)
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(chipCorner)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(loc("Открыть", "Open"), fontSize = 13.sp)
                                }
                            }
                        }
                    }

                    if (exportedImages.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.Image,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = loc(
                                        isEn,
                                        "Изображений: ${exportedImages.size} (${imgFormat.label})",
                                        "Images: ${exportedImages.size} (${imgFormat.label})"
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Button(
                                enabled = !isBusy,
                                shape = RoundedCornerShape(chipCorner),
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    val filesSnapshot = exportedImages.toList()
                                    val albumSnapshot = exportedImgAlbum
                                    val fmtSnapshot = imgFormat
                                    navViewModel.launchToolkitTask(
                                        toolId = tool.id,
                                        busyLabel = loc(isEn, "Сохранение в Галерею...", "Saving to Gallery..."),
                                        clearResults = false
                                    ) {
                                        suspendRunCatching {
                                            val count = PdfToolkit.saveImagesToGallery(
                                                context = appContext,
                                                files = filesSnapshot,
                                                albumName = albumSnapshot,
                                                format = fmtSnapshot
                                            )
                                            if (count == 0) {
                                                setErrorMsg(loc(isEn, "Не удалось сохранить в Галерею", "Failed to save to Gallery"))
                                            } else {
                                                setStatusMsg(
                                                    loc(
                                                        isEn,
                                                        "Сохранено в Галерею: $count (Pictures/Vitro/$albumSnapshot)",
                                                        "Saved to Gallery: $count (Pictures/Vitro/$albumSnapshot)"
                                                    )
                                                )
                                            }
                                        }.onFailure { err ->
                                            setErrorMsg(
                                                err.localizedMessage
                                                    ?: loc(isEn, "Не удалось сохранить в Галерею", "Failed to save to Gallery")
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Rounded.SaveAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(loc(isEn, "В Галерею (${exportedImages.size})", "Save to Gallery (${exportedImages.size})"))
                            }
                        }
                    }

                    if (splitPdfFiles.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = loc(
                                    isEn,
                                    "Готово файлов: ${splitPdfFiles.size}",
                                    "Created ${splitPdfFiles.size} PDF files"
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Button(
                                enabled = !isBusy,
                                shape = RoundedCornerShape(chipCorner),
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { saveSplitFolderLauncher.launch(null) }
                            ) {
                                Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(loc("Сохранить в папку", "Save all to folder"))
                            }
                        }
                    }

                    statusMsg?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Tool-specific workflow UI
        when (tool) {
            PdfToolkitTool.IMAGES_TO_PDF -> {
                item(key = "img_controls") {
                    AdaptiveSectionCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ToolkitOptionChip(
                                label = loc("По фото", "Fit image"),
                                selected = !fitToA4,
                                corner = chipCorner,
                                onClick = { fitToA4 = false }
                            )
                            ToolkitOptionChip(
                                label = loc("Лист A4", "A4 page"),
                                selected = fitToA4,
                                corner = chipCorner,
                                onClick = { fitToA4 = true }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = { pickImagesLauncher.launch(arrayOf("image/*")) },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(chipCorner),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (selectedImages.isEmpty()) loc("Выбрать фото", "Pick images")
                                    else loc("+ Ещё", "+ More")
                                )
                            }
                            if (selectedImages.isNotEmpty()) {
                                Button(
                                    enabled = !isBusy,
                                    shape = RoundedCornerShape(chipCorner),
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        val imagesSnapshot = selectedImages.toList()
                                        val fitA4Snapshot = fitToA4
                                        if (imagesSnapshot.isEmpty()) return@Button
                                        navViewModel.launchToolkitTask(
                                            toolId = tool.id,
                                            busyLabel = loc(
                                                isEn,
                                                "Сборка PDF (${imagesSnapshot.size})...",
                                                "Building PDF (${imagesSnapshot.size})..."
                                            )
                                        ) {
                                            suspendRunCatching {
                                                val outDir = File(appContext.cacheDir, "converted").apply { mkdirs() }
                                                val outFile = File(outDir, "images_${System.currentTimeMillis() % 100000}.pdf")
                                                val pages = PdfToolkit.imagesToPdf(
                                                    context = appContext,
                                                    imageUris = imagesSnapshot.map { it.first },
                                                    outputFile = outFile,
                                                    fitToA4 = fitA4Snapshot
                                                )
                                                setSinglePdfResult(
                                                    outFile to loc(
                                                        isEn,
                                                        "Создан PDF ($pages стр.)",
                                                        "Created PDF ($pages p.)"
                                                    )
                                                )
                                            }.onFailure { err ->
                                                setErrorMsg(
                                                    friendlyPdfError(err, isEn, "Ошибка создания PDF", "Failed to create PDF")
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    Text(loc(isEn, "Создать (${selectedImages.size})", "Create (${selectedImages.size})"))
                                }
                            }
                        }
                    }
                }

                if (selectedImages.isEmpty()) {
                    item(key = "img_empty") {
                        AdaptiveSectionCard {
                            Text(
                                text = loc(
                                    isEn,
                                    "Выберите изображения (JPG, PNG, WebP) и задайте порядок.",
                                    "Select images (JPG, PNG, WebP) and arrange their order."
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    item(key = "img_list_label") {
                        Text(
                            text = loc(isEn, "Страницы (${selectedImages.size})", "Pages (${selectedImages.size})"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(selectedImages.size, key = { idx -> "img_${selectedImages[idx].first}" }) { idx ->
                        val (_, name) = selectedImages[idx]
                        ReorderableQueueRow(
                            index = idx,
                            total = selectedImages.size,
                            title = name,
                            badge = "${idx + 1}",
                            badgeColor = tool.sourceColor,
                            corner = cardCorner,
                            enabled = !isBusy,
                            onMoveUp = {
                                if (!isBusy && idx > 0) {
                                    val moved = selectedImages.removeAt(idx)
                                    selectedImages.add(idx - 1, moved)
                                }
                            },
                            onMoveDown = {
                                if (!isBusy && idx < selectedImages.lastIndex) {
                                    val moved = selectedImages.removeAt(idx)
                                    selectedImages.add(idx + 1, moved)
                                }
                            },
                            onRemove = { if (!isBusy && idx in selectedImages.indices) selectedImages.removeAt(idx) }
                        )
                    }
                }
            }

            PdfToolkitTool.MERGE_PDF -> {
                item(key = "merge_queue_card") {
                    AdaptiveSectionCard {
                        Text(
                            text = if (mergeQueue.isEmpty()) {
                                loc(isEn, "Выберите от 2 PDF-файлов.", "Select at least 2 PDF files.")
                            } else {
                                loc(isEn, "Выбрано: ${mergeQueue.size}", "Selected: ${mergeQueue.size}")
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = { pickMultiplePdfsLauncher.launch(arrayOf("application/pdf")) },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(chipCorner),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(loc("С устройства", "From device"), maxLines = 1)
                            }
                            Button(
                                enabled = mergeQueue.size >= 2 && !isBusy,
                                shape = RoundedCornerShape(chipCorner),
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    val queueSnapshot = mergeQueue.toList()
                                    if (queueSnapshot.size < 2) return@Button
                                    navViewModel.launchToolkitTask(
                                        toolId = tool.id,
                                        busyLabel = loc(isEn, "Склейка ${queueSnapshot.size} PDF...", "Merging ${queueSnapshot.size} PDFs...")
                                    ) {
                                        val tempHashes = mutableListOf<String>()
                                        try {
                                            suspendRunCatching {
                                                val localFiles = queueSnapshot.map { (_, doc) ->
                                                    val ws = container.workspaceManager.openEphemeralWorkspace(doc)
                                                    tempHashes.add(ws.docHash)
                                                    ws.workingFile
                                                }
                                                val outDir = File(appContext.cacheDir, "converted").apply { mkdirs() }
                                                val firstBase = FileSafetyUtils.sanitizeBaseName(
                                                    queueSnapshot.first().second.displayName,
                                                    "merged"
                                                )
                                                val outFile = FileSafetyUtils.safeChildFile(
                                                    outDir,
                                                    "${firstBase}_merged.pdf",
                                                    "merged.pdf"
                                                )
                                                val totalPages = PdfToolkit.mergePdfs(appContext, localFiles, outFile)
                                                setSinglePdfResult(
                                                    outFile to loc(
                                                        isEn,
                                                        "Склеено: ${queueSnapshot.size} ($totalPages стр.)",
                                                        "Merged ${queueSnapshot.size} files ($totalPages p.)"
                                                    )
                                                )
                                            }.onFailure { err ->
                                                setErrorMsg(
                                                    friendlyPdfError(err, isEn, "Ошибка склейки PDF", "Failed to merge PDFs")
                                                )
                                            }
                                        } finally {
                                            if (tempHashes.isNotEmpty()) {
                                                val toClean = tempHashes.toList()
                                                container.applicationScope.launch {
                                                    toClean.forEach { container.workspaceManager.cleanWorkspace(it) }
                                                }
                                            }
                                        }
                                    }
                                }
                            ) {
                                Text(loc(isEn, "Склеить (${mergeQueue.size})", "Merge (${mergeQueue.size})"), maxLines = 1)
                            }
                        }
                    }
                }

                if (mergeQueue.isNotEmpty()) {
                    items(mergeQueue.size, key = { idx -> "mq_${mergeQueue[idx].first}" }) { idx ->
                        val doc = mergeQueue[idx].second
                        ReorderableQueueRow(
                            index = idx,
                            total = mergeQueue.size,
                            title = doc.displayName,
                            badge = "${idx + 1}",
                            badgeColor = tool.sourceColor,
                            corner = cardCorner,
                            enabled = !isBusy,
                            onMoveUp = {
                                if (!isBusy && idx > 0) {
                                    val moved = mergeQueue.removeAt(idx)
                                    mergeQueue.add(idx - 1, moved)
                                }
                            },
                            onMoveDown = {
                                if (!isBusy && idx < mergeQueue.lastIndex) {
                                    val moved = mergeQueue.removeAt(idx)
                                    mergeQueue.add(idx + 1, moved)
                                }
                            },
                            onRemove = { if (!isBusy && idx in mergeQueue.indices) mergeQueue.removeAt(idx) }
                        )
                    }
                }

                item(key = "merge_search") {
                    ToolkitSearchBar(
                        query = searchQuery,
                        placeholder = loc("Поиск PDF...", "Search PDFs..."),
                        corner = chipCorner,
                        onQueryChange = { searchQuery = it }
                    )
                }

                if (pdfCandidates.isNotEmpty()) {
                    item(key = "merge_cand_hdr") {
                        Text(
                            text = loc(isEn, "Добавить из списка (${pdfCandidates.size})", "Tap to add (${pdfCandidates.size})"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    adaptiveGroupedItems(
                        items = pdfCandidates,
                        config = config,
                        key = { _, item -> "mc_${item.id}" }
                    ) { item, _ ->
                        val inQueueIdx = mergeQueue.indexOfFirst { it.second.id == item.id }
                        DocumentRowContent(
                            item = item,
                            folderBadge = if (inQueueIdx >= 0) "#${inQueueIdx + 1}" else null,
                            onClick = { if (!isBusy) mergeQueue.add(nextMergeUid++ to item) },
                            onToggleFavorite = { scope.launch { container.fileRepository.toggleFavorite(item) } }
                        )
                    }
                }
            }

            PdfToolkitTool.PDF_TO_IMAGES -> {
                if (selectedSourcePdf != null) {
                    val src = selectedSourcePdf!!
                    item(key = "p2i_config") {
                        AdaptiveSectionCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = src.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (sourcePdfPageCount > 0) {
                                        Text(
                                            text = loc(isEn, "Страниц: $sourcePdfPageCount", "Pages: $sourcePdfPageCount"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(
                                    enabled = !isBusy,
                                    onClick = { selectSourcePdf(null) }
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = loc("Сменить файл", "Change file"))
                                }
                            }

                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PdfImageExportFormat.entries.forEach { fmt ->
                                    ToolkitOptionChip(
                                        label = fmt.label,
                                        selected = imgFormat == fmt,
                                        corner = chipCorner,
                                        onClick = { imgFormat = fmt }
                                    )
                                }
                                ToolkitOptionChip(
                                    label = "150 DPI",
                                    selected = !highQualityImg,
                                    corner = chipCorner,
                                    onClick = { highQualityImg = false }
                                )
                                ToolkitOptionChip(
                                    label = "250 DPI",
                                    selected = highQualityImg,
                                    corner = chipCorner,
                                    onClick = { highQualityImg = true }
                                )
                            }

                            AdaptiveTextField(
                                value = pageRangeSpec,
                                onValueChange = { pageRangeSpec = it },
                                placeholder = loc("Страницы: пусто = все, или 1-3, 5", "Pages: blank = all, or 1-3, 5")
                            )

                            Button(
                                enabled = !isBusy && !sourcePdfLoadFailed && sourcePdfPageCount > 0,
                                shape = RoundedCornerShape(chipCorner),
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    val fmtSnapshot = imgFormat
                                    val hiQSnapshot = highQualityImg
                                    val rangeSnapshot = pageRangeSpec
                                    val pageCountSnapshot = sourcePdfPageCount
                                    navViewModel.launchToolkitTask(
                                        toolId = tool.id,
                                        busyLabel = loc(isEn, "Экспорт в ${fmtSnapshot.label}...", "Exporting to ${fmtSnapshot.label}...")
                                    ) {
                                        var tempWsHash: String? = null
                                        try {
                                            suspendRunCatching {
                                                val ws = container.workspaceManager.openEphemeralWorkspace(src)
                                                tempWsHash = ws.docHash
                                                val total = if (pageCountSnapshot > 0) pageCountSnapshot
                                                    else PdfToolkit.readPageCount(appContext, ws.workingFile)
                                                require(total > 0) { loc(isEn, "PDF не содержит страниц", "PDF has no pages") }
                                                val indices: List<Int>? = if (rangeSnapshot.isBlank()) {
                                                    null
                                                } else {
                                                    PdfToolkit.parsePageRanges(rangeSnapshot, total).also { parsed ->
                                                        require(parsed.isNotEmpty()) {
                                                            loc(isEn, "Некорректный диапазон (1–$total)", "Invalid range (1–$total)")
                                                        }
                                                    }
                                                }
                                                val base = FileSafetyUtils.sanitizeBaseName(src.displayName, "pdf")
                                                val outDir = File(appContext.cacheDir, "pdf_images_export")
                                                val files = PdfToolkit.pdfToImages(
                                                    context = appContext,
                                                    pdfFile = ws.workingFile,
                                                    outputDir = outDir,
                                                    baseName = base,
                                                    format = fmtSnapshot,
                                                    renderWidthPx = if (hiQSnapshot) 2200 else 1400,
                                                    pageIndicesZeroBased = indices
                                                )
                                                navViewModel.updateToolkitState(tool.id) {
                                                    it.copy(exportedImgAlbum = base, exportedImages = files)
                                                }
                                            }.onFailure { err ->
                                                setErrorMsg(
                                                    friendlyPdfError(err, isEn, "Ошибка экспорта страниц", "Failed to export pages")
                                                )
                                            }
                                        } finally {
                                            tempWsHash?.let { hash ->
                                                container.applicationScope.launch {
                                                    container.workspaceManager.cleanWorkspace(hash)
                                                }
                                            }
                                        }
                                    }
                                }
                            ) {
                                Text(loc(isEn, "Экспорт в ${imgFormat.label}", "Export to ${imgFormat.label}"))
                            }
                        }
                    }
                } else {
                    item(key = "p2i_search") {
                        ToolkitSearchBar(
                            query = searchQuery,
                            placeholder = loc("Поиск PDF...", "Search PDFs..."),
                            corner = chipCorner,
                            onQueryChange = { searchQuery = it }
                        )
                    }
                    item(key = "p2i_saf") {
                        Button(
                            onClick = { pickSinglePdfLauncher.launch(arrayOf("application/pdf")) },
                            shape = RoundedCornerShape(chipCorner),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(loc("Выбрать с устройства", "Pick from device"))
                        }
                    }
                    if (pdfCandidates.isNotEmpty()) {
                        item(key = "p2i_hdr") {
                            Text(
                                text = "PDF (${pdfCandidates.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        adaptiveGroupedItems(
                            items = pdfCandidates,
                            config = config,
                            key = { _, item -> "p2i_${item.id}" }
                        ) { item, _ ->
                            DocumentRowContent(
                                item = item,
                                onClick = { selectSourcePdf(item) },
                                onToggleFavorite = { scope.launch { container.fileRepository.toggleFavorite(item) } }
                            )
                        }
                    }
                }
            }

            PdfToolkitTool.SPLIT_PDF -> {
                if (selectedSourcePdf != null) {
                    val src = selectedSourcePdf!!
                    item(key = "split_config") {
                        AdaptiveSectionCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = src.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (sourcePdfPageCount > 0) {
                                        Text(
                                            text = loc(isEn, "Страниц: $sourcePdfPageCount", "Pages: $sourcePdfPageCount"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(
                                    enabled = !isBusy,
                                    onClick = { selectSourcePdf(null) }
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = loc("Сменить файл", "Change file"))
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ToolkitOptionChip(
                                    label = loc("Диапазон", "Range"),
                                    selected = !splitEveryPage,
                                    corner = chipCorner,
                                    onClick = { splitEveryPage = false }
                                )
                                ToolkitOptionChip(
                                    label = loc("По 1 странице", "Every page"),
                                    selected = splitEveryPage,
                                    corner = chipCorner,
                                    onClick = { splitEveryPage = true }
                                )
                            }

                            if (!splitEveryPage) {
                                AdaptiveTextField(
                                    value = pageRangeSpec,
                                    onValueChange = { pageRangeSpec = it },
                                    placeholder = loc(
                                        isEn,
                                        "Например: 1-3, 5 (из ${sourcePdfPageCount.coerceAtLeast(1)})",
                                        "e.g. 1-3, 5 (of ${sourcePdfPageCount.coerceAtLeast(1)})"
                                    )
                                )
                                if (sourcePdfPageCount >= 2) {
                                    val mid = sourcePdfPageCount / 2
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        ToolkitOptionChip(
                                            label = "1–$mid",
                                            selected = pageRangeSpec == "1-$mid",
                                            corner = chipCorner,
                                            onClick = { pageRangeSpec = "1-$mid" }
                                        )
                                        ToolkitOptionChip(
                                            label = "${mid + 1}–$sourcePdfPageCount",
                                            selected = pageRangeSpec == "${mid + 1}-$sourcePdfPageCount",
                                            corner = chipCorner,
                                            onClick = { pageRangeSpec = "${mid + 1}-$sourcePdfPageCount" }
                                        )
                                        ToolkitOptionChip(
                                            label = loc("Нечётные", "Odd"),
                                            selected = false,
                                            corner = chipCorner,
                                            onClick = {
                                                pageRangeSpec = (1..sourcePdfPageCount step 2).joinToString(", ")
                                            }
                                        )
                                        ToolkitOptionChip(
                                            label = loc("Чётные", "Even"),
                                            selected = false,
                                            corner = chipCorner,
                                            onClick = {
                                                pageRangeSpec = (2..sourcePdfPageCount step 2).joinToString(", ")
                                            }
                                        )
                                    }
                                }
                            }

                            Button(
                                enabled = !isBusy && !sourcePdfLoadFailed && sourcePdfPageCount > 0 && (splitEveryPage || pageRangeSpec.isNotBlank()),
                                shape = RoundedCornerShape(chipCorner),
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    val splitEverySnapshot = splitEveryPage
                                    val rangeSnapshot = pageRangeSpec
                                    val pageCountSnapshot = sourcePdfPageCount
                                    navViewModel.launchToolkitTask(
                                        toolId = tool.id,
                                        busyLabel = if (splitEverySnapshot) loc(isEn, "Разделение...", "Splitting...")
                                            else loc(isEn, "Извлечение...", "Extracting...")
                                    ) {
                                        var tempWsHash: String? = null
                                        try {
                                            suspendRunCatching {
                                                val ws = container.workspaceManager.openEphemeralWorkspace(src)
                                                tempWsHash = ws.docHash
                                                val base = FileSafetyUtils.sanitizeBaseName(src.displayName, "split")
                                                if (splitEverySnapshot) {
                                                    val outDir = File(appContext.cacheDir, "pdf_split_pages")
                                                    val files = PdfToolkit.splitPdfByPages(
                                                        context = appContext,
                                                        inputFile = ws.workingFile,
                                                        outputDir = outDir,
                                                        baseName = base
                                                    )
                                                    navViewModel.updateToolkitState(tool.id) {
                                                        it.copy(splitPdfFiles = files)
                                                    }
                                                } else {
                                                    val total = if (pageCountSnapshot > 0) pageCountSnapshot
                                                        else PdfToolkit.readPageCount(appContext, ws.workingFile)
                                                    require(total > 0) { loc(isEn, "PDF не содержит страниц", "PDF has no pages") }
                                                    val indices = PdfToolkit.parsePageRanges(rangeSnapshot, total)
                                                    require(indices.isNotEmpty()) {
                                                        loc(isEn, "Некорректный диапазон (1–$total)", "Invalid range (1–$total)")
                                                    }
                                                    val outDir = File(appContext.cacheDir, "converted").apply { mkdirs() }
                                                    val outFile = FileSafetyUtils.safeChildFile(
                                                        outDir,
                                                        "${base}_extracted.pdf",
                                                        "extracted.pdf"
                                                    )
                                                    val count = PdfToolkit.extractPdfPages(
                                                        context = appContext,
                                                        inputFile = ws.workingFile,
                                                        outputFile = outFile,
                                                        pageIndicesZeroBased = indices
                                                    )
                                                    setSinglePdfResult(
                                                        outFile to loc(
                                                            isEn,
                                                            "Извлечено страниц: $count",
                                                            "Extracted $count pages"
                                                        )
                                                    )
                                                }
                                            }.onFailure { err ->
                                                setErrorMsg(
                                                    friendlyPdfError(err, isEn, "Ошибка разделения PDF", "Failed to split PDF")
                                                )
                                            }
                                        } finally {
                                            tempWsHash?.let { hash ->
                                                container.applicationScope.launch {
                                                    container.workspaceManager.cleanWorkspace(hash)
                                                }
                                            }
                                        }
                                    }
                                }
                            ) {
                                Text(
                                    if (splitEveryPage) loc("Разбить по страницам", "Split all pages")
                                    else loc("Извлечь страницы", "Extract pages")
                                )
                            }
                        }
                    }
                } else {
                    item(key = "split_search") {
                        ToolkitSearchBar(
                            query = searchQuery,
                            placeholder = loc("Поиск PDF...", "Search PDFs..."),
                            corner = chipCorner,
                            onQueryChange = { searchQuery = it }
                        )
                    }
                    item(key = "split_saf") {
                        Button(
                            onClick = { pickSinglePdfLauncher.launch(arrayOf("application/pdf")) },
                            shape = RoundedCornerShape(chipCorner),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(loc("Выбрать с устройства", "Pick from device"))
                        }
                    }
                    if (pdfCandidates.isNotEmpty()) {
                        item(key = "split_hdr") {
                            Text(
                                text = "PDF (${pdfCandidates.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        adaptiveGroupedItems(
                            items = pdfCandidates,
                            config = config,
                            key = { _, item -> "sp_${item.id}" }
                        ) { item, _ ->
                            DocumentRowContent(
                                item = item,
                                onClick = { selectSourcePdf(item) },
                                onToggleFavorite = { scope.launch { container.fileRepository.toggleFavorite(item) } }
                            )
                        }
                    }
                }
            }

            PdfToolkitTool.COMPRESS_PDF -> {
                if (selectedSourcePdf != null) {
                    val src = selectedSourcePdf!!
                    item(key = "compress_config") {
                        AdaptiveSectionCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = src.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val meta = buildList {
                                        if (src.sizeBytes > 0L) add(formatSize(src.sizeBytes, isEn))
                                        if (sourcePdfPageCount > 0) {
                                            add(loc(isEn, "$sourcePdfPageCount стр.", "$sourcePdfPageCount pages"))
                                        }
                                    }.joinToString(" • ")
                                    if (meta.isNotEmpty()) {
                                        Text(
                                            text = meta,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(
                                    enabled = !isBusy,
                                    onClick = { selectSourcePdf(null) }
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = loc("Сменить файл", "Change file"))
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                PdfCompressionLevel.entries.forEach { level ->
                                    val selected = compressLevel == level
                                    val levelShape = RoundedCornerShape(chipCorner)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(levelShape)
                                            .background(
                                                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                                else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.55f)
                                            )
                                            .border(
                                                width = if (selected) 1.5.dp else 0.75.dp,
                                                color = if (selected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                                shape = levelShape
                                            )
                                            .clickable(enabled = !isBusy) { compressLevel = level }
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = level.title(isEn),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = level.subtitle(isEn),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Button(
                                enabled = !isBusy && !sourcePdfLoadFailed && sourcePdfPageCount > 0,
                                shape = RoundedCornerShape(chipCorner),
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    val levelSnapshot = compressLevel
                                    navViewModel.launchToolkitTask(
                                        toolId = tool.id,
                                        busyLabel = loc(isEn, "Сжатие PDF...", "Compressing PDF...")
                                    ) {
                                        var tempWsHash: String? = null
                                        try {
                                            suspendRunCatching {
                                                val ws = container.workspaceManager.openEphemeralWorkspace(src)
                                                tempWsHash = ws.docHash
                                                val base = FileSafetyUtils.sanitizeBaseName(src.displayName, "compressed")
                                                val outDir = File(appContext.cacheDir, "converted").apply { mkdirs() }
                                                val outFile = FileSafetyUtils.safeChildFile(
                                                    outDir,
                                                    "${base}_compressed.pdf",
                                                    "compressed.pdf"
                                                )
                                                val res = PdfToolkit.compressPdf(
                                                    context = appContext,
                                                    inputFile = ws.workingFile,
                                                    outputFile = outFile,
                                                    level = levelSnapshot
                                                )
                                                val summary = if (res.keptOriginal) {
                                                    loc(
                                                        isEn,
                                                        "Файл уже оптимально сжат (${formatSize(res.originalBytes, false)})",
                                                        "Already optimized (${formatSize(res.originalBytes, true)})"
                                                    )
                                                } else {
                                                    "${formatSize(res.originalBytes, isEn)} → ${formatSize(res.compressedBytes, isEn)} (−${res.savingsPercent}%)"
                                                }
                                                setSinglePdfResult(res.outputFile to summary)
                                            }.onFailure { err ->
                                                setErrorMsg(
                                                    friendlyPdfError(err, isEn, "Ошибка сжатия PDF", "Failed to compress PDF")
                                                )
                                            }
                                        } finally {
                                            tempWsHash?.let { hash ->
                                                container.applicationScope.launch {
                                                    container.workspaceManager.cleanWorkspace(hash)
                                                }
                                            }
                                        }
                                    }
                                }
                            ) {
                                Text(loc("Сжать PDF", "Compress PDF"))
                            }
                        }
                    }
                } else {
                    item(key = "cmp_search") {
                        ToolkitSearchBar(
                            query = searchQuery,
                            placeholder = loc("Поиск PDF...", "Search PDFs..."),
                            corner = chipCorner,
                            onQueryChange = { searchQuery = it }
                        )
                    }
                    item(key = "cmp_saf") {
                        Button(
                            onClick = { pickSinglePdfLauncher.launch(arrayOf("application/pdf")) },
                            shape = RoundedCornerShape(chipCorner),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(loc("Выбрать с устройства", "Pick from device"))
                        }
                    }
                    if (pdfCandidates.isNotEmpty()) {
                        item(key = "cmp_hdr") {
                            Text(
                                text = "PDF (${pdfCandidates.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        adaptiveGroupedItems(
                            items = pdfCandidates,
                            config = config,
                            key = { _, item -> "cmp_${item.id}" }
                        ) { item, _ ->
                            DocumentRowContent(
                                item = item,
                                onClick = { selectSourcePdf(item) },
                                onToggleFavorite = { scope.launch { container.fileRepository.toggleFavorite(item) } }
                            )
                        }
                    }
                }
            }

            PdfToolkitTool.ORGANIZE_PDF -> {
                if (selectedSourcePdf != null) {
                    val src = selectedSourcePdf!!
                    val hasChanges = organizerPages.size != sourcePdfPageCount ||
                        organizerPages.withIndex().any { (idx, p) -> p.originalIndex != idx || p.extraRotation != 0 }

                    item(key = "org_header_card") {
                        AdaptiveSectionCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = src.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val countText = if (sourcePdfPageCount > 0) {
                                        loc(
                                            isEn,
                                            "Страниц: ${organizerPages.size} из $sourcePdfPageCount",
                                            "Pages: ${organizerPages.size} of $sourcePdfPageCount"
                                        )
                                    } else if (loadingThumbnails) {
                                        loc(isEn, "Загрузка страниц…", "Loading pages…")
                                    } else {
                                        ""
                                    }
                                    if (countText.isNotEmpty()) {
                                        Text(
                                            text = countText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (hasChanges && !isBusy) {
                                        IconButton(
                                            onClick = {
                                                organizerPages.clear()
                                                for (i in 0 until sourcePdfPageCount) {
                                                    organizerPages.add(OrganizerPageItem(uid = i, originalIndex = i, extraRotation = 0))
                                                }
                                                setSinglePdfResult(null)
                                            }
                                        ) {
                                            Icon(
                                                Icons.Rounded.RestartAlt,
                                                contentDescription = loc("Сбросить", "Reset"),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    IconButton(
                                        enabled = !isBusy,
                                        onClick = { selectSourcePdf(null) }
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = loc("Сменить файл", "Change file"))
                                    }
                                }
                            }

                            Button(
                                enabled = !isBusy && !sourcePdfLoadFailed && organizerPages.isNotEmpty(),
                                shape = RoundedCornerShape(chipCorner),
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    val ops = organizerPages.map {
                                        PdfPageEditOp(
                                            originalIndex = it.originalIndex,
                                            extraRotationDegrees = it.extraRotation
                                        )
                                    }
                                    navViewModel.launchToolkitTask(
                                        toolId = tool.id,
                                        busyLabel = loc(isEn, "Сохранение PDF...", "Building PDF...")
                                    ) {
                                        var tempWsHash: String? = null
                                        try {
                                            suspendRunCatching {
                                                val ws = container.workspaceManager.openEphemeralWorkspace(src)
                                                tempWsHash = ws.docHash
                                                val base = FileSafetyUtils.sanitizeBaseName(src.displayName, "organized")
                                                val outDir = File(appContext.cacheDir, "converted").apply { mkdirs() }
                                                val outFile = FileSafetyUtils.safeChildFile(
                                                    outDir,
                                                    "${base}_edited.pdf",
                                                    "edited.pdf"
                                                )
                                                val count = PdfToolkit.organizePdfPages(
                                                    context = appContext,
                                                    inputFile = ws.workingFile,
                                                    operations = ops,
                                                    outputFile = outFile
                                                )
                                                setSinglePdfResult(
                                                    outFile to loc(
                                                        isEn,
                                                        "Готово: $count стр.",
                                                        "Ready: $count pages"
                                                    )
                                                )
                                            }.onFailure { err ->
                                                setErrorMsg(
                                                    friendlyPdfError(err, isEn, "Не удалось обновить PDF", "Failed to organize PDF")
                                                )
                                            }
                                        } finally {
                                            tempWsHash?.let { hash ->
                                                container.applicationScope.launch {
                                                    container.workspaceManager.cleanWorkspace(hash)
                                                }
                                            }
                                        }
                                    }
                                }
                            ) {
                                Text(loc("Применить и создать PDF", "Apply & create PDF"))
                            }
                        }
                    }

                    if (organizerPages.isEmpty() && loadingThumbnails) {
                        item(key = "org_loading") {
                            AdaptiveSectionCard {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AdaptiveLoadingIndicator(size = 20.dp, strokeWidth = 2.2.dp)
                                    Text(
                                        text = loc("Подготовка миниатюр страниц…", "Loading page thumbnails…"),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else if (organizerPages.isNotEmpty()) {
                        val rows = organizerPages.withIndex().chunked(2)
                        items(rows.size, key = { r -> "org_row_${rows[r].joinToString("_") { it.value.uid.toString() }}" }) { rowIdx ->
                            val pair = rows[rowIdx]
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { (idx, pageItem) ->
                                    val thumb = organizerThumbnails[pageItem.originalIndex]
                                    val totalCount = organizerPages.size
                                    SurfaceGlassContainer(
                                        shape = RoundedCornerShape(cardCorner),
                                        lightweight = true,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .aspectRatio(0.74f)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(Color.White)
                                                    .border(
                                                        0.75.dp,
                                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                                        RoundedCornerShape(10.dp)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (thumb != null) {
                                                    Image(
                                                        bitmap = thumb,
                                                        contentDescription = loc(isEn, "Страница ${idx + 1}", "Page ${idx + 1}"),
                                                        contentScale = ContentScale.Fit,
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .graphicsLayer {
                                                                rotationZ = pageItem.extraRotation.toFloat()
                                                            }
                                                    )
                                                } else {
                                                    Text(
                                                        text = "${pageItem.originalIndex + 1}",
                                                        style = MaterialTheme.typography.titleLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF475569)
                                                    )
                                                }
                                                // New page position pill
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopStart)
                                                        .padding(6.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(0xCC0B0F16))
                                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = "#${idx + 1}",
                                                        color = Color.White,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                                if (pageItem.extraRotation != 0) {
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .padding(6.dp)
                                                            .clip(CircleShape)
                                                            .background(MaterialTheme.colorScheme.primary)
                                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(
                                                            text = "${pageItem.extraRotation}°",
                                                            color = MaterialTheme.colorScheme.onPrimary,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                IconButton(
                                                    enabled = !isBusy && idx > 0,
                                                    onClick = {
                                                        if (idx > 0) {
                                                            val moved = organizerPages.removeAt(idx)
                                                            organizerPages.add(idx - 1, moved)
                                                            setSinglePdfResult(null)
                                                        }
                                                    },
                                                    modifier = Modifier.size(34.dp)
                                                ) {
                                                    Icon(
                                                        Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                                        contentDescription = loc("Влево", "Move earlier"),
                                                        modifier = Modifier.size(19.dp)
                                                    )
                                                }
                                                IconButton(
                                                    enabled = !isBusy && idx < totalCount - 1,
                                                    onClick = {
                                                        if (idx < organizerPages.lastIndex) {
                                                            val moved = organizerPages.removeAt(idx)
                                                            organizerPages.add(idx + 1, moved)
                                                            setSinglePdfResult(null)
                                                        }
                                                    },
                                                    modifier = Modifier.size(34.dp)
                                                ) {
                                                    Icon(
                                                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                                        contentDescription = loc("Вправо", "Move later"),
                                                        modifier = Modifier.size(19.dp)
                                                    )
                                                }
                                                IconButton(
                                                    enabled = !isBusy,
                                                    onClick = {
                                                        organizerPages[idx] = pageItem.copy(
                                                            extraRotation = (pageItem.extraRotation + 90) % 360
                                                        )
                                                        setSinglePdfResult(null)
                                                    },
                                                    modifier = Modifier.size(34.dp)
                                                ) {
                                                    Icon(
                                                        Icons.AutoMirrored.Rounded.RotateRight,
                                                        contentDescription = loc("Повернуть 90°", "Rotate 90°"),
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                IconButton(
                                                    enabled = !isBusy && totalCount > 1,
                                                    onClick = {
                                                        if (organizerPages.size > 1) {
                                                            organizerPages.removeAt(idx)
                                                            setSinglePdfResult(null)
                                                        }
                                                    },
                                                    modifier = Modifier.size(34.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.DeleteOutline,
                                                        contentDescription = loc("Удалить страницу", "Delete page"),
                                                        tint = if (totalCount > 1) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    item(key = "org_search") {
                        ToolkitSearchBar(
                            query = searchQuery,
                            placeholder = loc("Поиск PDF...", "Search PDFs..."),
                            corner = chipCorner,
                            onQueryChange = { searchQuery = it }
                        )
                    }
                    item(key = "org_saf") {
                        Button(
                            onClick = { pickSinglePdfLauncher.launch(arrayOf("application/pdf")) },
                            shape = RoundedCornerShape(chipCorner),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(loc("Выбрать с устройства", "Pick from device"))
                        }
                    }
                    if (pdfCandidates.isNotEmpty()) {
                        item(key = "org_hdr") {
                            Text(
                                text = "PDF (${pdfCandidates.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        adaptiveGroupedItems(
                            items = pdfCandidates,
                            config = config,
                            key = { _, item -> "org_${item.id}" }
                        ) { item, _ ->
                            DocumentRowContent(
                                item = item,
                                onClick = { selectSourcePdf(item) },
                                onToggleFavorite = { scope.launch { container.fileRepository.toggleFavorite(item) } }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolkitSearchBar(
    query: String,
    placeholder: String,
    corner: Dp,
    onQueryChange: (String) -> Unit
) {
    val config = LocalThemeConfig.current
    val fontManager = LocalCustomFontManager.current
    val fontVersion = fontManager?.fontLoadVersion?.collectAsState()?.value ?: 0
    val appFont = remember(config.appFont, config.appCustomFontFile, fontManager, fontVersion) {
        fontManager?.resolve(config.appFont, config.appCustomFontFile)
            ?: config.appFont.toFontFamily()
    }
    SurfaceGlassContainer(
        shape = RoundedCornerShape(corner),
        lightweight = true,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(19.dp)
            )
            Spacer(Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = appFont,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = (15f * config.appFontScale).sp
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                ) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = loc("Очистить поиск", "Clear search"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ToolkitOptionChip(
    label: String,
    selected: Boolean,
    corner: Dp,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(corner)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceContainerHigh
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ReorderableQueueRow(
    index: Int,
    total: Int,
    title: String,
    badge: String,
    badgeColor: Color,
    corner: Dp,
    enabled: Boolean = true,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit
) {
    SurfaceGlassContainer(
        shape = RoundedCornerShape(corner),
        lightweight = true,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badge,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onMoveUp,
                enabled = enabled && index > 0,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = loc("Выше", "Move up"), modifier = Modifier.size(18.dp))
            }
            IconButton(
                onClick = onMoveDown,
                enabled = enabled && index < total - 1,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = loc("Ниже", "Move down"), modifier = Modifier.size(18.dp))
            }
            IconButton(
                onClick = onRemove,
                enabled = enabled,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = loc("Убрать", "Remove"),
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}
