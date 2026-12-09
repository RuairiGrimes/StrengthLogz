package com.strengthlogz.mobile.ui.theme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Mandatory scroll clearance at the bottom of every scrollable screen rendered above
 * [GlassFloatingBottomBar].
 */
val GlassDockBottomClearance: Dp = 120.dp

/**
 * Living ambient mesh backdrop hosted once at the root behind the navigation content.
 * Paints a vertical obsidian canvas gradient with 4 softly drifting ember/gold light orbs.
 */
@Composable
fun AnimatedMeshBackground(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "mesh_bg")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mesh_phase"
    )
    val breathe by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mesh_breathe"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        GlassTokens.CanvasDeep,
                        GlassTokens.CanvasBase,
                        GlassTokens.CanvasElevated.copy(alpha = 0.65f),
                        GlassTokens.CanvasDeep
                    )
                )
            )
    ) {
        val w = size.width
        val h = size.height

        val orbs = listOf(
            Triple(
                Offset(w * (0.18f + 0.14f * cos(phase)), h * (0.12f + 0.08f * sin(phase))),
                w * 0.92f * breathe,
                GlassTokens.MeshOrb1.copy(alpha = 0.28f)
            ),
            Triple(
                Offset(w * (0.86f + 0.12f * sin(phase * 0.85f)), h * (0.35f + 0.10f * cos(phase * 0.9f))),
                w * 0.82f,
                GlassTokens.MeshOrb2.copy(alpha = 0.20f)
            ),
            Triple(
                Offset(w * (0.22f + 0.16f * sin(phase * 0.7f + 1.4f)), h * (0.80f + 0.09f * cos(phase * 0.7f))),
                w * 0.88f * breathe,
                GlassTokens.MeshOrb3.copy(alpha = 0.24f)
            ),
            Triple(
                Offset(w * (0.78f + 0.10f * cos(phase + 2.1f)), h * (0.10f + 0.06f * sin(phase + 1.2f))),
                w * 0.60f,
                GlassTokens.MeshOrb4.copy(alpha = 0.16f)
            )
        )

        orbs.forEach { (center, radius, color) ->
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color, Color.Transparent),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )
        }
    }
}

/**
 * Frosted-glass surface card with directional specular hairline border and spring press physics.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    elevated: Boolean = false,
    modal: Boolean = false,
    highlightBorder: Boolean = false,
    accentBorderColor: Color? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 0.98f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "glass_press_scale"
    )

    val baseColor = if (elevated || modal) GlassTokens.GlassSurfaceElevated else GlassTokens.GlassSurfaceFill
    val topAlpha = when {
        modal -> 0.88f
        elevated -> 0.44f
        else -> 0.36f
    }
    val bottomAlpha = when {
        modal -> 0.80f
        elevated -> 0.28f
        else -> 0.20f
    }
    val fillBrush = Brush.verticalGradient(
        colors = listOf(
            baseColor.copy(alpha = topAlpha),
            GlassTokens.CanvasDeep.copy(alpha = bottomAlpha)
        )
    )
    val borderBrush = Brush.linearGradient(
        colors = when {
            accentBorderColor != null -> listOf(
                accentBorderColor.copy(alpha = 0.78f),
                accentBorderColor.copy(alpha = 0.34f),
                GlassTokens.GlassHighlightBorder.copy(alpha = 0.14f)
            )
            highlightBorder -> listOf(
                GlassTokens.PrimaryAccent.copy(alpha = 0.78f),
                GlassTokens.SecondaryAccent.copy(alpha = 0.38f),
                GlassTokens.GlassHighlightBorder.copy(alpha = 0.14f)
            )
            else -> listOf(
                GlassTokens.GlassHighlightBorder.copy(alpha = if (elevated) 0.32f else 0.26f),
                GlassTokens.GlassHighlightBorder.copy(alpha = if (elevated) 0.13f else 0.10f),
                GlassTokens.GlassHighlightBorder.copy(alpha = 0.04f)
            )
        }
    )

    Column(
        modifier = modifier
            .scale(scale)
            .clip(shape)
            .background(fillBrush, shape)
            .border(
                width = if (highlightBorder || accentBorderColor != null) 1.3.dp else 1.dp,
                brush = borderBrush,
                shape = shape
            )
            .let { mod ->
                if (onClick != null) {
                    mod.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else {
                    mod
                }
            }
            .padding(contentPadding),
        content = content
    )
}

/**
 * Convenience overload with uniform Dp padding.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    elevated: Boolean = false,
    modal: Boolean = false,
    highlightBorder: Boolean = false,
    accentBorderColor: Color? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp,
    content: @Composable ColumnScope.() -> Unit
) {
    GlassCard(
        modifier = modifier,
        shape = shape,
        elevated = elevated,
        modal = modal,
        highlightBorder = highlightBorder,
        accentBorderColor = accentBorderColor,
        onClick = onClick,
        contentPadding = PaddingValues(contentPadding),
        content = content
    )
}

/**
 * High-contrast full-pill primary CTA using StrengthLogz Ember Orange & deep obsidian ink.
 * Enforces zero-wrap label rules.
 */
@Composable
fun GlassPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    height: Dp = 54.dp,
    containerColor: Color = GlassTokens.CtaFill,
    contentColor: Color = GlassTokens.InkOnCta,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 0.dp)
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(height),
        shape = RoundedCornerShape(999.dp),
        contentPadding = contentPadding,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.28f),
            disabledContentColor = contentColor.copy(alpha = 0.50f)
        )
    ) {
        if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
        if (trailingIcon != null) {
            Spacer(Modifier.width(6.dp))
            Icon(trailingIcon, contentDescription = null, modifier = Modifier.size(18.dp))
        }
    }
}

/**
 * Frosted translucent secondary full-pill button with hairline specular border.
 * Enforces zero-wrap label rules and matches [GlassPrimaryButton] height (50.dp) when paired.
 */
@Composable
fun GlassSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    height: Dp = 50.dp,
    accentColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 0.dp)
) {
    val borderColor = accentColor?.copy(alpha = 0.48f) ?: GlassTokens.GlassHighlightBorder.copy(alpha = 0.26f)
    val fillColor = accentColor?.copy(alpha = 0.14f) ?: GlassTokens.GlassSurfaceElevated.copy(alpha = 0.28f)
    val inkColor = accentColor ?: GlassTokens.PrimaryInk

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(height),
        shape = RoundedCornerShape(999.dp),
        contentPadding = contentPadding,
        border = BorderStroke(1.dp, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = fillColor,
            contentColor = inkColor,
            disabledContainerColor = fillColor.copy(alpha = 0.22f),
            disabledContentColor = inkColor.copy(alpha = 0.40f)
        )
    ) {
        if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
        if (trailingIcon != null) {
            Spacer(Modifier.width(6.dp))
            Icon(trailingIcon, contentDescription = null, modifier = Modifier.size(17.dp))
        }
    }
}

/**
 * Compact frosted utility pill (e.g., top-bar shortcuts, filters, quick actions).
 */
@Composable
fun GlassUtilityPill(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    active: Boolean = false,
    accentColor: Color = GlassTokens.PrimaryAccent,
    horizontalPadding: Dp = 11.dp,
    verticalPadding: Dp = 6.dp,
    iconSize: Dp = 15.dp
) {
    val shape = RoundedCornerShape(999.dp)
    val bgBrush = if (active) {
        Brush.verticalGradient(
            listOf(
                accentColor.copy(alpha = 0.24f),
                accentColor.copy(alpha = 0.14f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                GlassTokens.GlassSurfaceElevated.copy(alpha = 0.36f),
                GlassTokens.GlassSurfaceFill.copy(alpha = 0.22f)
            )
        )
    }
    val borderBrush = if (active) {
        Brush.linearGradient(
            listOf(
                accentColor.copy(alpha = 0.72f),
                accentColor.copy(alpha = 0.28f)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                GlassTokens.GlassHighlightBorder.copy(alpha = 0.28f),
                GlassTokens.GlassHighlightBorder.copy(alpha = 0.08f)
            )
        )
    }

    Row(
        modifier = modifier
            .clip(shape)
            .background(bgBrush, shape)
            .border(1.dp, borderBrush, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) accentColor else accentColor.copy(alpha = 0.90f),
                modifier = Modifier.size(iconSize)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (active) accentColor else GlassTokens.PrimaryInk,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Compact frosted circular icon pill.
 */
@Composable
fun GlassIconPill(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    accentColor: Color = GlassTokens.PrimaryAccent,
    size: Dp = 36.dp
) {
    val bgBrush = if (active) {
        Brush.verticalGradient(
            listOf(accentColor.copy(alpha = 0.24f), accentColor.copy(alpha = 0.14f))
        )
    } else {
        Brush.verticalGradient(
            listOf(
                GlassTokens.GlassSurfaceElevated.copy(alpha = 0.36f),
                GlassTokens.GlassSurfaceFill.copy(alpha = 0.22f)
            )
        )
    }
    val borderBrush = if (active) {
        Brush.linearGradient(listOf(accentColor.copy(alpha = 0.72f), accentColor.copy(alpha = 0.28f)))
    } else {
        Brush.linearGradient(
            listOf(
                GlassTokens.GlassHighlightBorder.copy(alpha = 0.28f),
                GlassTokens.GlassHighlightBorder.copy(alpha = 0.08f)
            )
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgBrush, CircleShape)
            .border(1.dp, borderBrush, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) accentColor else GlassTokens.SecondaryInk,
            modifier = Modifier.size(17.dp)
        )
    }
}

/**
 * Staggered card entrance animation.
 */
@Composable
fun AnimatedGlassReveal(
    delayMillis: Int = 0,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(durationMillis = 320, delayMillis = delayMillis)) +
            slideInVertically(
                animationSpec = tween(
                    durationMillis = 360,
                    delayMillis = delayMillis,
                    easing = FastOutSlowInEasing
                ),
                initialOffsetY = { it / 10 }
            )
    ) {
        content()
    }
}

/**
 * Segmented glass tab switcher for 2 options.
 */
@Composable
fun GlassTwoTabSwitch(
    leftLabel: String,
    rightLabel: String,
    selectedTab: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    GlassSegmentedSwitch(
        options = listOf(leftLabel, rightLabel),
        selectedIndex = selectedTab,
        onSelect = onSelect,
        modifier = modifier
    )
}

/**
 * Multi-option segmented glass switcher with smooth CTA highlight animation.
 */
@Composable
fun GlassSegmentedSwitch(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val outerShape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(outerShape)
            .background(GlassTokens.GlassSurfaceFill.copy(alpha = 0.36f), outerShape)
            .border(1.dp, GlassTokens.GlassHighlightBorder.copy(alpha = 0.20f), outerShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            val bg by animateColorAsState(
                targetValue = if (selected) GlassTokens.CtaFill else Color.Transparent,
                animationSpec = tween(200),
                label = "tab_bg_$idx"
            )
            val fg by animateColorAsState(
                targetValue = if (selected) GlassTokens.InkOnCta else GlassTokens.SecondaryInk,
                animationSpec = tween(200),
                label = "tab_fg_$idx"
            )
            val pillShape = RoundedCornerShape(12.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(pillShape)
                    .background(bg, pillShape)
                    .clickable { onSelect(idx) }
                    .padding(vertical = 10.dp, horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = fg,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Specification for a tab item in [GlassFloatingBottomBar].
 */
data class GlassNavTab(
    val id: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val hasBadge: Boolean = false
)

/**
 * Floating frosted-glass bottom navigation dock anchored above the system navigation bar.
 */
@Composable
fun GlassFloatingBottomBar(
    tabs: List<GlassNavTab>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dockShape = RoundedCornerShape(30.dp)
    val dockFill = Brush.verticalGradient(
        colors = listOf(
            GlassTokens.GlassDockTop.copy(alpha = 0.70f),
            GlassTokens.GlassDockBottom.copy(alpha = 0.76f)
        )
    )
    val dockBorder = Brush.linearGradient(
        colors = listOf(
            GlassTokens.GlassHighlightBorder.copy(alpha = 0.32f),
            GlassTokens.PrimaryAccent.copy(alpha = 0.30f),
            GlassTokens.GlassHighlightBorder.copy(alpha = 0.10f)
        )
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(dockShape)
                .background(dockFill, dockShape)
                .border(1.dp, dockBorder, dockShape)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val isSelected = tab.id == selectedId
                val pillBg by animateColorAsState(
                    targetValue = if (isSelected) GlassTokens.PrimaryAccent.copy(alpha = 0.16f) else Color.Transparent,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "dock_pill_bg_${tab.id}"
                )
                val pillBorder by animateColorAsState(
                    targetValue = if (isSelected) GlassTokens.PrimaryAccent.copy(alpha = 0.42f) else Color.Transparent,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "dock_pill_border_${tab.id}"
                )
                val contentTint by animateColorAsState(
                    targetValue = if (isSelected) GlassTokens.PrimaryAccent else GlassTokens.SecondaryInk,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "dock_tint_${tab.id}"
                )
                val iconScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.08f else 0.96f,
                    animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
                    label = "dock_scale_${tab.id}"
                )
                val interactionSource = remember { MutableInteractionSource() }
                val itemShape = RoundedCornerShape(24.dp)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(itemShape)
                        .background(pillBg, itemShape)
                        .border(1.dp, pillBorder, itemShape)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = { onSelect(tab.id) }
                        )
                        .padding(vertical = 7.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier.size(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label,
                            tint = contentTint,
                            modifier = Modifier
                                .size(20.dp)
                                .scale(iconScale)
                        )
                        if (tab.hasBadge && !isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .align(Alignment.TopEnd)
                                    .clip(CircleShape)
                                    .background(GlassTokens.PrimaryAccent)
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = contentTint,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/**
 * Editorial uppercase eyebrow text placed above screen headers or hero sections.
 */
@Composable
fun GlassEyebrow(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = GlassTokens.PrimaryAccent
) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.1.sp,
        color = color,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

/**
 * Shared glass-styled OutlinedTextField colors for inputs inside screens and modal sheets.
 */
@Composable
fun glassTextFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedTextColor = GlassTokens.PrimaryInk,
    unfocusedTextColor = GlassTokens.PrimaryInk,
    focusedBorderColor = GlassTokens.PrimaryAccent,
    unfocusedBorderColor = GlassTokens.GlassHighlightBorder.copy(alpha = 0.22f),
    focusedContainerColor = GlassTokens.GlassSurfaceElevated.copy(alpha = 0.42f),
    unfocusedContainerColor = GlassTokens.GlassSurfaceFill.copy(alpha = 0.30f),
    focusedLabelColor = GlassTokens.PrimaryAccent,
    unfocusedLabelColor = GlassTokens.SecondaryInk,
    focusedPlaceholderColor = GlassTokens.MutedInk,
    unfocusedPlaceholderColor = GlassTokens.MutedInk,
    cursorColor = GlassTokens.PrimaryAccent
)
