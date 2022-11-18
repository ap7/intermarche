package com.intermarche.moninter.ui.designsystem.atoms

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.ui.designsystem.foundations.ELEVATION_XS
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme

@Composable
fun ItmCard(
    modifier: Modifier,
    witElevation: Boolean,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (witElevation) ELEVATION_XS else 0.dp
        ),
        content = content
    )
}

@Preview
@Composable
fun previewCardElevated() {
    MonInterTheme {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            ItmCard(Modifier.size(300.dp), witElevation = true) {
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
            ItmCard(Modifier.size(300.dp), witElevation = false) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Test Card No Elevated")
                }
            }
        }
    }
}
