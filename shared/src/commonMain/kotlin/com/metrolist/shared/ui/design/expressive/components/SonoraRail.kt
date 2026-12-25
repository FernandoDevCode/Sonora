package com.metrolist.shared.ui.design.expressive.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// Adapted from N-Stop db8df335, MiniPlayerRail.kt. One metric for drawing and touch projection.
internal class SonoraRail(
    width: Float,
    height: Float,
    radius: Float,
) {
    private val corner = radius.coerceAtMost(width / 2f).coerceAtLeast(.1f)
    val inset = corner * (2.5f / 13f)
    val strokeWidth = inset
    val r = corner - inset
    val left = corner
    val cy = height - corner
    val bottom = cy + r
    private val innerRadius = corner - strokeWidth / 2f
    val right =
        (width - corner + sqrt((innerRadius * innerRadius - r * r).coerceAtLeast(0f)))
            .coerceAtLeast(left)
    val arc = (PI * r / 2).toFloat()
    val straight = right - left
    val length = arc + straight

    /** Partial paths use the same distance as point/fraction, without a second length metric. */
    fun writePath(
        path: Path,
        from: Float = 0f,
        until: Float = 1f,
    ) {
        path.reset()
        val start = from.coerceIn(0f, 1f) * length
        val end = until.coerceIn(from.coerceIn(0f, 1f), 1f) * length
        val first = point(from)
        path.moveTo(first.x, first.y)
        if (start < arc && end > start) {
            val sweep = (minOf(end, arc) - start) / r * 180f / PI.toFloat()
            path.arcTo(
                Rect(left - r, cy - r, left + r, cy + r),
                180f - start / r * 180f / PI.toFloat(),
                -sweep,
                false,
            )
        }
        if (end > arc) path.lineTo(left + end - arc, bottom)
    }

    fun point(fraction: Float): Offset {
        val distance = fraction.coerceIn(0f, 1f) * length
        if (distance >= arc) return Offset(left + distance - arc, bottom)
        val angle = PI.toFloat() - distance / r
        return Offset(left + r * cos(angle), cy + r * sin(angle))
    }

    /** Nearest bounded candidate on the arc or horizontal line. */
    fun fraction(point: Offset): Float {
        val angle =
            atan2((point.y - cy).coerceAtLeast(0f), point.x - left)
                .coerceIn((PI / 2).toFloat(), PI.toFloat())
        val arcFraction = ((PI.toFloat() - angle) * r / length).coerceIn(0f, arc / length)
        val lineFraction = (arc + point.x.coerceIn(left, right) - left) / length
        return if ((this.point(arcFraction) - point).getDistanceSquared() <=
            (this.point(lineFraction) - point).getDistanceSquared()
        ) {
            arcFraction
        } else {
            lineFraction
        }
    }

    fun distanceTo(point: Offset): Float = (this.point(fraction(point)) - point).getDistance()
}

@Composable
internal fun Modifier.sonoraRail(
    songId: String,
    progress: () -> Float,
    onSeek: ((Float) -> Unit)?,
    direction: LayoutDirection,
): Modifier {
    var preview by remember(songId) { mutableStateOf<Float?>(null) }
    val commit by rememberUpdatedState(onSeek)
    val accessible =
        if (onSeek == null) {
            this
        } else {
            semantics {
                val position = progress().takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0f
                progressBarRangeInfo = ProgressBarRangeInfo(position, 0f..1f)
                setProgress { target ->
                    if (!target.isFinite()) return@setProgress false
                    onSeek(target.coerceIn(0f, 1f))
                    true
                }
            }
        }
    return accessible
        .pointerInput(songId, onSeek != null, direction) {
            if (onSeek == null) return@pointerInput
            val corridor = 14.dp.toPx()

            fun project(point: Offset) = if (direction == LayoutDirection.Rtl) Offset(size.width - point.x, point.y) else point
            awaitEachGesture {
                val down = awaitFirstDown(pass = PointerEventPass.Initial)
                val rail = SonoraRail(size.width.toFloat(), size.height.toFloat(), 13.dp.toPx())
                val point = project(down.position)
                // Leave button presses, cover taps and body swipes with their existing handlers.
                if (point.y < size.height - corridor || rail.distanceTo(point) > corridor ||
                    (point.x > size.width - 112.dp.toPx() && point.y < size.height - 5.dp.toPx())
                ) {
                    return@awaitEachGesture
                }
                down.consume()
                preview = rail.fraction(point)
                try {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.singleOrNull() ?: break
                        if (change.id != down.id || change.isConsumed) break
                        change.consume()
                        val fraction = rail.fraction(project(change.position))
                        preview = fraction
                        if (!change.pressed) {
                            commit?.invoke(fraction)
                            break
                        }
                    }
                } finally {
                    preview = null
                }
            }
        }.drawWithCache {
            val rail = SonoraRail(size.width, size.height, 13.dp.toPx())
            val track = Path().also { rail.writePath(it) }
            val played = Path()
            val stroke = Stroke(rail.strokeWidth, cap = StrokeCap.Round)
            val dot = 3.dp.toPx()
            onDrawBehind {
                val fraction = preview ?: progress().takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0f
                withTransform({
                    if (direction == LayoutDirection.Rtl) scale(-1f, 1f, center)
                }) {
                    drawPath(track, Color.White.copy(alpha = 0.20f), style = stroke)
                    if (fraction > 0f) {
                        rail.writePath(played, until = fraction)
                        drawPath(played, Color.White, style = stroke)
                    }
                    val head = rail.point(fraction)
                    drawCircle(Color.White.copy(alpha = 0.16f), dot * 2f, head)
                    drawCircle(Color.White, dot, head)
                }
            }
        }
}
