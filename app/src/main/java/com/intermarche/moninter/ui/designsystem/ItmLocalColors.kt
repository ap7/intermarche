package com.intermarche.moninter.ui.designsystem

import com.intermarche.moninter.isFrFlavor
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors

object ItmLocalColors {
    val currentlyBenefitColor = if (isFrFlavor()) ItmColors.orange500 else ItmColors.primary
}
