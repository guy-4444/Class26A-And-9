package com.guy.class26a_and_9

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.guy.class26a_and_9.ui.components.CircleMode
import com.guy.class26a_and_9.ui.components.CircularScoreView
import com.guy.class26a_and_9.ui.components.CircularScoreViewSmooth
import com.guy.class26a_and_9.ui.theme.Class26AAnd9Theme

class ProgressActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Class26AAnd9Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ProgressDemoScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun ProgressDemoScreen(modifier: Modifier = Modifier) {
    var score by remember { mutableIntStateOf(82) }
    var circleMode by remember { mutableStateOf(CircleMode.HALF) }
    var isSegmented by remember { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Progress View
        if (isSegmented) {
            CircularScoreView(
                score = score,
                circleMode = circleMode,
                title = "Driving Score",
                subtitle = "+12% better than last week",
                activeColor = Color(0xFF7C6EE6),
                size = 220.dp
            )
        } else {
            CircularScoreViewSmooth(
                score = score,
                circleMode = circleMode,
                title = "Driving Score",
                subtitle = "+12% better than last week",
                activeColor = Color(0xFF7C6EE6),
                size = 220.dp
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Score Slider
        Text("Score: $score")
        Slider(
            value = score.toFloat(),
            onValueChange = { score = it.toInt() },
            valueRange = 0f..100f,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        // Circle Mode Toggle
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = circleMode == CircleMode.QUARTER,
                onClick = { circleMode = CircleMode.QUARTER },
                label = { Text("Quarter") }
            )
            FilterChip(
                selected = circleMode == CircleMode.HALF,
                onClick = { circleMode = CircleMode.HALF },
                label = { Text("Half") }
            )
            FilterChip(
                selected = circleMode == CircleMode.FULL,
                onClick = { circleMode = CircleMode.FULL },
                label = { Text("Full") }
            )
        }

        // Style Toggle
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            FilterChip(
                selected = isSegmented,
                onClick = { isSegmented = true },
                label = { Text("Segmented") }
            )
            FilterChip(
                selected = !isSegmented,
                onClick = { isSegmented = false },
                label = { Text("Smooth") }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProgressDemoPreview() {
    Class26AAnd9Theme {
        ProgressDemoScreen()
    }
}