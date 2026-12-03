package com.gyan.rout.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyan.rout.ui.theme.Abyss
import com.gyan.rout.ui.theme.AuroraBlobs
import com.gyan.rout.ui.theme.GlassBorder
import com.gyan.rout.ui.theme.GlassBorderBright
import com.gyan.rout.ui.theme.GlassFill
import com.gyan.rout.ui.theme.TextMuted

/**
 * Liquid-glass building blocks.
 *
 * The look: a near-black background, slowly drifting aurora blobs
 * (violet / cyan / pink), and frosted translucent panels on top —
 * thin bright edge, soft fill, big corner radii. `Modifier.blur` is a
 * no-op below API 31, where the translucent fill still reads as glass.
 */

/** Full-screen aurora background. Draws the content on top of it. */
@Composable
fun AuroraBackground(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Abyss)
    ) {
        // Drifting aurora blobs.
        val transition = rememberInfiniteTransition(label = "aurora")
        val drift by transition.animateFloat(
            initialValue = -14f,
            targetValue = 14f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "auroraDrift"
        )
        Box(
            modifier = Modifier
                .offset(x = 190.dp, y = (60f + drift).dp)
                .size(340.dp)
                .blur(70.dp)
                .background(AuroraBlobs[0].first.copy(alpha = AuroraBlobs[0].second), CircleShape)
        )
        Box(
            modifier = Modifier
                .offset(x = (-70).dp, y = (320f - drift).dp)
                .size(300.dp)
                .blur(70.dp)
                .background(AuroraBlobs[1].first.copy(alpha = AuroraBlobs[1].second), CircleShape)
        )
        Box(
            modifier = Modifier
                .offset(x = 120.dp, y = (640f + drift).dp)
                .size(320.dp)
                .blur(80.dp)
                .background(AuroraBlobs[2].first.copy(alpha = AuroraBlobs[2].second), CircleShape)
        )
        Box(
            modifier = Modifier
                .offset(x = (-40).dp, y = (60f + drift).dp)
                .size(260.dp)
                .blur(80.dp)
                .background(AuroraBlobs[3].first.copy(alpha = AuroraBlobs[3].second), CircleShape)
        )
        // Subtle top sheen, like light falling on glass.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.06f),
                            Color.Transparent,
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.25f)
                        )
                    )
                )
        )
        content()
    }
}

/** Frosted glass panel. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    brightEdge: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val clickable = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Box(
        modifier = modifier
            .clip(shape)
            .background(GlassFill, shape)
            .border(
                width = 1.dp,
                color = if (brightEdge) GlassBorderBright else GlassBorder,
                shape = shape
            )
            .then(clickable),
        content = content
    )
}

/** Glass pill — the model selector at the top of the chat screen. */
@Composable
fun GlassPill(
    text: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null
) {
    val clickable = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(GlassFill, CircleShape)
            .border(1.dp, GlassBorderBright, CircleShape)
            .then(clickable)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        leading?.invoke()
        if (leading != null) Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/** Small glass chip (e.g. "Active", "Default", model taglines). */
@Composable
fun GlassChip(
    text: String,
    modifier: Modifier = Modifier,
    accent: Color? = null
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background((accent ?: Color.White).copy(alpha = 0.14f), CircleShape)
            .border(1.dp, (accent ?: Color.White).copy(alpha = 0.35f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = accent ?: Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

/** Three bouncing dots — the "Rout is thinking" indicator. */
@Composable
fun TypingDots(
    modifier: Modifier = Modifier,
    dotSize: Dp = 8.dp,
    color: Color = Color.White
) {
    val transition = rememberInfiniteTransition(label = "typing")
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { index ->
            val alpha by transition.animateFloat(
                initialValue = 0.25f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 500, delayMillis = index * 170),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot$index"
            )
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .alpha(alpha)
                    .background(color, CircleShape)
            )
        }
    }
}

/** Muted caption text used for timestamps and hints. */
@Composable
fun CaptionText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = TextMuted,
        fontSize = 12.sp,
        modifier = modifier
    )
}
