package com.monkey453qw.phone.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

private data class TactilePalette(
    val base: Color,
    val light: Color,
    val shade: Color,
    val dark: Boolean,
)

@Composable
private fun tactilePalette(): TactilePalette {
    val surface = MaterialTheme.colorScheme.surface
    val dark = surface.luminance() < 0.5f
    return TactilePalette(
        // In dark mode a shadow on near-black is invisible, so the key itself
        // steps up to the high surface container and the light border does the
        // separating. Pressing drops it back towards the background.
        base = if (dark) MaterialTheme.colorScheme.surfaceContainerHigh else surface,
        light = if (dark) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.9f),
        shade = if (dark) Color.Black.copy(alpha = 0.55f) else Color(0xFFA6ABC2).copy(alpha = 0.55f),
        dark = dark,
    )
}

private fun Modifier.raisedSurface(
    shape: Shape,
    palette: TactilePalette,
    elevation: Dp,
): Modifier = this
    .shadow(elevation, shape, clip = false, ambientColor = palette.shade, spotColor = palette.shade)
    .background(palette.base, shape)
    .border(
        width = 1.dp,
        brush = Brush.linearGradient(
            listOf(palette.light, Color.Transparent, palette.shade.copy(alpha = palette.shade.alpha * 0.5f)),
        ),
        shape = shape,
    )

private fun Modifier.pressedSurface(
    shape: Shape,
    palette: TactilePalette,
    cornerRadius: Dp,
): Modifier = this
    .background(palette.base, shape)
    .drawBehind {
        val radius = if (cornerRadius >= 500.dp) {
            CornerRadius(size.minDimension / 2f)
        } else {
            CornerRadius(cornerRadius.toPx())
        }
        drawRoundRect(
            brush = Brush.linearGradient(
                listOf(palette.shade, Color.Transparent, palette.light),
                start = Offset.Zero,
                end = Offset(size.width, size.height),
            ),
            cornerRadius = radius,
            style = Stroke(width = 2.dp.toPx()),
        )
        drawRoundRect(
            brush = Brush.linearGradient(
                listOf(palette.shade.copy(alpha = palette.shade.alpha * 0.22f), Color.Transparent),
                start = Offset.Zero,
                end = Offset(size.width, size.height),
            ),
            cornerRadius = radius,
        )
    }

/**
 * The workhorse of the design: a soft raised surface that presses inward.
 * Shadow blur is approximated with elevation plus a light/shade border, which
 * stays smooth on mid-range panels where real inset blur would stutter.
 */
@Composable
fun TactileButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    cornerRadius: Dp = 999.dp,
    enabled: Boolean = true,
    elevation: Dp = 6.dp,
    onLongClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val palette = tactilePalette()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.95f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "tactileScale",
    )
    val interactionModifier = if (onLongClick != null) {
        Modifier.combinedClickable(
            interactionSource = interaction,
            indication = null,
            enabled = enabled,
            role = Role.Button,
            onClick = onClick,
            onLongClick = onLongClick,
        )
    } else {
        Modifier.clickable(
            interactionSource = interaction,
            indication = null,
            enabled = enabled,
            role = Role.Button,
            onClick = onClick,
        )
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.42f
            }
            .then(
                if (pressed && enabled) {
                    Modifier.pressedSurface(shape, palette, cornerRadius)
                } else {
                    Modifier.raisedSurface(shape, palette, elevation)
                },
            )
            .then(interactionModifier),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
fun TactileCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = tactilePalette()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .raisedSurface(shape, palette, 6.dp)
            .padding(contentPadding),
        content = content,
    )
}

@Composable
fun TactileSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val track = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    val thumbColor = MaterialTheme.colorScheme.surface
    val offset by androidx.compose.animation.core.animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = tween(durationMillis = 180),
        label = "switchThumb",
    )
    Box(
        modifier = modifier
            .size(width = 48.dp, height = 28.dp)
            .clip(CircleShape)
            .background(track, CircleShape)
            .toggleable(
                value = checked,
                interactionSource = interaction,
                indication = null,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            ),
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(offset.roundToPx(), 2.dp.roundToPx()) }
                .size(24.dp)
                .shadow(2.dp, CircleShape)
                .background(thumbColor, CircleShape),
        )
    }
}

@Composable
fun <T> TactileSegmented(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f), CircleShape)
            .padding(3.dp),
    ) {
        options.forEach { option ->
            val active = option == selected
            val interaction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .then(if (active) Modifier.shadow(2.dp, CircleShape) else Modifier)
                    .background(
                        if (active) MaterialTheme.colorScheme.surface else Color.Transparent,
                        CircleShape,
                    )
                    .selectable(
                        selected = active,
                        interactionSource = interaction,
                        indication = null,
                        role = Role.Tab,
                        onClick = { onSelect(option) },
                    )
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label(option),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (active) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}
