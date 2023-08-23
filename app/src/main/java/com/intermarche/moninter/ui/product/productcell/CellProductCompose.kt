package com.intermarche.moninter.ui.product.productcell

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
import com.intermarche.moninter.domain.product.CurrentlyBenefit
import com.intermarche.moninter.domain.product.GoodDealBenefit
import com.intermarche.moninter.domain.product.details.ProductScoreInnit
import com.intermarche.moninter.domain.product.details.isAvoidableScore
import com.intermarche.moninter.ui.ImageLoadingOptions
import com.intermarche.moninter.ui.ImageLoadingPlaceholders
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.designsystem.ItmLocalColors
import com.intermarche.moninter.ui.designsystem.atoms.ItmBadge
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.atoms.TagDisabled
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.defaultTextColor
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.grey400
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.grey600
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLB
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.organisms.MoreMenu
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder.StringData
import com.intermarche.moninter.ui.product.formattedScore
import com.intermarche.moninter.ui.product.getScoreColor
import com.intermarche.moninter.ui.product.productcell.CellProductActions.PRODUCT
import com.intermarche.moninter.ui.smartconsoDesignSystem.SmartConsoColors
import com.intermarche.moninter.ui.utils.toComposeColor
import com.intermarche.moninter.utils.ComposePackagePrivate

@OptIn(ComposePackagePrivate::class)
@Composable
fun CellProductSlider(
    state: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit,
    listActionsOverflow: ArrayList<Pair<String, () -> Unit>> = arrayListOf(),
    modifier: Modifier = Modifier,
    isCartScope: Boolean = false,
) {
    ItmCard(
        modifier = modifier
            .width(if (CellProductRenderChooser.isProductCellRedesignEnabled) 360.dp else 350.dp)
            .then(
                if (CellProductRenderChooser.isProductCellRedesignEnabled) {
                    Modifier.fillMaxHeight()
                } else {
                    Modifier.height(200.dp)
                },
            ),
        withElevation = true,
    ) {
        // Use Cart Product Card for lucky cart
        if (isCartScope) {
            CartCellProduct(
                modifier = Modifier
                    .fillMaxSize(),
                state = state,
                listener = listener,
                listActionsOverflow = listActionsOverflow,
            )
        } else {
            CellProduct(
                modifier = Modifier
                    .fillMaxSize(),
                state = state,
                listener = listener,
                listActionsOverflow = listActionsOverflow,
            )
        }
    }
}

@OptIn(ComposePackagePrivate::class)
@Composable
@Suppress("CyclomaticComplexMethod")
internal fun CellProduct(
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .wrapContentHeight(),
    state: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit,
    listActionsOverflow: ArrayList<Pair<String, () -> Unit>> = arrayListOf(),
) {
    if (CellProductRenderChooser.isProductCellRedesignEnabled) {
        if (state.renderingMode == CellProductCartRendering.CART) {
            throw UnsupportedOperationException(
                "CellProductDecorated is not designed for Cart Items.",
            )
        }
        val clickableModifier =
            if (state.renderingMode == CellProductCartRendering.END_CAPS_SUMMARY) {
                Modifier
            } else {
                Modifier.clickable {
                    listener.invoke(PRODUCT, state)
                }
            }
        Column(
            modifier = modifier
                .background(ItmColors.white)
                .then(clickableModifier)
                .padding(8.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val showBannerBloc = state.renderingMode !in listOf(
                    CellProductCartRendering.QUADRIPTIQUE_SLIDER,
                    CellProductCartRendering.END_CAPS_LIST,
                    CellProductCartRendering.END_CAPS_SUMMARY,
                )
                if (showBannerBloc) {
                    val banner = state.customBanner
                    if (banner != null) {
                        ProductCellHighlightedBloc(
                            label = banner.title,
                            backgroundColor = banner.backgroundColor.toComposeColor(
                                ItmLocalColors.currentlyBenefitColor,
                            ),
                            textColor = banner.textColor.toComposeColor(ItmColors.white),
                        )
                    } else {
                        FlashSaleBloc(state.highlightBenefit, state.benefit)
                    }
                }
                val hasTopLeftBloc = state.scoreInnit != null || state.pictos.isNotEmpty()
                val hasTopRightBloc = state.shoppingListAllowed ||
                    !state.endCapLabel.isNullOrBlank()
                if (hasTopRightBloc || hasTopLeftBloc) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            state.scoreInnit?.let {
                                ProductInnitScoreBadge(scoreInnit = state.scoreInnit)
                            }
                            PictosProductCompose(state.pictos)
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (!state.endCapLabel.isNullOrBlank()) {
                                ItmBadge(labelResData = StringData(state.endCapLabel))
                            }
                            if (state.shoppingListAllowed && state.idProduit.isNotBlank()) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_add_to_list),
                                    contentScale = ContentScale.Inside,
                                    contentDescription = stringResource(
                                        R.string.product_details_add_to_list_image_content_description,
                                    ),
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clickable {
                                            listener.invoke(CellProductActions.SHOPPING_LIST, state)
                                        },
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    with(state) {
                        ProductImage(state.imageUrl, state.volumeLabel)
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .wrapContentHeight(),
                        ) {
                            if (isSponsored) {
                                Text(
                                    text = stringResource(
                                        id = R.string.product_cell_sponsored_label,
                                    ),
                                    style = ItmTextStyles.contentSR,
                                    color = grey600,
                                )
                            }
                            state.brand?.let {
                                Text(
                                    text = state.brand,
                                    style = marque,
                                )
                            }
                            Text(
                                state.label,
                                style = description,
                            )

                            marketPlaceStateProduct?.let {
                                TextContentLB(
                                    labelString = it,
                                    color = ItmColors.grey500,
                                )
                            }

                            category?.let {
                                Text(
                                    text = stringResource(R.string.product_cell_category, it),
                                    modifier = Modifier.fillMaxWidth(),
                                    style = description,
                                )
                            }
                            state.conditioning?.let {
                                Text(
                                    it,
                                    style = conditionnement,
                                )
                            }
                            Spacer(Modifier.height(16.dp))
                            state.productOrigin.takeIf { it.isNotBlank() }?.let {
                                Text(
                                    text = it,
                                    style = paysOrigine24,
                                )
                            }
                            if (!isAvailable && isAddToCartEnabled) {
                                UnavailableProductText()
                            } else {
                                collector?.let {
                                    PictoCollector(it)
                                }
                            }

                            marketPlaceSeller?.let {
                                MarketPlaceSeller(it)
                            }

                            marketPlaceDelivery?.let {
                                MarketPlaceDelivery(text = it)
                            }

                            marketPlaceDeliveryMinDays?.let {
                                MarketPlaceDelivery(text = it)
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (state.renderingMode == CellProductCartRendering.ALTERNATIVES_HISTORY) {
                    AlternativeHistoryBlocCompose(model = state, listener = listener)
                } else {
                    BenefitPrice(state = state, listener = listener)
                    if (state.isSimilarProductAllowed) {
                        SimilarProductCellBlocCompose(
                            modifier = Modifier.fillMaxWidth(),
                            model = state,
                            listener = listener,
                        )
                    }
                }
                if (state.customOffer) {
                    Text(
                        modifier = Modifier.padding(start = NEW_IMAGE_SIZE),
                        text = stringResource(R.string.advantages_custom_offer_subtext),
                        color = defaultTextColor,
                        fontFamily = opensansFont,
                        fontWeight = FontWeight.Normal,
                        fontSize = 10.sp,
                    )
                }
                if (state.showProspectusMention && !state.customOffer) {
                    ProspectusMentionCompose()
                }
            }
        }
    } else {
        CartCellProduct(
            state = state,
            listener = listener,
            listActionsOverflow = listActionsOverflow,
            modifier = modifier,
        )
    }
}

@Suppress("FunctionNaming")
@ComposePackagePrivate
@Composable
internal fun PictosProductCompose(
    pictos: List<String>,
    modifier: Modifier = Modifier,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = modifier) {
        pictos.forEach { url ->
            LoadImage(
                imageUrl = url,
                imagePlaceholders = ImageLoadingPlaceholders(
                    previewPlaceHolder = R.drawable.ic_qualification_placeholder,
                ),
                modifier = Modifier.size(PICTO_SIZE),
            )
        }
    }
}

@ComposePackagePrivate
@Composable
fun BenefitPrice(
    state: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit,
) {
    val benefit = state.benefit.takeUnless { it is CurrentlyBenefit || it is GoodDealBenefit }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        benefit?.let {
            BenefitCard(benefit = it, productQuantity = state.quantity)
        } ?: kotlin.run {
            Spacer(Modifier.width(NEW_IMAGE_SIZE))
        }

        state.price?.let {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CellPrice(state.price, state.renderingMode)
                Spacer(Modifier.width(8.dp))
                Quantity(state, listener)
            }
        } ?: kotlin.run {
            Quantity(state, listener)
        }
    }
}

@ComposePackagePrivate
@Composable
fun CartUnavailableProductText() {
    Text(
        text = stringResource(id = R.string.unavailable),
        fontFamily = intermarcheFont,
        color = ItmColors.grey700,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        modifier = Modifier
            .background(color = ItmColors.outline, RoundedCornerShape(100.dp))
            .padding(4.dp),
    )
}

@ComposePackagePrivate
@Composable
fun UnavailableProductText() {
    TagDisabled(stringResource(id = R.string.unavailable))
}

@ComposePackagePrivate
@Composable
fun ProductImage(imageUrl: String?, volumeLabel: String?) {
    with(LocalDensity.current) {
        Box(Modifier.width(NEW_IMAGE_SIZE)) {
            LoadImage(
                imageUrl = imageUrl,
                imageOptions = ImageLoadingOptions(
                    resizeData = Pair(NEW_IMAGE_SIZE.roundToPx(), NEW_IMAGE_SIZE.roundToPx()),
                ),
                imagePlaceholders = ImageLoadingPlaceholders(
                    previewPlaceHolder = R.drawable.ic_product_no_visual,
                    error = R.drawable.ic_product_no_visual,
                ),
                modifier = Modifier.size(NEW_IMAGE_SIZE),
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
                        .border(1.dp, color = defaultTextColor, RoundedCornerShape(4.dp))
                        .background(color = Color.White)
                        .padding(vertical = 2.dp),
                )
            }
        }
    }
}

@ComposePackagePrivate
@Composable
fun CartProductImage(
    imageUrl: String?,
    modifier: Modifier = Modifier,
    volumeLabel: String? = null,
    size: Dp = OLD_IMAGE_SIZE,
) {
    with(LocalDensity.current) {
        Box(contentAlignment = Alignment.Center, modifier = modifier) {
            val imageSizeInPx = size.roundToPx()
            LoadImage(
                imageUrl = imageUrl,
                imagePlaceholders = ImageLoadingPlaceholders(
                    previewPlaceHolder = R.drawable.ic_product_no_visual,
                    error = R.drawable.ic_product_no_visual,
                ),
                imageOptions = ImageLoadingOptions(
                    resizeData = Pair(imageSizeInPx, imageSizeInPx),
                ),
                modifier = Modifier.size(size),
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
                        .border(1.dp, color = defaultTextColor, RoundedCornerShape(4.dp))
                        .background(color = Color.White)
                        .padding(vertical = 2.dp),
                )
            }
        }
    }
}

@ComposePackagePrivate
@Composable
internal fun ProductInnitScoreBadge(
    scoreInnit: ProductScoreInnit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .width(60.dp)
            .height(24.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, color = ItmColors.outline, RoundedCornerShape(16.dp))
                .background(Color.White),
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_innit),
                contentDescription = "",
                modifier = Modifier
                    .padding(start = 4.dp, end = 8.dp)
                    .size(24.dp)
                    .align(Alignment.CenterEnd),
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
                contentDescription = null,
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
                        shape = CircleShape,
                    )
                    .size(24.dp)
                    .wrapContentHeight(),
            )
        }
    }
}

@ComposePackagePrivate
@Composable
fun DescriptionRow(
    state: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit,
    listActionsOverflow: ArrayList<Pair<String, () -> Unit>> = arrayListOf(),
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
                    .padding(top = 8.dp),
            )
            @Suppress("ComplexCondition")
            if (renderingMode == CellProductCartRendering.CART && isAvailable &&
                hasComment && !isMarketPlace
            ) {
                Icon(
                    painterResource(id = R.drawable.ic_product_comment),
                    contentDescription = null,
                    modifier = Modifier.padding(top = 12.dp, start = 8.dp),
                )
            }

            if (!(renderingMode == CellProductCartRendering.CART && !isAvailable)) {
                Actions(state, listener, listActionsOverflow.toList())
            }
        }
    }
}

@ComposePackagePrivate
@Composable
fun Description(
    brand: String?,
    label: String,
    conditioning: String?,
    modifier: Modifier = Modifier,
    isAvailable: Boolean = true,
) {
    Column(modifier = modifier) {
        // Brand and Label
        BrandAndLabel(brand = brand, label = label, isAvailable = isAvailable)

        // conditionning
        conditioning?.let {
            Text(
                text = it,
                color = grey400,
                fontFamily = opensansFont,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
        }
    }
}

@ComposePackagePrivate
@Composable
private fun BrandAndLabel(
    brand: String?,
    label: String,
    modifier: Modifier = Modifier,
    isAvailable: Boolean = true,
) {
    val colorText = if (isAvailable) defaultTextColor else grey400
    Column(modifier = modifier.fillMaxWidth()) {
        if (brand != null) {
            Text(
                text = brand,
                color = colorText,
                overflow = TextOverflow.Ellipsis,
                fontSize = 14.sp,
                lineHeight = 12.sp,
                fontFamily = opensansFont,
                fontWeight = FontWeight.Bold,
                modifier = modifier,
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
            modifier = modifier,
        )
    }
}

@ComposePackagePrivate
@Composable
fun Actions(
    state: CellProductUiState,
    listener: (CellProductActions, CellProductUiState) -> Unit,
    listActionsOverflow: List<Pair<String, () -> Unit>>,
    modifier: Modifier = Modifier,
) {
    state.apply {
        when {
            renderingMode in listOf(
                CellProductCartRendering.SHELF,
                CellProductCartRendering.SLIDER,
            ) && !isMarketPlace && shoppingListAllowed && idProduit.isNotBlank() -> Image(
                painter = painterResource(id = R.drawable.ic_add_to_list),
                contentDescription = stringResource(
                    R.string.product_details_add_to_list_image_content_description,
                ),
                modifier = modifier
                    .size(48.dp)
                    .clickable {
                        listener.invoke(CellProductActions.SHOPPING_LIST, state)
                    }
                    .padding(start = 10.dp, end = 8.dp, top = 8.dp, bottom = 10.dp),
            )

            listActionsOverflow.isEmpty() || renderingMode == CellProductCartRendering.CART && isMarketPlace -> Spacer(
                modifier = modifier.width(8.dp),
            )

            else -> MoreMenu(actions = listActionsOverflow.toList(), modifier = modifier)
        }
    }
}

@ComposePackagePrivate
@Composable
fun MarketPlaceSeller(
    seller: String,
) {
    Text(
        text = buildAnnotatedString {
            withStyle(style = SpanStyle(color = grey600)) {
                append(stringResource(R.string.product_cell_mkp_seller_prefix))
                // Trailing space are trimed from xml.
                append(" ")
            }

            withStyle(style = SpanStyle(color = ItmColors.primary, fontWeight = FontWeight.W700)) {
                append(seller)
            }
        },
        style = mkpR12,
    )
}

@Composable
fun MarketPlaceDelivery(
    text: String,
) {
    Text(
        text = text,
        style = mkpR12,
        color = grey600,
    )
}

@ComposePackagePrivate
@Composable
fun CartMarketPlaceSeller(
    seller: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = buildAnnotatedString {
            withStyle(style = SpanStyle(color = defaultTextColor)) {
                append(stringResource(R.string.product_cell_mkp_seller_prefix))
                // Trailing space are trimed from xml.
                append(" ")
            }

            withStyle(style = SpanStyle(color = ItmColors.primary)) {
                append(seller)
            }
        },
        fontSize = 12.sp,
        fontFamily = opensansFont,
        fontWeight = FontWeight.Normal,
        modifier = modifier,
    )
}

@Composable
fun CartMarketPlaceDelivery(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        fontSize = 12.sp,
        color = defaultTextColor,
        fontFamily = opensansFont,
        fontWeight = FontWeight.Normal,
        modifier = modifier,
    )
}

fun CellProductUiState.shouldDisplayPrice(): Boolean {
    val renderingModeValid = renderingMode != CellProductCartRendering.ALTERNATIVES_HISTORY
    return isAvailable && renderingModeValid && price != null
}

enum class CellProductCartRendering {
    NONE, SHELF, CART, ALTERNATIVES_PREVIEW, ALTERNATIVES_HISTORY, HISTORY, CUMBERSOME,
    SCAN_HISTORY, SLIDER, QUADRIPTIQUE_SLIDER, END_CAPS_SUMMARY, END_CAPS_LIST
}

enum class CellProductActions {
    PRODUCT, SHOPPING_LIST, ADD_CART, ADD_CART_QUANTITY, ALTERNATIVES, DELETE, COMMENT
}

val CART_PICTO_HEIGHT = 24.dp
val PICTO_SIZE = 24.dp
val COLLECTOR_WIDTH = 24.dp

val NEW_IMAGE_SIZE = 140.dp
val OLD_IMAGE_SIZE = 100.dp
