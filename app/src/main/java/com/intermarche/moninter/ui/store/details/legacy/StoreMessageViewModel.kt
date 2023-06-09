package com.intermarche.moninter.ui.store.details.legacy

class StoreMessageViewModel(val message: String?) {

    val visible = !message.isNullOrEmpty()
}
