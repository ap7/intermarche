package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account.Address
import com.intermarche.moninter.ui.shared.widget.MixedDelegate


class UiAddressItem(val address: Address) : MixedDelegate.Item {
    override val viewType = R.id.type_addresses_item
}

class UiAddressHeaderItem(val title: String) : MixedDelegate.Item {
    override val viewType = R.id.type_addresses_header
}

class UiNoAddressItem : MixedDelegate.Item {
    override val viewType = R.id.type_addresses_empty
}
