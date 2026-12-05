package com.kidslearn.ui.tracing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.kidslearn.ui.theme.CorrectGreen
import com.kidslearn.ui.theme.DotGrey
import com.kidslearn.ui.theme.TraceInk

/**
 * Finger-tracing canvas. Success when ≥ [coverageGoal] of guide dots are covered
 * and most of the child's strokes stay on the letter (so scribbling everywhere doesn't count).
 */
@Composable
fun TracingBoard(
    letter: Char,
    resetKey: Int,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
    coverageGoal: Float = 0.7f,
    precisionGoal: Float = 0.55f
) {
    val density = LocalDensity.current
    val stepPx = with(density) { 14.dp.toPx() }
    val hitRadius = with(density) { 26.dp.toPx() }
    val hitRadiusSq = hitRadius * hitRadius
    val currentOnComplete by rememberUpdatedState(onComplete)

    var boardSize by remember { mutableStateOf(IntSize.Zero) }
    val targets = remember(letter, boardSize) { sampleLetterPoints(letter, boardSize, stepPx) }

    val covered = remember(targets, resetKey) { BooleanArray(targets.size) }
    var coveredCount by remember(targets, resetKey) { mutableIntStateOf(0) }
    val strokes = remember(targets, resetKey) { mutableStateListOf<List<Offset>>() }
    val current = remember(targets, resetKey) { mutableStateListOf<Offset>() }
    var onTrackPoints by remember(targets, resetKey) { mutableIntStateOf(0) }
    var totalPoints by remember(targets, resetKey) { mutableIntStateOf(0) }
    var done by remember(targets, resetKey) { mutableStateOf(false) }

    fun register(p: Offset) {
        current += p
        totalPoints++
        var near = false
        for (i in targets.indices) {
            val d = targets[i] - p
            if (d.x * d.x + d.y * d.y <= hitRadiusSq) {
                near = true
                if (!covered[i]) {
                    covered[i] = true
                    coveredCount++
                }
            }
        }
        if (near) onTrackPoints++
        if (!done && targets.isNotEmpty()) {
            val coverage = coveredCount / targets.size.toFloat()
            val precision = onTrackPoints / totalPoints.toFloat()
            if (coverage >= coverageGoal && precision >= precisionGoal) {
                done = true
                currentOnComplete()
            }
        }
    }

    Canvas(
        modifier = modifier
            .onSizeChanged { boardSize = it }
            .pointerInput(targets, resetKey) {
                detectDragGestures(
                    onDragStart = { start ->
                        current.clear()
                        register(start)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        register(change.position)
                    },
                    onDragEnd = {
                        strokes += current.toList()
                        current.clear()
                    },
                    onDragCancel = {
                        strokes += current.toList()
                        current.clear()
                    }
                )
            }
    ) {
        // Reading coveredCount subscribes the draw phase to coverage changes.
        if (coveredCount < 0) return@Canvas
        val dotRadius = 5.dp.toPx()
        targets.forEachIndexed { i, t ->
            drawCircle(
                color = if (covered.getOrElse(i) { false }) CorrectGreen else DotGrey,
                radius = if (covered.getOrElse(i) { false }) dotRadius * 1.3f else dotRadius,
                center = t
            )
        }
        val strokeStyle = Stroke(width = 20.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        (strokes + listOf(current.toList())).forEach { points ->
            if (points.isEmpty()) return@forEach
            val path = Path().apply {
                moveTo(points.first().x, points.first().y)
                points.drop(1).forEach { lineTo(it.x, it.y) }
                if (points.size == 1) lineTo(points.first().x + 0.1f, points.first().y)
            }
            drawPath(path, TraceInk.copy(alpha = 0.75f), style = strokeStyle)
        }
    }
}
