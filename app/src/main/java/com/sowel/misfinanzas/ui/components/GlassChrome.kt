package com.sowel.misfinanzas.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sowel.misfinanzas.ui.theme.AppSurfaceStyle
import com.sowel.misfinanzas.ui.theme.LocalGlassContentColor
import com.sowel.misfinanzas.ui.theme.LocalGlassSecondaryColor
import com.sowel.misfinanzas.ui.theme.LocalSurfaceStyle
import dev.chrisbanes.haze.HazeState
import kotlin.math.min
import kotlin.math.roundToInt

val LocalGlassChromeInsets = compositionLocalOf { PaddingValues(0.dp) }

@Composable
fun ProvideGlassChromeInsets(insets: PaddingValues, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalGlassChromeInsets provides insets, content = content)
}

@Composable
fun GlassChromeInsetsBox(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(LocalGlassChromeInsets.current)
    ) {
        content()
    }
}

@Composable
fun GlassIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    brush: Brush? = null,
    glowAlpha: Float = 0f,
    glowColor: Color = Color.White
) {
    val isGlass = LocalSurfaceStyle.current == AppSurfaceStyle.Glass
    val contentColor = LocalGlassContentColor.current
    val resolvedBrush = brush ?: Brush.verticalGradient(
        listOf(contentColor, contentColor.copy(alpha = 0.74f))
    )
    val effectiveGlow = if (isGlass) glowAlpha else 0f

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (effectiveGlow > 0f) {
            Box(
                modifier = Modifier
                    .size(size * 1.9f)
                    .background(
                        Brush.radialGradient(
                            0.0f to glowColor.copy(alpha = 0.50f * effectiveGlow),
                            0.55f to glowColor.copy(alpha = 0.12f * effectiveGlow),
                            1.0f to Color.Transparent
                        ),
                        shape = CircleShape
                    )
            )
        }
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier
                .size(size)
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                .drawWithContent {
                    drawContent()
                    drawRect(brush = resolvedBrush, blendMode = BlendMode.SrcIn)
                }
        )
    }
}

@Composable
fun <T> GlassSegmentedControl(
    options: List<T>,
    selectedKey: Any?,
    keyOf: (T) -> Any,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    hazeState: HazeState,
    modifier: Modifier = Modifier,
    height: Dp = 46.dp
) {
    if (options.isEmpty()) return
    val selectedIndex = options.indexOfFirst { keyOf(it) == selectedKey }.coerceAtLeast(0)

    val isGlass = LocalSurfaceStyle.current == AppSurfaceStyle.Glass
    val contentColor = LocalGlassContentColor.current
    val secondaryColor = LocalGlassSecondaryColor.current
    val primary = MaterialTheme.colorScheme.primary
    val outline = MaterialTheme.colorScheme.outlineVariant

    val thumbBrush = if (isGlass) {
        Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.20f), Color.White.copy(alpha = 0.05f))
        )
    } else {
        Brush.verticalGradient(
            listOf(primary.copy(alpha = 0.20f), primary.copy(alpha = 0.12f))
        )
    }
    val thumbBorder = if (isGlass) {
        Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.72f), Color.White.copy(alpha = 0.10f))
        )
    } else {
        Brush.verticalGradient(listOf(primary.copy(alpha = 0.45f), outline))
    }

    GlassSurface(
        hazeState = hazeState,
        modifier = modifier.height(height),
        shape = GlassDefaults.pillShape,
        material = GlassDefaults.chromeMaterial,
        chrome = true
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp)
        ) {
            val segmentWidth = maxWidth / options.size
            val thumbOffset by animateDpAsState(
                targetValue = segmentWidth * selectedIndex,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "segmentThumb"
            )
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .width(segmentWidth)
                    .fillMaxHeight()
                    .clip(GlassDefaults.pillShape)
                    .background(thumbBrush)
                    .border(
                        width = 1.dp,
                        brush = thumbBorder,
                        shape = GlassDefaults.pillShape
                    )
            )

            Row(modifier = Modifier.fillMaxSize()) {
                options.forEachIndexed { index, option ->
                    val selected = index == selectedIndex
                    val interaction = remember(keyOf(option)) { MutableInteractionSource() }
                    val textAlpha by animateFloatAsState(
                        targetValue = if (selected) 1f else 0f,
                        label = "segmentTextAlpha"
                    )
                    val textColor = androidx.compose.ui.graphics.lerp(
                        secondaryColor,
                        contentColor,
                        textAlpha
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(GlassDefaults.pillShape)
                            .clickable(
                                interactionSource = interaction,
                                indication = null
                            ) { onSelect(option) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label(option),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = textColor,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun <T> GlassDropdownSwitcher(
    options: List<T>,
    selectedKey: Any?,
    keyOf: (T) -> Any,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    hazeState: HazeState,
    modifier: Modifier = Modifier,
    height: Dp = 46.dp
) {
    if (options.isEmpty()) return
    var expanded by remember { mutableStateOf(false) }
    val current = options.firstOrNull { keyOf(it) == selectedKey } ?: options.first()

    val isGlass = LocalSurfaceStyle.current == AppSurfaceStyle.Glass
    val contentColor = LocalGlassContentColor.current
    val secondaryColor = LocalGlassSecondaryColor.current
    val menuContainer = if (isGlass) {
        Color(0xFF0E1420).copy(alpha = 0.96f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    val menuContent = if (isGlass) Color.White else MaterialTheme.colorScheme.onSurface
    val menuMuted = if (isGlass) {
        Color.White.copy(alpha = 0.7f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(modifier = modifier) {
        GlassSurface(
            hazeState = hazeState,
            modifier = Modifier.height(height),
            shape = GlassDefaults.pillShape,
            material = GlassDefaults.chromeMaterial,
            chrome = true,
            onClick = { expanded = true }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(start = 18.dp, end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = label(current),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    color = contentColor
                )
                val rotation by animateFloatAsState(
                    targetValue = if (expanded) 180f else 0f,
                    label = "chevron"
                )
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = secondaryColor,
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer { rotationZ = rotation }
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = menuContainer,
            shape = RoundedCornerShape(20.dp)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = label(option),
                            color = if (keyOf(option) == keyOf(current)) menuContent else menuMuted
                        )
                    },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun <T> GlassWorkspaceSwitcher(
    options: List<T>,
    selectedKey: Any?,
    keyOf: (T) -> Any,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    hazeState: HazeState,
    modifier: Modifier = Modifier,
    maxSegments: Int = 3
) {
    if (options.size <= maxSegments) {
        GlassSegmentedControl(
            options = options,
            selectedKey = selectedKey,
            keyOf = keyOf,
            label = label,
            onSelect = onSelect,
            hazeState = hazeState,
            modifier = modifier
                .widthIn(max = 340.dp)
                .fillMaxWidth(0.82f)
        )
    } else {
        GlassDropdownSwitcher(
            options = options,
            selectedKey = selectedKey,
            keyOf = keyOf,
            label = label,
            onSelect = onSelect,
            hazeState = hazeState,
            modifier = modifier
        )
    }
}

@Immutable
data class GlassNavItem(
    val key: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun GlassPillNavBar(
    items: List<GlassNavItem>,
    selectedKey: String?,
    onSelect: (GlassNavItem) -> Unit,
    hazeState: HazeState,
    modifier: Modifier = Modifier,
    visibleItems: Int = 3,
    itemSize: Dp = 56.dp,
    accent: Color = Color.White
) {
    if (items.isEmpty()) return

    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val shown = min(visibleItems, items.size)
    val viewportWidth = itemSize * shown
    val selectedIndex = items.indexOfFirst { it.key == selectedKey }

    LaunchedEffect(selectedIndex, shown) {
        if (selectedIndex >= 0) {
            val itemPx = with(density) { itemSize.toPx() }
            val viewportPx = with(density) { viewportWidth.toPx() }
            val target = ((selectedIndex + 0.5f) * itemPx - viewportPx / 2f)
                .coerceAtLeast(0f)
                .roundToInt()
            scrollState.animateScrollTo(target)
        }
    }

    GlassSurface(
        hazeState = hazeState,
        modifier = modifier,
        shape = GlassDefaults.pillShape,
        material = GlassDefaults.chromeMaterial,
        chrome = true
    ) {
        Row(
            modifier = Modifier
                .width(viewportWidth)
                .height(itemSize + 8.dp)
                .padding(vertical = 4.dp)
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                .drawWithContent {
                    drawContent()
                    if (items.size > shown) {
                        drawRect(
                            brush = Brush.horizontalGradient(
                                0.00f to Color.Transparent,
                                0.10f to Color.Black,
                                0.90f to Color.Black,
                                1.00f to Color.Transparent
                            ),
                            blendMode = BlendMode.DstIn
                        )
                    }
                }
                .horizontalScroll(scrollState),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                GlassNavIconButton(
                    item = item,
                    selected = item.key == selectedKey,
                    accent = accent,
                    size = itemSize,
                    onClick = { onSelect(item) }
                )
            }
        }
    }
}

@Composable
private fun GlassNavIconButton(
    item: GlassNavItem,
    selected: Boolean,
    accent: Color,
    size: Dp,
    onClick: () -> Unit
) {
    val isGlass = LocalSurfaceStyle.current == AppSurfaceStyle.Glass
    val contentColor = LocalGlassContentColor.current
    val secondaryColor = LocalGlassSecondaryColor.current
    val primary = MaterialTheme.colorScheme.primary
    val outline = MaterialTheme.colorScheme.outlineVariant

    val interaction = remember { MutableInteractionSource() }
    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.88f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "navIconScale"
    )
    val thumbAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "navThumbAlpha"
    )
    val selectionAmount by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        label = "navSelection"
    )

    val iconColor = if (isGlass) {
        androidx.compose.ui.graphics.lerp(secondaryColor, contentColor, selectionAmount)
    } else {
        androidx.compose.ui.graphics.lerp(secondaryColor, primary, selectionAmount)
    }

    val thumbBackground = if (isGlass) {
        Brush.radialGradient(
            0.0f to Color.White.copy(alpha = 0.24f),
            0.62f to Color.White.copy(alpha = 0.075f),
            1.0f to Color.White.copy(alpha = 0.015f)
        )
    } else {
        Brush.radialGradient(
            0.0f to primary.copy(alpha = 0.20f),
            1.0f to primary.copy(alpha = 0.12f)
        )
    }
    val thumbBorder = if (isGlass) {
        Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.78f), Color.White.copy(alpha = 0.08f))
        )
    } else {
        Brush.verticalGradient(listOf(primary.copy(alpha = 0.40f), outline))
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size - 10.dp)
                .graphicsLayer { alpha = thumbAlpha }
                .clip(CircleShape)
                .background(thumbBackground)
                .border(width = 1.dp, brush = thumbBorder, shape = CircleShape)
        )

        GlassIcon(
            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
            contentDescription = item.label,
            size = 24.dp,
            glowAlpha = if (selected) 0.85f else 0f,
            glowColor = accent,
            brush = Brush.verticalGradient(
                listOf(iconColor, iconColor.copy(alpha = iconColor.alpha * 0.68f))
            ),
            modifier = Modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
        )
    }
}

@Composable
fun GlassIconButton(
    imageVector: ImageVector,
    contentDescription: String,
    hazeState: HazeState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 54.dp,
    label: String? = null,
    accent: Color = Color.White
) {
    val isGlass = LocalSurfaceStyle.current == AppSurfaceStyle.Glass
    val secondaryColor = LocalGlassSecondaryColor.current

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GlassSurface(
            hazeState = hazeState,
            modifier = Modifier.size(size),
            shape = GlassDefaults.pillShape,
            material = GlassDefaults.thinMaterial,
            onClick = onClick
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                GlassIcon(
                    imageVector = imageVector,
                    contentDescription = contentDescription,
                    size = 22.dp,
                    glowAlpha = if (isGlass) 0.4f else 0f,
                    glowColor = accent,
                    brush = if (isGlass) null else Brush.verticalGradient(listOf(accent, accent))
                )
            }
        }
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = secondaryColor,
                maxLines = 1
            )
        }
    }
}
