package com.example.recorder.composables

import androidx.compose.foundation.Canvas
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asComposePath
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.toPath
import kotlin.math.min

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AudioVisualizer(
    modifier: Modifier = Modifier,
    amplitude: Float = 0f,
    rotation: Float = 0f
) {
    val colors = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.inversePrimary,
        MaterialTheme.colorScheme.tertiary
    )
    val rotations = listOf(rotation, rotation * 1.25f, rotation * 1.5f)

    val morph = Morph(start = MaterialShapes.Circle, end = MaterialShapes.SoftBoom)
    val paths = listOf(
        morph.toPath(amplitude).asComposePath(),
        morph.toPath(amplitude).asComposePath(),
        morph.toPath(amplitude).asComposePath()
    )

    Canvas(
        modifier = modifier
    ) {
        val easeInMultiplier = amplitude * amplitude
        val easeOutMultiplier = 1 - (1 - amplitude) * (1 - amplitude)

        var baseSize = size.times(0.55f)
        val innerSize = Size(
            baseSize.width + (size.width - baseSize.width) * easeInMultiplier,
            baseSize.height + (size.height - baseSize.height) * easeInMultiplier
        )
        baseSize = size.times(0.45f)
        val middleSize = Size(
            baseSize.width + (size.width - baseSize.width) * easeOutMultiplier,
            baseSize.height + (size.height - baseSize.height) * easeOutMultiplier
        )
        baseSize = size.times(0.25f)
        val outerSize = Size(
            baseSize.width + (size.width - baseSize.width) * easeOutMultiplier,
            baseSize.height + (size.height - baseSize.height) * easeOutMultiplier
        )

        drawPath(transformPath(paths[2], outerSize, rotations[2], size), colors[2])
        drawPath(transformPath(paths[1], middleSize, rotations[1], size), colors[1])
        drawPath(transformPath(paths[0], innerSize, rotations[0], size), colors[0])
    }
}

/**
 * Transforms [path] to match [pathSize] while maintaining its aspect ratio and being centered
 * within its parent container, whose size is [containerSize].
 *
 * @param path: the path being transformed
 * @param pathSize: desired size of the transformed path
 * @param rotation: how many degrees to rotate the path
 * @param containerSize: size of the path's parent container
 * @return the transformed path
 */
fun transformPath(
    path: Path,
    pathSize: Size,
    rotation: Float,
    containerSize: Size
): Path {
    val bounds = path.getBounds()
    val scale = min(pathSize.width / bounds.width, pathSize.height / bounds.height)
    val matrix = Matrix()
    matrix.resetToPivotedTransform(
        pivotX = bounds.center.x,
        pivotY = bounds.center.y,
        rotationZ = rotation
    )
    matrix *= Matrix().apply {
        scale(scale, scale)
    }
    matrix *= Matrix().apply {
        translate(
            (containerSize.width - pathSize.width) / 2,
            (containerSize.height - pathSize.height) / 2
        )
    }
    path.transform(matrix)
    return path
}
