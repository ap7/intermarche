package com.intermarche.moninter.ui.store


class StoreMessageViewModel(val message: String?) {

    val visible = !message.isNullOrEmpty()

}