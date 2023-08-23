package com.intermarche.moninter.ui.designsystem.atoms

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.ui.designsystem.foundations.ELEVATION_XS
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItmCard(
    modifier: Modifier,
    withElevation: Boolean,
    containerColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val defaultElevation = if (withElevation) ELEVATION_XS else 0.dp

    val elevation = CardDefaults.cardElevation(
        defaultElevation = defaultElevation,
        pressedElevation = defaultElevation,
        focusedElevation = defaultElevation,
        hoveredElevation = defaultElevation,
    )
    val colors = containerColor?.let {
        CardDefaults.cardColors(containerColor = it)
    } ?: CardDefaults.cardColors()
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier,
            elevation = elevation,
            content = content,
            colors = colors,
        )
    } else {
        Card(
            modifier = modifier,
            elevation = elevation,
            content = content,
            colors = colors,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItmOutlineCard(
    modifier: Modifier,
    containerColor: Color? = null,
    onClick: (() -> Unit)? = null,
    outlineColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val cardColors =
        containerColor?.let {
            CardDefaults.cardColors(containerColor = containerColor)
        } ?: CardDefaults.cardColors()
    val border = BorderStroke(1.dp, color = outlineColor ?: MaterialTheme.colorScheme.outline)
    if (onClick == null) {
        OutlinedCard(
            modifier = modifier,
            colors = cardColors,
            content = content,
            border = border,
        )
    } else {
        OutlinedCard(
            modifier = modifier,
            colors = cardColors,
            content = content,
            border = border,
            onClick = onClick,
        )
    }
}

@Preview
@Composable
fun previewCardElevated() {
    MonInterTheme {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            ItmCard(Modifier.size(300.dp), withElevation = true) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Test Card Elevated ")
                }
            }
        }
    }
}

@Preview
@Composable
fun previewCardNoElevated() {
    MonInterTheme {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            ItmCard(Modifier.size(300.dp), withElevation = false) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Test Card No Elevated")
                }
            }
        }
    }
}

@Preview
@Composable
fun previewCardOutline() {
    MonInterTheme {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            ItmOutlineCard(Modifier.size(300.dp)) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Test Card No Elevated")
                }
            }
        }
    }
}
