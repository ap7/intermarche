package com.intermarche.moninter.ui.product.productcell

import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.designsystem.ItmLocalColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.shared.views.product.mapHighlightBenefit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@Composable
fun FlashSaleBloc(highlightBenefit: HighlightBenefit?, benefit: Benefit?) {
    val benefitState = remember { mutableStateOf(highlightBenefit) }
    val resource = AndroidResources(LocalContext.current)

    if (benefit != null && highlightBenefit != null && highlightBenefit.isFlashSale) {
        LaunchedEffect(key1 = benefit) {
            launch(Dispatchers.IO) {
                var hasFlashSale = true
                while (isActive && hasFlashSale) {
                    delay(DateUtils.SECOND_IN_MILLIS)
                    val updatedBenefit = benefit.mapHighlightBenefit(resource)
                    hasFlashSale = updatedBenefit != null
                    benefitState.value = updatedBenefit
                }
            }
        }
    }
    benefitState.value?.let {
        ProductCellHighlightedBloc(it.label)
    }
}

@Composable
fun ProductCellHighlightedBloc(
    label: String,
    backgroundColor: Color = ItmLocalColors.currentlyBenefitColor,
    textColor: Color = ItmColors.white,
) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(4.dp),
            )
            .padding(4.dp),
        text = label,
        textAlign = TextAlign.Center,
        style = moment,
        color = textColor,
    )
}
