package com.intermarche.moninter.ui.designsystem.atoms

import androidx.compose.material3.Divider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors

@Composable
fun ItmDivider(modifier: Modifier = Modifier) {
    Divider(color = ItmColors.grey200, modifier = modifier)
}
