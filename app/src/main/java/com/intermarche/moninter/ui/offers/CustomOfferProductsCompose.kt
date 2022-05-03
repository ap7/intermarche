package com.intermarche.moninter.ui.offers

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.Divider
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.rememberScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.blueGrey
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.grey100
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.white
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.molecules.CollectMessagesForGenericSnackbar
import com.intermarche.moninter.ui.designsystem.molecules.ItmRetrySnackbarHost
import com.intermarche.moninter.ui.designsystem.organisms.ErrorState
import com.intermarche.moninter.ui.designsystem.organisms.Loader
import com.intermarche.moninter.ui.designsystem.utils.quantityStringResource
import com.intermarche.moninter.ui.product.productcell.CellProduct
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.product.productcell.CellProductCartRendering
import com.intermarche.moninter.ui.shared.views.product.CellProductModel

@Composable
fun CustomOffersProductsScreen(
    viewModel: CustomOfferProductsViewModel,
    listenerActions: (CustomOfferProductsAction) -> Unit,
    listenerCell: (CellProductActions, CellProductModel) -> Unit
) {
    val customOffer = viewModel.customOffer.observeAsState()
    val products = viewModel.customOfferProducts.collectAsState()
    val allowShoppingList = viewModel.isOnlineStore.observeAsState(false)

    val scaffoldState = rememberScaffoldState()

    Scaffold(
        modifier = Modifier,
        scaffoldState = scaffoldState,
        snackbarHost = ItmRetrySnackbarHost()
    ) {
        CollectMessagesForGenericSnackbar(viewModel.wordingFeedback, scaffoldState)
        when (val productList = products.value) {
            is State.Success -> CustomOffersProductsList(
                customOffer.value,
                productList.data,
                allowShoppingList.value,
                listenerActions,
                listenerCell
            )
            is State.Error -> ErrorState(
                onClickPrimaryAction = { listenerActions.invoke(CustomOfferProductsAction.Retry) },
                throwable = productList.throwable
            )
            else -> Loader()
        }
    }
}

@Composable
fun CustomOffersProductsList(
    offer: CustomOfferUIData?,
    listProducts: List<CellProductModel>,
    allowShoppingList: Boolean,
    listenerActions: (CustomOfferProductsAction) -> Unit,
    listenerCell: (CellProductActions, CellProductModel) -> Unit
) {
    LazyColumn {
        offer?.let {
            item {
                CustomOfferDetail(it, listener = listenerActions)
            }
        }
        items(listProducts) { product ->
            CellProduct(
                cellModel = product,
                isUserConnected = allowShoppingList,
                listener = listenerCell,
                cartRendering = CellProductCartRendering.NONE,
                customOffer = true
            )
            Divider(color = ItmColors.grey50)
        }
    }
}

@Composable
fun CustomOfferDetail(
    offer: CustomOfferUIData,
    backgroundColor: Color = blueGrey,
    listener: (CustomOfferProductsAction) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Row(
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    val colorInfos = offer.getRemainingDaysUIInfos()
                    Image(
                        painter = painterResource(id = colorInfos.second),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = quantityStringResource(
                            id = R.plurals.custom_offers_days_remaining,
                            offer.daysRemaining.toInt(),
                            offer.daysRemaining
                        ),
                        color = colorInfos.first,
                        fontFamily = opensansFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_offers_ticket),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(
                            id = R.string.custom_offers_offers_remaining,
                            offer.offersRemaining
                        ),
                        fontFamily = opensansFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { listener.invoke(CustomOfferProductsAction.SeeCGU) }
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_offers_question_cgu),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = stringResource(id = R.string.custom_offers_offers_cgu),
                    fontFamily = opensansFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

@Composable
fun CustomOfferExplanationDetailScreen(
    offer: MutableLiveData<Pair<CustomOfferUIData, String>>,
    listener: () -> Unit
) {
    val customOfferData = offer.observeAsState().value
    customOfferData?.apply {
        CustomOfferExplanationDetail(first, second, listener)
    }
}

@Composable
fun CustomOfferExplanationDetail(
    offer: CustomOfferUIData,
    discount: String,
    listener: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.height(24.dp))
        val textValue = if (offer.freeBundleQty > 0) {
            stringResource(
                R.string.custom_offers_detail_discount_detail_bundle,
                discount, offer.data.discount.minimumNumberProduct,
                offer.endDate
            )
        } else {
            stringResource(R.string.custom_offers_detail_discount_detail, discount, offer.endDate)
        }
        TextContentSR(
            textValue,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        TextContentSR(
            R.string.custom_offers_detail_discount_conditions,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        CustomOfferDetail(offer, white) {
            if (it is CustomOfferProductsAction.SeeCGU) listener.invoke()
        }
        Spacer(modifier = Modifier.height(16.dp))
        Divider(color = grey100, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(modifier = Modifier.height(16.dp))
        TextContentSB(
            label = R.string.custom_offers_detail_discount_usage_title,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Image(painterResource(R.drawable.ic_custom_offer_store), contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            TextContentSB(label = R.string.custom_offers_detail_discount_usage_store_title)
            Spacer(modifier = Modifier.width(4.dp))
            TextContentSR(label = R.string.custom_offers_detail_discount_usage_store_text)
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

sealed class CustomOfferProductsAction {
    object SeeCGU : CustomOfferProductsAction()
    object Retry : CustomOfferProductsAction()
}
