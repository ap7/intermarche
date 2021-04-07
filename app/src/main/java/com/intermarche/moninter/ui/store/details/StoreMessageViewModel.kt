package com.intermarche.moninter.ui.store.details


class StoreMessageViewModel(val message: String?) {

    val visible = !message.isNullOrEmpty()

}