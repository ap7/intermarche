package com.intermarche.moninter.ui.designsystem.foundations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

val ELEVATION_XS = 2.dp
val ELEVATION_SM = 6.dp
val ELEVATION_MD = 8.dp
val ELEVATION_LG = 12.dp

@Preview
@Composable
fun PreviewElevation() {
    Column(
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(
            rememberScrollState(),
        ),
    ) {
        MonInterTheme {
            Card(
                modifier = Modifier.size(100.dp),
                elevation = CardDefaults.cardElevation(
                    ELEVATION_XS,
                ),
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "XS")
                }
            }

            Card(
                modifier = Modifier.size(100.dp),
                elevation = CardDefaults.cardElevation(
                    ELEVATION_SM,
                ),
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "SM")
                }
            }

            Card(
                modifier = Modifier.size(100.dp),
                elevation = CardDefaults.cardElevation(
                    ELEVATION_MD,
                ),
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "MD")
                }
            }

            Card(
                modifier = Modifier.size(100.dp),
                elevation = CardDefaults.cardElevation(
                    ELEVATION_LG,
                ),
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "LG")
                }
            }
            Spacer(Modifier.height(100.dp))
        }
    }
}
