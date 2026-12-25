package com.metrolist.shared.ui.navigation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp

// Glyph geometry and compatibility glow adapted from N-Stop db8df335, VisualChromeIcons.kt.
@Composable
internal fun SonoraTabGlyph(
    screen: Screen,
    selected: Boolean,
    ink: Color,
    background: Color,
    dark: Boolean,
) {
    val outline =
        remember(screen) {
            Path().apply {
                when (screen) {
                    Screen.Home -> {
                        moveTo(3.5f, 10f)
                        lineTo(12f, 3f)
                        lineTo(20.5f, 10f)
                        lineTo(20.5f, 21f)
                        lineTo(14.8f, 21f)
                        lineTo(14.8f, 14.2f)
                        lineTo(9.2f, 14.2f)
                        lineTo(9.2f, 21f)
                        lineTo(3.5f, 21f)
                        close()
                    }

                    is Screen.Browse -> {
                        addOval(Rect(3f, 3f, 21f, 21f))
                    }

                    Screen.Search -> {
                        addOval(Rect(3f, 2.5f, 18.5f, 18f))
                        moveTo(16.6f, 16.2f)
                        lineTo(22f, 21.5f)
                    }

                    Screen.Library -> {
                        moveTo(4f, 3.5f)
                        lineTo(4f, 20.5f)
                        moveTo(8.8f, 3.5f)
                        lineTo(8.8f, 20.5f)
                        moveTo(13.6f, 3.5f)
                        lineTo(13.6f, 20.5f)
                        moveTo(18f, 4.5f)
                        lineTo(22f, 20.5f)
                    }

                    Screen.Radio -> {
                        moveTo(5.5f, 4.5f)
                        cubicTo(.2f, 8.6f, .2f, 15.4f, 5.5f, 19.5f)
                        moveTo(8.7f, 7.5f)
                        cubicTo(5.7f, 10f, 5.7f, 14f, 8.7f, 16.5f)
                        moveTo(18.5f, 4.5f)
                        cubicTo(23.8f, 8.6f, 23.8f, 15.4f, 18.5f, 19.5f)
                        moveTo(15.3f, 7.5f)
                        cubicTo(18.3f, 10f, 18.3f, 14f, 15.3f, 16.5f)
                    }

                    else -> {
                        Unit
                    }
                }
            }
        }
    val needle =
        remember {
            Path().apply {
                moveTo(8f, 16f)
                lineTo(10f, 10f)
                lineTo(16f, 8f)
                lineTo(14f, 14f)
                close()
            }
        }
    val light by animateFloatAsState(if (selected && dark) 1f else 0f, tween(220), label = "tab-glow")
    Canvas(Modifier.size(22.dp)) {
        withTransform({ scale(size.width / 24f, size.height / 24f, Offset.Zero) }) {
            if (light > 0f) {
                val energy =
                    when (screen) {
                        Screen.Radio -> 0.65f
                        Screen.Library -> 0.8f
                        else -> 1f
                    }
                for ((width, opacity) in glowStrokes) {
                    drawPath(
                        outline,
                        Color(0xFFD4D8E0).copy(alpha = opacity * light * energy),
                        style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                }
            }
            if (selected && (screen == Screen.Home || screen is Screen.Browse)) {
                drawPath(outline, ink)
            } else {
                drawPath(outline, ink, style = Stroke(if (selected) 1.9f else 1.55f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            if (screen is Screen.Browse) {
                val color = if (selected) background else ink
                drawPath(needle, color, style = Stroke(1.2f, join = StrokeJoin.Round))
                drawCircle(color, 0.9f, Offset(12f, 12f))
            }
            if (screen == Screen.Radio) drawCircle(ink, if (selected) 2.1f else 1.6f, Offset(12f, 12f))
        }
    }
}

private val glowStrokes = listOf(15f to 0.02f, 12f to 0.04f, 9f to 0.07f, 7f to 0.12f, 5f to 0.2f, 3f to 0.3f)
