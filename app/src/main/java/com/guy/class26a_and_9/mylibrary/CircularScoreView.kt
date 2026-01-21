package com.guy.class26a_and_9.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class CircleMode {
    QUARTER,
    HALF,
    FULL
}

@Composable
fun CircularScoreView(
    score: Int,
    maxScore: Int = 100,
    modifier: Modifier = Modifier,
    circleMode: CircleMode = CircleMode.HALF,
    title: String? = null,
    subtitle: String? = null,
    activeColor: Color = Color(0xFF7C6EE6),
    inactiveColor: Color = Color(0xFFE8E6F0),
    textColor: Color = Color.Black,
    segmentCount: Int = 24,
    segmentRatio: Float = 0.6f,  // 0.0-1.0, ratio of segment vs gap
    strokeWidth: Dp = 16.dp,
    size: Dp = 200.dp
) {
    val progress = (score.toFloat() / maxScore).coerceIn(0f, 1f)

    // Calculate dimensions based on circle mode
    val canvasHeight = when (circleMode) {
        CircleMode.QUARTER -> size / 2 + strokeWidth
        CircleMode.HALF -> size / 2 + strokeWidth
        CircleMode.FULL -> size
    }

    val boxHeight = when (circleMode) {
        CircleMode.QUARTER -> size / 2 + 60.dp
        CircleMode.HALF -> size / 2 + 60.dp
        CircleMode.FULL -> size
    }

    Box(
        modifier = modifier.size(size, boxHeight),
        contentAlignment = when (circleMode) {
            CircleMode.QUARTER -> Alignment.BottomStart
            CircleMode.HALF -> Alignment.BottomCenter
            CircleMode.FULL -> Alignment.Center
        }
    ) {
        Canvas(
            modifier = Modifier
                .size(size, canvasHeight)
                .align(
                    when (circleMode) {
                        CircleMode.QUARTER -> Alignment.TopStart
                        CircleMode.HALF -> Alignment.TopCenter
                        CircleMode.FULL -> Alignment.Center
                    }
                )
        ) {
            val strokeWidthPx = strokeWidth.toPx()
            val diameter = size.toPx() - strokeWidthPx
            val topLeft = Offset(strokeWidthPx / 2, strokeWidthPx / 2)

            val (totalSweep, startAngle) = when (circleMode) {
                CircleMode.QUARTER -> 90f to 180f
                CircleMode.HALF -> 180f to 180f
                CircleMode.FULL -> 360f to -90f
            }

            // Adjust segment count based on mode
            val adjustedSegmentCount = when (circleMode) {
                CircleMode.QUARTER -> (segmentCount * 0.5f).toInt().coerceAtLeast(6)
                CircleMode.HALF -> segmentCount
                CircleMode.FULL -> (segmentCount * 2)
            }

            val filledSegments = (progress * adjustedSegmentCount).toInt()

            // Calculate angles
            val anglePerSlot = totalSweep / adjustedSegmentCount
            val segmentSweep = anglePerSlot * segmentRatio.coerceIn(0.1f, 0.95f)
            val gapAngle = anglePerSlot - segmentSweep

            for (i in 0 until adjustedSegmentCount) {
                val segmentStartAngle = startAngle + i * anglePerSlot + gapAngle / 2
                val color = if (i < filledSegments) activeColor else inactiveColor

                // Draw arc segment with rounded ends
                drawArc(
                    color = color,
                    startAngle = segmentStartAngle,
                    sweepAngle = segmentSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(diameter, diameter),
                    style = Stroke(
                        width = strokeWidthPx,
                        cap = StrokeCap.Round
                    )
                )
            }
        }

        // Text content positioning
        val textOffset = when (circleMode) {
            CircleMode.QUARTER -> Modifier
                .align(Alignment.BottomStart)
                .offset(x = size / 4, y = (-20).dp)
            CircleMode.HALF -> Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-20).dp)
            CircleMode.FULL -> Modifier.align(Alignment.Center)
        }

        Column(
            horizontalAlignment = when (circleMode) {
                CircleMode.QUARTER -> Alignment.Start
                else -> Alignment.CenterHorizontally
            },
            modifier = textOffset
        ) {
            title?.let {
                Text(
                    text = it,
                    color = textColor.copy(alpha = 0.7f),
                    fontSize = 14.sp,
                    textAlign = if (circleMode == CircleMode.QUARTER) TextAlign.Start else TextAlign.Center
                )
            }

            Text(
                text = score.toString(),
                color = textColor,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                textAlign = if (circleMode == CircleMode.QUARTER) TextAlign.Start else TextAlign.Center
            )

            subtitle?.let {
                Text(
                    text = it,
                    color = activeColor,
                    fontSize = 12.sp,
                    textAlign = if (circleMode == CircleMode.QUARTER) TextAlign.Start else TextAlign.Center
                )
            }
        }
    }
}

// Smooth arc version (no segments)
@Composable
fun CircularScoreViewSmooth(
    score: Int,
    maxScore: Int = 100,
    modifier: Modifier = Modifier,
    circleMode: CircleMode = CircleMode.HALF,
    title: String? = null,
    subtitle: String? = null,
    activeColor: Color = Color(0xFF7C6EE6),
    inactiveColor: Color = Color(0xFFE8E6F0),
    textColor: Color = Color.Black,
    strokeWidth: Dp = 16.dp,
    size: Dp = 200.dp
) {
    val progress = (score.toFloat() / maxScore).coerceIn(0f, 1f)

    val canvasHeight = when (circleMode) {
        CircleMode.QUARTER -> size / 2 + strokeWidth
        CircleMode.HALF -> size / 2 + strokeWidth
        CircleMode.FULL -> size
    }

    val boxHeight = when (circleMode) {
        CircleMode.QUARTER -> size / 2 + 60.dp
        CircleMode.HALF -> size / 2 + 60.dp
        CircleMode.FULL -> size
    }

    Box(
        modifier = modifier.size(size, boxHeight),
        contentAlignment = when (circleMode) {
            CircleMode.QUARTER -> Alignment.BottomStart
            CircleMode.HALF -> Alignment.BottomCenter
            CircleMode.FULL -> Alignment.Center
        }
    ) {
        Canvas(
            modifier = Modifier
                .size(size, canvasHeight)
                .align(
                    when (circleMode) {
                        CircleMode.QUARTER -> Alignment.TopStart
                        CircleMode.HALF -> Alignment.TopCenter
                        CircleMode.FULL -> Alignment.Center
                    }
                )
        ) {
            val strokeWidthPx = strokeWidth.toPx()
            val diameter = size.toPx() - strokeWidthPx
            val topLeft = Offset(strokeWidthPx / 2, strokeWidthPx / 2)

            val (totalSweep, startAngle) = when (circleMode) {
                CircleMode.QUARTER -> 90f to 180f
                CircleMode.HALF -> 180f to 180f
                CircleMode.FULL -> 360f to -90f
            }

            // Background arc
            drawArc(
                color = inactiveColor,
                startAngle = startAngle,
                sweepAngle = totalSweep,
                useCenter = false,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
            )

            // Progress arc
            if (progress > 0f) {
                drawArc(
                    color = activeColor,
                    startAngle = startAngle,
                    sweepAngle = totalSweep * progress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(diameter, diameter),
                    style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                )
            }
        }

        // Text content positioning
        val textOffset = when (circleMode) {
            CircleMode.QUARTER -> Modifier
                .align(Alignment.BottomStart)
                .offset(x = size / 4, y = (-20).dp)
            CircleMode.HALF -> Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-20).dp)
            CircleMode.FULL -> Modifier.align(Alignment.Center)
        }

        Column(
            horizontalAlignment = when (circleMode) {
                CircleMode.QUARTER -> Alignment.Start
                else -> Alignment.CenterHorizontally
            },
            modifier = textOffset
        ) {
            title?.let {
                Text(
                    text = it,
                    color = textColor.copy(alpha = 0.7f),
                    fontSize = 14.sp,
                    textAlign = if (circleMode == CircleMode.QUARTER) TextAlign.Start else TextAlign.Center
                )
            }

            Text(
                text = score.toString(),
                color = textColor,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                textAlign = if (circleMode == CircleMode.QUARTER) TextAlign.Start else TextAlign.Center
            )

            subtitle?.let {
                Text(
                    text = it,
                    color = activeColor,
                    fontSize = 12.sp,
                    textAlign = if (circleMode == CircleMode.QUARTER) TextAlign.Start else TextAlign.Center
                )
            }
        }
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
fun QuarterCirclePreview() {
    CircularScoreView(
        score = 70,
        circleMode = CircleMode.QUARTER,
        title = "Speed Score",
        subtitle = "Safe driving"
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
fun HalfCirclePreview() {
    CircularScoreView(
        score = 82,
        circleMode = CircleMode.HALF,
        title = "Driving Score",
        subtitle = "+12% better than last week"
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
fun FullCirclePreview() {
    CircularScoreView(
        score = 75,
        circleMode = CircleMode.FULL,
        title = "Overall Score",
        subtitle = "Good progress!"
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
fun HalfCircleWideSegmentsPreview() {
    CircularScoreView(
        score = 65,
        circleMode = CircleMode.HALF,
        title = "Wide Segments",
        segmentRatio = 0.75f
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
fun HalfCircleNarrowSegmentsPreview() {
    CircularScoreView(
        score = 50,
        circleMode = CircleMode.HALF,
        title = "Narrow Segments",
        segmentRatio = 0.4f
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
fun QuarterCircleSmoothPreview() {
    CircularScoreViewSmooth(
        score = 60,
        circleMode = CircleMode.QUARTER,
        title = "Fuel Score"
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
fun HalfCircleSmoothPreview() {
    CircularScoreViewSmooth(
        score = 82,
        circleMode = CircleMode.HALF,
        title = "Driving Score",
        subtitle = "+12% better than last week"
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
fun FullCircleSmoothPreview() {
    CircularScoreViewSmooth(
        score = 65,
        circleMode = CircleMode.FULL,
        title = "Health Score"
    )
}