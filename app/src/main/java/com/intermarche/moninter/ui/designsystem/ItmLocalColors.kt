package com.intermarche.moninter.ui.designsystem

import com.intermarche.moninter.data.util.isFRFlavor
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors

object ItmLocalColors {
    val currentlyBenefitColor = if (isFRFlavor()) ItmColors.orange500 else ItmColors.primary
}
