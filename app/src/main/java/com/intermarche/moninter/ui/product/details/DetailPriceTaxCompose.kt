package com.intermarche.moninter.ui.product.details

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.ui.designsystem.utils.toAnnotatedString
import com.intermarche.moninter.ui.product.details.TaxType.DEEE
import com.intermarche.moninter.ui.product.details.TaxType.PRIVATE_COPY
import com.intermarche.moninter.ui.product.productcell.mkpR12

@Composable
fun PriceTaxCompose(
    modifier: Modifier = Modifier,
    data: TaxPriceData,
    onClick: (tax: TaxType) -> Unit,
) {
    PriceTaxComposeBloc(modifier = modifier, label = data.label, onClick = {
        onClick.invoke(data.taxType)
    })
}

@Composable
private fun PriceTaxComposeBloc(
    modifier: Modifier = Modifier,
    label: LabelHolder,
    @DrawableRes icon: Int = R.drawable.ic_information,
    onClick: () -> Unit = { },
) {
    Row(
        modifier = modifier.clickable {
            onClick.invoke()
        },
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = null,
            tint = ItmColors.outline,
            modifier = Modifier.size(ButtonDefaults.IconSize),
        )
        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
        Text(
            text = toAnnotatedString(labelResData = label),
            color = ItmColors.outline,
            style = mkpR12,
        )
    }
}

data class TaxPriceData(val label: LabelHolder, val taxType: TaxType)

fun String.toTaxPriceData(taxType: TaxType): TaxPriceData {
    @StringRes
    val textRes = when (taxType) {
        DEEE -> R.string.product_details_eco_participation_amount_information
        PRIVATE_COPY -> R.string.product_details_private_copy_tax_information
    }

    return TaxPriceData(label = stringRes(resId = textRes, this), taxType = taxType)
}
