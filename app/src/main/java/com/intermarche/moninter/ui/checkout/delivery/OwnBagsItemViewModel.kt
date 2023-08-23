package com.intermarche.moninter.ui.checkout.delivery

import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import com.intermarche.moninter.domain.bagmanagement.OwnBagsChoiceUseCase
import com.intermarche.moninter.domain.store.Store

class OwnBagsItemViewModel(
    private val accessMode: Store.AccessMode,
    private val ownBagsChoiceUseCase: OwnBagsChoiceUseCase,
) : BaseObservable() {

    val visible get() = ownBagsChoiceUseCase.userCanChangeChoice(accessMode)

    @Bindable
    fun getUseOwnBags() = ownBagsChoiceUseCase.getSavedUserChoice() ?: false
    fun setUseOwnBags(value: Boolean) {
        ownBagsChoiceUseCase.setUseOwnBags(value)
    }

    init {
        onResume()
    }

    fun onResume() {
        notifyPropertyChanged(BR.useOwnBags)
    }
}
