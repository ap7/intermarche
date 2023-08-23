package com.intermarche.moninter.ui.utils

import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size

fun Modifier.highLightPromotionBackground(color: androidx.compose.ui.graphics.Color): Modifier {
    return composed {
        this.then(
            drawBehind {
                drawRect(
                    color = color,
                    topLeft = Offset(0F, size.height / 2),
                    size = Size(size.width, size.height / 2),
                )
            },
        )
    }
}
