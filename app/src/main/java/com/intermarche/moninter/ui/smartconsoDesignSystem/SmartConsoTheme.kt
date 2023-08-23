package com.intermarche.moninter.ui.smartconsoDesignSystem

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmOutlineCard
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.itmThemeColorScheme
import com.intermarche.moninter.ui.designsystem.foundations.itmThemeShapes
import com.intermarche.moninter.ui.designsystem.foundations.itmThemeTypography
import com.intermarche.moninter.ui.smartconsoDesignSystem.InnitColors.extInnit

@Composable
fun SmartConsoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = itmThemeColorScheme.copy(
            primary = extInnit,
            secondary = extInnit,
            onSecondaryContainer = extInnit,
            outline = extInnit,
        ),
        typography = itmThemeTypography,
        content = content,
        shapes = itmThemeShapes,
    )
}

@Composable
fun SmartConsoInfoCard(
    modifier: Modifier = Modifier,
    textContent: @Composable () -> Unit,
    ctaContent: @Composable () -> Unit = {},
) {
    ItmOutlineCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = ItmColors.green50,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Image(
                    painter = painterResource(id = R.drawable.ic_idea_conso),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    textContent.invoke()
                }
            }
            ctaContent.invoke()
        }
    }
}
