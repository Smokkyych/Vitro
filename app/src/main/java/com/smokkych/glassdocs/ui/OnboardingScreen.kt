package com.smokkych.glassdocs.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smokkych.glassdocs.AppContainer
import com.smokkych.glassdocs.core.ui.AppLanguage
import com.smokkych.glassdocs.core.ui.AppStylePreset
import com.smokkych.glassdocs.core.ui.AppThemeConfig
import com.smokkych.glassdocs.core.ui.GlassSurface
import com.smokkych.glassdocs.core.ui.LocalGlassBackdrop
import com.smokkych.glassdocs.core.ui.LocalIsDarkTheme
import com.smokkych.glassdocs.core.ui.LocalIsEnglish
import com.smokkych.glassdocs.core.ui.LocalThemeConfig
import com.smokkych.glassdocs.core.ui.SurfaceGlassContainer
import com.smokkych.glassdocs.core.ui.UiStyle
import com.smokkych.glassdocs.core.ui.adaptiveBadgeShape
import com.smokkych.glassdocs.core.ui.adaptiveChipCornerDp
import com.smokkych.glassdocs.core.ui.adaptiveCornerDp
import com.smokkych.glassdocs.core.ui.glassRoot
import com.smokkych.glassdocs.core.ui.loc
import com.smokkych.glassdocs.core.ui.rememberGlassBackdrop
import kotlinx.coroutines.launch

private val ONBOARDING_PRESETS = listOf(
    AppStylePreset.APPLE_GLASS,
    AppStylePreset.FROSTED_ICE,
    AppStylePreset.PIXEL_EXPRESSIVE,
    AppStylePreset.PURE_AMOLED
)

@Composable
internal fun OnboardingOverlay(
    container: AppContainer,
    onRequestScannerAccess: () -> Unit,
    onComplete: () -> Unit
) {
    val config = LocalThemeConfig.current
    val isDark = LocalIsDarkTheme.current
    val isEn = LocalIsEnglish.current
    val hasScanner by container.allFilesAccess.collectAsState()
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 3 })

    var selectedPreset by remember {
        mutableStateOf<AppStylePreset?>(
            inferActiveStylePreset(config)?.takeIf { it in ONBOARDING_PRESETS }
        )
    }

    val needsBackdrop = config.style.usesLiveBackdrop
    val onboardingBackdrop = if (needsBackdrop) rememberGlassBackdrop() else null

    BackHandler {
        if (pagerState.currentPage > 0) {
            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
        } else {
            onComplete()
        }
    }

    CompositionLocalProvider(LocalGlassBackdrop provides onboardingBackdrop) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Live ambient backdrop matching the active visual style (re-paints immediately when user picks a preset)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (onboardingBackdrop != null) Modifier.glassRoot(onboardingBackdrop) else Modifier)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                if (config.style == UiStyle.LIQUID_GLASS && !config.amoledPureBlack) {
                    GlassBackdropCanvas(
                        style = config.glassBackgroundStyle,
                        primary = MaterialTheme.colorScheme.primary,
                        isDark = isDark
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
            ) {
                // Top bar: quick language switch + always-visible Skip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SurfaceGlassContainer(
                        shape = RoundedCornerShape(adaptiveChipCornerDp(config)),
                        lightweight = true,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 44.dp)
                            .clickable(role = Role.Button) {
                                val nextLang = if (isEn) AppLanguage.RU else AppLanguage.EN
                                container.themeRepository.update { it.copy(appLanguage = nextLang) }
                            }
                    ) {
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 44.dp)
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isEn) "RU" else "EN",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    TextButton(
                        onClick = onComplete,
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Text(
                            text = loc("Пропустить", "Skip"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Pager content
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { page ->
                    when (page) {
                        0 -> OnboardingOfflineStep(config = config)
                        1 -> OnboardingStyleStep(
                            config = config,
                            selectedPreset = selectedPreset,
                            onPickPreset = { preset ->
                                selectedPreset = preset
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                container.themeRepository.applyPreset(preset)
                            }
                        )
                        else -> OnboardingAccessStep(
                            config = config,
                            hasScanner = hasScanner
                        )
                    }
                }

                // Bottom progress dots + one-handed primary action
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(3) { idx ->
                            val active = pagerState.currentPage == idx
                            val dotWidth by animateDpAsState(
                                targetValue = if (active) 28.dp else 8.dp,
                                animationSpec = spring(dampingRatio = 0.72f, stiffness = 460f),
                                label = "onboardDotWidth"
                            )
                            val dotColor by animateColorAsState(
                                targetValue = if (active) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.30f),
                                label = "onboardDotColor"
                            )
                            Box(
                                modifier = Modifier
                                    .height(8.dp)
                                    .width(dotWidth)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                        }
                    }

                    val ctaShape = RoundedCornerShape(adaptiveChipCornerDp(config))
                    if (pagerState.currentPage < 2) {
                        Button(
                            onClick = {
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                            },
                            shape = ctaShape,
                            contentPadding = PaddingValues(vertical = 15.dp, horizontal = 20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 54.dp)
                        ) {
                            Text(
                                text = loc("Далее", "Continue"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else if (hasScanner) {
                        Button(
                            onClick = onComplete,
                            shape = ctaShape,
                            contentPadding = PaddingValues(vertical = 15.dp, horizontal = 20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 54.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = loc("Открыть библиотеку", "Open library"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                onRequestScannerAccess()
                            },
                            shape = ctaShape,
                            contentPadding = PaddingValues(vertical = 15.dp, horizontal = 20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 54.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FolderOpen,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = loc("Включить автосканер", "Enable auto-scanner"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        TextButton(
                            onClick = onComplete,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(
                                text = loc("Открывать файлы вручную через «+»", "Open files manually via «+»"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingOfflineStep(config: AppThemeConfig) {
    val badgeShape = adaptiveBadgeShape(config)
    val cardRadius = adaptiveCornerDp(config)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Signature "Optical Desk" fanned format preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp),
            contentAlignment = Alignment.Center
        ) {
            // Left fanned DOCX badge card
            SurfaceGlassContainer(
                shape = RoundedCornerShape(cardRadius),
                lightweight = true,
                modifier = Modifier
                    .width(132.dp)
                    .height(144.dp)
                    .offset(x = (-92).dp, y = 12.dp)
                    .graphicsLayer { rotationZ = -10f }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(badgeShape)
                            .background(Color(0xFF2563EB)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("DOC", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(
                            Modifier
                                .fillMaxWidth(0.85f)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f))
                        )
                        Box(
                            Modifier
                                .fillMaxWidth(0.55f)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f))
                        )
                    }
                }
            }

            // Right fanned XLSX badge card (badge aligned top-end so it peeks cleanly past the hero card)
            SurfaceGlassContainer(
                shape = RoundedCornerShape(cardRadius),
                lightweight = true,
                modifier = Modifier
                    .width(132.dp)
                    .height(144.dp)
                    .offset(x = 92.dp, y = 12.dp)
                    .graphicsLayer { rotationZ = 10f }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(badgeShape)
                            .background(Color(0xFF059669)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("XLS", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(0.80f)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f))
                        )
                        Box(
                            Modifier
                                .fillMaxWidth(0.55f)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f))
                        )
                    }
                }
            }

            // Front floating live-glass PDF hero card
            GlassSurface(
                cornerRadius = cardRadius + 4.dp,
                modifier = Modifier
                    .width(214.dp)
                    .height(166.dp)
            ) {
                val fg = LocalContentColor.current
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(badgeShape)
                                .background(Color(0xFFDC2626)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("PDF", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "GlassDocs",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = fg,
                                maxLines = 1
                            )
                            Text(
                                text = loc("PDF • Office • Код", "PDF • Office • Code"),
                                style = MaterialTheme.typography.bodySmall,
                                color = fg.copy(alpha = 0.68f),
                                maxLines = 1
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = loc("100% на устройстве", "100% on-device"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = loc("Документы без лишнего шума", "Documents, without the noise"),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.5).sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = loc(
                "Открывайте, редактируйте, аннотируйте и конвертируйте PDF, Word, Excel и код полностью офлайн — без рекламы, подписок и облака.",
                "Open, edit, annotate, and convert PDF, Word, Excel, and code completely offline — with zero ads, subscriptions, or cloud lock-in."
            ),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}

@Composable
private fun OnboardingStyleStep(
    config: AppThemeConfig,
    selectedPreset: AppStylePreset?,
    onPickPreset: (AppStylePreset) -> Unit
) {
    val isEn = LocalIsEnglish.current
    val badgeShape = adaptiveBadgeShape(config)
    val cardRadius = adaptiveCornerDp(config)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = loc("Выберите свой стиль", "Pick your visual style"),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.5).sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = loc(
                "Нажмите на стиль — интерфейс преобразится прямо сейчас.",
                "Tap any look to transform the interface live."
            ),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(20.dp))

        // Live preview row responding immediately to the selected theme preset
        SurfaceGlassContainer(
            shape = RoundedCornerShape(cardRadius),
            lightweight = false,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(badgeShape)
                        .background(Color(0xFFDC2626)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("PDF", color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = loc("Конспект_Лекции_2026.pdf", "Lecture_Notes_2026.pdf"),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = loc("2.4 МБ • Стр. 14/48 • Загрузки", "2.4 MB • p. 14/48 • Downloads"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = Color(0xFFF59E0B),
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // 2x2 grid of 4 signature presets
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ONBOARDING_PRESETS.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { preset ->
                        val active = selectedPreset == preset
                        val shape = RoundedCornerShape(cardRadius.coerceIn(12.dp, 22.dp))
                        val borderColor = if (active) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

                        SurfaceGlassContainer(
                            shape = shape,
                            lightweight = true,
                            showHighlight = !active,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 84.dp)
                                .border(if (active) 2.dp else 0.75.dp, borderColor, shape)
                                .clickable(role = Role.RadioButton) { onPickPreset(preset) }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color(preset.previewBg))
                                            .border(2.dp, Color(preset.previewAccent), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(Color(preset.previewAccent))
                                        )
                                    }
                                    if (active) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = loc("Выбрано", "Selected"),
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = preset.title(isEn),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = preset.subtitle(isEn),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = loc(
                "Все 5 тем, 12 иконок и свои шрифты можно менять в Настройках.",
                "All 5 styles, 12 icons, and custom fonts remain editable in Settings."
            ),
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun OnboardingAccessStep(
    config: AppThemeConfig,
    hasScanner: Boolean
) {
    val cardRadius = adaptiveCornerDp(config)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        GlassSurface(
            cornerRadius = cardRadius + 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            val fg = LocalContentColor.current
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (hasScanner) Icons.Rounded.CheckCircle else Icons.Rounded.FolderOpen,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Text(
                    text = if (hasScanner) {
                        loc("Автосканер подключён", "Auto-scanner ready")
                    } else {
                        loc("Все файлы под рукой", "All your files, ready")
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = fg
                )

                Text(
                    text = if (hasScanner) {
                        loc(
                            "GlassDocs автоматически соберёт ваши PDF, Word, Excel и заметки в библиотеке.",
                            "GlassDocs will automatically organize your PDF, Word, Excel, and text files."
                        )
                    } else {
                        loc(
                            "Разрешите доступ к хранилищу, чтобы библиотека сама нашла документы из Загрузок и мессенджеров — или открывайте файлы по одному через «+».",
                            "Grant storage access so the library gathers documents from Downloads and messengers automatically — or open files one by one via «+»."
                        )
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = fg.copy(alpha = 0.76f)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Helpful gesture tip for the signature optical droplet
        SurfaceGlassContainer(
            shape = RoundedCornerShape(cardRadius),
            lightweight = true,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Swipe,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = loc(
                        "Жест: тяните стеклянную каплю на нижней панели влево и вправо, чтобы плавно переключать вкладки.",
                        "Tip: drag the glass droplet across the bottom bar to glide smoothly between tabs."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
