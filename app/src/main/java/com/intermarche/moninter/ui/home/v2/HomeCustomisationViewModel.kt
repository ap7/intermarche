package com.intermarche.moninter.ui.home.v2

import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.home.HomeCustomisation
import com.intermarche.moninter.domain.home.KeyHomeItems
import com.intermarche.moninter.domain.home.KeyHomeItems.GALLERIES
import com.intermarche.moninter.domain.home.KeyHomeItems.GAS_PRICES
import com.intermarche.moninter.domain.home.KeyHomeItems.LOYALTY
import com.intermarche.moninter.domain.home.KeyHomeItems.PROMO_SHOPS
import com.intermarche.moninter.domain.home.KeyHomeItems.RAYONS
import com.intermarche.moninter.domain.home.KeyHomeItems.SHOPANIMATION
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class HomeCustomisationViewModelFactory(private val localPreferences: LocalPreferences) {
    fun supply() = HomeCustomisationViewModel(localPreferences)
}

class HomeCustomisationViewModel(private val localPreferences: LocalPreferences) : ViewModel() {
    val homeCustomisationItemViewModels = ObservableArrayList<HomeCustomisationItemViewModel>()
    val lastOrderSaved = mutableListOf<KeyHomeItems>()
    var shouldRearrangeItemsInLocal = false

    init {
        localPreferences.initHomeCustomisationPreferences()
        lastOrderSaved.addAll(HomeCustomisation.items)
    }

    fun setHomeCustomisationItems(homeCustomisationItem: HomeCustomisationListener) {
        HomeCustomisation.items.forEach {
            homeCustomisationItemViewModels.add(
                HomeCustomisationItemViewModel(
                    getHomeCustomisationTitleItem(itemKey = it),
                    itemKey = it
                )
            )
        }
        homeCustomisationItem.onAllItemsLoaded()
        shouldRearrangeItemsInLocal = true
    }

    private fun getHomeCustomisationTitleItem(itemKey: KeyHomeItems): Int {
        return when (itemKey) {
            RAYONS -> R.string.home_univers_title
            PROMO_SHOPS -> R.string.home_promo_shops_title
            GALLERIES -> R.string.home_gallerys_title
            SHOPANIMATION -> R.string.shop_animation_title
            LOYALTY -> R.string.home_loyltiy_title
            GAS_PRICES -> R.string.home_gas_prices_title
        }
    }

    fun updateIsDisabledNowItem(isDisabledNow: Boolean, keyHomeItems: KeyHomeItems) {
        val item = homeCustomisationItemViewModels.firstOrNull {
            it.itemKey.name == keyHomeItems.name
        }
        item?.isDisabledNow?.set(isDisabledNow)
    }

    fun swipeItem(from: Int, to: Int) {
        val toItem = HomeCustomisation.items[to]
        val fromItem = HomeCustomisation.items[from]
        HomeCustomisation.items[from] = toItem
        HomeCustomisation.items[to] = fromItem
    }

    fun reinitParams() {
        homeCustomisationItemViewModels.clear()
        HomeCustomisation.firstSate()
        HomeCustomisation.items.forEach {
            homeCustomisationItemViewModels.add(
                HomeCustomisationItemViewModel(
                    getHomeCustomisationTitleItem(it),
                    it
                )
            )
        }
        localPreferences.reorderHomeCustomisationreferences()
    }

    fun onCancelClicked() {
        HomeCustomisation.items.clear()
        HomeCustomisation.items.addAll(lastOrderSaved)
    }

    fun onInitParamsClicked() {
        reinitParams()
    }

    fun onSaveParamsClicked() {
        localPreferences.rearrangeHomeCustomisationPreferences(homeCustomisationItemViewModels.map { it.itemKey })
        HomeCustomisation.onChange.onNext(true)
    }
}

interface HomeCustomisationListener {
    fun onAllItemsLoaded()
}

class HomeCustomisationItemViewModel(val title: Int, val itemKey: KeyHomeItems) :
    AutobindedViewModel {
    val isDisabledNow = ObservableBoolean(false)
    override val layout = R.layout.home_customisation_item
    override val variable = BR.model
}
