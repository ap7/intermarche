package com.intermarche.moninter.ui.account.account

import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate


class AccountAddressItemView(override val view: View) : ViewHolderDelegate<UiAddressItem> {

    private val addressView = view.findViewById<TextView>(R.id.account_address)
    private val zipCityView = view.findViewById<TextView>(R.id.account_address_zip_city)
    private val countryView = view.findViewById<TextView>(R.id.account_address_country)

    override fun bindItem(item: UiAddressItem, withPosition: Int) {
        item.address.apply {
            addressView.text = address
            zipCityView.text = "$zipCode $city"
            countryView.text = country.label
        }
    }
}

class AccountAddressHeaderView(override val view: View) : ViewHolderDelegate<UiAddressHeaderItem> {

    private val titleView = view.findViewById<TextView>(R.id.account_address_header_title)

    override fun bindItem(item: UiAddressHeaderItem, withPosition: Int) {
        titleView.text = item.title
    }
}

class AccountNoAddressItemView(override val view: View) : ViewHolderDelegate<UiNoAddressItem> {
    override fun bindItem(item: UiNoAddressItem, withPosition: Int) {
        
    }
}