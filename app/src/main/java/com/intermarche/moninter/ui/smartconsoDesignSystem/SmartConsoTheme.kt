package com.intermarche.moninter.ui.smartconsoDesignSystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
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
            outline = extInnit
        ),
        typography = itmThemeTypography,
        content = content,
        shapes = itmThemeShapes
    )
}
