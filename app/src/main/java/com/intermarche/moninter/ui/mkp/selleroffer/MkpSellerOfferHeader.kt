package com.intermarche.moninter.ui.mkp.selleroffer

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.ImageLoadingOptions
import com.intermarche.moninter.ui.ImageLoadingPlaceholders
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.designsystem.atoms.SecondaryOutlinedButtonBlack
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLR
import com.intermarche.moninter.ui.designsystem.molecules.ItmRatingGlobal

@Composable
fun MkpSellerOfferHeader(
    sellerInfo: SellerOfferUiData?,
    onSellerOfferReviewClick: () -> Unit,
) {
    if (sellerInfo != null) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MkpSellerOfferBaseHeaderCompose(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                sellerInfo = sellerInfo,
            )
            SecondaryOutlinedButtonBlack(
                label = stringResource(id = R.string.mkp_seller_offer_know_more),
                onClick = { onSellerOfferReviewClick() },
                isLarge = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            )
            Spacer(modifier = Modifier.height(16.dp))
            ItmDivider()
        }
    }
}

@Composable
fun MkpSellerOfferBaseHeaderCompose(modifier: Modifier = Modifier, sellerInfo: SellerOfferUiData) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LoadImage(
            imageUrl = sellerInfo.image,
            imagePlaceholders = ImageLoadingPlaceholders(
                previewPlaceHolder = R.drawable.ic_product_error,
                error = R.drawable.ic_product_error,
            ),
            imageOptions = ImageLoadingOptions(contentScale = ContentScale.Inside),
            modifier = Modifier
                .width(200.dp)
                .aspectRatio(ratio = 1.33F)
                .border(1.dp, ItmColors.outline, RoundedCornerShape(8.dp)),
        )
        sellerInfo.rate?.let {
            ItmRatingGlobal(
                it,
                globalLabel = stringResource(
                    R.string.mkp_seller_offer_see_all_review,
                    sellerInfo.evaluationsCount,
                    sellerInfo.formattedRate,
                ),
                modifier = Modifier
                    .padding(top = 16.dp),
            )
        }
        sellerInfo.shippingCountry?.let {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                TextContentLR(labelRes = R.string.mkp_seller_country_shipping)
                TextContentLB(
                    it,
                    modifier = Modifier
                        .padding(horizontal = 2.dp),
                )
            }
        }
    }
}
