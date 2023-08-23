package com.intermarche.moninter.ui.checkout.orderrecap

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextSubtitle
import com.intermarche.moninter.ui.shared.views.benefitsrecap.BenefitUiState
import com.intermarche.moninter.ui.shared.views.benefitsrecap.BenefitsRecap
import com.intermarche.moninter.utils.isNullOrEmpty

@Composable
fun OrderRecapBenefitsView(
    benefits: List<BenefitUiState>?,
) {
    benefits.takeUnless { it.isNullOrEmpty() }?.let {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = ItmColors.grey50),
        ) {
            TextSubtitle(
                labelRes = R.string.recap_benefits_titles,
                modifier = Modifier.padding(horizontal = 16.dp).padding(top = 16.dp),
            )
            BenefitsRecap(
                benefits = it,
                modifier = Modifier.fillMaxWidth().padding(16.dp),
            )
            ItmDivider()
        }
    }
}
