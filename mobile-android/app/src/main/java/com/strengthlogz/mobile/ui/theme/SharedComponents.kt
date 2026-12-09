package com.strengthlogz.mobile.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

val TabularStyle = TextStyle(fontFamily = EditorialSans, fontFeatureSettings = "tnum")
val CardHairline = BorderStroke(1.dp, GlassTokens.GlassHighlightBorder.copy(alpha = 0.16f))

/**
 * Frosted-glass sentence-case category pill with a subtle category indicator dot.
 */
@Composable
fun CategoryPill(
    category: String,
    modifier: Modifier = Modifier,
    active: Boolean = false
) {
    val dotColor = when (category.trim().lowercase(Locale.US)) {
        "chest" -> AccentOrange
        "back" -> BlueAccent
        "legs" -> IncreaseGreen
        "shoulders" -> PurpleAccent
        "arms" -> GoldPR
        "core" -> Color(0xFFF472B6)
        else -> TextSecondary
    }
    val displayLabel = category.trim().ifBlank { "Other" }
        .lowercase(Locale.US)
        .replaceFirstChar { it.titlecase(Locale.US) }

    val pillShape = RoundedCornerShape(999.dp)
    Surface(
        modifier = modifier,
        shape = pillShape,
        color = if (active) dotColor else GlassTokens.GlassSurfaceElevated.copy(alpha = 0.56f),
        border = if (active) null else BorderStroke(0.9.dp, GlassTokens.GlassHighlightBorder.copy(alpha = 0.14f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        ) {
            if (!active) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
            Text(
                text = displayLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                color = if (active) GlassTokens.InkOnCta else TextSecondary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Frosted gold PR badge with crisp tabular numerals.
 */
@Composable
fun PrTrophyBadge(
    text: String,
    modifier: Modifier = Modifier,
    isNewPr: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = if (isNewPr) Color(0x30FFD166) else Color(0x1CFFD166),
        border = BorderStroke(
            width = 0.9.dp,
            color = if (isNewPr) GoldPR.copy(alpha = 0.72f) else GoldPR.copy(alpha = 0.40f)
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = GoldPR,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

/**
 * Tactile spring completion checkmark for workout sets.
 */
@Composable
fun SetCompletionCheckButton(
    isCompleted: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isCompleted) 1.04f else 0.96f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "checkScale"
    )

    val bgColor by animateColorAsState(
        targetValue = if (isCompleted) IncreaseGreen else GlassTokens.GlassSurfaceElevated.copy(alpha = 0.55f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "checkBg"
    )

    val iconColor by animateColorAsState(
        targetValue = if (isCompleted) Color(0xFF092114) else TextMuted,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "checkIcon"
    )

    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier = modifier
            .size(34.dp)
            .scale(scale)
            .clip(shape)
            .background(bgColor, shape)
            .border(
                width = 1.dp,
                color = if (isCompleted) IncreaseGreen.copy(alpha = 0.85f) else GlassTokens.GlassHighlightBorder.copy(alpha = 0.16f),
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onToggle
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Check,
            contentDescription = if (isCompleted) "Completed" else "Mark Complete",
            tint = iconColor,
            modifier = Modifier.size(18.dp)
        )
    }
}

/**
 * Frosted-glass card container with directional specular border and spring press feedback.
 * Backwards-compatible across all screens while applying the GlassDesign material system.
 */
@Composable
fun StrengthCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(22.dp),
    border: BorderStroke? = null,
    gradientBrush: Brush? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    elevated: Boolean = false,
    highlightBorder: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.98f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "cardPress"
    )

    val baseColor = if (elevated) GlassTokens.GlassSurfaceElevated else GlassTokens.GlassSurfaceFill
    val fillBrush = gradientBrush ?: Brush.verticalGradient(
        colors = listOf(
            baseColor.copy(alpha = if (elevated) 0.42f else 0.34f),
            GlassTokens.CanvasDeep.copy(alpha = if (elevated) 0.26f else 0.18f)
        )
    )
    val defaultBorderBrush = Brush.linearGradient(
        colors = if (highlightBorder) {
            listOf(
                GlassTokens.PrimaryAccent.copy(alpha = 0.78f),
                GlassTokens.SecondaryAccent.copy(alpha = 0.38f),
                GlassTokens.GlassHighlightBorder.copy(alpha = 0.14f)
            )
        } else {
            listOf(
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
            .let { mod ->
                if (border != null) {
                    mod.border(border = border, shape = shape)
                } else {
                    mod.border(
                        width = if (highlightBorder) 1.3.dp else 1.dp,
                        brush = defaultBorderBrush,
                        shape = shape
                    )
                }
            }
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
 * Frosted-glass search bar with leading icon and instant clear button.
 */
@Composable
fun ModernSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    trailingContent: (@Composable () -> Unit)? = null
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = if (query.isNotBlank()) AccentOrange else TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else {
                trailingContent?.invoke()
            }
        },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = glassTextFieldColors()
    )
}

/**
 * Editorial screen header with optional uppercase accent eyebrow, Title Case headline,
 * tabular badge pill, and trailing action slot.
 */
@Composable
fun ModernScreenHeader(
    title: String,
    subtitle: String = "",
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    badgeText: String? = null,
    action: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (!eyebrow.isNullOrBlank()) {
                GlassEyebrow(
                    text = eyebrow,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (!badgeText.isNullOrBlank()) {
                    Surface(
                        color = GlassTokens.GlassSurfaceElevated.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(0.9.dp, GlassTokens.GlassHighlightBorder.copy(alpha = 0.16f))
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 3.dp)
                )
            }
        }

        if (action != null) {
            Spacer(Modifier.width(10.dp))
            action()
        }
    }
}
