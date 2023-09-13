package com.intermarche.moninter.ui.designsystem.atoms

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors

@Composable
fun StepsProgressBar(modifier: Modifier = Modifier, numberOfSteps: Int, currentStep: Int) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        for (step in 1..numberOfSteps) {
            Step(
                modifier = Modifier.weight(1F),
                isColored = step <= currentStep,
                stepType = when (step) {
                    1 -> StepType.START
                    in 2 until numberOfSteps -> StepType.MIDDLE
                    else -> StepType.END
                },
            )
        }
    }
}

enum class StepType {
    START, MIDDLE, END
}

@Composable
fun Step(modifier: Modifier = Modifier, isColored: Boolean, stepType: StepType) {
    val color = if (isColored) ItmColors.positiveColor else ItmColors.blueGrey
    val shape = when (stepType) {
        StepType.START -> semiLeftButtonShape
        StepType.MIDDLE -> RectangleShape
        StepType.END -> semiRightButtonShape
    }
    Box(
        modifier = modifier
            .size(width = 80.dp, height = 16.dp)
            .background(color = color, shape = shape),
    )
}

@Preview
@Composable
fun StepsProgressBarPreview() {
    StepsProgressBar(
        modifier = Modifier.fillMaxWidth(),
        numberOfSteps = 5,
        currentStep = 4,
    )
}
