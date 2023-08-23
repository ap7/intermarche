package com.intermarche.moninter.ui.mkp.sellerinfo

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.mkpsellerinfo.ShippingMkpSellerInfo
import com.intermarche.moninter.ui.designsystem.ItmTab
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.SecondaryOutlinedButtonBlack
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.mkp.sellerinfo.MkpSellerInfoItemConst.SHIPPING_STORE_CODE
import com.intermarche.moninter.ui.mkp.selleroffer.MkpSellerOfferBaseHeaderCompose
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import timber.log.Timber

@Composable
fun MkpSellerInfoContentScreen(
    mkpSellerInfoState: SellerInfoContent,
    seeAllReview: (Double?) -> Unit,
    seeSellerShop: () -> Unit = {},
) {
    Column(modifier = Modifier.fillMaxSize()) {
        MkpSellerInfoContent(
            modifier = Modifier.fillMaxWidth().weight(1F, true),
            mkpSellerInfoState = mkpSellerInfoState,
            seeAllReview = seeAllReview,
        )
        if (mkpSellerInfoState.showFooter) {
            SellerInfoFooter(
                modifier = Modifier,
                offersCount = mkpSellerInfoState.mkpSellerInfo.offersCount,
                seeSellerShop = seeSellerShop,
            )
        }
    }
}

@Composable
fun MkpSellerInfoContent(
    modifier: Modifier,
    mkpSellerInfoState: SellerInfoContent,
    seeAllReview: (Double?) -> Unit,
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
        }.filterNotNull().filter {
            it.index == 0
        }.map {
            it.offset != 0
        }.distinctUntilChanged().collect {
            Timber.e("tabvisible $it")
            tabVisible = it
        }
    }
    LaunchedEffect(indexTabs) {
        snapshotFlow { indexTabs.value }.filterNotNull().filter { it in listOfTabs.indices }
            .distinctUntilChanged().collect {
                Timber.e("index of item $it")
                tabIndex = it
            }
    }

    Box(modifier = modifier) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState,
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            val mkpSellerInfo = mkpSellerInfoState.mkpSellerInfo
            val mkpSellerEvaluationList = mkpSellerInfoState.evaluationList
            item {
                MkpSellerOfferBaseHeaderCompose(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    sellerInfo = mkpSellerInfoState.headerUiData,
                )
            }
            if (mkpSellerInfo.shippingMkpSellerInfoList.isNotEmpty()) {
                item {
                    DropDownInfo(
                        title = stringResource(R.string.mkp_seller_shipping_title),
                    ) {
                        ShippingMethod(mkpSellerInfo.shippingMkpSellerInfoList)
                    }
                }
            }
            mkpSellerInfo.description?.let {
                item {
                    DropDownInfo(
                        title = stringResource(R.string.mkp_seller_description),
                        content = {
                            Text(
                                it,
                                fontFamily = opensansFont,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(16.dp),
                            )
                        },

                    )
                }
            }
            mkpSellerInfo.returnPolicy?.let {
                item {
                    DropDownInfo(
                        title = stringResource(R.string.mkp_seller_return_policy),
                    ) {
                        Text(
                            it,
                            fontFamily = opensansFont,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            }
            if (mkpSellerEvaluationList.isNotEmpty()) {
                item {
                    DropDownInfo(
                        title = stringResource(R.string.mkp_seller_evaluation),
                        showBottomDivider = true,
                    ) {
                        Column(
                            Modifier.fillMaxSize(),
                        ) {
                            mkpSellerEvaluationList.forEachIndexed { index, item ->
                                MkpSellerReviewComposable(
                                    item,
                                    if (index == 0) {
                                        Modifier.padding(
                                            top = 16.dp,
                                            start = 16.dp,
                                            end = 16.dp,
                                        )
                                    } else {
                                        Modifier.padding(horizontal = 16.dp)
                                    },
                                )
                            }
                            if ((
                                    mkpSellerInfo.evaluationsCount
                                        ?: 0
                                    ) > MkpSellerInfoItemConst.NUMBER_OF_REVIEW_MAX
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                                ) {
                                    SecondaryOutlinedButtonBlack(
                                        onClick = {
                                            seeAllReview.invoke(
                                                mkpSellerInfo.rate,
                                            )
                                        },
                                        label = stringResource(
                                            R.string.see_more_reviews_button_text,
                                        ),
                                        modifier = Modifier.align(Alignment.Center),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        AnimatedVisibility(tabVisible) {
            ScrollableTabRow(
                selectedTabIndex = tabIndex,
                containerColor = ItmColors.white,
                contentColor = ItmColors.primary,
                edgePadding = 0.dp,
                modifier = Modifier.align(Alignment.TopStart),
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
fun DropDownInfo(
    title: String,
    showBottomDivider: Boolean = false,
    onExpended: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    var expanded by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxWidth()) {
        DividingLine()
        Row(
            Modifier.fillMaxWidth().clickable {
                expanded = !expanded
                if (expanded) onExpended?.invoke()
            }.padding(16.dp),
            verticalAlignment = CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,

        ) {
            Text(
                text = title,
                modifier = Modifier.weight(1.0f),
                fontSize = 16.sp,
                fontFamily = opensansFont,
            )
            Icon(
                painter = painterResource(
                    id = if (expanded) {
                        R.drawable.ic_keyboard_arrow_up
                    } else {
                        R.drawable.ic_keyboard_arrow_down
                    },
                ),
                contentDescription = "",
            )
        }
        AnimatedVisibility(expanded || showBottomDivider) {
            DividingLine()
        }
        AnimatedVisibility(expanded) {
            content()
        }
    }
}

@Composable
fun ShippingMethod(shippingMkpSellerInfoList: List<ShippingMkpSellerInfo>) {
    Column(
        Modifier.fillMaxWidth().padding(16.dp),
    ) {
        shippingMkpSellerInfoList.forEach {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = CenterVertically,
            ) {
                Image(
                    painter = painterResource(
                        id = if (it.code != SHIPPING_STORE_CODE) {
                            R.drawable.ic_mode_de_livraison
                        } else {
                            R.drawable.ic_magasin
                        },
                    ),
                    contentDescription = "",
                    modifier = Modifier.width(24.dp).height(24.dp),
                )
                Text(
                    text = it.label,
                    fontSize = 14.sp,
                    fontFamily = opensansFont,
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                )
            }
        }
    }
}

@Composable
fun DividingLine(thickness: Dp = 1.dp) {
    Divider(
        color = ItmColors.grey300,
        modifier = Modifier.fillMaxWidth(),
        thickness = thickness,
    )
}

@Composable
fun SellerInfoFooter(
    modifier: Modifier = Modifier,
    offersCount: Int?,
    seeSellerShop: () -> Unit = {},
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shadowElevation = 4.dp,
    ) {
        ItmDivider(modifier = Modifier.fillMaxWidth())
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = CenterVertically,
        ) {
            offersCount?.let {
                Text(
                    modifier = modifier.weight(1F, fill = true),
                    text = stringResource(
                        id = R.string.mkp_seller_infos_offer_count,
                        offersCount,
                    ),
                )
                ItmFilledButton(
                    labelRes = R.string.mkp_seller_infos_see_all_products,
                    onClick = seeSellerShop,
                )
            }
        }
    }
}

object MkpSellerInfoItemConst {
    const val NUMBER_OF_REVIEW_MAX = 10
    const val SHIPPING_STORE_CODE = "RETPDV"
}

enum class TabMkpInfo(@StringRes val title: Int) {
    SHIPPING_MODES(R.string.mkp_seller_shipping_title),
    DESCRIPTION(R.string.mkp_seller_description),
    RETURN_POLICY(R.string.mkp_seller_return_policy),
    REVIEWS(R.string.mkp_seller_evaluation),
}
