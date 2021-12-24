package com.intermarche.moninter.ui

import androidx.databinding.ObservableBoolean

class NoEcommerceViewHolder(val onChangeStoreClicked: () -> Unit) {
    fun changeStoreClicked() {
        onChangeStoreClicked.invoke()
    }

    val visible: ObservableBoolean = ObservableBoolean(false)
}
