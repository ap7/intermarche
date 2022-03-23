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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstrainedLayoutReference
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.ConstraintLayoutBaseScope
import androidx.constraintlayout.compose.ConstraintLayoutScope
import androidx.constraintlayout.compose.Dimension
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.getQuantityLabel
import com.intermarche.moninter.core.toPricePerUnitLabel
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.domain.product.BenefitType
import com.intermarche.moninter.domain.product.BundleDiscount
import com.intermarche.moninter.domain.product.CurrentlyBenefit
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.benefit
import com.intermarche.moninter.domain.product.details.ProductScoreInnit
import com.intermarche.moninter.domain.product.details.isAvoidableScore
import com.intermarche.moninter.domain.product.freeUnits
import com.intermarche.moninter.domain.product.hasBenefit
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.paidUnits
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.ui.cart.decoratePriceBeforeDiscount
import com.intermarche.moninter.ui.product.formattedScore
import com.intermarche.moninter.ui.product.getScoreColor
import com.intermarche.moninter.ui.shared.composable.AutoSizeText
import com.intermarche.moninter.ui.shared.composable.DP_16
import com.intermarche.moninter.ui.shared.composable.DP_24
import com.intermarche.moninter.ui.shared.composable.DP_4
import com.intermarche.moninter.ui.shared.composable.DP_8
import com.intermarche.moninter.ui.shared.composable.ItmColors
import com.intermarche.moninter.ui.shared.composable.LoadImage
import com.intermarche.moninter.ui.shared.composable.MonInterTheme
import com.intermarche.moninter.ui.shared.composable.SmartConsoColors
import com.intermarche.moninter.ui.shared.composable.intermarcheFont
import com.intermarche.moninter.ui.shared.composable.opensansFont
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.formatOrigin
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale

@Preview
@Composable
fun PreviewLists() {
    ListCellProducts(
        listProducts = listPreviewCells,
        isUserConnected = true,
        listener = listenerCell
    )
}

@Preview
@Composable
private fun PreviewRenderings() {

    val buildCellProductModel = { renderingMode: CellProductCartRendering ->
        previewProduct1.toCellProductModelV2(
            cartRendering = renderingMode,
            quantity = 1,
            quantityLabel = "1",
            strikeThroughPrice = null
        )
    }

    MonInterTheme {
        LazyColumn {
            items(CellProductCartRendering.values()) {
                CellProduct(buildCellProductModel(it), { _, _ -> })
            }
        }
    }
}

@Composable
fun ListCellProducts(
    listProducts: List<CellProductModel>,
    isUserConnected: Boolean,
    listener: (CellProductActions, CellProductModel) -> Unit
) {
    LazyColumn {
        items(listProducts) { product ->
            CellProduct(
                cellModel = product,
                isUserConnected = isUserConnected,
                listener = listener
            )
            Divider(color = ItmColors.grey50)
        }
    }
}

@Composable
fun CellProduct(
    cellModel: CellProductModel,
    isUserConnected: Boolean,
    listener: (CellProductActions, CellProductModel) -> Unit,
    listActionsOverflow: ArrayList<Pair<String, () -> Unit>> = arrayListOf(),
    cartRendering: CellProductCartRendering = CellProductCartRendering.CART,
    showPromos: Boolean = true
) {
    CellProduct(
        cellModel = cellModel.product.toCellProductModelV2(
            cartRendering = cartRendering,
            quantityLabel = cellModel.quantityLabel,
            quantity = cellModel.quantity,
            isUserConnected = isUserConnected,
            strikeThroughPrice = cellModel.priceOrigin?.toString()
        ),
        listener = { action, _ -> listener(action, cellModel) },
        listActionsOverflow = listActionsOverflow
    )
}

@Composable
fun CellProductReadOnly(
    item: ShoppingCart.Item,
    cartRendering: CellProductCartRendering = CellProductCartRendering.CUMBERSOME
) {
    CellProduct(
        cellModel = item.product.toCellProductModelV2(
            cartRendering = cartRendering,
            quantityLabel = item.getQuantityLabel(countryLocale),
            quantity = item.quantityIncrementCount,
            strikeThroughPrice = item.decoratePriceBeforeDiscount(countryLocale, currency)
                ?.toString()
        ),
        listener = { _, _ -> }
    )
}

fun Product.toCellProductModelV2(
    cartRendering: CellProductCartRendering,
    quantityLabel: String,
    quantity: Int,
    strikeThroughPrice: String?,
    isUserConnected: Boolean = false
): CellProductModelV2 {
    return CellProductModelV2(
        renderingMode = cartRendering,
        imageUrl = imageUrl,
        isAvailable = isAvailable,
        category = category ?: "",
        volumeLabel = toVolumeLabel(),
        scoreInnit = getScoreInnit(),
        brand = brand,
        label = label,
        conditioning = conditioning,
        productOrigin = productOrigin.formatOrigin(),
        pictogramUrl = pictograms.firstOrNull {
            it.idCategory == Product.Pictogram.CategoryType.QUALITY.id
        }?.imageUrl,
        benefit = benefit,
        isUserConnected = isUserConnected,
        isMarketPlace = isMarketPlace,
        hasAlternatives = hasAlternatives ?: false,
        quantityLabel = quantityLabel,
        quantity = quantity,
        price = ProductPriceModel(
            hasBenefit = hasBenefit,
            price = PriceFormatter.format(price = price),
            strikeThroughPrice = strikeThroughPrice,
            pricePerUnit = toPricePerUnitLabel(countryLocale)
        )
    )
}

data class CellProductModelV2(
    val renderingMode: CellProductCartRendering,
    val imageUrl: String?,
    val isAvailable: Boolean,
    val category: String,
    val volumeLabel: String?,
    val scoreInnit: ProductScoreInnit?,
    val brand: String?,
    val label: String,
    val conditioning: String?,
    val productOrigin: String,
    val pictogramUrl: String?,

    val benefit: Benefit?,
    val isMarketPlace: Boolean,
    val hasAlternatives: Boolean,
    val quantityLabel: String,
    val isUserConnected: Boolean,
    val quantity: Int,

    val price: ProductPriceModel?,
)

data class ProductPriceModel(
    val hasBenefit: Boolean,
    val price: String,
    val strikeThroughPrice: String?,
    val pricePerUnit: String?
)

@Composable
fun CellProduct(
    cellModel: CellProductModelV2,
    listener: (CellProductActions, CellProductModelV2) -> Unit,
    listActionsOverflow: ArrayList<Pair<String, () -> Unit>> = arrayListOf(),
) {
    Row(
        modifier = Modifier
            .background(ItmColors.white)
            .fillMaxWidth()
            .clickable { listener.invoke(CellProductActions.PRODUCT, cellModel) }
    ) {
        ConstraintLayout(modifier = Modifier.fillMaxWidth()) {
            val (image, textContent, catRef, box) = createRefs()

            // PRODUCT IMAGE
            ProductImage(
                imageUrl = cellModel.imageUrl,
                isAvailable = cellModel.isAvailable,
                modifier = Modifier
                    .constrainAs(image) {
                        top.linkTo(parent.top, margin = 32.dp)
                        start.linkTo(parent.start, margin = DP_16)
                    }
                    .padding(bottom = DP_4, top = DP_8)
            )

            // PRODUCT CATEGORY
            Text(
                text = cellModel.category,
                modifier = Modifier
                    .padding(bottom = DP_4)
                    .constrainAs(catRef) {
                        top.linkTo(image.bottom)
                        start.linkTo(image.start)
                        end.linkTo(image.end)
                    },
                fontSize = 10.sp
            )

            // PRODUCT VOLUME
            cellModel.volumeLabel?.let {
                CreateVolumeContent(this, it, image)
            }

            // PRODUCT SCORE INNIT
            cellModel.scoreInnit?.let {
                CreateInnitContent(scope = this, it)
            }

            // PRODUCT LABEL BRAND CONDITIONING ORIGIN
            // FURTHER CALLS PICTOS AND BENEFITS
            val textModifier = Modifier
                .padding(bottom = DP_4)
                .constrainAs(textContent) {
                    top.linkTo(parent.top, margin = DP_8)
                    end.linkTo(parent.end, margin = 48.dp)
                    start.linkTo(image.end, margin = DP_4)
                    width = Dimension.fillToConstraints
                }
            CreateBasicProductInfos(cellModel, textModifier)

            // Barrier used to detect the lowest view available, to anchor the cart on it
            val bottomBarrier = createBottomBarrier(textContent, image, catRef)

            val boxModifier = Modifier
                .constrainAs(box) {
                    top.linkTo(parent.top, margin = DP_8)
                    end.linkTo(parent.end, margin = DP_8)
                }
                .fillMaxWidth()

            // OVERFLOW WITH SHOPPING LIST AND ITEM DELETION
            CreateOverflowContent(
                cellModel,
                listener,
                listActionsOverflow,
                boxModifier
            )

            // CART MANAGER
            CreateCartContent(this, cellModel, bottomBarrier, listener)

            // BASE PRICE, ACTUAL PRICE, UNIT PRICE
            if (cellModel.isAvailable &&
                cellModel.renderingMode != CellProductCartRendering.ALTERNATIVES_HISTORY &&
                cellModel.price != null
            ) {
                CreatePriceContent(
                    this,
                    cellModel.price,
                    bottomBarrier
                )
            }
        }
    }
}

@Composable
fun CreateVolumeContent(
    constraintLayoutScope: ConstraintLayoutScope,
    volume: String,
    image: ConstrainedLayoutReference
) {
    constraintLayoutScope.apply {
        val volumeRef = createRef()
        Text(
            text = volume,
            textAlign = TextAlign.Center,
            fontFamily = intermarcheFont,
            fontWeight = FontWeight.Normal,
            fontSize = 10.sp,
            modifier = Modifier
                .constrainAs(volumeRef) {
                    start.linkTo(image.start)
                    bottom.linkTo(image.bottom, margin = 8.dp)
                }
                .width(40.dp)
                .border(1.dp, color = ItmColors.grey900, RoundedCornerShape(4.dp))
                .padding(vertical = 2.dp)
        )
    }
}

@Composable
fun ProductImage(
    imageUrl: String?,
    isAvailable: Boolean = true,
    size: Dp = 100.dp,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
    ) {
        LoadImage(
            url = imageUrl,
            placeholderRes = R.drawable.bg_product_placeholder,
            errorRes = R.drawable.ic_product_error,
            modifier = Modifier.size(size)
        )

        if (!isAvailable) {
            Text(
                text = stringResource(id = R.string.delivery_slot_picker_list_header_unavailable),
                fontFamily = opensansFont,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                modifier = Modifier
                    .background(
                        color = ItmColors.shadeWhite75,
                        RoundedCornerShape(4.dp)
                    )
                    .padding(4.dp)
            )
        }
    }
}

@Composable
fun CreateInnitContent(
    scope: ConstraintLayoutScope,
    scoreInnit: ProductScoreInnit,
) {
    val innitColor = scoreInnit.getScoreColor()?.let {
        Color(it)
    } ?: SmartConsoColors.redInnitAvoid()

    scope.apply {
        val (colorCircle, verticalBar, chip) = createRefs()
        Divider(
            color = innitColor,
            modifier = Modifier
                .width(DP_4)
                .constrainAs(verticalBar) {
                    top.linkTo(parent.top)
                    start.linkTo(parent.start)
                    bottom.linkTo(parent.bottom)
                    height = Dimension.fillToConstraints
                }
        )

        Row(
            horizontalArrangement = Arrangement.End,
            modifier = Modifier
                .width(60.dp)
                .height(24.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(
                    1.dp,
                    color = ItmColors.grey200,
                    RoundedCornerShape(16.dp)
                )
                .background(ItmColors.white)
                .padding(end = 8.dp)
                .constrainAs(chip) {
                    top.linkTo(colorCircle.top)
                    start.linkTo(colorCircle.start)
                }
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_innit),
                contentDescription = "",
                modifier = Modifier
                    .width(DP_24)
                    .height(DP_24)
            )
        }

        if (scoreInnit.isAvoidableScore()) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(SmartConsoColors.redInnitAvoid())
                    .constrainAs(colorCircle) {
                        top.linkTo(parent.top, margin = DP_8)
                        start.linkTo(parent.start, margin = DP_8)
                    }
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_avoid),
                    contentDescription = null,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(innitColor)
                    .constrainAs(colorCircle) {
                        top.linkTo(parent.top, margin = DP_8)
                        start.linkTo(parent.start, margin = DP_8)
                    }
            ) {
                Text(
                    text = scoreInnit.formattedScore(),
                    fontFamily = opensansFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = ItmColors.white,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

@Composable
fun CreateBasicProductInfos(
    cellModel: CellProductModelV2,
    modifier: Modifier
) {
    val colorText = if (cellModel.isAvailable) ItmColors.grey900 else ItmColors.grey400

    Column(modifier = modifier) {
        Description(
            brand = cellModel.brand,
            label = cellModel.label,
            conditioning = cellModel.conditioning,
            isAvailable = cellModel.isAvailable
        )

        Text(
            text = cellModel.productOrigin,
            color = colorText,
            fontFamily = opensansFont,
            fontWeight = FontWeight.Normal,
            fontSize = 18.sp
        )
        Spacer(modifier = Modifier.height(DP_4))

        // PRODUCTS QUALITY PICTOS
        CreatePictos(cellModel.pictogramUrl, cellModel.isAvailable)
        Spacer(modifier = Modifier.height(DP_8))

        if (cellModel.renderingMode != CellProductCartRendering.ALTERNATIVES_HISTORY &&
            cellModel.benefit != null
        ) {
            // PRODUCT BENEFITS
            CreateBenefits(cellModel.benefit)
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
                color = ItmColors.grey400,
                fontFamily = opensansFont,
                fontWeight = FontWeight.Normal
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
    val colorText = if (isAvailable) ItmColors.grey900 else ItmColors.grey400

    val brandAndLabel = buildAnnotatedString {
        var regularFontInitialPos = 0
        brand?.let {
            append(it)
            addStyle(
                SpanStyle(
                    color = colorText,
                    fontFamily = opensansFont,
                    fontWeight = FontWeight.Bold
                ),
                start = 0,
                end = it.length
            )
            append(" - ")
            regularFontInitialPos = it.length + 1
        }
        append(label)
        addStyle(
            SpanStyle(color = colorText, fontFamily = opensansFont, fontWeight = FontWeight.Normal),
            start = regularFontInitialPos,
            end = this.length
        )
    }
    Text(
        text = brandAndLabel,
        color = colorText,
        modifier = modifier
    )
}

@Composable
fun CreatePictos(pictogramUrl: String?, isAvailable: Boolean) {
    pictogramUrl?.let {
        val modifierPicto = Modifier
            .width(32.dp)
            .height(DP_24)
        LoadImage(
            modifier = modifierPicto,
            url = it,
            R.drawable.ic_qualification_placeholder,
            grayScale = !isAvailable
        )
    } ?: run {
        Spacer(modifier = Modifier.height(DP_24))
    }
}

@Composable
fun CreateBenefits(benefit: Benefit) {
    Card(
        backgroundColor = when (benefit) {
            is ImmediateReduction -> ItmColors.red500
            is LoyaltyCardBenefit -> ItmColors.conifer500
            is BundleDiscount -> ItmColors.purple500
            is CurrentlyBenefit -> ItmColors.shadeWhite75
            else -> ItmColors.grey200
        },
        elevation = 0.dp
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .width(96.dp)
                .height(40.dp)
                .padding(horizontal = 4.dp)
        ) {
            when (benefit) {
                is ImmediateReduction -> {
                    AutoSizeText(
                        text = FormatBenefitLefText(benefit.type, benefit.value ?: benefit.amount),
                        color = ItmColors.white,
                        fontFamily = intermarcheFont,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(3f)
                    )
                    AutoSizeText(
                        text = stringResource(id = R.string.benefit_immediate_reduction_text),
                        color = ItmColors.white,
                        fontFamily = intermarcheFont,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(3f)
                    )
                }
                is LoyaltyCardBenefit -> {
                    AutoSizeText(
                        text = FormatBenefitLefText(benefit.type, benefit.value ?: benefit.amount),
                        color = ItmColors.white,
                        fontFamily = intermarcheFont,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(3f)
                    )
                    AutoSizeText(
                        text = "en avantage\ncarte".uppercase(),
                        color = ItmColors.white,
                        fontFamily = intermarcheFont,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(4f)
                    )
                }
                is BundleDiscount -> {
                    val bundleTextColor = ItmColors.yellow500
                    val textamount = buildAnnotatedString {
                        withStyle(style = SpanStyle(color = ItmColors.white)) {
                            append("SUR LE\n")
                        }
                        withStyle(style = SpanStyle(color = bundleTextColor)) {
                            append("${benefit.bundleSize}ÈME")
                        }
                    }

                    when (benefit.type) {
                        BundleDiscount.Type.AMOUNT -> {
                            AutoSizeText(
                                text = PriceFormatter.format(
                                    countryLocale,
                                    currency,
                                    benefit.value ?: benefit.amount,
                                    round = true
                                ),
                                color = ItmColors.white,
                                fontFamily = intermarcheFont,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            AutoSizeText(
                                text = textamount,
                                fontFamily = intermarcheFont,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        BundleDiscount.Type.PERCENTAGE -> {
                            AutoSizeText(
                                text = "-${benefit.value ?: benefit.amount}%",
                                color = ItmColors.white,
                                fontFamily = intermarcheFont,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            AutoSizeText(
                                text = textamount,
                                fontFamily = intermarcheFont,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        BundleDiscount.Type.UNIT -> {
                            val leftText = buildAnnotatedString {
                                withStyle(style = SpanStyle(color = ItmColors.white)) {
                                    append("${benefit.paidUnits}+")
                                }
                                withStyle(style = SpanStyle(color = bundleTextColor)) {
                                    append(benefit.freeUnits.toString())
                                }
                            }
                            AutoSizeText(
                                text = leftText,
                                fontFamily = intermarcheFont,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            AutoSizeText(
                                text = if (benefit.freeUnits > 1)
                                    LocalContext.current.resources.getString(
                                        R.string.benefit_bundle_discount_unit_text
                                    ) else
                                    LocalContext.current.resources.getString(
                                        R.string.benefit_bundle_discount_unit_plurals_text
                                    ),
                                color = ItmColors.white,
                                fontFamily = intermarcheFont,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormatBenefitLefText(type: BenefitType, value: Double): String = when (type) {
    BenefitType.PERCENTAGE -> stringResource(
        id = R.string.benefit_percentage_format,
        "${value.toInt()}"
    )
    BenefitType.AMOUNT -> PriceFormatter.format(countryLocale, currency, value, round = true)
}

@Composable
fun CreateCartContent(
    constraintLayoutScope: ConstraintLayoutScope,
    cellModel: CellProductModelV2,
    barrier: ConstraintLayoutBaseScope.HorizontalAnchor,
    listener: (CellProductActions, CellProductModelV2) -> Unit
) {
    val redItmCart = ItmColors.red500

    constraintLayoutScope.apply {
        val cartRef = createRef()
        Row(
            modifier = Modifier
                .constrainAs(cartRef) {
                    bottom.linkTo(barrier, margin = DP_4)
                    end.linkTo(parent.end, margin = DP_4)
                },
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val modifierCart = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(6.dp))

            // QUANTITY ORDERED
            if (shouldDisplayHistory(cellModel.renderingMode)) {
                QuantityOrdered(cellModel.quantityLabel)
            }

            when (cellModel.renderingMode) {
                CellProductCartRendering.CART -> {
                    if (cellModel.isAvailable) {
                        if (cellModel.quantity > 0) {
                            // Quantity picker case
                            Row(
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = CenterVertically,
                                modifier = modifierCart
                                    .background(ItmColors.white)
                                    .clickable {
                                        listener.invoke(
                                            CellProductActions.ADD_CART_QUANTITY,
                                            cellModel
                                        )
                                    }
                                    .border(
                                        2.dp,
                                        color = redItmCart,
                                        RoundedCornerShape(6.dp)
                                    )
                            ) {
                                Text(
                                    text = cellModel.quantityLabel,
                                    color = redItmCart,
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.End,
                                    fontFamily = opensansFont, fontWeight = FontWeight.Normal
                                )
                                Image(
                                    painter = painterResource(id = R.drawable.ic_up_down),
                                    contentDescription = "",
                                    modifier = Modifier
                                        .width(10.dp)
                                        .height(25.dp)
                                )
                            }
                        } else {
                            // Regular add to cart
                            Row(
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = CenterVertically,
                                modifier = modifierCart
                                    .clickable {
                                        listener.invoke(
                                            CellProductActions.ADD_CART,
                                            cellModel
                                        )
                                    }
                                    .background(redItmCart)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_cart_add),
                                    contentDescription = "",
                                    modifier = Modifier
                                        .size(25.dp)
                                )
                            }
                        }
                    } else {
                        Row(
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = CenterVertically,
                            modifier = modifierCart
                                .clickable {
                                    listener.invoke(
                                        CellProductActions.ALTERNATIVES,
                                        cellModel
                                    )
                                }
                                .background(redItmCart)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_substitution),
                                contentDescription = "",
                                modifier = Modifier
                                    .size(24.dp)
                            )
                        }
                    }
                }
                CellProductCartRendering.ALTERNATIVES_HISTORY,
                CellProductCartRendering.ALTERNATIVES -> {
                    if (cellModel.hasAlternatives) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = CenterVertically,
                            modifier = modifierCart
                                .clickable {
                                    listener.invoke(
                                        CellProductActions.ALTERNATIVES,
                                        cellModel
                                    )
                                }
                                .alpha(if (cellModel.hasAlternatives) 1.0f else 0.0f)
                                .background(redItmCart)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_alternatives),
                                contentDescription = "",
                                modifier = Modifier
                                    .size(25.dp)
                            )
                        }
                    }
                }
                else -> {
                }
            }
        }
    }
}

@Composable
fun QuantityOrdered(
    quantityLabel: String,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .size(40.dp)
            .background(ItmColors.grey50)
            .border(
                1.dp,
                color = ItmColors.grey200,
                RoundedCornerShape(6.dp)
            )
    ) {
        Text(
            text = quantityLabel,
            textAlign = TextAlign.Center,
            fontFamily = opensansFont, fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun CreatePriceContent(
    constraintLayoutScope: ConstraintLayoutScope,
    priceModel: ProductPriceModel,
    barrier: ConstraintLayoutBaseScope.HorizontalAnchor
) {
    val redItmCart = ItmColors.red500

    constraintLayoutScope.apply {
        val columnRef = createRef()
        Column(
            modifier = Modifier
                .constrainAs(columnRef) {
                    bottom.linkTo(barrier, margin = DP_4)
                    end.linkTo(parent.end, margin = 54.dp)
                },
            horizontalAlignment = Alignment.End
        ) {
            if (priceModel.strikeThroughPrice != null) {
                ConstraintLayout {
                    val (oldPrice, strike) = createRefs()
                    Text(
                        text = priceModel.strikeThroughPrice,
                        fontSize = 12.sp,
                        textAlign = TextAlign.End,
                        fontFamily = intermarcheFont, fontWeight = FontWeight.Normal,
                        modifier = Modifier.constrainAs(oldPrice) { }
                    )
                    Divider(
                        color = ItmColors.grey900,
                        modifier = Modifier.constrainAs(strike) {
                            start.linkTo(oldPrice.start)
                            end.linkTo(oldPrice.end)
                            top.linkTo(oldPrice.top)
                            bottom.linkTo(oldPrice.bottom)
                            width = Dimension.fillToConstraints
                        }
                    )
                }
            }

            val colorPrice = if (priceModel.hasBenefit) redItmCart else ItmColors.grey900
            Text(
                text = priceModel.price,
                fontSize = 18.sp,
                color = colorPrice,
                fontFamily = intermarcheFont, fontWeight = FontWeight.Bold
            )

            val alpha = if (priceModel.pricePerUnit != null) {
                1.0f
            } else {
                0.0f
            }
            Text(
                text = priceModel.pricePerUnit ?: "",
                fontSize = 10.sp,
                fontFamily = intermarcheFont, fontWeight = FontWeight.Normal,
                modifier = Modifier.alpha(alpha)
            )
        }
    }
}

@Composable
fun CreateOverflowContent(
    cellModel: CellProductModelV2,
    listener: (CellProductActions, CellProductModelV2) -> Unit,
    listActionsOverflow: ArrayList<Pair<String, () -> Unit>>,
    modifier: Modifier
) {
    var showMenu by remember { mutableStateOf(false) }

    val overflowActions = arrayListOf<Pair<String, () -> Unit>>()
    if (!cellModel.isMarketPlace && cellModel.isUserConnected) {
        overflowActions.add(
            0,
            Pair(
                stringResource(id = R.string.scan_history_add_list),
                { listener.invoke(CellProductActions.SHOPPING_LIST, cellModel) }
            )
        )
    }
    overflowActions.addAll(listActionsOverflow)

    if (overflowActions.isNotEmpty()) {
        Box(modifier) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_more),
                    contentDescription = "",
                    modifier = Modifier
                        .width(DP_24)
                        .height(DP_24)
                        .clickable {
                            showMenu = true
                        }
                )

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    overflowActions.forEach { item ->
                        DropdownMenuItem(onClick = {
                            showMenu = false
                            item.second.invoke()
                        }) {
                            Text(text = item.first)
                        }
                    }
                }
            }
        }
    }
}

fun shouldDisplayHistory(cartRendering: CellProductCartRendering): Boolean {
    return cartRendering == CellProductCartRendering.HISTORY ||
        cartRendering == CellProductCartRendering.ALTERNATIVES_HISTORY ||
        cartRendering == CellProductCartRendering.CUMBERSOME
}

enum class CellProductCartRendering {
    NONE,
    CART,
    ALTERNATIVES,
    ALTERNATIVES_HISTORY,
    HISTORY,
    CUMBERSOME,
    QUANTITY_ERROR
}

enum class CellProductActions {
    PRODUCT,
    SHOPPING_LIST,
    ADD_CART,
    ADD_CART_QUANTITY,
    ALTERNATIVES,
    DELETE
}
