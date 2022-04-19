package com.intermarche.moninter.ui.mkpSellerInfo

import android.graphics.drawable.LayerDrawable
import androidx.annotation.StringRes
import androidx.appcompat.widget.AppCompatRatingBar
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ButtonDefaults.textButtonColors
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.ScrollableTabRow
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Alignment.Companion.TopStart
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.graphics.BlendModeColorFilterCompat
import androidx.core.graphics.BlendModeCompat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.mkpSellerInfo.MkpSellerInfo
import com.intermarche.moninter.domain.mkpSellerInfo.ShippingMkpSellerInfo
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.designsystem.atoms.SecondaryButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmTab
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.mkpSellerInfo.MkpSellerInfoItemConst.NUMBER_OF_REVIEW_MAX
import com.intermarche.moninter.ui.mkpSellerInfo.MkpSellerInfoItemConst.NUMBER_OF_STARS
import com.intermarche.moninter.ui.mkpSellerInfo.MkpSellerInfoItemConst.SHIPPING_STORE_CODE
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import timber.log.Timber

@Composable
fun MkpSellerInfoItem(
    mkpSellerInfoState: MkpSellerInfoState,
    seeAllReview: (Double?) -> Unit
) {
    val listState = rememberLazyListState()
    var tabIndex by remember { mutableStateOf(0) }
    val coroutineScopeScope = rememberCoroutineScope()
    val listOfTabs = mkpSellerInfoState.listOfTabs

    val indexTabs = remember {
        derivedStateOf {
            listState.firstVisibleItemIndex
        }
    }

    val firstVisibleItemInfo = remember {
        derivedStateOf {
            listState.layoutInfo.visibleItemsInfo.firstOrNull()
        }
    }

    var tabVisible by remember {
        mutableStateOf<Boolean>(false)
    }
    LaunchedEffect(key1 = firstVisibleItemInfo) {
        snapshotFlow {
            firstVisibleItemInfo.value
        }.filterNotNull()
            .filter {
                it.index == 0
            }.map {
                it.offset != 0
            }.distinctUntilChanged()
            .collect {
                Timber.e("tabvisible $it")
                tabVisible = it
            }
    }
    LaunchedEffect(indexTabs) {
        snapshotFlow { indexTabs.value }
            .filterNotNull()
            .filter { it in listOfTabs.indices }
            .distinctUntilChanged()
            .collect {
                Timber.e("index of item $it")
                tabIndex = it
            }
    }
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            state = listState
        ) {
            val mkpSellerInfo = mkpSellerInfoState.mkpSellerInfo
            val mkpSellerEvaluationList = mkpSellerInfoState.evaluationList
            if (mkpSellerInfo != null) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .padding(top = 15.dp),
                    ) {
                        CardImgSeller(mkpSellerInfo, Modifier.align(Center))
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                    Text(
                        text = mkpSellerInfo.name,
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        fontWeight = FontWeight.Bold,
                        fontFamily = intermarcheFont,
                        fontSize = 16.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        Modifier.padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = CenterVertically,
                    ) {
                        val rate = mkpSellerInfo.rate ?: 0
                        RatingBarComposable(rating = rate.toFloat(), color = R.color.yellow900)
                        Text(
                            text = "($rate/5)",
                            fontSize = 16.sp,
                            fontFamily = opensansFont,
                            modifier = Modifier.padding(start = 16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    mkpSellerInfo.evaluationsCount?.let {
                        if (it > 1) {
                            SecondaryButton(
                                label = stringResource(
                                    R.string.see_all_review_mkp_seller,
                                    it.toString()
                                ),
                                onClick = {
                                    seeAllReview(mkpSellerInfo.rate)
                                },
                                modifier = Modifier.padding(start = 16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    mkpSellerInfo.shippingCountry?.let {
                        Text(
                            text = buildAnnotatedString {
                                pushStyle(
                                    SpanStyle(
                                        color = Color.Black,
                                        fontSize = 16.sp,
                                        fontFamily = opensansFont
                                    )
                                )
                                append(
                                    stringResource(
                                        R.string.mkp_seller_country_shipping,
                                    )
                                )
                                pop()
                                pushStyle(
                                    SpanStyle(
                                        color = Color.Black,
                                        fontSize = 16.sp,
                                        fontFamily = opensansFont,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                append(" $it")
                            },
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    DividingLine()
                }
                if (mkpSellerInfo.shippingMkpSellerInfoList.isNotEmpty()) {
                    item {
                        DropDownInfo(
                            title = stringResource(R.string.mkp_seller_shipping_title)
                        ) {
                            DividingLine()
                            ShippingMethod(mkpSellerInfo.shippingMkpSellerInfoList)
                        }
                        DividingLine()
                    }
                }
                mkpSellerInfo.description?.let {
                    item {
                        DropDownInfo(
                            title = stringResource(R.string.mkp_seller_description),
                            content = {
                                DividingLine()
                                Text(
                                    it,
                                    fontFamily = opensansFont,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }

                        )
                        DividingLine()
                    }
                }
                mkpSellerInfo.returnPolicy?.let {
                    item {
                        DropDownInfo(
                            title = stringResource(R.string.mkp_seller_return_policy),
                        ) {
                            DividingLine()
                            Text(
                                it,
                                fontFamily = opensansFont,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                        DividingLine()
                    }
                }
                if (mkpSellerEvaluationList.isNotEmpty()) {
                    item {
                        DropDownInfo(
                            title = stringResource(R.string.mkp_seller_evaluation),
                        ) {
                            DividingLine()
                            Column(
                                Modifier
                                    .fillMaxSize()
                            ) {
                                mkpSellerEvaluationList.forEachIndexed { index, item ->
                                    MkpSellerReviewComposable(
                                        item,
                                        if (index == 0) Modifier.padding(
                                            top = 16.dp,
                                            start = 16.dp,
                                            end = 16.dp
                                        )
                                        else Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                                if ((mkpSellerInfo.evaluationsCount ?: 0) > NUMBER_OF_REVIEW_MAX) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 16.dp)
                                    ) {
                                        TextButton(
                                            onClick = { seeAllReview.invoke(mkpSellerInfo.rate) },
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, Color.Black),
                                            colors = textButtonColors(
                                                backgroundColor = Color.White,
                                                contentColor = Color.Black
                                            ),
                                            modifier = Modifier.align(Center)
                                        ) {
                                            Text(text = stringResource(R.string.see_more_reviews_button_text))
                                        }
                                    }
                                }
                            }
                        }
                        DividingLine()
                    }
                }
            }
        }
        AnimatedVisibility(tabVisible) {
            ScrollableTabRow(
                selectedTabIndex = tabIndex, backgroundColor = ItmColors.white,
                contentColor = ItmColors.red500,
                edgePadding = 0.dp,
                modifier = Modifier.align(TopStart)
            ) {
                listOfTabs.forEachIndexed { index, tab ->
                    ItmTab(selected = index == tabIndex, onClick = {
                        tabIndex = index
                        coroutineScopeScope.launch {
                            listState.animateScrollToItem(index)
                        }
                    }, text = stringResource(id = tab.title))
                }
            }
        }
    }
}

@Composable
fun CardImgSeller(mkpSellerInfo: MkpSellerInfo, modifier: Modifier) {
    Box(
        modifier = Modifier
            .width(200.dp)
            .height(170.dp)
            .border(1.dp, ItmColors.grey200, RoundedCornerShape(8.dp))
            .then(modifier)
    ) {

        LoadImage(
            imageUrl = mkpSellerInfo.image,
            placeHolder = R.drawable.bg_product_placeholder,
            error = R.drawable.ic_product_error,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .align(Center),
            contentScale = ContentScale.Inside,
            previewPlaceHolder = R.drawable.ic_product_error
        )
    }
}

@Composable
fun DropDownInfo(
    title: String,
    onExpended: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    var expanded by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable {
                    expanded = !expanded
                    if (expanded) onExpended?.invoke()
                }
                .padding(16.dp),
            verticalAlignment = CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween

        ) {
            Text(
                text = title,
                modifier = Modifier.weight(1.0f),
                fontSize = 16.sp,
                fontFamily = opensansFont
            )
            Icon(
                painter = painterResource(
                    id = if (expanded) R.drawable.ic_keyboard_arrow_up
                    else R.drawable.ic_keyboard_arrow_down
                ),
                contentDescription = "",
            )
        }

        AnimatedVisibility(expanded) {
            content()
        }
    }
}

@Composable
fun ShippingMethod(shippingMkpSellerInfoList: List<ShippingMkpSellerInfo>) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {

        shippingMkpSellerInfoList.forEach {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {

                Image(
                    painter = painterResource(
                        id = if (it.code != SHIPPING_STORE_CODE) R.drawable.ic_mode_de_livraison
                        else R.drawable.ic_magasin
                    ),
                    contentDescription = "",
                    modifier = Modifier
                        .width(24.dp)
                        .height(24.dp)
                )
                Text(
                    text = it.label,
                    fontSize = 14.sp,
                    fontFamily = opensansFont,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                )
            }
        }
    }
}

@Composable
fun DividingLine(thickness: Dp = 1.dp) {
    Divider(
        color = ItmColors.grey300,
        modifier = Modifier
            .fillMaxWidth(),
        thickness = thickness
    )
}

@Suppress("TooGenericExceptionCaught")
@Composable
fun RatingBarComposable(rating: Float, color: Int?, numberOfStar: Int = NUMBER_OF_STARS) {
    AndroidView(factory = { context ->
        AppCompatRatingBar(context, null, android.R.attr.ratingBarStyleSmall).apply {
            setIsIndicator(true)
            this.rating = rating
            if (color != null) {
                try {
                    (progressDrawable as LayerDrawable).getDrawable(2)
                        .colorFilter =
                        BlendModeColorFilterCompat.createBlendModeColorFilterCompat(
                            ContextCompat.getColor(context, color),
                            BlendModeCompat.SRC_ATOP
                        )
                } catch (e: Throwable) {
                    Timber.e("failed to set color ")
                }
            }
            numStars = numberOfStar
        }
    })
}

object MkpSellerInfoItemConst {
    const val NUMBER_OF_STARS = 5
    const val NUMBER_OF_REVIEW_MAX = 10
    const val SHIPPING_STORE_CODE = "RETPDV"
}

enum class TabMkpInfo(@StringRes val title: Int) {
    SHIPPING_MODES(R.string.mkp_seller_shipping_title),
    DESCRIPTION(R.string.mkp_seller_description),
    RETURN_POLICY(R.string.mkp_seller_return_policy),
    REVIEWS(R.string.mkp_seller_evaluation)
}
