package com.intermarche.moninter.ui.compose

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.*
import com.intermarche.moninter.R
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.ProductScoreInnit
import com.intermarche.moninter.domain.product.details.isAvoidableScore
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.ui.product.formattedScore
import com.intermarche.moninter.ui.product.getScoreColor
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.utils.compose.LoadImage
import com.intermarche.moninter.utils.*

interface CellProductActionListener {
    fun onTileClicked(cellProductModel: CellProductModel)
    fun onRetry()
    fun onShoppingListClicked(cellProductModel: CellProductModel)
    fun onAddToCartClicked(cellProductModel: CellProductModel)
    fun onAddToCartQuantityClicked(cellProductModel: CellProductModel)
    fun onAlternativesClicked(cellProductModel: CellProductModel)
}

/**
 * @see CellProductComposePreview (not linkable since debug package)
 * for preview with meaningful data
 */

@Composable
fun LoadingProductList(loading: Boolean = true) {
    val showLoading by remember { mutableStateOf(loading) }
    if (showLoading) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(DP_2)
        ) {
            LinearProgressIndicator(
                color = colorResource(id = R.color.accent),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun EmptyStateCellList() {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .background(colorResource(id = R.color.background_grey))
            .padding(vertical = DP_12, horizontal = DP_12)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_no_product),
            contentDescription = ""
        )
        Spacer(modifier = Modifier.height(DP_16))
        Text(
            text = stringResource(id = R.string.product_scan_not_found),
            fontFamily = RegularOpen,
            fontSize = 13.sp

        )
        Spacer(modifier = Modifier.height(DP_16))
    }
}

@Composable
fun CellProduct(
    cellModel: CellProductModel,
    isUserConnected: Boolean,
    listener: CellProductActionListener,
    listActionsOverflow: ArrayList<Pair<String, () -> Unit>> = arrayListOf(),
    cartRendering: CellProductCartRendering = CellProductCartRendering.CART
) {
    Row(
        modifier = Modifier
            .background(Color.White)
            .fillMaxWidth()
            .clickable { listener.onTileClicked(cellModel) }
    ) {
        ConstraintLayout(modifier = Modifier.fillMaxWidth()) {
            val (cart, image, textContent, catRef) = createRefs()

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
                    end.linkTo(cart.start, margin = DP_4)
                    start.linkTo(image.end, margin = DP_4)
                    width = Dimension.fillToConstraints
                }
            CreateBasicProductInfos(cellModel, textModifier)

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
            CreateCartContent(this, cellModel, cart, bottomBarrier, listener, cartRendering)

            // QUANTITY ORDERED
            if (shouldDisplayHistory(cartRendering)) {
                CreateQuantityOrderedContent(this, cellModel.quantityLabel, cart)
            }

            // BASE PRICE, ACTUAL PRICE, UNIT PRICE
            if (cartRendering != CellProductCartRendering.ALTERNATIVES_HISTORY) {
                CreatePriceContent(this, cellModel, cart, bottomBarrier)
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
            R.drawable.bg_product_placeholder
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
    modifier: Modifier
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

        // PRODUCT BENEFITS
        CreateBenefits(cellModel.benefit)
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
            R.drawable.ic_qualification_placeholder,
            grayScale = !cellModel.product.isAvailable
        )
    } ?: run {
        Spacer(modifier = Modifier.height(DP_24))
    }
}

@Composable
fun CreateBenefits(benefit: UiBenefit?) {
    ConstraintLayout {
        benefit?.let { benefit ->
            Card(backgroundColor = Color(benefit.backgroundTint), elevation = 0.dp) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier
                        .width(96.dp)
                        .height(40.dp)
                        .padding(horizontal = 4.dp)
                ) {
                    Text(
                        text = benefit.leftText.toString().uppercase(),
                        textAlign = TextAlign.Center,
                        color = Color.White,
                        fontFamily = boldIntermarche,
                    )
                    Text(
                        text = benefit.rightText.toString().uppercase(),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        fontSize = 9.sp,
                        fontFamily = boldIntermarche,
                    )
                }
            }
        }
    }
}

@Composable
fun CreateCartContent(
    constraintLayoutScope: ConstraintLayoutScope,
    cellModel: CellProductModel,
    cart: ConstrainedLayoutReference,
    barrier: ConstraintLayoutBaseScope.HorizontalAnchor,
    listener: CellProductActionListener,
    cartRendering: CellProductCartRendering
) {
    val redItmCart = colorResource(id = R.color.intermarche_basket_red)

    constraintLayoutScope.apply {
        val modifierCart = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(6.dp))
            .constrainAs(cart) {
                bottom.linkTo(barrier, margin = DP_4)
                end.linkTo(parent.end, margin = DP_4)
            }

        when (cartRendering) {
            CellProductCartRendering.CART -> {
                val alphaCart = if (cellModel.product.isAvailable) 1.0f else 0.0f
                if (cellModel.quantity > 0) {
                    // Quantity picker case
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = CenterVertically,
                        modifier = modifierCart
                            .alpha(alphaCart)
                            .background(Color.White)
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
                                .clickable { listener.onAddToCartQuantityClicked(cellModel) }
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
                            .alpha(alphaCart)
                            .background(redItmCart)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_cart_add),
                            contentDescription = "",
                            modifier = Modifier
                                .clickable { listener.onAddToCartClicked(cellModel) }
                                .size(25.dp))
                    }
                }
            }
            CellProductCartRendering.ALTERNATIVES_HISTORY,
            CellProductCartRendering.ALTERNATIVES -> {
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = CenterVertically,
                    modifier = modifierCart
                        .alpha(if (cellModel.product.hasAlternatives == true) 1.0f else 0.0f)
                        .background(redItmCart)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_substitution),
                        contentDescription = "",
                        modifier = Modifier
                            .clickable { listener.onAlternativesClicked(cellModel) }
                            .size(25.dp))
                }

            }
            else -> {
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = CenterVertically,
                    modifier = modifierCart
                        .alpha(0.0f)
                ) { }
            }
        }
    }
}

@Composable
fun CreateQuantityOrderedContent(
    constraintLayoutScope: ConstraintLayoutScope,
    quantity: String,
    cart: ConstrainedLayoutReference
) {
    constraintLayoutScope.apply {
        Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .constrainAs(createRef()) {
                    end.linkTo(cart.start, margin = 8.dp)
                    bottom.linkTo(cart.bottom)
                    top.linkTo(cart.top)
                }
                .size(44.dp)
                .border(1.dp, color = Color.Black, RoundedCornerShape(6.dp))
                .padding(2.dp)) {
            Text(
                text = quantity,
                textAlign = TextAlign.Center,
                fontFamily = RegularIntermarche,
                fontSize = 14.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }

    }
}

@Composable
fun CreatePriceContent(
    constraintLayoutScope: ConstraintLayoutScope,
    cellModel: CellProductModel,
    cart: ConstrainedLayoutReference,
    barrier: ConstraintLayoutBaseScope.HorizontalAnchor
) {
    val redItmCart = colorResource(id = R.color.intermarche_basket_red)

    constraintLayoutScope.apply {
        if (cellModel.product.isAvailable) {
            Column(
                modifier = Modifier
                    .constrainAs(createRef()) {
                        bottom.linkTo(barrier, margin = DP_4)
                        end.linkTo(cart.start, margin = DP_8)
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
                    Text(
                        text = cellModel.price.toString(),
                        fontSize = 18.sp,
                        color = redItmCart,
                        fontFamily = RegularIntermarche
                    )
                }
                if (cellModel.pricePerUnit != null && cellModel.product.isAvailable) {
                    Text(
                        text = cellModel.pricePerUnit.toString(),
                        fontSize = 10.sp,
                        fontFamily = RegularIntermarche
                    )
                }
            }
        }
    }
}

@Composable
fun CreateOverflowContent(
    cellModel: CellProductModel,
    modifier: Modifier,
    userConnected: Boolean,
    listener: CellProductActionListener,
    listActionsOverflow: ArrayList<Pair<String, () -> Unit>>
) {
    var showMenu by remember { mutableStateOf(false) }

    val overflowActions = arrayListOf<Pair<String, () -> Unit>>()
    if (!cellModel.product.isMarketPlace && userConnected) {
        overflowActions.add(
            0,
            Pair(
                stringResource(id = R.string.scan_history_add_list),
                { listener.onShoppingListClicked(cellModel) })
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
