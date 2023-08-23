package com.intermarche.moninter.ui.mkp.selleroffer

import androidx.annotation.Keep
import com.intermarche.moninter.domain.mkpsellerinfo.MkpSellerInfo
import com.intermarche.moninter.utils.countryLocale
import java.math.RoundingMode
import java.text.DecimalFormat
import javax.annotation.concurrent.Immutable

@Immutable
@Keep
data class MkpSellerOfferState(
    val mkpSellerInfo: SellerOfferUiData? = null,
)

@Immutable
@Keep
data class SellerOfferUiData(
    val image: String?,
    val name: String,
    val formattedRate: String,
    val rate: Float?,
    val evaluationsCount: String,
    val shippingCountry: String?,
)

fun MkpSellerInfo.toSellerOfferUiData(): SellerOfferUiData {
    return SellerOfferUiData(
        image,
        name,
        formattedRate = formatRate(rate),
        rate = rate?.toFloat(),
        evaluationsCount.toString(),
        shippingCountry,
    )
}

private fun formatRate(rate: Double?): String {
    if (rate == null) return ""
    val numberFormat = DecimalFormat.getInstance(countryLocale).apply {
        maximumFractionDigits = 2
        minimumFractionDigits = 0
        roundingMode = RoundingMode.HALF_UP
    }
    return numberFormat.format(rate)
}
