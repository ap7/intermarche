package com.intermarche.moninter.ui.home.v2

import androidx.databinding.Bindable
import androidx.databinding.ObservableArrayList
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.home.HomeCustomisationItem
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class HomeCustomisationViewModelFactory(private val localPreferences: LocalPreferences) {
    fun supply() = HomeCustomisationViewModel(localPreferences)
}

class HomeCustomisationViewModel(private val localPreferences: LocalPreferences) : ViewModel() {
    private val homeCustomisationItemViewModels = ObservableArrayList<HomeCustomisationItemViewModel>()

    init {
        localPreferences.initHomeCustomisationPreferences()
    }

    fun setHomeCustomisationItems() {
        localPreferences.getHomeCustomisationPreferences()
        HomeCustomisationItem.values().forEach {
            homeCustomisationItemViewModels.add(HomeCustomisationItemViewModel(it.title, it.keyLocal, it.isEnabled))
        }
    }


    override fun onCleared() {
        super.onCleared()
    }
}

class HomeCustomisationItemViewModel(val title: String, private val itemKey: String, var isEnabled: Boolean) : AutobindedViewModel {
    override val layout = R.layout.home_customisation_item
    override val variable = BR.model
    @Bindable
    fun getCheck(): Boolean {
        return isEnabled
    }

    fun setCheck(value: Boolean) {
        if (isEnabled != value) {
            isEnabled = false
        }
    }
}