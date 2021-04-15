package com.intermarche.moninter.ui.home.v2

import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.home.HomeCustomisation
import com.intermarche.moninter.domain.home.HomeCustomisationItem
import com.intermarche.moninter.domain.home.KeyHomeItems
import com.intermarche.moninter.domain.home.KeyHomeItems.COMMANDES
import com.intermarche.moninter.domain.home.KeyHomeItems.GALLERIES
import com.intermarche.moninter.domain.home.KeyHomeItems.GAS_PRICES
import com.intermarche.moninter.domain.home.KeyHomeItems.LOYALTY
import com.intermarche.moninter.domain.home.KeyHomeItems.PROSPECTUS
import com.intermarche.moninter.domain.home.KeyHomeItems.RAYONS
import com.intermarche.moninter.domain.home.KeyHomeItems.SHOPANIMATION
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class HomeCustomisationViewModelFactory(private val localPreferences: LocalPreferences) {
    fun supply() = HomeCustomisationViewModel(localPreferences)
}

class HomeCustomisationViewModel(private val localPreferences: LocalPreferences) : ViewModel() {
    val homeCustomisationItemViewModels = ObservableArrayList<HomeCustomisationItemViewModel>()
    val lastOrderSaved = mutableListOf<HomeCustomisationItem>()
    var shouldRearrangeItemsInLocal = false

    init {
        localPreferences.initHomeCustomisationPreferences()
        lastOrderSaved.addAll(HomeCustomisation.items)
    }


    fun setHomeCustomisationItems(homeCustomisationItem: HomeCustomisationListener) {
        localPreferences.getHomeCustomisationPreferences()
        HomeCustomisation.items.forEach {
            homeCustomisationItemViewModels.add(HomeCustomisationItemViewModel(getHomeCustomisationTitleItem(itemKey = it.keyLocal),
                                                                               it.keyLocal,
                                                                               it.isEnabled,
                                                                               null))
        }
        homeCustomisationItem.onAllItemsLoaded()
        shouldRearrangeItemsInLocal = true
    }

    private fun getHomeCustomisationTitleItem(itemKey: KeyHomeItems): Int {
        return when (itemKey) {
            RAYONS -> R.string.home_univers_title
            PROSPECTUS -> R.string.home_prospectus_title
            GALLERIES -> R.string.home_shop_title
            SHOPANIMATION -> R.string.shop_animation_title
            COMMANDES -> R.string.my_order_home_title_customisation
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
    fun reinitParams (){
        homeCustomisationItemViewModels.clear()
        HomeCustomisation.firstSate()
        HomeCustomisation.items.forEach {
            homeCustomisationItemViewModels.add(HomeCustomisationItemViewModel(getHomeCustomisationTitleItem(itemKey = it.keyLocal),
                                                                               it.keyLocal,
                                                                               it.isEnabled,
                                                                               null))
        }
        localPreferences.reorderHomeCustomisationreferences()
    }

    fun onCancelClicked(){
        HomeCustomisation.items.clear()
        HomeCustomisation.items.addAll(lastOrderSaved)
    }
    fun onInitParamsClicked() {
       reinitParams()
    }

    fun onSaveParamsClicked() {
        localPreferences.rearrangeHomeCustomisationPreferences(homeCustomisationItemViewModels.map { it.itemKey })
    }
}

interface HomeCustomisationItemCallBack {
    fun onCheckedChanged(itemKey: KeyHomeItems)

}

interface HomeCustomisationListener {
    fun onAllItemsLoaded()
}

class HomeCustomisationItemViewModel(val title: Int, val itemKey: KeyHomeItems, var isEnabled: Boolean, val callBack: HomeCustomisationItemCallBack?) : AutobindedViewModel {
    val isDisabledNow = ObservableBoolean(false)
    override val layout = R.layout.home_customisation_item
    override val variable = BR.model
    fun onCheckedChanged(checked: Boolean) {
        callBack?.onCheckedChanged(itemKey)
    }
}