package com.intermarche.moninter.ui.designsystem.atoms

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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

@Composable
fun ItmCard(
    modifier: Modifier,
    withElevation: Boolean,
    containerColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (withElevation) ELEVATION_XS else 0.dp
        ),
        content = content,
        colors = containerColor?.let {
            CardDefaults.cardColors(containerColor = it)
        } ?: CardDefaults.cardColors()
    )
}

@Composable
fun ItmOutlineCard(
    modifier: Modifier,
    containerColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    OutlinedCard(
        modifier = modifier,
        colors = containerColor?.let {
            CardDefaults.cardColors(containerColor = containerColor)
        } ?: CardDefaults.cardColors(),
        content = content,
        border = BorderStroke(1.dp, color = MaterialTheme.colorScheme.outline)
    )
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
