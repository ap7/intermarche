package com.intermarche.moninter.ui.product.productcell

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize.Min
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ui.ImageLoadingPlaceholders
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.product.productcell.CellProductActions.PRODUCT
import com.intermarche.moninter.ui.product.productcell.CellProductCartRendering.CART
import com.intermarche.moninter.ui.product.productcell.CellProductCartRendering.SLIDER
import com.intermarche.moninter.utils.ComposePackagePrivate

@ComposePackagePrivate
@Composable
internal fun CartCellProduct(
    modifier: Modifier = Modifier,
    state: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit,
    listActionsOverflow: ArrayList<Pair<String, () -> Unit>> = arrayListOf(),
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth().background(ItmColors.white).height(Min)
            .clickable { listener.invoke(PRODUCT, state) }.run {
                if (state.scoreColor != null && state.renderingMode !in listOf(CART, SLIDER)) {
                    this.leftRectBorder(4.dp, SolidColor(state.scoreColor))
                } else {
                    this
                }
            },
    ) {
        ProductCellLeftColumn(state = state, modifier = Modifier.fillMaxHeight())
        ProductCellRightColumn(
            state = state,
            listener = listener,
            listActionsOverflow = listActionsOverflow,
        )
    }
}

@ComposePackagePrivate
@Composable
internal fun ProductCellLeftColumn(
    modifier: Modifier = Modifier,
    state: CellProductUiState,
) {
    Column(
        modifier = Modifier
            .width(100.dp)
            .padding(bottom = 8.dp, top = 4.dp, start = 8.dp)
            .then(modifier),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        state.apply {
            if (scoreInnit != null && state.renderingMode != CART) {
                ProductInnitScoreBadge(scoreInnit = scoreInnit)
            }

            CartProductImage(
                imageUrl = imageUrl,
                volumeLabel = volumeLabel,
                modifier = Modifier.padding(top = 4.dp),

            )

            category?.let {
                Text(
                    text = stringResource(string.product_cell_category, it),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    fontSize = 10.sp,
                )
            }
        }
    }
}

@ComposePackagePrivate
@Composable
internal fun ProductCellRightColumn(
    state: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit,
    listActionsOverflow: ArrayList<Pair<String, () -> Unit>> = arrayListOf(),
) {
    Column(Modifier.fillMaxSize()) {
        state.apply {
            DescriptionRow(
                state = state,
                listener = listener,
                listActionsOverflow = listActionsOverflow,
            )
            if (!isAvailable) {
                Spacer(modifier = Modifier.height(4.dp))
                CartUnavailableProductText()
            }
            Origin(
                productOrigin = productOrigin,
                modifier = Modifier.padding(end = 8.dp),
                isAvailable = isAvailable,
            )
            marketPlaceSeller?.let {
                CartMarketPlaceSeller(it, Modifier.padding(top = 12.dp))
            }

            marketPlaceDelivery?.let {
                CartMarketPlaceDelivery(text = it)
            }

            BenefitCardSection(
                shouldDisplayPrice = state.shouldDisplayPrice(),
                benefit = state.benefit,
                modifier = Modifier.wrapContentWidth().padding(top = 8.dp, end = 32.dp),
                productQuantity = state.quantity,
            )

            Spacer(
                modifier = Modifier
                    .padding(8.dp)
                    .weight(1f),
            )

            Pictos(state = state, modifier = Modifier.padding(top = 8.dp, end = 8.dp))

            // Price
            CartPrice(
                state = state,
                listener = listener,
                modifier = Modifier.padding(top = 8.dp, end = 8.dp, bottom = 4.dp),
            )

            if (state.customOffer) {
                Text(
                    text = stringResource(string.advantages_custom_offer_subtext),
                    color = ItmColors.defaultTextColor,
                    fontFamily = opensansFont,
                    fontWeight = FontWeight.Normal,
                    fontSize = 10.sp,
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@ComposePackagePrivate
@Composable
internal fun BenefitCardSection(
    modifier: Modifier = Modifier,
    shouldDisplayPrice: Boolean,
    benefit: Benefit?,
    productQuantity: Int,
) {
    if (shouldDisplayPrice && benefit != null) {
        if (CellProductRenderChooser.isProductCellRedesignEnabled) {
            BenefitCard(
                benefit = benefit,
                modifier = modifier,
                isCartRendering = true,
                productQuantity = productQuantity,
            )
        } else {
            BenefitCardOld(benefit)
        }
    }
}

@ComposePackagePrivate
@Composable
internal fun CartPrice(
    state: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(verticalAlignment = Alignment.Bottom, modifier = modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.weight(1f))
        if (state.shouldDisplayPrice()) {
            state.price?.let { CellPrice(it, state.renderingMode) }
        }
        Quantity(model = state, listener = listener, modifier = Modifier.padding(start = 8.dp))
    }
}

@ComposePackagePrivate
@Composable
internal fun Pictos(
    state: CellProductUiState,
    modifier: Modifier = Modifier,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier) {
        listOf(state.pictoUrl1, state.pictoUrl2).forEach { url ->
            url?.let {
                LoadImage(
                    imageUrl = it,
                    imagePlaceholders = ImageLoadingPlaceholders(
                        previewPlaceHolder = R.drawable.ic_qualification_placeholder,
                    ),
                    modifier = Modifier
                        .width(32.dp)
                        .height(CART_PICTO_HEIGHT),
                )
            }
        }

        if (state.isAvailable) {
            state.collector?.let { PictoCollector(it) }
        }
    }
}

@ComposePackagePrivate
@Composable
internal fun PictoCollector(collector: Product.Collector, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .height(24.dp)
            .semantics {
                contentDescription = "${collector.collectorPoint} ${collector.collectorLabel}"
            }
            .border(1.dp, color = ItmColors.defaultTextColor, RoundedCornerShape(4.dp))
            .padding(vertical = 1.dp, horizontal = 8.dp),
    ) {
        LoadImage(
            imageUrl = collector.collectorIcon,
            modifier = Modifier
                .width(32.dp)
                .height(COLLECTOR_WIDTH),
        )

        Text(
            text = "+${collector.collectorPoint}",
            fontFamily = intermarcheFont,
            fontWeight = FontWeight.Bold,
            color = ItmColors.defaultTextColor,
            fontSize = 18.sp,
        )

        Text(
            text = collector.collectorLabel.uppercase(),
            fontFamily = intermarcheFont,
            fontWeight = FontWeight.Bold,
            color = ItmColors.defaultTextColor,
            fontSize = 9.sp,
        )
    }
}

@Suppress("UnnecessaryComposedModifier")
internal fun Modifier.leftRectBorder(
    sizeStroke: Dp,
    brush: Brush = SolidColor(ItmColors.defaultTextColor),
): Modifier = composed(factory = {
    this.then(
        Modifier.drawWithCache {
            onDrawWithContent {
                drawContent()
                drawLine(brush, Offset.Zero, Offset(0f, size.height), sizeStroke.toPx())
            }
        },
    )
})

@ComposePackagePrivate
@Composable
internal fun Origin(
    productOrigin: String,
    modifier: Modifier = Modifier,
    isAvailable: Boolean = true,
) {
    if (productOrigin.isNotBlank()) {
        Text(
            text = productOrigin,
            color = if (isAvailable) ItmColors.defaultTextColor else ItmColors.grey400,
            fontFamily = opensansFont,
            fontWeight = FontWeight.Normal,
            fontSize = 18.sp,
            modifier = modifier,
        )
    }
}
