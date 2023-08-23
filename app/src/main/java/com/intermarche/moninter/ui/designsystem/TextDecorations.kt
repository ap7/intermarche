package com.intermarche.moninter.ui.designsystem

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors

fun Modifier.warningUnderline(): Modifier = drawWithCache {
    onDrawWithContent {
        drawContent()

        val path = Path()
        path.moveTo(0f, size.height)
        path.lineTo(size.width, size.height)
        drawPath(
            path = path,
            color = ItmColors.warningColor,
            style = Stroke(
                width = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 3.dp.toPx())),
            ),
        )
    }
}
