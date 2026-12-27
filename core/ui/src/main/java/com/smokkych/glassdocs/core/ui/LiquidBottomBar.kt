package com.smokkych.glassdocs.core.ui

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.runtimeShaderEffect
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

data class LiquidNavItem(
    val id: String,
    val label: String,
    val icon: ImageVector
)

/**
 * Adaptive navigation bar honoring:
 * - Active UiStyle (iOS 26 / Kyant0 Optical Liquid Glass droplet, Material 3, Fluent 2, AMOLED, Classic Lite)
 * - Unclipped optical crystal droplet positioned via layout offset so magnification (`scale`)
 *   and spherical SDF refraction + 7-band chromatic dispersion stay 100% centered on EVERY tab.
 * - Zero coroutine allocation during drag and zero composition churn during animations.
 */
@Composable
fun LiquidBottomBar(
    items: List<LiquidNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isDocked: Boolean = false,
    externalBarBackdrop: LayerBackdrop? = null
) {
    if (items.isEmpty()) return

    val config = LocalThemeConfig.current
    val isDark = LocalIsDarkTheme.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val viewConfig = LocalViewConfiguration.current

    val safeSelectedIndex = selectedIndex.coerceIn(0, items.lastIndex)

    val animatedPos = remember { Animatable(safeSelectedIndex.toFloat()) }
    var isDragging by remember { mutableStateOf(false) }
    var isPressed by remember { mutableStateOf(false) }
    var liveDragPos by remember { mutableFloatStateOf(safeSelectedIndex.toFloat()) }
    var liveVelocity by remember { mutableFloatStateOf(0f) }
    var lastHapticSlot by remember { mutableIntStateOf(safeSelectedIndex) }
    val latestOnSelect by rememberUpdatedState(onSelect)
    val latestSelectedIndex by rememberUpdatedState(safeSelectedIndex)

    fun currentPosition(): Float = if (isDragging) liveDragPos else animatedPos.value

    val speed = config.animationSpeed.coerceIn(0.5f, 2.0f)
    val springSpec = remember(config.lensSpring, speed) {
        spring<Float>(
            dampingRatio = config.lensSpring.damping,
            stiffness = config.lensSpring.stiffness * speed
        )
    }

    LaunchedEffect(safeSelectedIndex, isPressed, config.lensSpring, speed, config.navTransitionStyle) {
        if (!isPressed) {
            if (config.navTransitionStyle == NavTransitionStyle.NONE) {
                animatedPos.snapTo(safeSelectedIndex.toFloat())
            } else {
                animatedPos.animateTo(
                    targetValue = safeSelectedIndex.toFloat(),
                    animationSpec = springSpec
                )
            }
            liveDragPos = safeSelectedIndex.toFloat()
            lastHapticSlot = safeSelectedIndex
        }
    }

    val pressProgressState: State<Float> = animateFloatAsState(
        targetValue = if (isPressed && config.microAnimations) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = 520f * speed
        ),
        label = "lensPressProgress"
    )
    val smoothedVelState: State<Float> = animateFloatAsState(
        targetValue = if (isDragging) liveVelocity else 0f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
        label = "lensVelStretch"
    )

    val barCorner = if (isDocked) 0.dp else adaptiveBarCornerDp(config)
    val dockedBottomInset = if (isDocked) WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() else 0.dp
    val isClassicLite = config.style == UiStyle.CLASSIC_LITE
    val isLiquidGlass = config.style == UiStyle.LIQUID_GLASS
    val caps = LocalActiveGlass.current
    val fontManager = LocalCustomFontManager.current
    val fontLoadVersion = fontManager?.fontLoadVersion?.collectAsState()?.value ?: 0
    val tabFont = remember(config.appFont, config.appCustomFontFile, fontManager, fontLoadVersion) {
        fontManager?.resolve(config.appFont, config.appCustomFontFile) ?: config.appFont.toFontFamily()
    }

    // Zero-overhead flat navigation bar for Classic Lite (weak devices)
    if (isClassicLite) {
        val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)
        Row(
            modifier = modifier
                .height(config.navBarHeightDp.dp + dockedBottomInset)
                .clip(RoundedCornerShape(barCorner))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .then(
                    if (isDocked) {
                        Modifier.drawBehind {
                            drawLine(
                                color = borderColor,
                                start = Offset(0f, 0f),
                                end = Offset(size.width, 0f),
                                strokeWidth = 0.75.dp.toPx()
                            )
                        }
                    } else {
                        Modifier.border(0.75.dp, borderColor, RoundedCornerShape(barCorner))
                    }
                )
                .padding(start = 4.dp, end = 4.dp, top = 4.dp, bottom = 4.dp + dockedBottomInset),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == safeSelectedIndex
                val fg = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                val showLabel = when (config.navLabelMode) {
                    NavLabelMode.ALWAYS -> true
                    NavLabelMode.SELECTED_ONLY -> selected
                    NavLabelMode.ICONS_ONLY -> false
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else Color.Transparent)
                        .semantics(mergeDescendants = true) {
                            contentDescription = item.label
                        }
                        .selectable(
                            selected = selected,
                            role = Role.Tab,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSelect(index) }
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(if (showLabel) 21.dp else 24.dp)
                    )
                    if (showLabel) {
                        Text(
                            text = item.label,
                            color = fg,
                            fontFamily = tabFont,
                            fontSize = (10.5f * config.appFontScale).sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        return
    }

    val useGlassDroplet = isLiquidGlass && caps.nativeBlurReady
    val outerBackdrop = if (useGlassDroplet) LocalGlassBackdrop.current?.layerBackdrop else null
    val barExportedBackdrop = if (useGlassDroplet) {
        externalBarBackdrop ?: rememberLayerBackdrop()
    } else null
    val tabsContentBackdrop = if (useGlassDroplet) rememberLayerBackdrop() else null
    val lensCombinedBackdrop = if (useGlassDroplet && barExportedBackdrop != null && tabsContentBackdrop != null) {
        if (outerBackdrop != null) {
            rememberCombinedBackdrop(outerBackdrop, barExportedBackdrop, tabsContentBackdrop)
        } else {
            rememberCombinedBackdrop(barExportedBackdrop, tabsContentBackdrop)
        }
    } else {
        null
    }

    val padH = 5.dp
    val padV = 4.dp
    val padHPx = with(density) { padH.toPx() }
    val touchSlopPx = viewConfig.touchSlop

    // Unclipped outer BoxWithConstraints so the optical droplet pops cleanly above/below the pill bar
    BoxWithConstraints(
        modifier = modifier
            .height(config.navBarHeightDp.dp + dockedBottomInset)
            .pointerInput(items.size, config.lensHaptics, config.lensSpring, speed, touchSlopPx, density) {
                val maxSlot = (items.size - 1).toFloat()

                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val initialInnerWidth = (size.width.toFloat() - padHPx * 2f).coerceAtLeast(1f)
                    val initialSlotWidth = initialInnerWidth / items.size.coerceAtLeast(1)
                    val downSlot = (((down.position.x - padHPx) / initialSlotWidth).toInt())
                        .coerceIn(0, items.lastIndex)

                    isPressed = true
                    var hasDragged = false
                    var totalDx = 0f
                    var handedOffDrag = false
                    var completedNormally = false

                    try {
                        if (downSlot != latestSelectedIndex) {
                            scope.launch {
                                animatedPos.animateTo(downSlot.toFloat(), animationSpec = springSpec)
                            }
                        }

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                                ?: event.changes.firstOrNull()
                                ?: break

                            val liveInnerWidth = (size.width.toFloat() - padHPx * 2f).coerceAtLeast(1f)
                            val liveSlotWidth = liveInnerWidth / items.size.coerceAtLeast(1)

                            if (change.changedToUpIgnoreConsumed() || !change.pressed) {
                                completedNormally = true
                                val wasCancelled = change.isConsumed
                                val finalPos = if (hasDragged) liveDragPos else downSlot.toFloat()
                                val target = if (wasCancelled) {
                                    latestSelectedIndex
                                } else {
                                    finalPos.roundToInt().coerceIn(0, items.lastIndex)
                                }
                                isPressed = false
                                liveVelocity = 0f
                                if (!wasCancelled) {
                                    if (!hasDragged && config.lensHaptics && target != latestSelectedIndex) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    latestOnSelect(target)
                                }
                                if (hasDragged) {
                                    handedOffDrag = true
                                    scope.launch(start = kotlinx.coroutines.CoroutineStart.UNDISPATCHED) {
                                        animatedPos.snapTo(finalPos)
                                        isDragging = false
                                        animatedPos.animateTo(target.toFloat(), animationSpec = springSpec)
                                    }
                                } else {
                                    isDragging = false
                                    scope.launch {
                                        animatedPos.animateTo(target.toFloat(), animationSpec = springSpec)
                                    }
                                }
                                break
                            }

                            val delta = change.positionChange()
                            if (abs(delta.x) > 0.01f) {
                                totalDx += delta.x
                                if (!hasDragged && abs(totalDx) > touchSlopPx * 0.45f) {
                                    hasDragged = true
                                    isDragging = true
                                }
                                if (hasDragged) {
                                    change.consume()
                                    val targetSlot = (((change.position.x - padHPx) / liveSlotWidth) - 0.5f)
                                        .coerceIn(0f, maxSlot)
                                    // Pure state write — zero coroutine allocations at 120Hz touch rate!
                                    liveDragPos = targetSlot
                                    liveVelocity = (delta.x / liveSlotWidth * 5.5f).coerceIn(-1.4f, 1.4f)
                                    val nearest = targetSlot.roundToInt().coerceIn(0, items.lastIndex)
                                    if (nearest != lastHapticSlot) {
                                        lastHapticSlot = nearest
                                        if (config.lensHaptics) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                    }
                                }
                            } else if (hasDragged) {
                                liveVelocity *= 0.65f
                            }
                        }
                    } finally {
                        isPressed = false
                        liveVelocity = 0f
                        if (!handedOffDrag) {
                            isDragging = false
                        }
                        if (!completedNormally) {
                            val revertTarget = latestSelectedIndex.toFloat()
                            scope.launch {
                                animatedPos.animateTo(revertTarget, animationSpec = springSpec)
                            }
                        }
                    }
                }
            }
    ) {
        val innerWidthDp = (maxWidth - padH * 2).coerceAtLeast(1.dp)
        val slotWidthDp = innerWidthDp / items.size
        val slotWidthPx = with(density) { slotWidthDp.toPx() }
        val lensRadius = when {
            config.style == UiStyle.FLUENT_2 -> (config.fluentCornerDp - 2).coerceAtLeast(3).dp
            isDocked -> (config.chipCornerDp).coerceIn(14, 28).dp
            else -> (barCorner - 4.dp).coerceAtLeast(16.dp)
        }
        val lensShape = remember(lensRadius) { RoundedCornerShape(lensRadius) }
        val dragExtraScale = if (config.microAnimations) (config.lensDragScale - 1f).coerceIn(0f, 0.42f) else 0f

        // Sibling 1: Translucent Glass Pill Bar background (omitted when unified metaball dock provides it)
        if (externalBarBackdrop == null) {
        GlassSurface(
            modifier = Modifier.fillMaxSize(),
            exportedBackdrop = barExportedBackdrop,
            cornerRadius = barCorner
        ) {
            if (!useGlassDroplet) {
                val indicatorModifier = Modifier
                    .padding(top = padV, bottom = padV + dockedBottomInset)
                    .offset { IntOffset((padHPx + currentPosition() * slotWidthPx).roundToInt(), 0) }
                    .width(slotWidthDp)
                    .fillMaxHeight()
                    .graphicsLayer {
                        val p = pressProgressState.value
                        scaleX = 1f + p * (dragExtraScale * 0.45f)
                        scaleY = 1f + p * (dragExtraScale * 0.35f)
                    }

                when (config.style) {
                    UiStyle.LIQUID_GLASS -> {
                        Box(
                            modifier = indicatorModifier
                                .clip(lensShape)
                                .background(
                                    if (isDark) Color.White.copy(alpha = 0.14f)
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                )
                                .border(
                                    0.8.dp,
                                    if (isDark) Color.White.copy(alpha = 0.28f)
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                                    lensShape
                                )
                        )
                    }

                    UiStyle.MATERIAL_3_EXPRESSIVE -> {
                        Box(
                            modifier = indicatorModifier
                                .padding(horizontal = 3.dp, vertical = 2.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer)
                        )
                    }

                    UiStyle.FLUENT_2 -> {
                        Box(
                            modifier = indicatorModifier
                                .clip(lensShape)
                                .background(
                                    if (isDark) Color.White.copy(alpha = 0.08f)
                                    else Color.Black.copy(alpha = 0.05f)
                                )
                        ) {
                            if (config.fluentAccentBar) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 3.dp)
                                        .width(22.dp)
                                        .height(3.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            }
                        }
                    }

                    UiStyle.AMOLED_MINIMAL -> {
                        Box(
                            modifier = indicatorModifier
                                .clip(lensShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.72f), lensShape)
                        )
                    }

                    UiStyle.CLASSIC_LITE -> Unit
                }
            }
        }
        }

        val activeColor = when (config.style) {
            UiStyle.LIQUID_GLASS -> if (isDark) Color.White else MaterialTheme.colorScheme.primary
            UiStyle.MATERIAL_3_EXPRESSIVE -> MaterialTheme.colorScheme.onSecondaryContainer
            UiStyle.FLUENT_2 -> MaterialTheme.colorScheme.onSurface
            UiStyle.AMOLED_MINIMAL -> MaterialTheme.colorScheme.primary
            UiStyle.CLASSIC_LITE -> MaterialTheme.colorScheme.primary
        }
        val inactiveColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f)

        // Sibling 2: Tab Icons & Labels (recorded into tabsContentBackdrop so the droplet refracts & magnifies them!)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = padH, end = padH, top = padV, bottom = padV + dockedBottomInset)
                .then(if (tabsContentBackdrop != null) Modifier.layerBackdrop(tabsContentBackdrop) else Modifier)
        ) {
            items.forEachIndexed { index, item ->
                LiquidNavTabButton(
                    item = item,
                    index = index,
                    positionProvider = ::currentPosition,
                    activeColor = activeColor,
                    inactiveColor = inactiveColor,
                    tabFont = tabFont,
                    appFontScale = config.appFontScale,
                    navLabelMode = config.navLabelMode,
                    microAnimations = config.microAnimations,
                    onSelect = { latestOnSelect(index) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        }

        // Sibling 3 (UNCLIPPED!): True iOS 26 / ttcuz Optical Liquid Glass Droplet
        // CRITICAL: horizontal movement uses Modifier.offset (layout coordinates), NEVER layerBlock.translationX,
        // so onDrawBackdrop { scale(zoom, pivot = center) } & lens() stay 100% centered on EVERY tab (0, 1, 2, 3)!
        if (useGlassDroplet && lensCombinedBackdrop != null) {
            val accent = MaterialTheme.colorScheme.primary
            val op = config.lensOpacity.coerceIn(0.2f, 1.0f)
            val lensStyle = config.lensStyle
            val caDp = config.glassChromaticAberrationDp
            val rimColor = if (isDark) Color.White else accent

            fun currentOptics(): Float {
                val pos = currentPosition()
                val travelFraction = (abs(pos - pos.roundToInt()) * 2f).coerceIn(0f, 1f)
                return maxOf(pressProgressState.value, travelFraction)
            }

            Box(
                modifier = Modifier
                    .padding(top = padV, bottom = padV + dockedBottomInset)
                    .offset { IntOffset((padHPx + currentPosition() * slotWidthPx).roundToInt(), 0) }
                    .width(slotWidthDp)
                    .fillMaxHeight()
                    .drawBackdrop(
                        backdrop = lensCombinedBackdrop,
                        shape = { lensShape },
                        effects = {
                            val optics = currentOptics()
                            // At rest (optics <= 0.01f): ZERO lens distortion so icons & labels stay 100% crisp & un-squashed!
                            // On touch/tap/drag: smoothly ramps into optical magnifying water-droplet refraction + chromatic dispersion.
                            if (optics > 0.01f && caps.agslReady && size.minDimension > 6f) {
                                vibrancy()
                                val minDim = size.minDimension
                                val maxRefHeight = (minDim * 0.34f).coerceAtLeast(2f)
                                val refHeight = (optics * 15.dp.toPx()).coerceIn(2f, maxRefHeight)
                                val refAmount = (optics * 26.dp.toPx()).coerceAtMost(minDim * 0.44f)
                                val useChromatic = optics > 0.10f && caDp > 0.1f
                                lens(
                                    refractionHeight = refHeight,
                                    refractionAmount = refAmount,
                                    depthEffect = true,
                                    chromaticAberration = useChromatic
                                )
                            }
                        },
                        onDrawBackdrop = { drawBackdrop ->
                            val optics = currentOptics()
                            val zoom = 1f + optics * 0.14f
                            if (zoom > 1.001f) {
                                scale(scale = zoom, pivot = center) {
                                    drawBackdrop()
                                }
                            } else {
                                drawBackdrop()
                            }
                        },
                        highlight = {
                            val optics = currentOptics()
                            // blurRadius = 0.dp keeps the specular rim 100% GPU-accelerated with zero CPU BlurMaskFilter stalls
                            Highlight.Default.copy(
                                width = (if (lensStyle == LensStyle.OUTLINE) 1.45f else 0.90f + optics * 0.55f).dp,
                                blurRadius = 0.dp,
                                alpha = ((0.68f + optics * 0.32f) * op).coerceIn(0.25f, 1f)
                            )
                        },
                        shadow = null,
                        innerShadow = null,
                        layerBlock = {
                            val optics = currentOptics()
                            val vel = abs(smoothedVelState.value)
                            val stretchX = (vel * 0.09f).coerceAtMost(0.13f)
                            val squashY = (vel * 0.055f).coerceAtMost(0.08f)
                            scaleX = 1f + optics * dragExtraScale + stretchX
                            scaleY = (1f + optics * (dragExtraScale * 1.15f) - squashY).coerceAtLeast(1f)
                        },
                        onDrawSurface = {
                            val optics = currentOptics()
                            val restFactor = (1f - optics * 0.92f).coerceIn(0.04f, 1f)
                            val surfaceFill = when (lensStyle) {
                                LensStyle.CRYSTAL -> Color.White.copy(
                                    alpha = ((if (isDark) 0.11f else 0.26f) * op * restFactor).coerceIn(0f, 0.34f)
                                )
                                LensStyle.TINTED -> accent.copy(
                                    alpha = ((if (isDark) 0.22f else 0.17f) * op * (0.20f + restFactor * 0.80f)).coerceIn(0.02f, 0.34f)
                                )
                                LensStyle.OUTLINE -> Color.Transparent
                            }
                            if (surfaceFill.alpha > 0.002f) {
                                drawRect(surfaceFill)
                            }
                        }
                    )
                    .then(
                        if (lensStyle == LensStyle.OUTLINE) {
                            Modifier.border(
                                width = 1.4.dp,
                                color = rimColor.copy(alpha = (0.76f * op).coerceIn(0.25f, 0.95f)),
                                shape = lensShape
                            )
                        } else {
                            Modifier
                        }
                    )
            )
        }
    }
}

@Composable
private fun LiquidNavTabButton(
    item: LiquidNavItem,
    index: Int,
    positionProvider: () -> Float,
    activeColor: Color,
    inactiveColor: Color,
    tabFont: FontFamily,
    appFontScale: Float,
    navLabelMode: NavLabelMode,
    microAnimations: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isActive by remember(index) {
        derivedStateOf { abs(positionProvider() - index) < 0.48f }
    }
    val contentColor by animateColorAsState(
        targetValue = if (isActive) activeColor else inactiveColor,
        animationSpec = tween(140),
        label = "navTabColor"
    )
    val showLabel = when (navLabelMode) {
        NavLabelMode.ALWAYS -> true
        NavLabelMode.SELECTED_ONLY -> isActive
        NavLabelMode.ICONS_ONLY -> false
    }

    Column(
        modifier = modifier.semantics(mergeDescendants = true) {
            role = Role.Tab
            selected = isActive
            contentDescription = item.label
            onClick(label = item.label) {
                onSelect()
                true
            }
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier
                .size(if (showLabel) 21.dp else 24.dp)
                .graphicsLayer {
                    val proximity = (1f - abs(positionProvider() - index)).coerceIn(0f, 1f)
                    val s = if (microAnimations) 1f + proximity * 0.08f else 1f
                    scaleX = s
                    scaleY = s
                }
        )
        if (showLabel) {
            Text(
                text = item.label,
                color = contentColor,
                fontFamily = tabFont,
                fontSize = (10.5f * appFontScale).sp,
                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun rubberBand(rawPx: Float, limitPx: Float): Float {
    if (limitPx <= 0f) return 0f
    val a = abs(rawPx)
    val damped = limitPx * (1f - 1f / (1f + a / limitPx))
    return if (rawPx < 0f) -damped else damped
}

/**
 * Alive, tactile floating "+" button across all 5 GlassDocs styles:
 * - In Liquid Glass: renders as a translucent, live-blurred optical glass orb matching the bottom bar.
 * - In M3 Expressive: preserves the ColorOS-safe convex shadow guard for custom shapes.
 * - Supports press swell + multi-directional rubber-band drag with jelly spring-back on release.
 */
@Composable
fun ElasticFloatingFab(
    expanded: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val config = LocalThemeConfig.current
    val isDark = LocalIsDarkTheme.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val viewConfig = LocalViewConfiguration.current
    val scope = rememberCoroutineScope()

    val fabSize = (config.navBarHeightDp - 4).coerceIn(52, 64).dp
    val fabShape = adaptiveFabShape(config)
    val speed = config.animationSpeed.coerceIn(0.5f, 2.0f)
    val elasticEnabled = config.microAnimations && config.navTransitionStyle != NavTransitionStyle.NONE

    var isPressed by remember { mutableStateOf(false) }
    var isDragging by remember { mutableStateOf(false) }
    var liveDx by remember { mutableFloatStateOf(0f) }
    var liveDy by remember { mutableFloatStateOf(0f) }
    val animDx = remember { Animatable(0f) }
    val animDy = remember { Animatable(0f) }
    val latestOnClick by rememberUpdatedState(onClick)

    fun currentDx(): Float = if (isDragging) liveDx else animDx.value
    fun currentDy(): Float = if (isDragging) liveDy else animDy.value

    val pressProgress by animateFloatAsState(
        targetValue = if (isPressed && elasticEnabled) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 500f * speed),
        label = "fabPress"
    )
    val iconRotation by animateFloatAsState(
        targetValue = if (expanded) 45f else 0f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 460f * speed),
        label = "fabIconRot"
    )

    val maxDragPx = with(density) { 18.dp.toPx() }
    val returnSpring = remember(speed) {
        spring<Float>(dampingRatio = 0.52f, stiffness = 460f * speed)
    }

    val gestureMod = Modifier
        .semantics {
            role = Role.Button
            this.contentDescription = contentDescription
            onClick(label = contentDescription) {
                latestOnClick()
                true
            }
        }
        .pointerInput(elasticEnabled, config.lensHaptics, speed, maxDragPx, viewConfig) {
            val tapSlopPx = viewConfig.touchSlop * 1.6f
            val holdTimeoutMs = viewConfig.longPressTimeoutMillis
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val downTime = down.uptimeMillis
                isPressed = true
                if (config.lensHaptics && elasticEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                var rawX = 0f
                var rawY = 0f
                var maxTravel = 0f
                var handedOff = false

                try {
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                            ?: event.changes.firstOrNull()
                            ?: break

                        if (change.changedToUpIgnoreConsumed() || !change.pressed) {
                            val cancelled = change.isConsumed
                            val holdMs = change.uptimeMillis - downTime
                            val isTap = !cancelled && maxTravel < tapSlopPx && (!elasticEnabled || holdMs < holdTimeoutMs)
                            val snapX = liveDx
                            val snapY = liveDy
                            isPressed = false
                            if (isTap) {
                                latestOnClick()
                            }
                            if (isDragging) {
                                handedOff = true
                                scope.launch(start = CoroutineStart.UNDISPATCHED) {
                                    animDx.snapTo(snapX)
                                    animDy.snapTo(snapY)
                                    isDragging = false
                                    liveDx = 0f
                                    liveDy = 0f
                                    launch { animDx.animateTo(0f, returnSpring) }
                                    launch { animDy.animateTo(0f, returnSpring) }
                                }
                            } else {
                                liveDx = 0f
                                liveDy = 0f
                            }
                            break
                        }

                        val delta = change.positionChange()
                        if (abs(delta.x) > 0.01f || abs(delta.y) > 0.01f) {
                            rawX += delta.x
                            rawY += delta.y
                            maxTravel = maxOf(maxTravel, hypot(rawX, rawY))
                            if (elasticEnabled && maxTravel > viewConfig.touchSlop * 0.35f) {
                                isDragging = true
                                change.consume()
                                liveDx = rubberBand(rawX, maxDragPx)
                                liveDy = rubberBand(rawY, maxDragPx)
                            }
                        }
                    }
                } finally {
                    isPressed = false
                    if (!handedOff) {
                        isDragging = false
                        liveDx = 0f
                        liveDy = 0f
                        scope.launch {
                            launch { animDx.animateTo(0f, returnSpring) }
                            launch { animDy.animateTo(0f, returnSpring) }
                        }
                    }
                }
            }
        }

    val motionMod = Modifier.graphicsLayer {
        val dx = currentDx()
        val dy = currentDy()
        translationX = dx
        translationY = dy
        val stretchX = (abs(dx) / maxDragPx.coerceAtLeast(1f)) * 0.07f
        val stretchY = (abs(dy) / maxDragPx.coerceAtLeast(1f)) * 0.07f
        val baseScale = 1f + pressProgress * 0.09f
        scaleX = baseScale + stretchX - stretchY * 0.4f
        scaleY = baseScale + stretchY - stretchX * 0.4f
    }

    val accent = MaterialTheme.colorScheme.primary
    val isLiquidGlass = config.style == UiStyle.LIQUID_GLASS
    val useCustomPathFab = config.style == UiStyle.MATERIAL_3_EXPRESSIVE &&
        config.m3ExpressiveFab &&
        config.m3Shape != M3ExpressiveShape.ARCH &&
        config.m3Shape != M3ExpressiveShape.PILL

    Box(
        modifier = modifier
            .size(fabSize)
            .then(motionMod)
            .then(gestureMod),
        contentAlignment = Alignment.Center
    ) {
        if (isLiquidGlass) {
            val tintAlpha = config.glassTintAlpha.coerceIn(0.06f, 0.68f)
            val glassFabTint = if (isDark) {
                lerp(Color(0xFF0E1117), accent, if (expanded) 0.52f else 0.28f)
                    .copy(alpha = (tintAlpha + if (expanded) 0.22f else 0.10f).coerceAtMost(0.64f))
            } else {
                lerp(Color(0xFFFFFFFF), accent, if (expanded) 0.34f else 0.18f)
                    .copy(alpha = (tintAlpha + 0.22f).coerceAtMost(0.78f))
            }
            GlassSurface(
                modifier = Modifier.fillMaxSize(),
                shape = CircleShape,
                cornerRadius = fabSize / 2,
                isPressed = pressProgress,
                tintOverride = glassFabTint
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = if (isDark) Color.White else if (expanded) accent else Color(0xFF111418),
                        modifier = Modifier
                            .size(25.dp)
                            .graphicsLayer { rotationZ = iconRotation }
                    )
                }
            }
        } else if (useCustomPathFab) {
            // Convex CircleShape shadow guard underneath clipped M3 Expressive concave path
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(elevation = 6.dp, shape = CircleShape, clip = false)
                    .clip(fabShape)
                    .background(accent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .size(25.dp)
                        .graphicsLayer { rotationZ = iconRotation }
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(elevation = 6.dp, shape = fabShape, clip = false)
                    .clip(fabShape)
                    .background(accent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .size(25.dp)
                        .graphicsLayer { rotationZ = iconRotation }
                )
            }
        }
    }
}

/**
 * Unified floating Liquid Glass dock pairing [LiquidBottomBar] with an inline translucent
 * blurred "+" glass orb rendered through a single-pass AGSL SDF smooth-minimum (metaball) shader.
 *
 * - At rest: two crisp, independent Liquid Glass pills with live blur, refraction, and specular rim.
 * - On press-hold or dragging "+" toward the bar: both glass bodies magnetically pull toward each
 *   other and fuse seamlessly via a continuous refracting Liquid Glass bridge; pulling away stretches
 *   and snaps the liquid neck apart with surface tension.
 */
@Composable
fun LiquidGlassDockWithFab(
    items: List<LiquidNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    fabExpanded: Boolean,
    fabOnLeft: Boolean,
    fabContentDescription: String,
    onFabClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val config = LocalThemeConfig.current
    val caps = LocalActiveGlass.current
    val isDark = LocalIsDarkTheme.current
    val backdrop = LocalGlassBackdrop.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val viewConfig = LocalViewConfiguration.current
    val scope = rememberCoroutineScope()

    val canUseMetaball = config.style == UiStyle.LIQUID_GLASS &&
        backdrop != null &&
        caps.nativeBlurReady &&
        caps.agslReady &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    if (!canUseMetaball) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (fabOnLeft) {
                ElasticFloatingFab(
                    expanded = fabExpanded,
                    contentDescription = fabContentDescription,
                    onClick = onFabClick
                )
            }
            LiquidBottomBar(
                items = items,
                selectedIndex = selectedIndex,
                onSelect = onSelect,
                modifier = Modifier.weight(1f)
            )
            if (!fabOnLeft) {
                ElasticFloatingFab(
                    expanded = fabExpanded,
                    contentDescription = fabContentDescription,
                    onClick = onFabClick
                )
            }
        }
        return
    }

    val speed = config.animationSpeed.coerceIn(0.5f, 2.0f)
    val elasticEnabled = config.microAnimations && config.navTransitionStyle != NavTransitionStyle.NONE
    val sidePad = 16.dp
    val gap = 12.dp
    val bleedTop = 28.dp
    val bleedBottom = 12.dp
    val barHeight = config.navBarHeightDp.dp
    val fabSize = (config.navBarHeightDp - 4).coerceIn(52, 64).dp
    val barCorner = adaptiveBarCornerDp(config)

    var fabPressed by remember { mutableStateOf(false) }
    var fabDragging by remember { mutableStateOf(false) }
    var liveDx by remember { mutableFloatStateOf(0f) }
    var liveDy by remember { mutableFloatStateOf(0f) }
    val animDx = remember { Animatable(0f) }
    val animDy = remember { Animatable(0f) }
    val latestOnFabClick by rememberUpdatedState(onFabClick)

    fun currentDx(): Float = if (fabDragging) liveDx else animDx.value
    fun currentDy(): Float = if (fabDragging) liveDy else animDy.value

    val pressProgressState: State<Float> = animateFloatAsState(
        targetValue = if (fabPressed && elasticEnabled) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.60f, stiffness = 420f * speed),
        label = "dockFabPress"
    )
    val iconRotation by animateFloatAsState(
        targetValue = if (fabExpanded) 45f else 0f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 460f * speed),
        label = "dockFabRot"
    )

    val dirToBar = if (fabOnLeft) 1f else -1f
    val maxTowardBarPx = with(density) { 24.dp.toPx() }
    val maxAwayPx = with(density) { 12.dp.toPx() }
    val maxUpPx = with(density) { 22.dp.toPx() }
    val maxDownPx = with(density) { 9.dp.toPx() }
    val mergeHapticPx = with(density) { 9.dp.toPx() }

    val returnSpring = remember(speed) {
        spring<Float>(dampingRatio = 0.50f, stiffness = 430f * speed)
    }

    val unifiedDockBackdrop = rememberLayerBackdrop()
    val accent = MaterialTheme.colorScheme.primary
    val tintAlpha = config.glassTintAlpha.coerceIn(0.04f, 0.72f)
    val barTint = if (isDark) {
        Color(0xFF0E1117).copy(alpha = tintAlpha)
    } else {
        Color(0xFFFFFFFF).copy(alpha = (tintAlpha + 0.16f).coerceAtMost(0.76f))
    }
    val fabTint = if (isDark) {
        lerp(Color(0xFF0E1117), accent, if (fabExpanded) 0.54f else 0.28f)
            .copy(alpha = (tintAlpha + if (fabExpanded) 0.22f else 0.11f).coerceAtMost(0.64f))
    } else {
        lerp(Color(0xFFFFFFFF), accent, if (fabExpanded) 0.36f else 0.18f)
            .copy(alpha = (tintAlpha + 0.22f).coerceAtMost(0.78f))
    }
    val rimStrength = config.glassRimStrength.coerceIn(0f, 1.4f)
    val blurDp = (config.glassBlurRadiusDp * config.blurQuality.radiusScale).coerceIn(0f, 40f)
    val refractionDp = config.glassRefractionDp.coerceIn(0f, 28f)
    val caDp = config.glassChromaticAberrationDp.coerceIn(0f, 5f)
    val saturation = config.glassSaturation.coerceIn(0.6f, 1.8f)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight + bleedTop + bleedBottom)
    ) {
        val sidePadPx = with(density) { sidePad.toPx() }
        val gapPx = with(density) { gap.toPx() }
        val bleedTopPx = with(density) { bleedTop.toPx() }
        val barHeightPx = with(density) { barHeight.toPx() }
        val fabSizePx = with(density) { fabSize.toPx() }
        val barWidthDp = (maxWidth - sidePad * 2 - fabSize - gap).coerceAtLeast(160.dp)
        val barWidthPx = with(density) { barWidthDp.toPx() }
        val barCornerPx = with(density) { barCorner.toPx() }

        val barLeftDp = if (fabOnLeft) sidePad + fabSize + gap else sidePad
        val fabLeftDp = if (fabOnLeft) sidePad else maxWidth - sidePad - fabSize
        val fabTopDp = bleedTop + (barHeight - fabSize) / 2

        val restBarCx = with(density) { barLeftDp.toPx() } + barWidthPx * 0.5f
        val restBarCy = bleedTopPx + barHeightPx * 0.5f
        val restFabCx = with(density) { fabLeftDp.toPx() } + fabSizePx * 0.5f
        val restFabCy = restBarCy

        fun computeBarShiftX(): Float {
            val press = pressProgressState.value
            val dx = currentDx()
            val towardBar = (dx * dirToBar).coerceIn(0f, maxTowardBarPx)
            val leanPx = with(density) { 2.4.dp.toPx() } * press + towardBar * 0.18f
            return -dirToBar * leanPx
        }

        fun computeFabMagneticX(): Float {
            val press = pressProgressState.value
            return dirToBar * with(density) { 2.8.dp.toPx() } * press
        }

        // Layer 1: Unified AGSL Metaball Liquid Glass surface (bar + "+" orb + live liquid bridge)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBackdrop(
                    backdrop = backdrop.layerBackdrop,
                    shape = { RectangleShape },
                    effects = {
                        if (saturation >= 1.05f) {
                            vibrancy()
                        } else if (abs(saturation - 1.0f) > 0.06f) {
                            colorControls(
                                brightness = if (isDark) -0.015f else 0.02f,
                                contrast = 1.02f,
                                saturation = saturation
                            )
                        }
                        val blurPx = blurDp.dp.toPx()
                        if (blurPx > 0.5f) {
                            blur(blurPx)
                        }
                        val press = pressProgressState.value
                        val dx = currentDx()
                        val dy = currentDy()
                        val towardBarPx = dx * dirToBar
                        val barShiftX = computeBarShiftX()
                        val fabMagX = computeFabMagneticX()

                        val dragActivity = (hypot(dx, dy) / 24.dp.toPx()).coerceIn(0f, 1f)
                        val mergeDriver = maxOf(press, dragActivity)

                        val baseMergeDp = 23.5f * mergeDriver
                        val towardBonusDp = (towardBarPx / 1.dp.toPx()).coerceIn(0f, 22f) * 0.36f
                        val awayPenaltyDp = ((-towardBarPx) / 1.dp.toPx()).coerceIn(0f, 16f) * 0.35f
                        val mergeKPx = if (mergeDriver <= 0.008f) {
                            0f
                        } else {
                            (baseMergeDp + towardBonusDp - awayPenaltyDp).coerceAtLeast(0f).dp.toPx()
                        }

                        val baseR = fabSizePx * 0.5f
                        val stretchX = (abs(dx) / maxTowardBarPx.coerceAtLeast(1f)) * 0.09f
                        val stretchY = (abs(dy) / maxUpPx.coerceAtLeast(1f)) * 0.09f
                        val fabRx = baseR * (1f + press * 0.085f + stretchX - stretchY * 0.42f)
                        val fabRy = baseR * (1f + press * 0.085f + stretchY - stretchX * 0.42f)

                        val barStretchX = abs(barShiftX) * 0.35f
                        val curBarHalfW = barWidthPx * 0.5f + barStretchX
                        val curBarHalfH = barHeightPx * 0.5f

                        val refPx = refractionDp.dp.toPx()
                        val maxRefHeight = (minOf(barHeightPx, fabSizePx) * 0.34f).coerceAtLeast(3f)
                        val refHeightPx = (refPx * 0.90f).coerceIn(3f, maxRefHeight)
                        val refAmountPx = (refPx * (1.45f + press * 0.40f))
                            .coerceAtMost(minOf(barHeightPx, fabSizePx) * 0.46f)
                        val chromaPx = if (caDp > 0.25f) (caDp * (0.95f + press * 0.45f)).dp.toPx() else 0f

                        // Guarantee generous backdrop padding so refracted edge samples never clamp
                        val neededPad = maxOf(padding, refAmountPx + chromaPx + 4f)
                        if (neededPad > padding) padding = neededPad

                        val rimAlpha = (rimStrength * (0.76f + press * 0.24f)).coerceIn(0f, 1f)
                        val rimWidthPx = (1.10f + press * 0.35f).dp.toPx()
                        val shadowAlpha = if (isDark) 0.30f else 0.14f
                        val shadowRadiusPx = (if (isDark) 13.dp else 9.dp).toPx()

                        runtimeShaderEffect(
                            key = "LiquidDockMetaball",
                            shaderString = GlassShaders.LIQUID_DOCK_METABALL_AGSL,
                            uniformShaderName = "content"
                        ) {
                            setFloatUniform("offset", -padding, -padding)
                            setFloatUniform("barCenter", restBarCx + barShiftX, restBarCy)
                            setFloatUniform("barHalfSize", curBarHalfW, curBarHalfH)
                            setFloatUniform("barRadius", barCornerPx)
                            setFloatUniform("fabCenter", restFabCx + dx + fabMagX, restFabCy + dy)
                            setFloatUniform("fabRadii", fabRx, fabRy)
                            setFloatUniform("mergeK", mergeKPx)
                            setFloatUniform("refractionHeight", refHeightPx)
                            setFloatUniform("refractionAmount", refAmountPx)
                            setFloatUniform("chromaAmount", chromaPx)
                            setFloatUniform("barTint", barTint.red, barTint.green, barTint.blue, barTint.alpha)
                            setFloatUniform("fabTint", fabTint.red, fabTint.green, fabTint.blue, fabTint.alpha)
                            setFloatUniform("rimColor", 1f, 1f, 1f, rimAlpha)
                            setFloatUniform("rimWidth", rimWidthPx)
                            setFloatUniform("shadowAlpha", shadowAlpha)
                            setFloatUniform("shadowRadius", shadowRadiusPx)
                        }
                    },
                    exportedBackdrop = unifiedDockBackdrop,
                    highlight = null,
                    shadow = null,
                    innerShadow = null
                )
        )

        // Layer 2: Interactive Navigation Tabs + Optical Crystal Droplet (locked to bar's elastic lean)
        LiquidBottomBar(
            items = items,
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            externalBarBackdrop = unifiedDockBackdrop,
            modifier = Modifier
                .offset(x = barLeftDp, y = bleedTop)
                .width(barWidthDp)
                .graphicsLayer {
                    translationX = computeBarShiftX()
                }
        )

        // Layer 3: Translucent Glass "+" Orb interactive layer & rotating icon
        Box(
            modifier = Modifier
                .offset(x = fabLeftDp, y = fabTopDp)
                .size(fabSize)
                .semantics {
                    role = Role.Button
                    contentDescription = fabContentDescription
                    onClick(label = fabContentDescription) {
                        latestOnFabClick()
                        true
                    }
                }
                .pointerInput(
                    elasticEnabled,
                    config.lensHaptics,
                    speed,
                    dirToBar,
                    maxTowardBarPx,
                    maxAwayPx,
                    maxUpPx,
                    maxDownPx,
                    viewConfig
                ) {
                    val tapSlopPx = viewConfig.touchSlop * 1.6f
                    val holdTimeoutMs = viewConfig.longPressTimeoutMillis
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val downTime = down.uptimeMillis
                        fabPressed = true
                        if (config.lensHaptics && elasticEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        var rawX = 0f
                        var rawY = 0f
                        var maxTravel = 0f
                        var firedDeepMergeHaptic = false
                        var handedOff = false

                        try {
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id }
                                    ?: event.changes.firstOrNull()
                                    ?: break

                                if (change.changedToUpIgnoreConsumed() || !change.pressed) {
                                    val cancelled = change.isConsumed
                                    val holdMs = change.uptimeMillis - downTime
                                    val isTap = !cancelled && maxTravel < tapSlopPx && (!elasticEnabled || holdMs < holdTimeoutMs)
                                    val snapX = liveDx
                                    val snapY = liveDy
                                    fabPressed = false
                                    if (isTap) {
                                        latestOnFabClick()
                                    }
                                    if (fabDragging) {
                                        handedOff = true
                                        scope.launch(start = CoroutineStart.UNDISPATCHED) {
                                            animDx.snapTo(snapX)
                                            animDy.snapTo(snapY)
                                            fabDragging = false
                                            liveDx = 0f
                                            liveDy = 0f
                                            launch { animDx.animateTo(0f, returnSpring) }
                                            launch { animDy.animateTo(0f, returnSpring) }
                                        }
                                    } else {
                                        liveDx = 0f
                                        liveDy = 0f
                                    }
                                    break
                                }

                                val delta = change.positionChange()
                                if (abs(delta.x) > 0.01f || abs(delta.y) > 0.01f) {
                                    rawX += delta.x
                                    rawY += delta.y
                                    maxTravel = maxOf(maxTravel, hypot(rawX, rawY))
                                    if (elasticEnabled && maxTravel > viewConfig.touchSlop * 0.30f) {
                                        fabDragging = true
                                        change.consume()
                                        val limitX = if (rawX * dirToBar >= 0f) maxTowardBarPx else maxAwayPx
                                        val limitY = if (rawY <= 0f) maxUpPx else maxDownPx
                                        val nextDx = rubberBand(rawX, limitX)
                                        val nextDy = rubberBand(rawY, limitY)
                                        liveDx = nextDx
                                        liveDy = nextDy
                                        val toward = nextDx * dirToBar
                                        if (!firedDeepMergeHaptic && toward >= mergeHapticPx) {
                                            firedDeepMergeHaptic = true
                                            if (config.lensHaptics) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                        } else if (firedDeepMergeHaptic && toward < mergeHapticPx * 0.45f) {
                                            firedDeepMergeHaptic = false
                                        }
                                    }
                                }
                            }
                        } finally {
                            fabPressed = false
                            if (!handedOff) {
                                fabDragging = false
                                liveDx = 0f
                                liveDy = 0f
                                scope.launch {
                                    launch { animDx.animateTo(0f, returnSpring) }
                                    launch { animDy.animateTo(0f, returnSpring) }
                                }
                            }
                        }
                    }
                }
                .graphicsLayer {
                    val press = pressProgressState.value
                    translationX = currentDx() + computeFabMagneticX()
                    translationY = currentDy()
                    val s = 1f + press * 0.12f
                    scaleX = s
                    scaleY = s
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                tint = if (isDark) Color.White else if (fabExpanded) accent else Color(0xFF111418),
                modifier = Modifier
                    .size(25.dp)
                    .graphicsLayer { rotationZ = iconRotation }
            )
        }
    }
}
