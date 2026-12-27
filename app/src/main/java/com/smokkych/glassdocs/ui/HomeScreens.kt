package com.smokkych.glassdocs.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.CallSplit
import androidx.compose.material.icons.automirrored.rounded.DriveFileMove
import androidx.compose.material.icons.automirrored.rounded.MergeType
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.ViewModule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.smokkych.glassdocs.AppContainer
import com.smokkych.glassdocs.MainNavViewModel
import com.smokkych.glassdocs.StudioLaunchRequest
import com.smokkych.glassdocs.core.files.DocumentCategory
import com.smokkych.glassdocs.core.files.DocumentFormat
import com.smokkych.glassdocs.core.files.DocumentItem
import com.smokkych.glassdocs.core.files.DocumentSource
import com.smokkych.glassdocs.core.files.FavoriteFolder
import com.smokkych.glassdocs.core.files.FileRepository
import com.smokkych.glassdocs.core.files.FileSafetyUtils
import com.smokkych.glassdocs.core.files.PinnedFolder
import com.smokkych.glassdocs.core.files.mergeLibraryDocuments
import com.smokkych.glassdocs.core.files.suspendRunCatching
import com.smokkych.glassdocs.core.ui.AdaptiveDialog
import com.smokkych.glassdocs.core.ui.AdaptiveFileBadge
import com.smokkych.glassdocs.core.ui.AdaptiveLinearProgressIndicator
import com.smokkych.glassdocs.core.ui.AdaptiveLoadingIndicator
import com.smokkych.glassdocs.core.ui.AdaptiveSectionCard
import com.smokkych.glassdocs.core.ui.AdaptiveTextField
import com.smokkych.glassdocs.core.ui.AppLocaleState
import com.smokkych.glassdocs.core.ui.LocalCustomFontManager
import com.smokkych.glassdocs.core.ui.LocalIsEnglish
import com.smokkych.glassdocs.core.ui.LocalModalHost
import com.smokkych.glassdocs.core.ui.LocalThemeConfig
import com.smokkych.glassdocs.core.ui.ScreenTitleHeader
import com.smokkych.glassdocs.core.ui.SurfaceGlassContainer
import com.smokkych.glassdocs.core.ui.adaptiveBadgeShape
import com.smokkych.glassdocs.core.ui.adaptiveChipCornerDp
import com.smokkych.glassdocs.core.ui.adaptiveCornerDp
import com.smokkych.glassdocs.core.ui.adaptiveGroupedItems
import com.smokkych.glassdocs.core.ui.adaptiveMorphingChipCornerDp
import com.smokkych.glassdocs.core.ui.loc
import com.smokkych.glassdocs.engine.office.ConversionGroup
import com.smokkych.glassdocs.engine.office.ConversionMatrix
import com.smokkych.glassdocs.engine.office.ConversionPreset
import com.smokkych.glassdocs.engine.office.LokConversionResult
import com.smokkych.glassdocs.engine.pdf.PdfToolkit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream

private enum class LibrarySortMode(val labelRu: String, val labelEn: String) {
    DATE_DESC("Сначала новые", "Newest first"),
    NAME_ASC("По имени (А–Я)", "Name (A–Z)"),
    SIZE_DESC("Сначала крупные", "Largest first"),
    SIZE_ASC("Сначала небольшие", "Smallest first");

    fun label(en: Boolean): String = if (en) labelEn else labelRu
}

private enum class LibraryMode {
    ALL,
    FAVORITES
}

@Composable
private fun LibraryModeSwitcher(
    mode: LibraryMode,
    favoritesCount: Int,
    onSelect: (LibraryMode) -> Unit
) {
    val config = LocalThemeConfig.current
    val isEn = LocalIsEnglish.current
    val outerShape = RoundedCornerShape(adaptiveChipCornerDp(config))
    val innerShape = RoundedCornerShape((adaptiveChipCornerDp(config) - 3.dp).coerceAtLeast(8.dp))

    SurfaceGlassContainer(
        shape = outerShape,
        lightweight = true,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val allSelected = mode == LibraryMode.ALL
            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 40.dp)
                    .clip(innerShape)
                    .background(if (allSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .clickable(role = Role.Tab) { onSelect(LibraryMode.ALL) }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = loc("Все файлы", "All files"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (allSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (allSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            val favSelected = mode == LibraryMode.FAVORITES
            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 40.dp)
                    .clip(innerShape)
                    .background(if (favSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .clickable(role = Role.Tab) { onSelect(LibraryMode.FAVORITES) }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = if (favSelected) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        contentDescription = null,
                        tint = if (favSelected) MaterialTheme.colorScheme.onPrimary else Color(0xFFF59E0B),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (favoritesCount > 0) {
                            loc(isEn, "Избранное ($favoritesCount)", "Favorites ($favoritesCount)")
                        } else {
                            loc("Избранное", "Favorites")
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (favSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (favSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun FilesTabScreen(
    container: AppContainer,
    onOpenDocument: (DocumentItem) -> Unit,
    onOpenFilePicker: () -> Unit = {},
    onPinFolderClick: () -> Unit,
    onRequestScannerAccess: () -> Unit,
    onOpenPdfTool: (PdfToolkitTool, DocumentItem) -> Unit = { _, _ -> },
    onOpenConverter: (DocumentItem) -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    topExtraPadding: Dp = 0.dp,
    bottomExtraPadding: Dp = 112.dp,
    showHeaderAddButton: Boolean = false,
    onHeaderAddClick: () -> Unit = {}
) {
    val config = LocalThemeConfig.current
    val isEn = LocalIsEnglish.current
    val recents by container.fileRepository.recents.collectAsState()
    val scanned by container.fileRepository.scannedFiles.collectAsState()
    val pinnedFolders by container.fileRepository.pinnedFolders.collectAsState()
    val isScanning by container.fileRepository.isScanning.collectAsState()
    val hasScanner by container.allFilesAccess.collectAsState()

    var libraryMode by rememberSaveable { mutableStateOf(LibraryMode.ALL) }
    val favoritesCount = remember(recents) { recents.count { it.isFavorite } }
    val filesListState = rememberLazyListState()
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf(DocumentCategory.ALL) }
    var sortMode by rememberSaveable { mutableStateOf(LibrarySortMode.DATE_DESC) }
    var activeSafFolder by remember { mutableStateOf<PinnedFolder?>(null) }
    val modalHost = LocalModalHost.current

    if (libraryMode == LibraryMode.FAVORITES) {
        FavoritesTabScreen(
            container = container,
            onOpenDocument = onOpenDocument,
            onGoToFiles = { libraryMode = LibraryMode.ALL },
            onOpenPdfTool = onOpenPdfTool,
            onOpenConverter = onOpenConverter,
            onShowMessage = onShowMessage,
            modeSwitcher = {
                LibraryModeSwitcher(
                    mode = libraryMode,
                    favoritesCount = favoritesCount,
                    onSelect = { libraryMode = it }
                )
            },
            topExtraPadding = topExtraPadding,
            bottomExtraPadding = bottomExtraPadding
        )
        return
    }

    BackHandler(
        enabled = modalHost?.isShowing != true &&
            (activeSafFolder != null || query.isNotBlank() || selectedCategory != DocumentCategory.ALL)
    ) {
        when {
            activeSafFolder != null -> activeSafFolder = null
            query.isNotBlank() -> query = ""
            selectedCategory != DocumentCategory.ALL -> selectedCategory = DocumentCategory.ALL
        }
    }

    var showSortDialog by remember { mutableStateOf(false) }
    var safFolderDocs by remember { mutableStateOf<List<DocumentItem>>(emptyList()) }
    var quickActionDoc by remember { mutableStateOf<DocumentItem?>(null) }
    var fileInfoDoc by remember { mutableStateOf<DocumentItem?>(null) }
    val scope = rememberCoroutineScope()
    val recentIds = remember(recents) { recents.map { it.id }.toSet() }

    LaunchedEffect(activeSafFolder, recents) {
        safFolderDocs = activeSafFolder?.let {
            container.fileRepository.listSafFolderDocuments(it.treeUri)
        } ?: emptyList()
    }

    val mergedDocs = remember(recents, scanned, activeSafFolder, safFolderDocs, query, selectedCategory, sortMode) {
        val base = if (activeSafFolder != null) {
            safFolderDocs
        } else {
            mergeLibraryDocuments(recents, scanned)
        }
        val filtered = base.filter { doc ->
            val catOk = selectedCategory == DocumentCategory.ALL || doc.format.category == selectedCategory
            val qOk = query.isBlank() || doc.displayName.contains(query, ignoreCase = true)
            catOk && qOk
        }
        when (sortMode) {
            LibrarySortMode.DATE_DESC -> filtered
            LibrarySortMode.NAME_ASC -> filtered.sortedBy { it.displayName.lowercase() }
            LibrarySortMode.SIZE_DESC -> filtered.sortedByDescending { it.sizeBytes }
            LibrarySortMode.SIZE_ASC -> filtered.sortedBy { it.sizeBytes }
        }
    }

    val showContinueReading = query.isBlank() &&
        selectedCategory == DocumentCategory.ALL &&
        activeSafFolder == null &&
        sortMode == LibrarySortMode.DATE_DESC
    val continueReadingDoc = remember(showContinueReading, recents, mergedDocs) {
        if (!showContinueReading) null
        else recents.firstOrNull()?.takeIf { recent -> mergedDocs.any { it.id == recent.id } }
    }
    val listDocs = remember(mergedDocs, continueReadingDoc) {
        if (continueReadingDoc == null) mergedDocs
        else mergedDocs.filterNot { it.id == continueReadingDoc.id }
    }

    val chipShape = RoundedCornerShape(adaptiveChipCornerDp(config))
    val sectionGap = config.uiDensity.listSpacingDp.dp

    LazyColumn(
        state = filesListState,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp + topExtraPadding,
            bottom = bottomExtraPadding
        )
    ) {
        // Editorial Screen Header
        item(key = "files_header") {
            ScreenTitleHeader(
                title = loc("Библиотека", "Library"),
                subtitle = if (mergedDocs.isEmpty()) null else formatFilesCount(mergedDocs.size, isEn),
                trailing = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val sortActive = sortMode != LibrarySortMode.DATE_DESC
                        val sortInteraction = remember { MutableInteractionSource() }
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clickable(
                                    role = Role.Button,
                                    interactionSource = sortInteraction,
                                    indication = null,
                                    onClick = { showSortDialog = true }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            SurfaceGlassContainer(
                                shape = chipShape,
                                lightweight = true,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(chipShape)
                                    .indication(sortInteraction, LocalIndication.current)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            if (sortActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                            else Color.Transparent
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Sort,
                                        contentDescription = loc("Сортировка", "Sort"),
                                        tint = if (sortActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        if (hasScanner) {
                            val refreshInteraction = remember { MutableInteractionSource() }
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .clickable(
                                        enabled = !isScanning,
                                        role = Role.Button,
                                        interactionSource = refreshInteraction,
                                        indication = null,
                                        onClick = {
                                            scope.launch { container.fileRepository.scanDeviceDocuments() }
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                SurfaceGlassContainer(
                                    shape = chipShape,
                                    lightweight = true,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(chipShape)
                                        .indication(refreshInteraction, LocalIndication.current)
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isScanning) {
                                            AdaptiveLoadingIndicator(size = 18.dp, strokeWidth = 2.dp)
                                        } else {
                                            Icon(
                                                imageVector = Icons.Rounded.Refresh,
                                                contentDescription = loc("Обновить", "Refresh"),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            val accessInteraction = remember { MutableInteractionSource() }
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .clickable(
                                        role = Role.Button,
                                        interactionSource = accessInteraction,
                                        indication = null,
                                        onClick = onRequestScannerAccess
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(chipShape)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                                        .indication(accessInteraction, LocalIndication.current)
                                        .padding(horizontal = 13.dp, vertical = 9.dp)
                                ) {
                                    Text(
                                        text = loc("Доступ", "Access"),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        if (showHeaderAddButton) {
                            val addInteraction = remember { MutableInteractionSource() }
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .clickable(
                                        role = Role.Button,
                                        interactionSource = addInteraction,
                                        indication = null,
                                        onClick = onHeaderAddClick
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(chipShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                        .indication(addInteraction, LocalIndication.current),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Add,
                                        contentDescription = loc("Добавить", "Add"),
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            )
            Spacer(Modifier.height(sectionGap))
        }

        // All / Favorites mode switcher integrated inside Library
        item(key = "files_mode_switcher") {
            LibraryModeSwitcher(
                mode = libraryMode,
                favoritesCount = favoritesCount,
                onSelect = { libraryMode = it }
            )
            Spacer(Modifier.height(sectionGap))
        }

        // Clean Adaptive Search Field
        item(key = "files_search") {
            SurfaceGlassContainer(
                modifier = Modifier.fillMaxWidth(),
                shape = chipShape,
                lightweight = false
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = config.uiDensity.rowVerticalDp.dp),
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
                                text = loc("Поиск документов…", "Search documents…"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        val fontManager = LocalCustomFontManager.current
                        val fontVersion = fontManager?.fontLoadVersion?.collectAsState()?.value ?: 0
                        val appFont = remember(config.appFont, config.appCustomFontFile, fontManager, fontVersion) {
                            fontManager?.resolve(config.appFont, config.appCustomFontFile)
                                ?: config.appFont.toFontFamily()
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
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
                            onClick = { query = "" },
                            modifier = Modifier.defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = loc("Очистить поиск", "Clear search"),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(sectionGap))
        }

        // Format Category Filter Chips (+ compact Pin Folder chip when no folders are pinned yet)
        item(key = "files_filters") {
            val categories = remember(isEn) {
                listOf(
                    DocumentCategory.ALL to loc(isEn, "Все", "All"),
                    DocumentCategory.WORD to "Word",
                    DocumentCategory.EXCEL to "Excel",
                    DocumentCategory.PPT to "PPT",
                    DocumentCategory.PDF to "PDF",
                    DocumentCategory.TEXT to loc(isEn, "Текст", "Text")
                )
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories, key = { it.first.name }) { (cat, label) ->
                    val selected = selectedCategory == cat
                    val morphShape = RoundedCornerShape(adaptiveMorphingChipCornerDp(config, selected))
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .clip(morphShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .clickable { selectedCategory = cat }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    } else {
                        SurfaceGlassContainer(
                            shape = morphShape,
                            lightweight = true,
                            modifier = Modifier.clickable { selectedCategory = cat }
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
                if (pinnedFolders.isEmpty()) {
                    item(key = "pin_folder_inline_chip") {
                        SurfaceGlassContainer(
                            shape = chipShape,
                            lightweight = true,
                            modifier = Modifier.clickable { onPinFolderClick() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CreateNewFolder,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = loc("+ Папка", "+ Folder"),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(sectionGap))
        }

        // Compact Pinned Folders Strip (shown only once at least one folder is pinned)
        if (pinnedFolders.isNotEmpty()) {
            item(key = "files_pinned_folders") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(pinnedFolders, key = { it.treeUri }) { folder ->
                        val isSelected = activeSafFolder?.treeUri == folder.treeUri
                        val folderShape = RoundedCornerShape(adaptiveMorphingChipCornerDp(config, isSelected))
                        Row(
                            modifier = Modifier
                                .clip(folderShape)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainer
                                )
                                .clickable {
                                    activeSafFolder = if (isSelected) null else folder
                                }
                                .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Folder,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = folder.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Spacer(Modifier.width(4.dp))
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable(role = Role.Button) {
                                        if (isSelected) activeSafFolder = null
                                        scope.launch {
                                            container.fileRepository.unpinSafFolder(folder.treeUri)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = loc("Открепить папку", "Unpin folder"),
                                    tint = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                    item(key = "pin_folder_add_more") {
                        SurfaceGlassContainer(
                            shape = chipShape,
                            lightweight = true,
                            modifier = Modifier.clickable { onPinFolderClick() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CreateNewFolder,
                                    contentDescription = loc("Закрепить папку", "Pin folder"),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = loc("+ Папка", "+ Folder"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(sectionGap))
            }
        }

        // Continue Reading Hero Card (most recent document with quick resume & page progress)
        if (continueReadingDoc != null) {
            item(key = "files_continue_reading") {
                ContinueReadingCard(
                    item = continueReadingDoc,
                    onClick = { onOpenDocument(continueReadingDoc) },
                    onMoreClick = { quickActionDoc = continueReadingDoc }
                )
                Spacer(Modifier.height(sectionGap))
            }
        }

        // Section Header (shown when Continue Reading hero is active, viewing a pinned folder, or non-default sort)
        if ((continueReadingDoc != null && listDocs.isNotEmpty()) || activeSafFolder != null || sortMode != LibrarySortMode.DATE_DESC) {
            item(key = "files_list_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = activeSafFolder?.displayName
                            ?: if (continueReadingDoc != null) loc("Все документы", "All documents") else loc("Файлы", "Files"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (sortMode != LibrarySortMode.DATE_DESC) {
                        Text(
                            text = sortMode.label(isEn),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showSortDialog = true }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        if (mergedDocs.isEmpty()) {
            item(key = "files_empty") {
                val hasActiveFilters = query.isNotBlank() || selectedCategory != DocumentCategory.ALL
                val currentFolder = activeSafFolder
                when {
                    hasActiveFilters -> {
                        EmptyStateCard(
                            icon = Icons.Rounded.SearchOff,
                            title = loc("Ничего не найдено", "No matching documents"),
                            body = if (query.isNotBlank()) {
                                loc(
                                    isEn,
                                    "По запросу «$query» документов нет. Попробуйте изменить запрос или сбросить фильтр.",
                                    "Nothing matches \"$query\". Try another query or reset active filters."
                                )
                            } else {
                                loc(
                                    isEn,
                                    "В выбранной категории пока нет документов.",
                                    "There are no documents in this category yet."
                                )
                            },
                            primaryLabel = loc("Сбросить фильтры", "Reset filters"),
                            onPrimaryClick = {
                                query = ""
                                selectedCategory = DocumentCategory.ALL
                            }
                        )
                    }
                    currentFolder != null -> {
                        EmptyStateCard(
                            icon = Icons.Rounded.FolderOpen,
                            title = loc(isEn, "В папке «${currentFolder.displayName}» пусто", "No documents in \"${currentFolder.displayName}\""),
                            body = loc(
                                isEn,
                                "Поддерживаемые документы в этой папке не найдены.",
                                "No supported documents were found in this pinned folder."
                            ),
                            primaryLabel = loc("Все документы", "All documents"),
                            onPrimaryClick = { activeSafFolder = null }
                        )
                    }
                    !hasScanner -> {
                        EmptyStateCard(
                            icon = Icons.Rounded.FolderOpen,
                            title = loc("Соберите документы в одном месте", "Bring your documents together"),
                            body = loc(
                                isEn,
                                "Включите офлайн-сканер, чтобы автоматически найти PDF, Word и таблицы на устройстве — или откройте нужный файл вручную.",
                                "Enable the offline scanner to find PDF, Word, and spreadsheets on your device automatically — or pick any file manually."
                            ),
                            primaryLabel = loc("Включить автосканер", "Enable auto-scanner"),
                            onPrimaryClick = onRequestScannerAccess,
                            secondaryLabel = loc("Открыть файл", "Open file"),
                            onSecondaryClick = onOpenFilePicker
                        )
                    }
                    else -> {
                        EmptyStateCard(
                            icon = Icons.Rounded.Description,
                            title = loc("Документов пока нет", "No documents yet"),
                            body = loc(
                                isEn,
                                "Откройте PDF, Word, таблицу или текстовый файл с устройства — все файлы остаются строго офлайн.",
                                "Open a PDF, Word doc, spreadsheet, or note from your device — everything stays strictly offline."
                            ),
                            primaryLabel = loc("Открыть файл", "Open file"),
                            onPrimaryClick = onOpenFilePicker,
                            secondaryLabel = loc("Обновить", "Refresh"),
                            onSecondaryClick = {
                                scope.launch { container.fileRepository.scanDeviceDocuments() }
                            }
                        )
                    }
                }
            }
        } else if (listDocs.isNotEmpty()) {
            adaptiveGroupedItems(
                items = listDocs,
                config = config,
                key = { _, doc -> doc.id }
            ) { doc, _ ->
                DocumentRowContent(
                    item = doc,
                    onClick = { onOpenDocument(doc) },
                    onMoreClick = { quickActionDoc = doc },
                    onToggleFavorite = {
                        scope.launch { container.fileRepository.toggleFavorite(doc) }
                    }
                )
            }
        }
    }

    quickActionDoc?.let { doc ->
        val latestDoc = recents.firstOrNull { it.id == doc.id } ?: doc
        DocumentQuickActionsDialog(
            document = latestDoc,
            isInRecents = latestDoc.id in recentIds,
            container = container,
            onDismiss = { quickActionDoc = null },
            onOpen = {
                quickActionDoc = null
                onOpenDocument(latestDoc)
            },
            onToggleFavorite = {
                scope.launch { container.fileRepository.toggleFavorite(latestDoc) }
            },
            onOpenPdfTool = { tool ->
                quickActionDoc = null
                onOpenPdfTool(tool, latestDoc)
            },
            onOpenConverter = {
                quickActionDoc = null
                onOpenConverter(latestDoc)
            },
            onShowInfo = {
                quickActionDoc = null
                fileInfoDoc = latestDoc
            },
            onRemoveRecent = {
                quickActionDoc = null
                scope.launch {
                    container.fileRepository.removeRecent(latestDoc.id)
                    onShowMessage(loc(isEn, "Убрано из недавних", "Removed from recents"))
                }
            },
            onShowMessage = onShowMessage
        )
    }

    fileInfoDoc?.let { infoDoc ->
        ViewerFileInfoDialog(
            document = infoDoc,
            workingFileSizeBytes = infoDoc.sizeBytes,
            pageSummary = if (infoDoc.totalPages > 0) {
                loc(isEn, "${infoDoc.totalPages} стр.", "${infoDoc.totalPages} pages")
            } else null,
            isEncrypted = false,
            themeConfig = config,
            onDismiss = { fileInfoDoc = null }
        )
    }

    if (showSortDialog) {
        AdaptiveDialog(
            title = loc("Сортировка", "Sort by"),
            icon = Icons.AutoMirrored.Rounded.Sort,
            onDismissRequest = { showSortDialog = false },
            actions = {
                TextButton(onClick = { showSortDialog = false }) {
                    Text(loc("Закрыть", "Close"))
                }
            }
        ) {
            LibrarySortMode.entries.forEach { mode ->
                val selected = sortMode == mode
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                        .clickable {
                            sortMode = mode
                            showSortDialog = false
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = mode.label(isEn),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                    )
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

private const val UNGROUPED_FOLDER_FILTER = "__ungrouped__"

@Composable
fun FavoritesTabScreen(
    container: AppContainer,
    onOpenDocument: (DocumentItem) -> Unit,
    onGoToFiles: () -> Unit = {},
    onOpenPdfTool: (PdfToolkitTool, DocumentItem) -> Unit = { _, _ -> },
    onOpenConverter: (DocumentItem) -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    modeSwitcher: (@Composable () -> Unit)? = null,
    topExtraPadding: Dp = 0.dp,
    bottomExtraPadding: Dp = 112.dp
) {
    val config = LocalThemeConfig.current
    val isEn = LocalIsEnglish.current
    val recents by container.fileRepository.recents.collectAsState()
    val favoriteFolders by container.fileRepository.favoriteFolders.collectAsState()
    val favorites = remember(recents) { recents.filter { it.isFavorite } }
    val folderNameById = remember(favoriteFolders) { favoriteFolders.associate { it.id to it.name } }
    val scope = rememberCoroutineScope()

    var selectedFolderFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var renamingFolder by remember { mutableStateOf<FavoriteFolder?>(null) }
    var deletingFolder by remember { mutableStateOf<FavoriteFolder?>(null) }
    var movingDoc by remember { mutableStateOf<DocumentItem?>(null) }
    var quickActionDoc by remember { mutableStateOf<DocumentItem?>(null) }
    var fileInfoDoc by remember { mutableStateOf<DocumentItem?>(null) }
    val modalHost = LocalModalHost.current

    BackHandler(enabled = modalHost?.isShowing != true && (selectedFolderFilter != null || modeSwitcher != null)) {
        if (selectedFolderFilter != null) {
            selectedFolderFilter = null
        } else {
            onGoToFiles()
        }
    }

    // If selected folder was deleted, reset filter cleanly
    LaunchedEffect(favoriteFolders, selectedFolderFilter) {
        val sel = selectedFolderFilter
        if (sel != null && sel != UNGROUPED_FOLDER_FILTER && favoriteFolders.none { it.id == sel }) {
            selectedFolderFilter = null
        }
    }

    val filteredFavorites = remember(favorites, selectedFolderFilter) {
        when (val filter = selectedFolderFilter) {
            null -> favorites
            UNGROUPED_FOLDER_FILTER -> favorites.filter { it.favoriteFolderId == null }
            else -> favorites.filter { it.favoriteFolderId == filter }
        }
    }

    val activeFolderObj = remember(favoriteFolders, selectedFolderFilter) {
        favoriteFolders.firstOrNull { it.id == selectedFolderFilter }
    }
    val chipShape = RoundedCornerShape(adaptiveChipCornerDp(config))
    val sectionGap = config.uiDensity.listSpacingDp.dp

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp + topExtraPadding,
            bottom = bottomExtraPadding
        )
    ) {
        item(key = "fav_header") {
            ScreenTitleHeader(
                title = if (modeSwitcher != null) loc("Библиотека", "Library") else loc("Избранное", "Favorites"),
                subtitle = if (favorites.isEmpty()) null else formatFilesCount(favorites.size, isEn),
                trailing = {
                    SurfaceGlassContainer(
                        shape = chipShape,
                        lightweight = true,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .clickable(role = Role.Button) { showCreateFolderDialog = true }
                    ) {
                        Row(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 44.dp)
                                .padding(horizontal = 13.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.CreateNewFolder,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = loc("Папка", "Folder"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            )
            Spacer(Modifier.height(sectionGap))
        }

        if (modeSwitcher != null) {
            item(key = "fav_mode_switcher") {
                modeSwitcher()
                Spacer(Modifier.height(sectionGap))
            }
        }

        // Favorite Folders Strip
        if (favoriteFolders.isNotEmpty() || favorites.isNotEmpty()) {
            item(key = "fav_folders_strip") {
                val ungroupedCount = remember(favorites) { favorites.count { it.favoriteFolderId == null } }
                val countsByFolder = remember(favorites) {
                    favorites.mapNotNull { it.favoriteFolderId }.groupingBy { it }.eachCount()
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item(key = "fav_all") {
                        FavoriteFolderChip(
                            label = loc(isEn, "Все (${favorites.size})", "All (${favorites.size})"),
                            selected = selectedFolderFilter == null,
                            shape = chipShape,
                            onClick = { selectedFolderFilter = null }
                        )
                    }
                    if (favoriteFolders.isNotEmpty()) {
                        item(key = "fav_ungrouped") {
                            FavoriteFolderChip(
                                label = loc(isEn, "Без папки ($ungroupedCount)", "Unfiled ($ungroupedCount)"),
                                selected = selectedFolderFilter == UNGROUPED_FOLDER_FILTER,
                                shape = chipShape,
                                onClick = { selectedFolderFilter = UNGROUPED_FOLDER_FILTER }
                            )
                        }
                    }
                    items(favoriteFolders, key = { it.id }) { folder ->
                        val count = countsByFolder[folder.id] ?: 0
                        FavoriteFolderChip(
                            label = "${folder.name} ($count)",
                            selected = selectedFolderFilter == folder.id,
                            shape = chipShape,
                            showFolderIcon = true,
                            onClick = {
                                selectedFolderFilter = if (selectedFolderFilter == folder.id) null else folder.id
                            }
                        )
                    }
                }
                Spacer(Modifier.height(sectionGap))
            }
        }

        // Active folder management bar (rename / delete)
        if (activeFolderObj != null) {
            item(key = "fav_folder_actions") {
                SurfaceGlassContainer(
                    shape = RoundedCornerShape(adaptiveCornerDp(config)),
                    lightweight = true,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Rounded.Folder,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = activeFolderObj.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row {
                            IconButton(
                                onClick = { renamingFolder = activeFolderObj },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Edit,
                                    contentDescription = loc("Переименовать", "Rename"),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = { deletingFolder = activeFolderObj },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = loc("Удалить папку", "Delete folder"),
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(sectionGap))
            }
        }

        if (filteredFavorites.isEmpty()) {
            item(key = "fav_empty") {
                if (favorites.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Rounded.StarOutline,
                        iconTint = Color(0xFFF59E0B),
                        title = loc("Важное — всегда под рукой", "Keep important files close"),
                        body = loc(
                            isEn,
                            "Отмечайте звёздочкой учебники, договоры и рабочие файлы, чтобы открывать их за секунду.",
                            "Star textbooks, contracts, and everyday documents to reach them in a single tap."
                        ),
                        primaryLabel = loc("Перейти к файлам", "Browse documents"),
                        onPrimaryClick = onGoToFiles
                    )
                } else {
                    EmptyStateCard(
                        icon = Icons.Rounded.FolderOpen,
                        title = loc("В этой папке пока пусто", "This folder is empty"),
                        body = loc(
                            isEn,
                            "Нажмите на иконку папки на любом избранном файле, чтобы перенести его сюда.",
                            "Tap the folder icon on any starred file to move it here."
                        ),
                        primaryLabel = loc("Все избранные", "Show all favorites"),
                        onPrimaryClick = { selectedFolderFilter = null }
                    )
                }
            }
        } else {
            adaptiveGroupedItems(
                items = filteredFavorites,
                config = config,
                key = { _, doc -> doc.id }
            ) { doc, _ ->
                DocumentRowContent(
                    item = doc,
                    folderBadge = if (selectedFolderFilter == null) doc.favoriteFolderId?.let { folderNameById[it] } else null,
                    onClick = { onOpenDocument(doc) },
                    onMoveToFolder = { movingDoc = doc },
                    onMoreClick = { quickActionDoc = doc },
                    onToggleFavorite = {
                        scope.launch { container.fileRepository.toggleFavorite(doc) }
                    }
                )
            }
        }
    }

    quickActionDoc?.let { doc ->
        val latestDoc = recents.firstOrNull { it.id == doc.id } ?: doc
        DocumentQuickActionsDialog(
            document = latestDoc,
            isInRecents = true,
            container = container,
            onDismiss = { quickActionDoc = null },
            onOpen = {
                quickActionDoc = null
                onOpenDocument(latestDoc)
            },
            onToggleFavorite = {
                scope.launch { container.fileRepository.toggleFavorite(latestDoc) }
            },
            onMoveToFolder = {
                quickActionDoc = null
                movingDoc = latestDoc
            },
            onOpenPdfTool = { tool ->
                quickActionDoc = null
                onOpenPdfTool(tool, latestDoc)
            },
            onOpenConverter = {
                quickActionDoc = null
                onOpenConverter(latestDoc)
            },
            onShowInfo = {
                quickActionDoc = null
                fileInfoDoc = latestDoc
            },
            onRemoveRecent = {
                quickActionDoc = null
                scope.launch {
                    container.fileRepository.removeRecent(latestDoc.id)
                    onShowMessage(loc(isEn, "Убрано из недавних", "Removed from recents"))
                }
            },
            onShowMessage = onShowMessage
        )
    }

    fileInfoDoc?.let { infoDoc ->
        ViewerFileInfoDialog(
            document = infoDoc,
            workingFileSizeBytes = infoDoc.sizeBytes,
            pageSummary = if (infoDoc.totalPages > 0) {
                loc(isEn, "${infoDoc.totalPages} стр.", "${infoDoc.totalPages} pages")
            } else null,
            isEncrypted = false,
            themeConfig = config,
            onDismiss = { fileInfoDoc = null }
        )
    }

    // Create Folder Dialog
    if (showCreateFolderDialog) {
        FolderNameDialog(
            title = loc("Новая папка", "New folder"),
            initialName = "",
            confirmLabel = loc("Создать", "Create"),
            onDismiss = { showCreateFolderDialog = false },
            onConfirm = { name ->
                scope.launch {
                    val created = container.fileRepository.createFavoriteFolder(name)
                    if (created != null) selectedFolderFilter = created.id
                }
                showCreateFolderDialog = false
            }
        )
    }

    // Rename Folder Dialog
    val folderToRename = renamingFolder
    if (folderToRename != null) {
        FolderNameDialog(
            title = loc("Переименовать папку", "Rename folder"),
            initialName = folderToRename.name,
            confirmLabel = loc("Сохранить", "Save"),
            onDismiss = { renamingFolder = null },
            onConfirm = { newName ->
                scope.launch { container.fileRepository.renameFavoriteFolder(folderToRename.id, newName) }
                renamingFolder = null
            }
        )
    }

    // Delete Folder Confirmation Dialog
    val folderToDelete = deletingFolder
    if (folderToDelete != null) {
        AdaptiveDialog(
            title = loc("Удалить папку?", "Delete folder?"),
            subtitle = folderToDelete.name,
            icon = Icons.Rounded.DeleteOutline,
            onDismissRequest = { deletingFolder = null },
            actions = {
                TextButton(onClick = { deletingFolder = null }) {
                    Text(loc("Отмена", "Cancel"))
                }
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    shape = RoundedCornerShape(adaptiveChipCornerDp(config)),
                    onClick = {
                        scope.launch { container.fileRepository.deleteFavoriteFolder(folderToDelete.id) }
                        if (selectedFolderFilter == folderToDelete.id) selectedFolderFilter = null
                        deletingFolder = null
                    }
                ) {
                    Text(loc("Удалить", "Delete"))
                }
            }
        ) {
            Text(
                text = loc(
                    isEn,
                    "Файлы не удаляются — они останутся в Избранном.",
                    "Files won't be deleted — they will stay in Favorites."
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    // Move Favorite Document to Folder Dialog
    val docToMove = movingDoc
    if (docToMove != null) {
        var inlineNewFolder by remember(docToMove.id) { mutableStateOf("") }
        AdaptiveDialog(
            title = loc("Папка для документа", "Folder for document"),
            subtitle = docToMove.displayName,
            icon = Icons.AutoMirrored.Rounded.DriveFileMove,
            onDismissRequest = { movingDoc = null },
            actions = {
                TextButton(onClick = { movingDoc = null }) {
                    Text(loc("Закрыть", "Close"))
                }
            }
        ) {
            MoveFolderOptionRow(
                label = loc("Без папки", "Unfiled"),
                selected = docToMove.favoriteFolderId == null,
                onClick = {
                    scope.launch { container.fileRepository.moveFavoriteToFolder(docToMove, null) }
                    movingDoc = null
                }
            )
            favoriteFolders.forEach { folder ->
                MoveFolderOptionRow(
                    label = folder.name,
                    selected = docToMove.favoriteFolderId == folder.id,
                    onClick = {
                        scope.launch { container.fileRepository.moveFavoriteToFolder(docToMove, folder.id) }
                        movingDoc = null
                    }
                )
            }
            Spacer(Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AdaptiveTextField(
                    value = inlineNewFolder,
                    onValueChange = { inlineNewFolder = it },
                    placeholder = loc("Новая папка...", "New folder..."),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    enabled = inlineNewFolder.isNotBlank(),
                    shape = RoundedCornerShape(adaptiveChipCornerDp(config)),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    onClick = {
                        val targetName = inlineNewFolder.trim()
                        scope.launch {
                            val created = container.fileRepository.createFavoriteFolder(targetName)
                            if (created != null) {
                                container.fileRepository.moveFavoriteToFolder(docToMove, created.id)
                            }
                        }
                        movingDoc = null
                    }
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun FavoriteFolderChip(
    label: String,
    selected: Boolean,
    shape: RoundedCornerShape,
    showFolderIcon: Boolean = false,
    onClick: () -> Unit
) {
    val config = LocalThemeConfig.current
    val resolvedShape = RoundedCornerShape(adaptiveMorphingChipCornerDp(config, selected))
    if (selected) {
        Row(
            modifier = Modifier
                .clip(resolvedShape)
                .background(MaterialTheme.colorScheme.primary)
                .clickable(onClick = onClick)
                .padding(horizontal = 13.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showFolderIcon) {
                Icon(
                    Icons.Rounded.Folder,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(5.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimary,
                maxLines = 1
            )
        }
    } else {
        SurfaceGlassContainer(
            shape = resolvedShape,
            lightweight = true,
            modifier = Modifier.clickable(onClick = onClick)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showFolderIcon) {
                    Icon(
                        Icons.Rounded.Folder,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun MoveFolderOptionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainerHigh
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
                Icons.Rounded.Folder,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (selected) {
            Icon(
                Icons.Rounded.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun FolderNameDialog(
    title: String,
    initialName: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val config = LocalThemeConfig.current
    var name by remember(initialName) { mutableStateOf(initialName) }
    AdaptiveDialog(
        title = title,
        icon = Icons.Rounded.CreateNewFolder,
        onDismissRequest = onDismiss,
        actions = {
            TextButton(onClick = onDismiss) {
                Text(loc("Отмена", "Cancel"))
            }
            Button(
                enabled = name.isNotBlank(),
                shape = RoundedCornerShape(adaptiveChipCornerDp(config)),
                onClick = { onConfirm(name.trim()) }
            ) {
                Text(confirmLabel)
            }
        }
    ) {
        AdaptiveTextField(
            value = name,
            onValueChange = { name = it },
            placeholder = loc("Учёба, Работа, Чеки...", "Study, Work, Receipts...")
        )
    }
}

private enum class ConverterFilter(val labelRu: String, val labelEn: String) {
    ALL("Все", "All"),
    PDF_AND_IMAGES("PDF и фото", "PDF & Images"),
    OFFICE("Офис и текст", "Office & Text");

    fun label(en: Boolean): String = if (en) labelEn else labelRu
}

@Composable
fun ConverterTabScreen(
    container: AppContainer,
    navViewModel: MainNavViewModel,
    onOpenDocument: (DocumentItem) -> Unit = {},
    pendingStudioRequest: StudioLaunchRequest? = null,
    onConsumePendingStudioRequest: () -> Unit = {},
    topExtraPadding: Dp = 0.dp,
    bottomExtraPadding: Dp = 112.dp
) {
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    val config = LocalThemeConfig.current
    val isEn = LocalIsEnglish.current
    val scope = rememberCoroutineScope()
    val recents by container.fileRepository.recents.collectAsState()
    val scanned by container.fileRepository.scannedFiles.collectAsState()
    val convState by navViewModel.studioConversionState.collectAsState()

    var lokInstalled by remember { mutableStateOf<Boolean?>(null) }
    var converterFilter by rememberSaveable { mutableStateOf(ConverterFilter.ALL) }
    var activePresetId by rememberSaveable { mutableStateOf<String?>(null) }
    var activePdfToolId by rememberSaveable { mutableStateOf<String?>(null) }
    var activePdfInitialDoc by rememberSaveable(stateSaver = NullableDocumentItemSaver) { mutableStateOf(null) }
    var targetConvertDoc by rememberSaveable(stateSaver = NullableDocumentItemSaver) { mutableStateOf(null) }

    val activePreset = remember(activePresetId) {
        activePresetId?.let { id -> ConversionMatrix.presets.firstOrNull { it.id == id } }
    }
    val activePdfTool = remember(activePdfToolId) {
        activePdfToolId?.let { id -> PdfToolkitTool.entries.firstOrNull { it.id == id } }
    }

    LaunchedEffect(pendingStudioRequest) {
        when (val req = pendingStudioRequest) {
            is StudioLaunchRequest.OpenPdfTool -> {
                val matched = PdfToolkitTool.entries.firstOrNull { it.id == req.toolId }
                if (matched != null) {
                    navViewModel.cancelStudioConversion()
                    activePresetId = null
                    targetConvertDoc = null
                    activePdfInitialDoc = req.document
                    activePdfToolId = matched.id
                }
                onConsumePendingStudioRequest()
            }
            is StudioLaunchRequest.ConvertDocument -> {
                navViewModel.cancelStudioConversion()
                activePdfToolId = null
                activePdfInitialDoc = null
                activePresetId = null
                targetConvertDoc = req.document
                onConsumePendingStudioRequest()
            }
            null -> Unit
        }
    }
    val modalHost = LocalModalHost.current
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val isConverting = convState.isConverting
    val convertingLabel = convState.convertingLabel
    val conversionError = convState.conversionError
    val savedMessage = convState.savedMessage
    val pendingPasswordSource = convState.pendingPasswordSource
    val wrongPassword = convState.wrongPassword
    val convertedResult: Pair<File, DocumentFormat>? = remember(convState.convertedResultPath, convState.convertedResultFormatName) {
        val path = convState.convertedResultPath ?: return@remember null
        val fmtName = convState.convertedResultFormatName ?: return@remember null
        val file = File(path).takeIf { it.exists() } ?: return@remember null
        val fmt = runCatching { DocumentFormat.valueOf(fmtName) }.getOrNull() ?: return@remember null
        file to fmt
    }

    BackHandler(enabled = (activePreset != null || targetConvertDoc != null) && activePdfTool == null && modalHost?.isShowing != true) {
        if (activePreset != null) {
            navViewModel.cancelStudioConversion()
            activePresetId = null
            searchQuery = ""
        } else {
            targetConvertDoc = null
        }
    }

    val saveConvertedMime = convertedResult?.second?.mimeType ?: "*/*"
    val saveConvertedContract = remember(saveConvertedMime) { PersistableCreateDocument(saveConvertedMime) }
    val saveConvertedLauncher = rememberLauncherForActivityResult(
        contract = saveConvertedContract
    ) { targetUri: Uri? ->
        val res = convertedResult ?: return@rememberLauncherForActivityResult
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
                    navViewModel.updateStudioConversion {
                        it.copy(savedMessage = loc(isEn, "Сохранено: ${resolved.displayName}", "Saved: ${resolved.displayName}"))
                    }
                }.onFailure { err ->
                    navViewModel.updateStudioConversion {
                        it.copy(
                            conversionError = err.localizedMessage
                                ?: loc(isEn, "Не удалось сохранить результат", "Failed to save result")
                        )
                    }
                }
            }
        }
    }

    val runConversion: (DocumentItem, DocumentFormat, String?) -> Unit = { source, targetFmt, pwd ->
        val label = "${source.displayName} → ${targetFmt.extension.uppercase()}"
        navViewModel.launchStudioConversion(label) {
            var tempWsHash: String? = null
            try {
                suspendRunCatching {
                    val ws = container.workspaceManager.openEphemeralWorkspace(source)
                    tempWsHash = ws.docHash
                    val baseName = FileSafetyUtils.sanitizeBaseName(source.displayName, "converted")
                    val outDir = File(appContext.cacheDir, "converted").apply { mkdirs() }
                    val outFile = FileSafetyUtils.safeChildFile(
                        outDir,
                        "$baseName.${targetFmt.extension}",
                        "converted.${targetFmt.extension}"
                    )
                    if (source.format == DocumentFormat.PDF && targetFmt == DocumentFormat.DOCX) {
                        try {
                            PdfToolkit.pdfToDocx(appContext, ws.workingFile, outFile, pwd)
                            navViewModel.updateStudioConversion {
                                it.copy(
                                    pendingPasswordSource = null,
                                    wrongPassword = false,
                                    convertedResultPath = outFile.absolutePath,
                                    convertedResultFormatName = targetFmt.name
                                )
                            }
                        } catch (_: SecurityException) {
                            navViewModel.updateStudioConversion {
                                it.copy(
                                    pendingPasswordSource = source to targetFmt,
                                    wrongPassword = !pwd.isNullOrEmpty()
                                )
                            }
                        }
                    } else {
                        when (val res = container.lokClient.convertDocument(ws.workingFile, outFile, targetFmt.extension, pwd)) {
                            is LokConversionResult.Success -> {
                                navViewModel.updateStudioConversion {
                                    it.copy(
                                        pendingPasswordSource = null,
                                        wrongPassword = false,
                                        convertedResultPath = res.outputFile.absolutePath,
                                        convertedResultFormatName = targetFmt.name
                                    )
                                }
                            }
                            is LokConversionResult.PasswordRequired -> {
                                navViewModel.updateStudioConversion {
                                    it.copy(
                                        pendingPasswordSource = source to targetFmt,
                                        wrongPassword = res.wrongPassword
                                    )
                                }
                            }
                            is LokConversionResult.Error -> {
                                navViewModel.updateStudioConversion {
                                    it.copy(
                                        pendingPasswordSource = null,
                                        conversionError = res.message
                                    )
                                }
                            }
                        }
                    }
                }.onFailure { err ->
                    navViewModel.updateStudioConversion {
                        it.copy(
                            conversionError = err.localizedMessage
                                ?: loc(isEn, "Ошибка конвертации", "Conversion error")
                        )
                    }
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

    val pickForPresetContract = remember { PersistableOpenDocument() }
    val pickForPresetLauncher = rememberLauncherForActivityResult(
        contract = pickForPresetContract
    ) { uri: Uri? ->
        val preset = activePreset ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            navViewModel.launchStudioWork {
                suspendRunCatching {
                    container.fileRepository.resolveDocumentFromUri(uri, persistPermission = true)
                }.onSuccess { doc ->
                    if (doc.format !in preset.sourceFormats) {
                        navViewModel.updateStudioConversion {
                            it.copy(
                                conversionError = loc(
                                    isEn,
                                    "Неподходящий формат файла (${doc.badgeLabel()}). Требуется: ${preset.acceptedSubtitle}",
                                    "Unsupported file format (${doc.badgeLabel()}). Expected: ${preset.acceptedSubtitle}"
                                )
                            )
                        }
                    } else {
                        runConversion(doc, preset.targetFormat, null)
                    }
                }.onFailure { err ->
                    navViewModel.updateStudioConversion {
                        it.copy(
                            conversionError = err.localizedMessage
                                ?: loc(isEn, "Не удалось открыть выбранный файл", "Failed to open selected file")
                        )
                    }
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        lokInstalled = container.lokClient.isNativeEngineInstalled()
    }

    val preset = activePreset
    val compatibleFiles = remember(preset, recents, scanned, searchQuery) {
        if (preset == null) {
            emptyList()
        } else {
            val merged = mergeLibraryDocuments(recents, scanned)
                .filter { it.format in preset.sourceFormats }
            val q = searchQuery.trim()
            if (q.isEmpty()) merged
            else merged.filter { it.displayName.contains(q, ignoreCase = true) }
        }
    }

    val sectionGap = config.uiDensity.listSpacingDp.dp
    val cardCorner = adaptiveCornerDp(config)
    val chipCorner = adaptiveChipCornerDp(config)

    Box(modifier = Modifier.fillMaxSize()) {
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
        if (preset == null) {
            // STEP 1: Studio hub (PDF tools hero + smart file handoff + format converter)
            item(key = "conv_header") {
                ScreenTitleHeader(
                    title = loc("Студия", "Studio"),
                    subtitle = loc("PDF-инструменты и конвертация", "PDF tools & conversion")
                )
            }

            // Smart "with this file" handoff banner when launched from Library / Favorites / Viewer
            val attachedDoc = targetConvertDoc
            if (attachedDoc != null) {
                val compatiblePresets = ConversionMatrix.presets.filter { attachedDoc.format in it.sourceFormats }
                item(key = "studio_attached_doc") {
                    SurfaceGlassContainer(
                        shape = RoundedCornerShape(cardCorner),
                        lightweight = false,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AdaptiveFileBadge(
                                    label = attachedDoc.badgeLabel(),
                                    badgeColor = formatBadgeColor(attachedDoc.format),
                                    size = 40.dp,
                                    fontSize = 10.5.sp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = loc("Выбранный файл", "Selected file"),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = attachedDoc.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = { targetConvertDoc = null },
                                    modifier = Modifier.defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = loc("Убрать файл", "Clear file"),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (compatiblePresets.isNotEmpty()) {
                                Text(
                                    text = loc("Конвертировать сразу в:", "Convert directly to:"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    compatiblePresets.take(4).forEach { targetPreset ->
                                        val canRun = lokInstalled != false || targetPreset.id == "pdf_to_docx"
                                        FilledTonalButton(
                                            enabled = canRun && !isConverting,
                                            shape = RoundedCornerShape(chipCorner),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                navViewModel.cancelStudioConversion()
                                                activePresetId = targetPreset.id
                                                searchQuery = ""
                                                targetConvertDoc = null
                                                runConversion(attachedDoc, targetPreset.targetFormat, null)
                                            }
                                        ) {
                                            Text(
                                                text = targetPreset.targetBadge,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    text = loc(
                                        "Для формата ${attachedDoc.badgeLabel()} нет доступных направлений конвертации.",
                                        "No conversion targets available for ${attachedDoc.badgeLabel()}."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (attachedDoc.format == DocumentFormat.PDF) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        PdfToolkitTool.ORGANIZE_PDF to loc("Страницы", "Pages"),
                                        PdfToolkitTool.COMPRESS_PDF to loc("Сжать", "Compress"),
                                        PdfToolkitTool.SPLIT_PDF to loc("Разделить", "Split")
                                    ).forEach { (pdfTool, shortLabel) ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(chipCorner))
                                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                                                .clickable {
                                                    activePdfInitialDoc = attachedDoc
                                                    activePdfToolId = pdfTool.id
                                                    targetConvertDoc = null
                                                }
                                                .padding(vertical = 9.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = shortLabel,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (lokInstalled == false) {
                item(key = "conv_engine_err") {
                    SurfaceGlassContainer(
                        shape = RoundedCornerShape(cardCorner),
                        lightweight = true,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Rounded.SwapHoriz,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = loc("Модуль конвертации недоступен", "Conversion engine unavailable"),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Category filter chips to tame the 14+ conversion tools
            item(key = "conv_filter_chips") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ConverterFilter.entries, key = { it.name }) { filter ->
                        val selected = converterFilter == filter
                        val morphShape = RoundedCornerShape(adaptiveMorphingChipCornerDp(config, selected))
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .clip(morphShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .clickable { converterFilter = filter }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = filter.label(isEn),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        } else {
                            SurfaceGlassContainer(
                                shape = morphShape,
                                lightweight = true,
                                modifier = Modifier.clickable { converterFilter = filter }
                            ) {
                                Text(
                                    text = filter.label(isEn),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            val openPreset: (ConversionPreset) -> Unit = { itemPreset ->
                navViewModel.cancelStudioConversion()
                activePresetId = itemPreset.id
                searchQuery = ""
            }

            if (converterFilter == ConverterFilter.ALL) {
                // Hero PDF Studio Grid (all 6 offline PDF tools front and center)
                item(key = "studio_pdf_hero_hdr") {
                    Text(
                        text = loc("Инструменты PDF", "PDF studio tools"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                val heroTools = listOf(
                    PdfToolkitTool.IMAGES_TO_PDF,
                    PdfToolkitTool.MERGE_PDF,
                    PdfToolkitTool.COMPRESS_PDF,
                    PdfToolkitTool.ORGANIZE_PDF,
                    PdfToolkitTool.SPLIT_PDF,
                    PdfToolkitTool.PDF_TO_IMAGES
                )
                val heroRows = heroTools.chunked(2)
                items(heroRows.size, key = { idx -> "studio_pdf_hero_row_$idx" }) { rowIdx ->
                    val pair = heroRows[rowIdx]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { toolItem ->
                            PdfToolkitPresetCard(
                                tool = toolItem,
                                cornerRadius = cardCorner,
                                elevated = rowIdx == 0,
                                onClick = {
                                    activePdfInitialDoc = null
                                    activePdfToolId = toolItem.id
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }

                ConversionGroup.entries.forEach { group ->
                    val groupPresets = ConversionMatrix.presets.filter { it.group == group }
                    if (groupPresets.isNotEmpty()) {
                        item(key = "conv_group_${group.name}") {
                            Text(
                                text = group.title(isEn),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                        val rows = groupPresets.chunked(2)
                        items(rows.size, key = { idx -> "conv_row_${group.name}_$idx" }) { rowIdx ->
                            val pair = rows[rowIdx]
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { itemPreset ->
                                    ConversionPresetCard(
                                        preset = itemPreset,
                                        enabled = lokInstalled != false || itemPreset.id == "pdf_to_docx",
                                        cornerRadius = cardCorner,
                                        onClick = { openPreset(itemPreset) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            } else if (converterFilter == ConverterFilter.PDF_AND_IMAGES) {
                item(key = "conv_group_pdf_toolkit") {
                    Text(
                        text = loc("Изображения и PDF", "Images & PDF"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                val toolkitRows = PdfToolkitTool.entries.chunked(2)
                items(toolkitRows.size, key = { idx -> "conv_toolkit_row_$idx" }) { rowIdx ->
                    val pair = toolkitRows[rowIdx]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { toolItem ->
                            PdfToolkitPresetCard(
                                tool = toolItem,
                                cornerRadius = cardCorner,
                                elevated = rowIdx == 0,
                                onClick = {
                                    activePdfInitialDoc = null
                                    activePdfToolId = toolItem.id
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                val pdfPresets = ConversionMatrix.presets.filter {
                    it.targetFormat == DocumentFormat.PDF || DocumentFormat.PDF in it.sourceFormats
                }
                item(key = "conv_group_pdf_conv") {
                    Text(
                        text = loc("Конвертация PDF", "PDF conversion"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                val pdfRows = pdfPresets.chunked(2)
                items(pdfRows.size, key = { idx -> "conv_pdf_row_$idx" }) { rowIdx ->
                    val pair = pdfRows[rowIdx]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { itemPreset ->
                            ConversionPresetCard(
                                preset = itemPreset,
                                enabled = lokInstalled != false || itemPreset.id == "pdf_to_docx",
                                cornerRadius = cardCorner,
                                onClick = { openPreset(itemPreset) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            } else {
                ConversionGroup.entries.forEach { group ->
                    val groupPresets = ConversionMatrix.presets.filter { it.group == group }
                    item(key = "conv_office_group_${group.name}") {
                        Text(
                            text = group.title(isEn),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    val rows = groupPresets.chunked(2)
                    items(rows.size, key = { idx -> "conv_office_row_${group.name}_$idx" }) { rowIdx ->
                        val pair = rows[rowIdx]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { itemPreset ->
                                ConversionPresetCard(
                                    preset = itemPreset,
                                    enabled = lokInstalled != false || itemPreset.id == "pdf_to_docx",
                                    cornerRadius = cardCorner,
                                    onClick = { openPreset(itemPreset) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        } else {
            // STEP 2: Pick a compatible recent/scanned file with search OR pick manually
            item(key = "conv_step2_header") {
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
                            .clickable(role = Role.Button) {
                                navViewModel.cancelStudioConversion()
                                activePresetId = null
                                searchQuery = ""
                            }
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
                            text = preset.localizedTitle(isEn),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (preset.isLossy) {
                                loc(
                                    isEn,
                                    "${preset.acceptedSubtitle} • форматирование может упроститься",
                                    "${preset.acceptedSubtitle} • layout may simplify"
                                )
                            } else {
                                preset.acceptedSubtitle
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Progress / Error / Converted Result Card
            if (isConverting || conversionError != null || convertedResult != null) {
                item(key = "conv_status_card") {
                    AdaptiveSectionCard {
                        if (isConverting) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AdaptiveLoadingIndicator(size = 20.dp, strokeWidth = 2.2.dp)
                                    Text(
                                        text = loc(
                                            isEn,
                                            "Конвертация: ${convertingLabel.orEmpty()}...",
                                            "Converting: ${convertingLabel.orEmpty()}..."
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                AdaptiveLinearProgressIndicator()
                            }
                        }
                        conversionError?.let { err ->
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = err,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilledTonalButton(
                                        onClick = {
                                            navViewModel.updateStudioConversion { it.copy(conversionError = null) }
                                            val mimes = preset.sourceFormats.map { it.mimeType }.distinct().toTypedArray()
                                            pickForPresetLauncher.launch(if (mimes.isNotEmpty()) mimes else arrayOf("*/*"))
                                        },
                                        shape = RoundedCornerShape(chipCorner),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(loc("Другой файл", "Pick another"), fontSize = 13.sp)
                                    }
                                    TextButton(
                                        onClick = { navViewModel.updateStudioConversion { it.copy(conversionError = null) } },
                                        modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                                    ) {
                                        Text(loc("Скрыть", "Dismiss"))
                                    }
                                }
                            }
                        }
                        convertedResult?.let { (file, fmt) ->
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
                                        text = loc(
                                            isEn,
                                            "Готово: ${file.name} (${formatSize(file.length(), false)})",
                                            "Done: ${file.name} (${formatSize(file.length(), true)})"
                                        ),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { saveConvertedLauncher.launch(file.name) },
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
                                            val tempDoc = DocumentItem(
                                                id = FileRepository.hashSource(source.rawId),
                                                displayName = file.name,
                                                source = source,
                                                format = fmt,
                                                sizeBytes = file.length(),
                                                lastModifiedMs = file.lastModified(),
                                                originLabel = loc(isEn, "Конвертер", "Converted")
                                            )
                                            onOpenDocument(tempDoc)
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(chipCorner)
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(loc("Открыть", "Open"), fontSize = 13.sp)
                                    }
                                }
                                savedMessage?.let { msg ->
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Search bar across compatible files
            item(key = "conv_search") {
                SurfaceGlassContainer(
                    shape = RoundedCornerShape(chipCorner),
                    lightweight = true,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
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
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = loc(
                                        isEn,
                                        "Поиск (${preset.acceptedSubtitle})...",
                                        "Search (${preset.acceptedSubtitle})..."
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            val convFontManager = LocalCustomFontManager.current
                            val convFontVersion = convFontManager?.fontLoadVersion?.collectAsState()?.value ?: 0
                            val convAppFont = remember(config.appFont, config.appCustomFontFile, convFontManager, convFontVersion) {
                                convFontManager?.resolve(config.appFont, config.appCustomFontFile)
                                    ?: config.appFont.toFontFamily()
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontFamily = convAppFont,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = (15f * config.appFontScale).sp
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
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

            // Manual file picker button
            item(key = "conv_pick_saf") {
                Button(
                    onClick = {
                        val mimes = preset.sourceFormats.map { it.mimeType }.distinct().toTypedArray()
                        pickForPresetLauncher.launch(if (mimes.isNotEmpty()) mimes else arrayOf("*/*"))
                    },
                    enabled = (lokInstalled == true || preset.id == "pdf_to_docx") && !isConverting,
                    shape = RoundedCornerShape(chipCorner),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(loc("Выбрать с устройства", "Pick from device"))
                }
            }

            // Compatible recent & scanned files list
            if (compatibleFiles.isNotEmpty()) {
                item(key = "conv_files_header") {
                    Text(
                        text = formatFilesCount(compatibleFiles.size, isEn),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            if (compatibleFiles.isEmpty()) {
                item(key = "conv_files_empty") {
                    AdaptiveSectionCard {
                        Text(
                            text = if (searchQuery.isNotBlank()) {
                                loc(
                                    isEn,
                                    "По запросу «$searchQuery» файлов не найдено.",
                                    "No files match \"$searchQuery\"."
                                )
                            } else {
                                loc(
                                    isEn,
                                    "Подходящих файлов (${preset.acceptedSubtitle}) нет в списке.",
                                    "No matching files (${preset.acceptedSubtitle}) found."
                                )
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                adaptiveGroupedItems(
                    items = compatibleFiles,
                    config = config,
                    key = { _, item -> "conv_${preset.id}_${item.id}" }
                ) { item, _ ->
                    DocumentRowContent(
                        item = item,
                        onClick = { runConversion(item, preset.targetFormat, null) },
                        onToggleFavorite = { scope.launch { container.fileRepository.toggleFavorite(item) } }
                    )
                }
            }
        }
    }

    pendingPasswordSource?.let { (source, targetFmt) ->
        PdfPasswordDialog(
            wrongPassword = wrongPassword,
            onSubmit = { pwd -> runConversion(source, targetFmt, pwd) },
            onDismiss = {
                navViewModel.updateStudioConversion {
                    it.copy(pendingPasswordSource = null, wrongPassword = false)
                }
            }
        )
    }

    activePdfTool?.let { selectedTool ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            PdfToolkitStepScreen(
                tool = selectedTool,
                container = container,
                navViewModel = navViewModel,
                initialDocument = activePdfInitialDoc,
                onBack = {
                    activePdfToolId = null
                    activePdfInitialDoc = null
                },
                onOpenDocument = onOpenDocument,
                topExtraPadding = topExtraPadding,
                bottomExtraPadding = bottomExtraPadding
            )
        }
    }
    }
}

@Composable
private fun ConversionPresetCard(
    preset: ConversionPreset,
    enabled: Boolean,
    cornerRadius: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEn = LocalIsEnglish.current
    val srcColor = formatBadgeColor(preset.sourceFormats.firstOrNull() ?: DocumentFormat.DOCX)
    val dstColor = formatBadgeColor(preset.targetFormat)

    SurfaceGlassContainer(
        shape = RoundedCornerShape(cornerRadius),
        lightweight = true,
        modifier = modifier.clickable(enabled = enabled, onClick = onClick)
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
                        .background(srcColor)
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = preset.sourceBadge,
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
                        .background(dstColor)
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = preset.targetBadge,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = preset.localizedTitle(isEn),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            val subtitleText = when {
                !preset.isLossy -> preset.acceptedSubtitle
                preset.id == "pdf_to_docx" -> loc(isEn, "Базовая вёрстка", "Basic layout")
                preset.id == "excel_to_csv" -> loc(isEn, "Только данные таблиц", "Table data only")
                preset.id == "doc_to_txt" -> loc(isEn, "Только текст", "Plain text only")
                else -> loc(isEn, "Базовая вёрстка", "Basic layout")
            }
            Text(
                text = subtitleText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ContinueReadingCard(
    item: DocumentItem,
    onClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    val context = LocalContext.current
    val config = LocalThemeConfig.current
    val isEn = LocalIsEnglish.current
    val haptic = LocalHapticFeedback.current
    val badgeColor = formatBadgeColor(item.format)
    val badgeShape = adaptiveBadgeShape(config)
    val cardCorner = adaptiveCornerDp(config)

    var pdfPreview by remember(item.source.rawId, item.lastModifiedMs, item.sizeBytes) {
        mutableStateOf<ImageBitmap?>(null)
    }
    LaunchedEffect(item.source.rawId, item.format, item.lastModifiedMs, item.sizeBytes) {
        if (item.format == DocumentFormat.PDF) {
            val bmp = PdfToolkit.renderPdfPageThumbnail(
                context = context,
                source = item.source,
                pageIndex = 0,
                targetWidthPx = 180,
                cacheTag = "${item.lastModifiedMs}_${item.sizeBytes}"
            )
            pdfPreview = bmp?.asImageBitmap()
        } else {
            pdfPreview = null
        }
    }

    val subtitle = remember(item.sizeBytes, item.totalPages, item.lastPage, item.originLabel, isEn) {
        buildList {
            if (item.totalPages > 0) {
                add(loc(isEn, "Стр. ${item.lastPage + 1} из ${item.totalPages}", "Page ${item.lastPage + 1} of ${item.totalPages}"))
            }
            if (item.sizeBytes > 0) add(formatSize(item.sizeBytes, isEn))
            if (item.totalPages <= 0 && item.originLabel.isNotBlank()) add(item.originLabel)
        }.joinToString(" • ")
    }
    val progress = remember(item.lastPage, item.totalPages) {
        if (item.totalPages > 1) {
            ((item.lastPage + 1).toFloat() / item.totalPages.toFloat()).coerceIn(0.04f, 1f)
        } else null
    }

    SurfaceGlassContainer(
        shape = RoundedCornerShape(cardCorner),
        lightweight = false,
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    if (config.lensHaptics) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    onMoreClick()
                }
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val preview = pdfPreview
                if (preview != null) {
                    val previewShape = RoundedCornerShape(10.dp)
                    Box(
                        modifier = Modifier
                            .width(46.dp)
                            .height(62.dp)
                            .clip(previewShape)
                            .background(Color.White)
                            .border(
                                width = 0.85.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f),
                                shape = previewShape
                            )
                    ) {
                        Image(
                            bitmap = preview,
                            contentDescription = item.displayName,
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.TopCenter,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(3.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(badgeColor.copy(alpha = 0.88f))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "PDF",
                                color = Color.White,
                                fontSize = 7.5.sp,
                                lineHeight = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    AdaptiveFileBadge(
                        label = item.badgeLabel(),
                        badgeColor = badgeColor,
                        size = 46.dp,
                        fontSize = 11.5.sp,
                        shape = badgeShape
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoStories,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = loc("Продолжить чтение", "Continue reading"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = item.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitle.isNotEmpty()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(onClick = onMoreClick) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = loc("Действия с файлом", "File actions"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            if (progress != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }
    }
}

@Composable
private fun DocumentQuickActionsDialog(
    document: DocumentItem,
    isInRecents: Boolean,
    container: AppContainer,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
    onMoveToFolder: (() -> Unit)? = null,
    onOpenPdfTool: (PdfToolkitTool) -> Unit,
    onOpenConverter: () -> Unit,
    onShowInfo: () -> Unit,
    onRemoveRecent: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val config = LocalThemeConfig.current
    val isEn = LocalIsEnglish.current
    val scope = rememberCoroutineScope()
    val chipRadius = adaptiveChipCornerDp(config).coerceIn(10.dp, 16.dp)
    var isSharing by remember { mutableStateOf(false) }

    val subtitle = remember(document.sizeBytes, document.totalPages, document.originLabel, isEn) {
        buildList {
            add(document.badgeLabel())
            if (document.sizeBytes > 0L) add(formatSize(document.sizeBytes, isEn))
            if (document.totalPages > 0) add(loc(isEn, "${document.totalPages} стр.", "${document.totalPages} pages"))
            if (document.originLabel.isNotBlank()) add(document.originLabel)
        }.joinToString(" • ")
    }

    AdaptiveDialog(
        title = document.displayName,
        subtitle = subtitle,
        icon = Icons.Rounded.Description,
        onDismissRequest = onDismiss,
        actions = {
            TextButton(onClick = onDismiss) {
                Text(loc("Закрыть", "Close"))
            }
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            QuickActionRow(
                icon = Icons.AutoMirrored.Rounded.OpenInNew,
                label = loc("Открыть", "Open"),
                corner = chipRadius,
                onClick = onOpen
            )
            QuickActionRow(
                icon = Icons.Rounded.Share,
                label = if (isSharing) loc("Подготовка файла…", "Preparing file…") else loc("Поделиться", "Share"),
                corner = chipRadius,
                enabled = !isSharing,
                onClick = {
                    isSharing = true
                    scope.launch {
                        var tempHash: String? = null
                        try {
                            suspendRunCatching {
                                val ws = container.workspaceManager.openEphemeralWorkspace(document)
                                tempHash = ws.docHash
                                DocumentPrintHelper.shareWorkingFile(context, document, ws.workingFile)
                            }.onFailure { err ->
                                onShowMessage(err.localizedMessage ?: loc(isEn, "Не удалось поделиться файлом", "Failed to share file"))
                            }
                        } finally {
                            tempHash?.let { hash ->
                                container.applicationScope.launch {
                                    container.workspaceManager.cleanWorkspace(hash)
                                }
                            }
                            isSharing = false
                            onDismiss()
                        }
                    }
                }
            )
            QuickActionRow(
                icon = if (document.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                label = if (document.isFavorite) {
                    loc("Убрать из избранного", "Remove from favorites")
                } else {
                    loc("Добавить в избранное", "Add to favorites")
                },
                iconTint = if (document.isFavorite) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurface,
                corner = chipRadius,
                onClick = {
                    onToggleFavorite()
                    onDismiss()
                }
            )
            if (onMoveToFolder != null) {
                QuickActionRow(
                    icon = Icons.AutoMirrored.Rounded.DriveFileMove,
                    label = loc("Перенести в папку", "Move to folder"),
                    corner = chipRadius,
                    onClick = onMoveToFolder
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                modifier = Modifier.padding(vertical = 4.dp)
            )

            if (document.format == DocumentFormat.PDF) {
                QuickActionRow(
                    icon = Icons.Rounded.ViewModule,
                    label = PdfToolkitTool.ORGANIZE_PDF.title(isEn),
                    corner = chipRadius,
                    onClick = { onOpenPdfTool(PdfToolkitTool.ORGANIZE_PDF) }
                )
                QuickActionRow(
                    icon = Icons.Rounded.Compress,
                    label = PdfToolkitTool.COMPRESS_PDF.title(isEn),
                    corner = chipRadius,
                    onClick = { onOpenPdfTool(PdfToolkitTool.COMPRESS_PDF) }
                )
                QuickActionRow(
                    icon = Icons.AutoMirrored.Rounded.CallSplit,
                    label = PdfToolkitTool.SPLIT_PDF.title(isEn),
                    corner = chipRadius,
                    onClick = { onOpenPdfTool(PdfToolkitTool.SPLIT_PDF) }
                )
                QuickActionRow(
                    icon = Icons.Rounded.Image,
                    label = PdfToolkitTool.PDF_TO_IMAGES.title(isEn),
                    corner = chipRadius,
                    onClick = { onOpenPdfTool(PdfToolkitTool.PDF_TO_IMAGES) }
                )
                QuickActionRow(
                    icon = Icons.AutoMirrored.Rounded.MergeType,
                    label = PdfToolkitTool.MERGE_PDF.title(isEn),
                    corner = chipRadius,
                    onClick = { onOpenPdfTool(PdfToolkitTool.MERGE_PDF) }
                )
                QuickActionRow(
                    icon = Icons.Rounded.SwapHoriz,
                    label = loc("Конвертировать", "Convert"),
                    corner = chipRadius,
                    onClick = onOpenConverter
                )
            } else if (document.format.isOffice || document.format.isTextEditable) {
                QuickActionRow(
                    icon = Icons.Rounded.SwapHoriz,
                    label = loc("Конвертировать", "Convert"),
                    corner = chipRadius,
                    onClick = onOpenConverter
                )
            }

            QuickActionRow(
                icon = Icons.Rounded.Info,
                label = loc("Свойства файла", "File info"),
                corner = chipRadius,
                onClick = onShowInfo
            )

            if (isInRecents) {
                QuickActionRow(
                    icon = Icons.Rounded.DeleteOutline,
                    label = loc("Убрать из недавних", "Remove from recents"),
                    contentColor = MaterialTheme.colorScheme.error,
                    iconTint = MaterialTheme.colorScheme.error,
                    backgroundColor = MaterialTheme.colorScheme.error.copy(alpha = 0.08f),
                    corner = chipRadius,
                    onClick = onRemoveRecent
                )
            }
        }
    }
}

@Composable
private fun QuickActionRow(
    icon: ImageVector,
    label: String,
    corner: Dp,
    enabled: Boolean = true,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    iconTint: Color = contentColor.copy(alpha = 0.88f),
    backgroundColor: Color = Color.Transparent,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(corner))
            .background(backgroundColor)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun DocumentRowContent(
    item: DocumentItem,
    folderBadge: String? = null,
    onClick: () -> Unit,
    onMoveToFolder: (() -> Unit)? = null,
    onMoreClick: (() -> Unit)? = null,
    onToggleFavorite: () -> Unit
) {
    val config = LocalThemeConfig.current
    val isEn = LocalIsEnglish.current
    val haptic = LocalHapticFeedback.current
    val animScope = rememberCoroutineScope()
    val starScale = remember { Animatable(1f) }
    val badgeColor = formatBadgeColor(item.format)
    val badgeShape = adaptiveBadgeShape(config)
    val badgeSize = config.fileBadgeSizeDp.coerceIn(30, 58)
    val badgeFontSp = (badgeSize * 0.24f).coerceIn(8.5f, 13.5f).sp

    val rowClickMod = if (onMoreClick != null) {
        Modifier.combinedClickable(
            onClick = onClick,
            onLongClick = {
                if (config.lensHaptics) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                }
                onMoreClick()
            }
        )
    } else {
        Modifier.clickable(onClick = onClick)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(rowClickMod)
            .padding(
                start = 14.dp,
                end = if (onMoreClick != null) 4.dp else 10.dp,
                top = config.uiDensity.rowVerticalDp.dp,
                bottom = config.uiDensity.rowVerticalDp.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AdaptiveFileBadge(
            label = item.badgeLabel(),
            badgeColor = badgeColor,
            size = badgeSize.dp,
            fontSize = badgeFontSp,
            shape = badgeShape
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.displayName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val metaParts = remember(folderBadge, item.sizeBytes, item.totalPages, item.lastPage, item.originLabel, isEn) {
                buildList {
                    if (!folderBadge.isNullOrBlank()) add(folderBadge)
                    if (item.sizeBytes > 0) add(formatSize(item.sizeBytes, isEn))
                    if (item.totalPages > 0) add(
                        loc(isEn, "Стр. ${item.lastPage + 1}/${item.totalPages}", "p. ${item.lastPage + 1}/${item.totalPages}")
                    )
                    if (item.originLabel.isNotBlank()) add(item.originLabel)
                }.joinToString(" • ")
            }
            if (metaParts.isNotEmpty()) {
                Text(
                    text = metaParts,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (onMoveToFolder != null) {
            IconButton(onClick = onMoveToFolder) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.DriveFileMove,
                    contentDescription = loc("В папку", "Move to folder"),
                    tint = if (item.favoriteFolderId != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        IconButton(
            onClick = {
                if (config.lensHaptics) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                if (config.microAnimations) {
                    animScope.launch {
                        starScale.snapTo(1f)
                        starScale.animateTo(1.28f, tween(90))
                        starScale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 650f))
                    }
                }
                onToggleFavorite()
            },
            modifier = Modifier.defaultMinSize(minWidth = 44.dp, minHeight = 48.dp)
        ) {
            Icon(
                imageVector = if (item.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                contentDescription = if (item.isFavorite) {
                    loc("Убрать из избранного", "Remove from favorites")
                } else {
                    loc("Добавить в избранное", "Add to favorites")
                },
                tint = if (item.isFavorite) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.graphicsLayer {
                    scaleX = starScale.value
                    scaleY = starScale.value
                }
            )
        }
        if (onMoreClick != null) {
            IconButton(
                onClick = onMoreClick,
                modifier = Modifier.defaultMinSize(minWidth = 44.dp, minHeight = 48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = loc("Действия с файлом", "File actions"),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

internal fun formatFilesCount(count: Int, en: Boolean = AppLocaleState.isEnglish): String {
    if (en) return if (count == 1) "1 file" else "$count files"
    val mod100 = count % 100
    val mod10 = count % 10
    val word = when {
        mod100 in 11..14 -> "файлов"
        mod10 == 1 -> "файл"
        mod10 in 2..4 -> "файла"
        else -> "файлов"
    }
    return "$count $word"
}

internal fun formatBadgeColor(format: DocumentFormat): Color = when (format.category) {
    DocumentCategory.WORD -> Color(0xFF2563EB)
    DocumentCategory.EXCEL -> Color(0xFF059669)
    DocumentCategory.PPT -> Color(0xFFEA580C)
    DocumentCategory.PDF -> Color(0xFFDC2626)
    DocumentCategory.TEXT -> Color(0xFF475569)
    DocumentCategory.ALL -> Color(0xFF475569)
}

internal fun formatSize(bytes: Long, en: Boolean = AppLocaleState.isEnglish): String = when {
    bytes >= 1024 * 1024 -> "%.1f %s".format(bytes / (1024f * 1024f), if (en) "MB" else "МБ")
    bytes >= 1024 -> "${bytes / 1024} ${if (en) "KB" else "КБ"}"
    else -> "$bytes ${if (en) "B" else "Б"}"
}

internal fun buildAllFilesAccessIntent(packageName: String): Intent =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        Intent(
            Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
            "package:$packageName".toUri()
        )
    } else {
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:$packageName".toUri())
    }

@Composable
internal fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    body: String,
    primaryLabel: String,
    onPrimaryClick: () -> Unit,
    secondaryLabel: String? = null,
    onSecondaryClick: (() -> Unit)? = null,
    iconTint: Color = MaterialTheme.colorScheme.primary
) {
    val config = LocalThemeConfig.current
    val chipShape = RoundedCornerShape(adaptiveChipCornerDp(config))
    AdaptiveSectionCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(2.dp))
            Button(
                onClick = onPrimaryClick,
                shape = chipShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Text(primaryLabel, fontWeight = FontWeight.SemiBold)
            }
            if (!secondaryLabel.isNullOrBlank() && onSecondaryClick != null) {
                FilledTonalButton(
                    onClick = onSecondaryClick,
                    shape = chipShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(secondaryLabel, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
