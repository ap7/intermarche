package com.intermarche.moninter.ui.home.v2

import android.content.Context
import androidx.annotation.StringRes
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.BR
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.ui.home.HomeItemViewModel
import com.intermarche.moninter.ui.home.HomeItemViewModel.HomeItems
import com.intermarche.moninter.ui.home.view.HomeShopItemViewHolder
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

abstract class BaseHomeSliderViewModel(
    override val layout: Int = R.layout.home_slider,
    @StringRes val title: Int,
    override val variable: Int = BR.model,
) : AutobindedViewModel {
    val models: ObservableArrayList<AutobindedViewModel> =
        ObservableArrayList<AutobindedViewModel>()
    val isVisible = ObservableBoolean(true)

    fun getLayoutManager(context: Context): RecyclerView.LayoutManager {
        return LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
    }
}

class HomePromoShopsViewModel(
    override val key: HomeItems = HomeItems.PromoShops,
    val onShopRedirection: (HomeShop) -> Unit,
    val onProspectusRedirection: () -> Unit
) : HomeItemViewModel,
    BaseHomeSliderViewModel(title = R.string.home_promo_shops_title) {
    companion object {
        private const val PROSPECTUS_ITEM_IMAGE_URL =
            BuildConfig.CDN_URL_BASE_URL + "visuels/visuel-prospectus-generique.png"
    }

    fun setHomeShops(homeShops: List<HomeShop>?) {
        val newModels = (homeShops ?: emptyList()).map {
            HomeShopItemViewHolder(
                title = it.title,
                imageUrl = it.images.mainImageUrl.orEmpty(),
                onItemClick = {
                    onShopRedirection(it)
                }
            )
        }.toMutableList()
        newModels.add(buildProspectusItem())
        models.clear()
        models.addAll(newModels)
    }

    private fun buildProspectusItem(): HomeShopItemViewHolder {
        return HomeShopItemViewHolder(
            title = MonInterApplication.getStringI18N(R.string.home_prospectus_bloc_item_title),
            imageUrl = PROSPECTUS_ITEM_IMAGE_URL,
            onItemClick = {
                onProspectusRedirection()
            }
        )
    }
}
