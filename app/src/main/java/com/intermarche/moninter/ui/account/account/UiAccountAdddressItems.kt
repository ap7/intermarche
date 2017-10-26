package com.intermarche.moninter.ui.account.account

import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.widget.MixedDelegate


class UiAddressItem(val address: String, val zipCode: String, val city: String, val country: String) : MixedDelegate.Item {
    override val viewType = R.id.type_addresses_item
}

class UiAddressHeaderItem(val title: String) : MixedDelegate.Item {
    override val viewType = R.id.type_addresses_header
}

class UiNoAddressItem : MixedDelegate.Item {
    override val viewType = R.id.type_addresses_empty
}
