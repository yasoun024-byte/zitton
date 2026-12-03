package com.example.ui.theme

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val LocalIsDarkTheme = compositionLocalOf { false }

@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val transition = rememberInfiniteTransition(label = "liquidAmbient")
    val driftState = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ambientDrift"
    )

    val baseBg by animateColorAsState(
        targetValue = if (isDark) Color(0xFF0A0F06) else Color(0xFFF3F6EC),
        animationSpec = tween(420),
        label = "glassBaseBg"
    )
    val oliveOrb by animateColorAsState(
        targetValue = if (isDark) Color(0xFF4F7218).copy(alpha = 0.44f) else Color(0xFF9EBC56).copy(alpha = 0.34f),
        animationSpec = tween(420),
        label = "glassOliveOrb"
    )
    val goldOrb by animateColorAsState(
        targetValue = if (isDark) Color(0xFFC29522).copy(alpha = 0.28f) else Color(0xFFE7C766).copy(alpha = 0.36f),
        animationSpec = tween(420),
        label = "glassGoldOrb"
    )
    val mistOrb by animateColorAsState(
        targetValue = if (isDark) Color(0xFF2B4620).copy(alpha = 0.36f) else Color(0xFFD0E3B2).copy(alpha = 0.45f),
        animationSpec = tween(420),
        label = "glassMistOrb"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBg)
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val r1 = (w * 0.78f).coerceAtLeast(1f)
                    val r2 = (w * 0.72f).coerceAtLeast(1f)
                    val r3 = (w * 0.82f).coerceAtLeast(1f)
                    val oliveBrush = Brush.radialGradient(
                        colors = listOf(oliveOrb, Color.Transparent),
                        center = Offset.Zero,
                        radius = r1
                    )
                    val goldBrush = Brush.radialGradient(
                        colors = listOf(goldOrb, Color.Transparent),
                        center = Offset.Zero,
                        radius = r2
                    )
                    val mistBrush = Brush.radialGradient(
                        colors = listOf(mistOrb, Color.Transparent),
                        center = Offset.Zero,
                        radius = r3
                    )
                    onDrawBehind {
                        val d = driftState.value
                        withTransform({ translate(w * (0.18f + 0.12f * d), h * (0.14f + 0.05f * d)) }) {
                            drawCircle(brush = oliveBrush, radius = r1, center = Offset.Zero)
                        }
                        withTransform({ translate(w * (0.85f - 0.10f * d), h * (0.36f + 0.08f * d)) }) {
                            drawCircle(brush = goldBrush, radius = r2, center = Offset.Zero)
                        }
                        withTransform({ translate(w * (0.32f + 0.14f * d), h * (0.82f - 0.06f * d)) }) {
                            drawCircle(brush = mistBrush, radius = r3, center = Offset.Zero)
                        }
                    }
                }
        )
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
            content()
        }
    }
}

@Composable
fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(22.dp),
    elevated: Boolean = false,
    accentTint: Color? = null
): Modifier {
    val isDark = LocalIsDarkTheme.current

    val fillBrush = remember(isDark, elevated, accentTint) {
        val top = if (isDark) {
            (accentTint ?: Color(0xFF28341D)).copy(alpha = if (elevated) 0.74f else 0.58f)
        } else {
            (accentTint ?: Color.White).copy(alpha = if (elevated) 0.84f else 0.70f)
        }
        val bottom = if (isDark) {
            Color(0xFF131A0D).copy(alpha = if (elevated) 0.80f else 0.64f)
        } else {
            Color(0xFFF6F8EE).copy(alpha = if (elevated) 0.72f else 0.54f)
        }
        Brush.verticalGradient(listOf(top, bottom))
    }

    val borderBrush = remember(isDark) {
        if (isDark) {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.30f),
                    Color(0xFFB5CE6A).copy(alpha = 0.20f),
                    Color.White.copy(alpha = 0.06f)
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.94f),
                    Color(0xFF92AB55).copy(alpha = 0.28f),
                    Color.White.copy(alpha = 0.48f)
                )
            )
        }
    }

    val withShadow = if (elevated) {
        val shadowColor = if (isDark) Color.Black.copy(alpha = 0.50f) else Color(0xFF4A5D23).copy(alpha = 0.14f)
        this.shadow(
            elevation = 10.dp,
            shape = shape,
            ambientColor = shadowColor,
            spotColor = shadowColor
        )
    } else {
        this
    }

    return withShadow
        .clip(shape)
        .background(brush = fillBrush, shape = shape)
        .border(width = 1.dp, brush = borderBrush, shape = shape)
}

@Composable
fun Modifier.liquidBouncyClick(
    enabled: Boolean = true,
    pressedScale: Float = 0.965f,
    onClick: () -> Unit
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "liquidBouncyScale"
    )
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            enabled = enabled,
            onClick = onClick
        )
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    elevated: Boolean = false,
    accentTint: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val baseMod = modifier
        .let { if (onClick != null) it.liquidBouncyClick(onClick = onClick) else it }
        .liquidGlass(shape = shape, elevated = elevated, accentTint = accentTint)

    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
        Column(modifier = baseMod, content = content)
    }
}

@Composable
fun liquidGlassTextFieldColors(): TextFieldColors {
    val isDark = LocalIsDarkTheme.current
    return OutlinedTextFieldDefaults.colors(
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = if (isDark) 0.42f else 0.50f),
        unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = if (isDark) 0.28f else 0.34f),
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = if (isDark) 0.72f else 0.55f),
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
        unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedTrailingIconColor = MaterialTheme.colorScheme.primary,
        unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        cursorColor = MaterialTheme.colorScheme.primary
    )
}

@Composable
fun liquidGlassBorderlessFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent,
    focusedBorderColor = Color.Transparent,
    unfocusedBorderColor = Color.Transparent,
    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
    focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
    unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
    cursorColor = MaterialTheme.colorScheme.primary
)

@Composable
fun liquidGlassFilterChipColors(): SelectableChipColors {
    val isDark = LocalIsDarkTheme.current
    return FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primary,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = if (isDark) 0.58f else 0.72f),
        labelColor = MaterialTheme.colorScheme.onSurface,
        iconColor = MaterialTheme.colorScheme.primary
    )
}

@Composable
fun liquidGlassFilterChipBorder(selected: Boolean) = FilterChipDefaults.filterChipBorder(
    enabled = true,
    selected = selected,
    borderColor = MaterialTheme.colorScheme.outline.copy(alpha = if (LocalIsDarkTheme.current) 0.52f else 0.35f),
    selectedBorderColor = Color.Transparent
)

@Composable
fun LiquidGlassIconOrb(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 20.dp,
    shape: Shape = CircleShape,
    tint: Color = MaterialTheme.colorScheme.primary,
    accentTint: Color? = MaterialTheme.colorScheme.primary,
    elevated: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val isDark = LocalIsDarkTheme.current
    val orbBrush = remember(isDark, accentTint) {
        Brush.linearGradient(
            colors = if (isDark) {
                listOf(
                    (accentTint ?: Color(0xFF4F7218)).copy(alpha = 0.34f),
                    Color(0xFF1A2411).copy(alpha = 0.72f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.92f),
                    (accentTint ?: Color(0xFF9EBC56)).copy(alpha = 0.24f)
                )
            }
        )
    }
    val rimBrush = remember(isDark) {
        Brush.linearGradient(
            colors = if (isDark) {
                listOf(Color.White.copy(alpha = 0.38f), Color.White.copy(alpha = 0.08f))
            } else {
                listOf(Color.White.copy(alpha = 0.96f), Color(0xFF8CA64E).copy(alpha = 0.30f))
            }
        )
    }

    val boxModifier = modifier
        .let { if (onClick != null) it.minimumInteractiveComponentSize() else it }
        .size(size)
        .shadow(elevation = if (elevated) 10.dp else 4.dp, shape = shape)
        .clip(shape)
        .background(orbBrush, shape)
        .border(1.dp, rimBrush, shape)
        .let { if (onClick != null) it.liquidBouncyClick(pressedScale = 0.90f, onClick = onClick) else it }

    Box(
        modifier = boxModifier,
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun LiquidGlassThemeToggleButton(
    isDarkMode: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val orbBrush = Brush.linearGradient(
        colors = if (isDark) {
            listOf(Color(0xFF3E521C).copy(alpha = 0.58f), Color(0xFF161E0E).copy(alpha = 0.78f))
        } else {
            listOf(Color.White.copy(alpha = 0.92f), Color(0xFFE7C766).copy(alpha = 0.28f))
        }
    )
    val rimBrush = Brush.linearGradient(
        colors = if (isDark) {
            listOf(Color.White.copy(alpha = 0.36f), Color.White.copy(alpha = 0.08f))
        } else {
            listOf(Color.White, Color(0xFF8CA64E).copy(alpha = 0.28f))
        }
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(46.dp)
            .shadow(8.dp, CircleShape)
            .clip(CircleShape)
            .background(orbBrush, CircleShape)
            .border(1.dp, rimBrush, CircleShape)
            .liquidBouncyClick(pressedScale = 0.88f, onClick = onToggle),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = isDarkMode,
            transitionSpec = {
                (fadeIn(tween(240)) + scaleIn(
                    initialScale = 0.55f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                )) togetherWith (fadeOut(tween(180)) + scaleOut(targetScale = 0.55f))
            },
            label = "themeIconMorph"
        ) { dark ->
            Icon(
                imageVector = if (dark) Icons.Default.LightMode else Icons.Default.DarkMode,
                contentDescription = if (dark) "تفعيل الوضع النهاري" else "تفعيل الوضع الليلي",
                tint = if (dark) Color(0xFFE6C465) else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
fun LiquidGlassHighlightStrip(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(50.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val pillBrush = Brush.horizontalGradient(
        colors = if (isDark) {
            listOf(
                MaterialTheme.colorScheme.primary.copy(alpha = 0.26f),
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.78f),
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
            )
        }
    )
    val rimColor = if (isDark) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.90f)

    Box(
        modifier = modifier
            .clip(shape)
            .background(pillBrush, shape)
            .border(1.dp, rimColor, shape),
        content = content
    )
}
