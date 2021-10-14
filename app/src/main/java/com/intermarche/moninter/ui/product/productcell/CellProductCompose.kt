package com.intermarche.moninter.ui.compose

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.*
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.domain.product.*
import com.intermarche.moninter.domain.product.details.ProductScoreInnit
import com.intermarche.moninter.domain.product.details.isAvoidableScore
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.product.formattedScore
import com.intermarche.moninter.ui.product.getScoreColor
import com.intermarche.moninter.ui.shared.composable.*
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.composable.LoadImage
import com.intermarche.moninter.utils.PriceFormatter
import java.util.*
import kotlin.collections.ArrayList

@Preview
@Composable
fun PreviewLists() {
    ListCellProducts(listProducts = listPreviewCells, isUserConnected = true, listener = listenerCell)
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
            Divider(color = colorResource(id = R.color.light_grey))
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
    Row(
        modifier = Modifier
                .background(Color.White)
                .fillMaxWidth()
                .clickable { listener.invoke(CellProductActions.PRODUCT, cellModel) }
    ) {
        ConstraintLayout(modifier = Modifier.fillMaxWidth()) {
            val (image, textContent, catRef) = createRefs()

            // PRODUCT IMAGE
            CreateImageProduct(this, cellModel, image)

            // PRODUCT CATEGORY
            Text(
                text = cellModel.product.category ?: "",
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
            cellModel.product.toVolumeLabel()?.let {
                CreateVolumeContent(this, it, image)
            }

            // PRODUCT SCORE INNIT
            cellModel.product.getScoreInnit()?.let {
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
            CreateBasicProductInfos(cellModel, textModifier, showPromos)

            // Barrier used to detect the lowest view available, to anchor the cart on it
            val bottomBarrier = createBottomBarrier(textContent, image, catRef)

            val boxModifier = Modifier
                    .constrainAs(createRef()) {
                        top.linkTo(parent.top, margin = DP_8)
                        end.linkTo(parent.end, margin = DP_8)
                    }
                    .fillMaxWidth()

            // OVERFLOW WITH SHOPPING LIST AND ITEM DELETION
            CreateOverflowContent(
                cellModel,
                boxModifier,
                isUserConnected,
                listener,
                listActionsOverflow
            )

            // CART MANAGER
            CreateCartContent(this, cellModel, bottomBarrier, listener, cartRendering)

            // BASE PRICE, ACTUAL PRICE, UNIT PRICE
            if (cartRendering != CellProductCartRendering.ALTERNATIVES_HISTORY) {
                CreatePriceContent(this, cellModel, bottomBarrier)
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
        Text(text = volume,
            textAlign = TextAlign.Center,
            fontFamily = RegularIntermarche,
            fontSize = 10.sp,
            modifier = Modifier
                .constrainAs(createRef()) {
                    start.linkTo(image.start)
                    bottom.linkTo(image.bottom, margin = 8.dp)
                }
                .width(40.dp)
                .border(1.dp, color = Color.Black, RoundedCornerShape(4.dp))
                .padding(vertical = 2.dp))
    }
}

@Composable
fun CreateImageProduct(
    constraintLayoutScope: ConstraintLayoutScope,
    cellModel: CellProductModel,
    image: ConstrainedLayoutReference
) {
    constraintLayoutScope.apply {
        val modifierPicture = Modifier
            .constrainAs(image) {
                top.linkTo(parent.top, margin = 32.dp)
                start.linkTo(parent.start, margin = DP_16)
            }
            .width(100.dp)
            .height(100.dp)
            .padding(bottom = DP_4, top = DP_8)
        LoadImage(
            modifier = modifierPicture,
            url = cellModel.product.imageUrl,
            placeholderRes = R.drawable.bg_product_placeholder,
                errorRes = R.drawable.ic_product_error
        )

        if (!cellModel.product.isAvailable) {
            Text(text = stringResource(id = R.string.delivery_slot_picker_list_header_unavailable),
                textAlign = TextAlign.Center,
                fontFamily = RegularOpen,
                fontSize = 12.sp,
                modifier = Modifier
                    .constrainAs(createRef()) {
                        top.linkTo(image.top)
                        start.linkTo(image.start)
                        end.linkTo(image.end)
                        bottom.linkTo(image.bottom)
                    }
                    .background(
                        color = colorResource(id = R.color.white_unavailable),
                        RoundedCornerShape(4.dp)
                    )
                    .padding(4.dp))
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
    } ?: Color.Red

    scope.apply {
        val (colorCircle) = createRefs()
        Divider(
            color = innitColor, modifier = Modifier
                .width(DP_4)
                .constrainAs(createRef()) {
                    top.linkTo(parent.top)
                    start.linkTo(parent.start)
                    bottom.linkTo(parent.bottom)
                    height = Dimension.fillToConstraints
                }
        )

        Row(horizontalArrangement = Arrangement.End,
            modifier = Modifier
                .width(60.dp)
                .height(24.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(
                    1.dp,
                    color = colorResource(id = R.color.comment_separator),
                    RoundedCornerShape(16.dp)
                )
                .background(Color.White)
                .padding(end = 8.dp)
                .constrainAs(createRef()) {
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
                    .background(colorResource(id = R.color.red_innit_avoid))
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
                    fontFamily = boldOpen,
                    fontSize = 12.sp,
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}


@Composable
fun CreateBasicProductInfos(
        cellModel: CellProductModel,
        modifier: Modifier,
        showPromos: Boolean
) {
    val colorText =
        if (cellModel.product.isAvailable) colorResource(id = R.color.black)
        else colorResource(id = R.color.text_light_shade)

    val brandAndLabel = buildAnnotatedString {
        var regularFontInitialPos = 0
        cellModel.product.brand?.let {
            append(it)
            addStyle(
                SpanStyle(color = colorText, fontFamily = boldOpen),
                start = 0,
                end = it.length
            )
            append(" - ")
            regularFontInitialPos = it.length + 1
        }
        append(cellModel.product.label)
        addStyle(
            SpanStyle(color = colorText, fontFamily = RegularOpen),
            start = regularFontInitialPos,
            end = this.length
        )
    }
    Column(modifier = modifier) {
        Text(text = brandAndLabel, color = colorText)
        cellModel.product.conditioning?.let {
            Text(text = it, color = colorText, fontFamily = RegularOpen, fontSize = 14.sp)
        }
        Text(
            text = cellModel.productOrigin,
            color = colorText,
            fontFamily = RegularOpen,
            fontSize = 18.sp
        )
        Spacer(modifier = Modifier.height(DP_4))

        // PRODUCTS QUALITY PICTOS
        CreatePictos(cellModel)
        Spacer(modifier = Modifier.height(DP_8))

        if (showPromos) {
           // PRODUCT BENEFITS
            CreateBenefits(cellModel)
        }

    }
}

@Composable
fun CreatePictos(cellModel: CellProductModel) {
    cellModel.product.pictograms.firstOrNull { it.idCategory == Product.Pictogram.CategoryType.QUALITY.id }?.imageUrl?.let {
        val modifierPicto = Modifier
            .width(32.dp)
            .height(DP_24)
        LoadImage(
            modifier = modifierPicto,
            url = it,
            grayScale = !cellModel.product.isAvailable
        )
    } ?: run {
        Spacer(modifier = Modifier.height(DP_24))
    }
}

@Composable
fun CreateBenefits(cellModel: CellProductModel) {
    cellModel.benefit?.let { benefit ->
        Card(backgroundColor = Color(benefit.backgroundTint), elevation = 0.dp) {
            CreateBenefitText(cellProductModel = cellModel)
        }
    }
}

@Composable
fun CreateBenefitText(cellProductModel: CellProductModel) {
    val unsafeBenefit = cellProductModel.product.benefit
    unsafeBenefit?.let { benefit ->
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
                            color = Color.White, fontFamily = boldIntermarche,
                            modifier = Modifier.weight(3f)
                    )
                    AutoSizeText(
                            text = stringResource(id = R.string.benefit_immediate_reduction_text),
                            color = Color.White, fontFamily = boldIntermarche,
                            modifier = Modifier.weight(3f)
                    )
                }
                is LoyaltyCardBenefit -> {
                    AutoSizeText(
                            text = FormatBenefitLefText(benefit.type, benefit.value ?: benefit.amount),
                            color = Color.White, fontFamily = boldIntermarche,
                            modifier = Modifier.weight(3f)
                    )
                    AutoSizeText(
                            text = "en avantage\ncarte".uppercase(),
                            color = Color.White, fontFamily = boldIntermarche,
                            modifier = Modifier.weight(4f)
                    )
                }
                is BundleDiscount -> {
                    val bundleTextColor = colorResource(id = R.color.benefit_bundle_discount_highlight_text)
                    val textamount = buildAnnotatedString {
                        withStyle(style = SpanStyle(color = Color.White)) {
                            append("SUR LE\n")
                        }
                        withStyle(style = SpanStyle(color = bundleTextColor)) {
                            append("${benefit.bundleSize}ÈME")
                        }
                    }

                    when (benefit.type) {
                        BundleDiscount.Type.AMOUNT -> {
                            AutoSizeText(
                                    text = PriceFormatter.format(Locale.getDefault(), currency, benefit.value ?: benefit.amount, round = true),
                                    color = Color.White, fontFamily = boldIntermarche,
                                    modifier = Modifier.weight(1f)
                            )
                            AutoSizeText(
                                    text = textamount,
                                    fontFamily = boldIntermarche,
                                    modifier = Modifier.weight(1f)
                            )
                        }
                        BundleDiscount.Type.PERCENTAGE -> {
                            AutoSizeText(
                                    text = "-${benefit.value ?: benefit.amount}%",
                                    color = Color.White, fontFamily = boldIntermarche,
                                    modifier = Modifier.weight(1f)
                            )
                            AutoSizeText(
                                    text = textamount,
                                    fontFamily = boldIntermarche,
                                    modifier = Modifier.weight(1f)
                            )
                        }
                        BundleDiscount.Type.UNIT -> {
                            val leftText = buildAnnotatedString {
                                withStyle(style = SpanStyle(color = Color.White)) {
                                    append("${benefit.paidUnits}+")
                                }
                                withStyle(style = SpanStyle(color = bundleTextColor)) {
                                    append(benefit.freeUnits.toString())
                                }
                            }
                            AutoSizeText(
                                    text = leftText,
                                    fontFamily = boldIntermarche,
                                    modifier = Modifier.weight(1f)
                            )
                            AutoSizeText(
                                    text = if (benefit.freeUnits >1) LocalContext.current.resources.getString(R.string.benefit_bundle_discount_unit_text) else LocalContext.current.resources.getString(R.string.benefit_bundle_discount_unit_plurals_text),
                                    color = Color.White, fontFamily = boldIntermarche,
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
    BenefitType.PERCENTAGE -> stringResource(id = R.string.benefit_percentage_format, "${value.toInt()}")
    BenefitType.AMOUNT -> PriceFormatter.format(Locale.getDefault(), currency, value, round = true)
}

@Composable
fun CreateCartContent(
    constraintLayoutScope: ConstraintLayoutScope,
    cellModel: CellProductModel,
    barrier: ConstraintLayoutBaseScope.HorizontalAnchor,
    listener: (CellProductActions, CellProductModel) -> Unit,
    cartRendering: CellProductCartRendering
) {
    val redItmCart = colorResource(id = R.color.intermarche_basket_red)

    constraintLayoutScope.apply {

        Row(
                modifier = Modifier
                .constrainAs(createRef()) {
                    bottom.linkTo(barrier, margin = DP_4)
                    end.linkTo(parent.end, margin = DP_4)
                },
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val modifierCart = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(6.dp))

            // QUANTITY ORDERED
            if (shouldDisplayHistory(cartRendering)) {
                Column(
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                                .size(44.dp)
                                .border(1.dp, color = Color.Black, RoundedCornerShape(6.dp))) {
                    Text(
                            text = cellModel.quantityLabel,
                            textAlign = TextAlign.Center,
                            fontFamily = boldIntermarche,
                            fontSize = 14.sp,
                            modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            when (cartRendering) {
                CellProductCartRendering.CART -> {
                    if (cellModel.product.isAvailable) {
                        if (cellModel.quantity > 0) {
                            // Quantity picker case
                            Row(
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = CenterVertically,
                                    modifier = modifierCart
                                            .background(Color.White)
                                            .clickable { listener.invoke(CellProductActions.ADD_CART_QUANTITY, cellModel) }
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
                                        fontFamily = RegularOpen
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
                                            .clickable { listener.invoke(CellProductActions.ADD_CART, cellModel) }
                                            .background(redItmCart)
                            ) {
                                Image(
                                        painter = painterResource(id = R.drawable.ic_cart_add),
                                        contentDescription = "",
                                        modifier = Modifier
                                                .size(25.dp))
                            }
                        }
                    }
                }
                CellProductCartRendering.ALTERNATIVES_HISTORY,
                CellProductCartRendering.ALTERNATIVES -> {
                    if (cellModel.product.hasAlternatives == true) {
                        Row(
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = CenterVertically,
                                modifier = modifierCart
                                        .clickable { listener.invoke(CellProductActions.ALTERNATIVES, cellModel) }
                                        .alpha(if (cellModel.product.hasAlternatives == true) 1.0f else 0.0f)
                                        .background(redItmCart)
                        ) {
                            Image(
                                    painter = painterResource(id = R.drawable.ic_alternatives),
                                    contentDescription = "",
                                    modifier = Modifier
                                            .size(25.dp))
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
fun CreatePriceContent(
    constraintLayoutScope: ConstraintLayoutScope,
    cellModel: CellProductModel,
    barrier: ConstraintLayoutBaseScope.HorizontalAnchor
) {
    val redItmCart = colorResource(id = R.color.intermarche_basket_red)

    constraintLayoutScope.apply {
        if (cellModel.product.isAvailable) {
            Column(
                modifier = Modifier
                    .constrainAs(createRef()) {
                        bottom.linkTo(barrier, margin = DP_4)
                        end.linkTo(parent.end, margin = 54.dp)
                    },
                horizontalAlignment = Alignment.End
            ) {
                if (cellModel.priceOrigin != null) {
                    ConstraintLayout {
                        val oldPrice = createRef()
                        Text(
                            text = cellModel.priceOrigin.toString(),
                            fontSize = 12.sp,
                            textAlign = TextAlign.End,
                            fontFamily = RegularIntermarche,
                            modifier = Modifier.constrainAs(oldPrice) { }
                        )
                        Divider(
                            color = Color.Black, modifier = Modifier.constrainAs(createRef()) {
                                start.linkTo(oldPrice.start)
                                end.linkTo(oldPrice.end)
                                top.linkTo(oldPrice.top)
                                bottom.linkTo(oldPrice.bottom)
                                width = Dimension.fillToConstraints
                            }
                        )
                    }
                }
                if (cellModel.product.isAvailable) {
                    val colorPrice = if (cellModel.product.hasBenefit) redItmCart else Color.Black
                    Text(
                        text = cellModel.price.toString(),
                        fontSize = 18.sp,
                        color = colorPrice,
                        fontFamily = boldIntermarche
                    )
                }
                val alpha = if (cellModel.pricePerUnit != null && cellModel.product.isAvailable) {
                    1.0f
                } else {
                    0.0f
                }
                Text(
                    text = cellModel.pricePerUnit?.toString() ?: "",
                    fontSize = 10.sp,
                    fontFamily = RegularIntermarche,
                    modifier = Modifier.alpha(alpha)
                )
            }
        }
    }
}

@Composable
fun CreateOverflowContent(
    cellModel: CellProductModel,
    modifier: Modifier,
    userConnected: Boolean,
    listener: (CellProductActions, CellProductModel) -> Unit,
    listActionsOverflow: ArrayList<Pair<String, () -> Unit>>
) {
    var showMenu by remember { mutableStateOf(false) }

    val overflowActions = arrayListOf<Pair<String, () -> Unit>>()
    if (!cellModel.product.isMarketPlace && userConnected) {
        overflowActions.add(
            0,
            Pair(
                stringResource(id = R.string.scan_history_add_list),
                { listener.invoke(CellProductActions.SHOPPING_LIST, cellModel) })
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
    return cartRendering == CellProductCartRendering.HISTORY || cartRendering == CellProductCartRendering.ALTERNATIVES_HISTORY
}

enum class CellProductCartRendering {
    NONE,
    CART,
    ALTERNATIVES,
    ALTERNATIVES_HISTORY,
    HISTORY
}

enum class CellProductActions {
    PRODUCT,
    SHOPPING_LIST,
    ADD_CART,
    ADD_CART_QUANTITY,
    ALTERNATIVES,
    DELETE
}
