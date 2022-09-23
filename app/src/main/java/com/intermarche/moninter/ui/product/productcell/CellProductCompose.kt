package com.intermarche.moninter.ui.product.productcell

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.ProductScoreInnit
import com.intermarche.moninter.domain.product.details.isAvoidableScore
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.grey400
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.grey900
import com.intermarche.moninter.ui.designsystem.foundations.SmartConsoColors
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.organisms.MoreMenu
import com.intermarche.moninter.ui.product.formattedScore
import com.intermarche.moninter.ui.product.getScoreColor

@Composable
fun CellProductSlider(
    state: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit,
    listActionsOverflow: ArrayList<Pair<String, () -> Unit>> = arrayListOf(),
    modifier: Modifier = Modifier
) {
    Card(
        elevation = 4.dp,
        modifier = modifier.width(350.dp).height(200.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        CellProduct(state, listener, listActionsOverflow)
    }
}

@Composable
fun CellProduct(
    state: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit,
    listActionsOverflow: ArrayList<Pair<String, () -> Unit>> = arrayListOf(),
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .background(
                ItmColors.white
            )
            .height(IntrinsicSize.Min)
            .clickable { listener.invoke(CellProductActions.PRODUCT, state) }
            .run {
                if (state.scoreColor != null &&
                    state.renderingMode !in listOf(
                            CellProductCartRendering.CART,
                            CellProductCartRendering.SLIDER
                        )
                ) {
                    this.leftRectBorder(4.dp, SolidColor(state.scoreColor))
                } else this
            }
    ) {
        ProductCellLeftColumn(state = state, modifier = Modifier.fillMaxHeight())
        ProductCellRightColumn(
            state = state,
            listener = listener,
            listActionsOverflow = listActionsOverflow
        )
    }
}

@Composable
fun ProductCellLeftColumn(
    state: CellProductUiState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = Modifier
            .width(100.dp)
            .padding(bottom = 8.dp, top = 4.dp, start = 8.dp)
            .then(modifier),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        state.apply {
            if (scoreInnit != null && state.renderingMode != CellProductCartRendering.CART) {
                ProductInnitScoreBadge(scoreInnit = scoreInnit)
            }

            ProductImage(
                imageUrl = imageUrl,
                volumeLabel = volumeLabel,
                modifier = Modifier.padding(top = 4.dp)

            )

            category?.let {
                Text(
                    text = stringResource(R.string.product_cell_category, it),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    fontSize = 10.sp
                )
            }
            if (francoScoreUrl != null && state.renderingMode != CellProductCartRendering.CART) {
                LoadImage(
                    imageUrl = francoScoreUrl,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                )
            }
        }
    }
}

@Composable
fun ProductCellRightColumn(
    state: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit,
    listActionsOverflow: ArrayList<Pair<String, () -> Unit>> = arrayListOf()
) {
    Column(Modifier.fillMaxSize()) {
        state.apply {
            DescriptionRow(
                state = state,
                listener = listener,
                listActionsOverflow = listActionsOverflow
            )

            if (!isAvailable) {
                Spacer(modifier = Modifier.height(4.dp))
                UnavailableProductText()
            }
            if (productOrigin.isNotBlank()) {
                Origin(
                    productOrigin = productOrigin,
                    modifier = Modifier.padding(end = 8.dp),
                    isAvailable = isAvailable
                )
            }

            marketPlaceSeller?.let {
                MarketPlaceSeller(it, Modifier.padding(top = 12.dp))
            }

            marketPlaceDelivery?.let {
                MarketPlaceDelivery(text = it)
            }

            Spacer(
                modifier = Modifier
                    .padding(8.dp)
                    .weight(1f)
            )

            Pictos(
                state = state,
                modifier = Modifier.padding(top = 8.dp, end = 8.dp)
            )

            // Benefit and price
            BenefitAndPrice(
                state = state,
                listener = listener,
                modifier = Modifier.padding(top = 8.dp, end = 8.dp, bottom = 4.dp)
            )

            if (state.customOffer) {
                Text(
                    text = stringResource(R.string.advantages_custom_offer_subtext),
                    color = grey900,
                    fontFamily = opensansFont,
                    fontWeight = FontWeight.Normal,
                    fontSize = 10.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun BenefitAndPrice(
    state: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.Bottom,
        modifier = modifier.fillMaxWidth()
    ) {
        if (state.shouldDisplayPrice()) {
            state.benefit?.let {
                BenefitCard(benefit = it)
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        if (state.shouldDisplayPrice()) {
            state.price?.let { Price(it) }
        }

        Quantity(
            model = state,
            listener = listener,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

@Composable
fun UnavailableProductText() {
    Text(
        text = stringResource(id = R.string.unavailable),
        fontFamily = intermarcheFont,
        color = ItmColors.grey700,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        modifier = Modifier
            .background(
                color = ItmColors.grey200,
                RoundedCornerShape(100.dp)
            )
            .padding(4.dp)
    )
}

@Composable
fun ProductImage(
    imageUrl: String?,
    modifier: Modifier = Modifier,
    volumeLabel: String? = null,
    size: Dp = 100.dp
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
    ) {
        LoadImage(
            imageUrl = imageUrl,
            placeHolder = R.drawable.bg_product_placeholder,
            error = R.drawable.ic_product_no_visual,
            modifier = Modifier.size(size),
            previewPlaceHolder = R.drawable.ic_product_no_visual
        )
        volumeLabel?.let {
            Text(
                text = it,
                textAlign = TextAlign.Center,
                fontFamily = intermarcheFont,
                fontWeight = FontWeight.Normal,
                fontSize = 10.sp,
                modifier = Modifier
                    .width(40.dp)
                    .align(Alignment.BottomStart)
                    .border(1.dp, color = ItmColors.grey900, RoundedCornerShape(4.dp))
                    .background(color = Color.White)
                    .padding(vertical = 2.dp)
            )
        }
    }
}

@Composable
fun ProductInnitScoreBadge(
    scoreInnit: ProductScoreInnit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(60.dp)
            .height(24.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .border(
                    1.dp,
                    color = ItmColors.grey200,
                    RoundedCornerShape(16.dp)
                )
                .background(Color.White)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_innit),
                contentDescription = "",
                modifier = Modifier
                    .padding(start = 4.dp, end = 8.dp)
                    .size(24.dp)
                    .align(Alignment.CenterEnd)
            )
        }
        if (scoreInnit.isAvoidableScore()) {
            Image(
                painter = painterResource(id = R.drawable.ic_avoid),
                contentScale = ContentScale.Inside,
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(SmartConsoColors.redInnitAvoid()),
                contentDescription = null
            )
        } else {
            Text(
                text = scoreInnit.formattedScore(),
                fontFamily = opensansFont,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = ItmColors.white,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .background(
                        scoreInnit
                            .getScoreColor()
                            ?.let { Color(it) } ?: ItmColors.white,
                        shape = CircleShape
                    )
                    .size(24.dp)
                    .wrapContentHeight()
            )
        }
    }
}

@Composable
fun DescriptionRow(
    state: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit,
    listActionsOverflow: ArrayList<Pair<String, () -> Unit>> = arrayListOf()
) {
    state.apply {
        Row {
            Description(
                brand = brand,
                label = label,
                conditioning = conditioning,
                isAvailable = isAvailable,
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 8.dp)
            )
            @Suppress("ComplexCondition")
            if (renderingMode == CellProductCartRendering.CART && isAvailable &&
                hasComment && !isMarketPlace
            ) {
                Icon(
                    painterResource(id = R.drawable.ic_product_comment),
                    contentDescription = null,
                    modifier = Modifier.padding(top = 12.dp, start = 8.dp)
                )
            }

            if (!(renderingMode == CellProductCartRendering.CART && !isAvailable)) {
                Actions(state, listener, listActionsOverflow.toList())
            }
        }
    }
}

@Composable
fun Description(
    brand: String?,
    label: String,
    conditioning: String?,
    modifier: Modifier = Modifier,
    isAvailable: Boolean = true
) {
    Column(
        modifier = modifier
    ) {
        // Brand and Label
        BrandAndLabel(
            brand = brand,
            label = label,
            isAvailable = isAvailable
        )

        // conditionning
        conditioning?.let {
            Text(
                text = it,
                color = grey400,
                fontFamily = opensansFont,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun BrandAndLabel(
    brand: String?,
    label: String,
    modifier: Modifier = Modifier,
    isAvailable: Boolean = true
) {
    val colorText = if (isAvailable) grey900 else grey400
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        if (brand != null) {
            Text(
                text = brand,
                color = colorText,
                overflow = TextOverflow.Ellipsis,
                fontSize = 14.sp,
                lineHeight = 12.sp,
                fontFamily = opensansFont,
                fontWeight = FontWeight.Bold,
                modifier = modifier
            )
        }
        Text(
            text = label,
            color = colorText,
            overflow = TextOverflow.Ellipsis,
            maxLines = 2,
            fontSize = 14.sp,
            lineHeight = 12.sp,
            fontFamily = opensansFont,
            fontWeight = FontWeight.Normal,
            modifier = modifier
        )
    }
}

@Composable
private fun Actions(
    state: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit,
    listActionsOverflow: List<Pair<String, () -> Unit>>,
    modifier: Modifier = Modifier
) {
    state.apply {
        when {
            renderingMode in listOf(
                CellProductCartRendering.SHELF,
                CellProductCartRendering.SLIDER
            ) &&
                !isMarketPlace &&
                shoppingListAllowed &&
                idProduit.isNotBlank() ->
                Image(
                    painter = painterResource(id = R.drawable.ic_add_to_list),
                    contentDescription = stringResource(
                        R.string.product_details_add_to_list_image_content_description
                    ),
                    modifier = modifier
                        .size(48.dp)
                        .clickable {
                            listener.invoke(CellProductActions.SHOPPING_LIST, state)
                        }
                        .padding(start = 10.dp, end = 8.dp, top = 8.dp, bottom = 10.dp)
                )

            listActionsOverflow.isEmpty() ||
                renderingMode == CellProductCartRendering.CART && isMarketPlace ->
                Spacer(modifier = modifier.width(8.dp))
            else ->
                MoreMenu(actions = listActionsOverflow.toList(), modifier = modifier)
        }
    }
}

@Composable
private fun Origin(
    productOrigin: String,
    modifier: Modifier = Modifier,
    isAvailable: Boolean = true
) {
    Text(
        text = productOrigin,
        color = if (isAvailable) ItmColors.grey900 else ItmColors.grey400,
        fontFamily = opensansFont,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        modifier = modifier
    )
}

@Composable
private fun MarketPlaceSeller(
    seller: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = buildAnnotatedString {
            withStyle(style = SpanStyle(color = ItmColors.grey900)) {
                append(stringResource(R.string.product_cell_mkp_seller_prefix))
                // Trailing space are trimed from xml.
                append(" ")
            }

            withStyle(style = SpanStyle(color = ItmColors.red500)) {
                append(seller)
            }
        },
        fontSize = 12.sp,
        fontFamily = opensansFont,
        fontWeight = FontWeight.Normal,
        modifier = modifier
    )
}

@Composable
private fun MarketPlaceDelivery(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        fontSize = 12.sp,
        color = ItmColors.grey900,
        fontFamily = opensansFont,
        fontWeight = FontWeight.Normal,
        modifier = modifier
    )
}

@Composable
private fun Pictos(
    state: CellProductUiState,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        listOf(state.pictoUrl1, state.pictoUrl2).forEach { url ->
            url?.let {
                LoadImage(
                    imageUrl = it,
                    previewPlaceHolder = R.drawable.ic_qualification_placeholder,
                    modifier = Modifier
                        .width(32.dp)
                        .height(PICTO_HEIGHT)
                )
            }
        }

        if (state.isAvailable) {
            state.collector?.let { PictoCollector(it) }
        }
    }
}

@Composable
private fun PictoCollector(collector: Product.Collector, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .height(20.dp)
            .semantics {
                contentDescription = "${collector.collectorPoint} ${collector.collectorLabel}"
            }
            .border(
                1.dp,
                color = ItmColors.grey900,
                RoundedCornerShape(4.dp)
            )
            .padding(vertical = 1.dp, horizontal = 8.dp)
    ) {
        LoadImage(
            imageUrl = collector.collectorIcon,
            modifier = Modifier
                .width(32.dp)
                .height(PICTO_HEIGHT)
        )

        Text(
            text = "+${collector.collectorPoint}",
            fontFamily = intermarcheFont,
            fontWeight = FontWeight.Bold,
            color = ItmColors.grey900,
            fontSize = 18.sp
        )

        Text(
            text = collector.collectorLabel.uppercase(),
            fontFamily = intermarcheFont,
            fontWeight = FontWeight.Bold,
            color = ItmColors.grey900,
            fontSize = 9.sp
        )
    }
}

@Suppress("UnnecessaryComposedModifier")
private fun Modifier.leftRectBorder(
    sizeStroke: Dp,
    brush: Brush = SolidColor(Color.Black)
): Modifier = composed(
    factory = {
        this.then(
            Modifier.drawWithCache {
                onDrawWithContent {
                    drawContent()
                    drawLine(brush, Offset.Zero, Offset(0f, size.height), sizeStroke.toPx())
                }
            }
        )
    }
)

fun CellProductUiState.shouldDisplayPrice(): Boolean {
    val renderingModeValid = renderingMode != CellProductCartRendering.ALTERNATIVES_HISTORY
    return isAvailable && renderingModeValid && price != null
}

enum class CellProductCartRendering {
    NONE,
    SHELF,
    CART,
    ALTERNATIVES,
    ALTERNATIVES_HISTORY,
    HISTORY,
    CUMBERSOME,
    SCAN_HISTORY,
    SLIDER
}

enum class CellProductActions {
    PRODUCT,
    SHOPPING_LIST,
    ADD_CART,
    ADD_CART_QUANTITY,
    ALTERNATIVES,
    DELETE,
    COMMENT
}

val PICTO_HEIGHT = 24.dp
