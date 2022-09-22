package com.intermarche.moninter.ui.home.v3

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.databinding.BindingAdapter
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import kotlinx.coroutines.flow.StateFlow

class HomeShopsViewHolder(
    override val layout: Int = R.layout.home_shops_list_compose_view,
    override val variable: Int = BR.model,
    val homeShopsState: StateFlow<HomeShopsState>,
    val onHomeShopSelected: (HomeShop) -> Unit
) : AutobindedViewModel {
    fun onHomeShopClicked(homeShopId: String) {
        if (homeShopId != homeShopsState.value.selectedHomeShopId) {
            homeShopsState.value.homeShops.firstOrNull { it.shopId == homeShopId }?.let {
                onHomeShopSelected(it)
            }
        }
    }
}

data class HomeShopsState(val homeShops: List<HomeShop>, val selectedHomeShopId: String?)

@BindingAdapter("bindHomeShops")
fun bindHomeShops(view: ComposeView, viewModel: HomeShopsViewHolder) {
    view.setContent {
        MonInterTheme {
            val state = viewModel.homeShopsState.collectAsState()
            state.value.let {
                // Promotions section
                if (it.homeShops.isNotEmpty()) {
                    Column(
                        Modifier.fillMaxWidth().background(ItmColors.blueGrey)
                            .padding(vertical = 24.dp)

                    ) {
                        TextTitle2(
                            stringResource(R.string.home_promo_shops_slider_title),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                        )

                        Spacer(Modifier.height(8.dp))
                        SliderPromotionTitles(
                            titlesList = it.homeShops.map {
                                HomeShopTitleItem(title = it.title, id = it.shopId)
                            },
                            selectedHomeShopId = it.selectedHomeShopId,
                            onSelectedItem = {
                                viewModel.onHomeShopClicked(it)
                            }
                        )
                    }
                }
            }
        }
    }
}
