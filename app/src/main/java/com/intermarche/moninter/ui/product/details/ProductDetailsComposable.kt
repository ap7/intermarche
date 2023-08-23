package com.intermarche.moninter.ui.product.details

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.product.productcell.BenefitCard
import com.intermarche.moninter.ui.product.productcell.CellPrice
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.product.productcell.CellProductUiState
import com.intermarche.moninter.ui.product.productcell.NEW_IMAGE_SIZE
import com.intermarche.moninter.ui.product.productcell.Quantity
import com.intermarche.moninter.ui.product.productcell.SimilarProductCellBlocCompose

@Composable
fun ShopSpotLightButton(name: String, shopId: String, onShopClick: (shopId: String) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, end = 8.dp, start = 8.dp)
            .background(color = ItmColors.blueGrey)
            .clickable {
                onShopClick.invoke(shopId)
            },
    ) {
        Text(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp,
                    vertical = 8.dp,
                ),
            text = buildAnnotatedString {
                withStyle(
                    ItmTextStyles.textStyleHug.copy(color = ItmColors.defaultTextColor)
                        .toSpanStyle(),
                ) {
                    append(stringResource(R.string.see_all_mdd_products))
                    withStyle(
                        ItmTextStyles.textStyleHug.copy(
                            color = ItmColors.defaultTextColor,
                            fontWeight = FontWeight.W700,
                        )
                            .toSpanStyle(),
                    ) {
                        append(" $name")
                    }
                }
            },
        )
    }
}

@Composable
fun ProductDetailFooterCompose(
    benefits: List<Benefit>,
    state: CellProductUiState?,
    taxPrices: List<TaxPriceData>,
    showCustomOffer: Boolean = false,
    showProspectusMention: Boolean = false,
    listener: (CellProductActions, CellProductUiState) -> Unit,
    taxListener: (TaxType) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ItmColors.white)
            .padding(8.dp),
    ) {
        ProductDetailFooterBenefitPriceBlocCompose(
            benefits = benefits,
            state = state,
            listener = listener,
        )
        state?.let {
            if (it.isSimilarProductAllowed) {
                SimilarProductCellBlocCompose(
                    modifier = Modifier.fillMaxWidth(),
                    model = it,
                    listener = listener,
                    minButtonWidthShift = 0.dp,
                )
            }
        }

        if (taxPrices.isNotEmpty()) {
            val taxModifier = if (state?.isAddToCartEnabled == true) {
                Modifier
                    .align(Alignment.End)
                    .padding(end = 52.dp)
            } else {
                Modifier.align(Alignment.End)
            }
            taxPrices.forEach {
                PriceTaxCompose(
                    modifier = taxModifier,
                    data = it,
                    onClick = taxListener,
                )
            }
        }
        if (showCustomOffer) {
            TextContentSR(
                modifier = Modifier.padding(top = 8.dp),
                labelRes = R.string.advantages_custom_offer_subtext,
            )
        } else if (showProspectusMention) {
            TextContentSR(
                modifier = Modifier.padding(top = 8.dp),
                labelRes = R.string.mention_prospectus_product,
                color = ItmColors.grey500,
            )
        }
    }
}

@Composable
fun ProductDetailFooterBenefitPriceBlocCompose(
    benefits: List<Benefit>,
    state: CellProductUiState?,
    listener: (CellProductActions, CellProductUiState) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FooterBenefitsListCompose(
            modifier = Modifier.weight(1F, fill = true),
            benefits = benefits,
            productQuantity = state?.quantity ?: 0,
        )
        state?.let { cellProductUiState ->
            cellProductUiState.price?.let {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        horizontalAlignment = Alignment.End,
                    ) {
                        CellPrice(cellProductUiState.price, cellProductUiState.renderingMode)
                    }
                    Spacer(Modifier.width(8.dp))
                    Quantity(cellProductUiState, listener)
                }
            } ?: kotlin.run {
                Quantity(cellProductUiState, listener)
            }
        }
    }
}

@Composable
private fun FooterBenefitsListCompose(
    modifier: Modifier,
    benefits: List<Benefit>,
    productQuantity: Int,
) {
    if (benefits.isNotEmpty()) {
        BoxWithConstraints(
            modifier = modifier,
            contentAlignment = Alignment.CenterStart,
            propagateMinConstraints = false,
        ) {
            val measuredBenefitRequiredWidth =
                (NEW_IMAGE_SIZE.times(benefits.size) + 8.dp.times(benefits.size))

            val rowModifier = if (measuredBenefitRequiredWidth > maxWidth) {
                val scaleFactor = maxWidth.div(measuredBenefitRequiredWidth)
                Modifier
                    .graphicsLayer(
                        scaleX = scaleFactor,
                        scaleY = scaleFactor,
                        transformOrigin = TransformOrigin.Center,
                    )
                    .requiredWidth(width = measuredBenefitRequiredWidth)
            } else {
                Modifier.fillMaxWidth()
            }
            Row(
                modifier = rowModifier,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                benefits.forEach {
                    BenefitCard(
                        benefit = it,
                        productQuantity = productQuantity,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }
        }
    }
}

@Composable
fun StateProductCompose(
    stateProduct: String,
    stateExplanation: String,
    showExplanation: Boolean = false,
) {
    var expanded by remember { mutableStateOf(showExplanation) }

    Column(
        Modifier
            .clickable { expanded = !expanded }
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = buildAnnotatedString {
                    withStyle(ItmTextStyles.contentLR.toSpanStyle()) {
                        append(stringResource(R.string.market_place_state_product))
                        withStyle(ItmTextStyles.contentLSB.toSpanStyle()) {
                            append(" $stateProduct")
                        }
                    }
                },
            )
            Icon(
                modifier = Modifier.size(16.dp),
                imageVector = if (expanded) {
                    Icons.Default.KeyboardArrowUp
                } else {
                    Icons.Default.KeyboardArrowDown
                },
                contentDescription = null,
            )
        }
        if (expanded) {
            TextContentSR(
                modifier = Modifier.fillMaxWidth(),
                labelString = stateExplanation,
            )
        }
    }
}

@Preview
@Composable
fun StateProductPreview() {
    val stateProduct = "Reconditionné - Etat correct"
    val stateExplanation = "Désigne des produits qui comportent des traces d’utilisation minime." +
        "Il n’y a aucune trace d’utilisation sur la face avant ou l'écran. La face arrière ainsi" +
        " que les tranches peuvent comporter des micros-rayures superficielles. C’est l'équivalent" +
        "du grade A ou “Or”."
    MonInterTheme {
        StateProductCompose(stateProduct, stateExplanation)
    }
}

@Preview
@Composable
fun StateProductIsOpenPreview() {
    val stateProduct = "Reconditionné - Etat correct"
    val stateExplanation = "Désigne les produits qui présentent des marques d'usures évidentes" +
        "dont de légers éclats de peintures, des rayures visibles. C'est l'équivalent du grade" +
        "C ou « Bronze/Stallone »."
    MonInterTheme {
        StateProductCompose(stateProduct, stateExplanation, showExplanation = true)
    }
}
