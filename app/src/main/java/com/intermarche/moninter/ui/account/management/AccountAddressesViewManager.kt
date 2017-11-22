package com.intermarche.moninter.ui.account.management

import android.support.constraint.Group
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.Binder
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate.Item
import com.intermarche.moninter.utils.unsafeLazy


class AccountAddressesViewManager(private val view: RecyclerView, private val emptyView: Group) {

    private val context by unsafeLazy { view.context }
    private val adapter by unsafeLazy {

        ArrayAdapter(MixedDelegate(
                Binder<Item, UiAddressItem>(R.id.type_addresses_item,
                                            R.layout.account_address_item,
                                            { view -> AccountAddressItemView(view) }
                ),
                Binder<Item, UiAddressHeaderItem>(R.id.type_addresses_header,
                                                  R.layout.account_addresses_header,
                                                  { view -> AccountAddressHeaderView(view) }),
                Binder<Item, UiNoAddressItem>(R.id.type_addresses_empty,
                                              R.layout.account_no_address_item,
                                              { view -> AccountNoAddressItemView(view) })
        )).also { view.adapter = it }
    }

    init {
        view.layoutManager = LinearLayoutManager(view.context)
    }

    private fun showAddresses() {
        view.visibility = View.VISIBLE
    }

    private fun hideAddresses() {
        view.visibility = View.GONE
    }

    private fun showEmptyState() {
        emptyView.visibility = View.VISIBLE
    }

    private fun hideEmptyState() {
        emptyView.visibility = View.GONE
    }

    fun setData(billingAddress: Account.Address?, shippingAddresses: List<Account.Address>) {
        if (billingAddress == null) {
            hideAddresses()
            showEmptyState()
        } else {
            val items = mutableListOf(UiAddressHeaderItem(context.getString(R.string.account_addresses_billing_address)),
                                      UiAddressItem(billingAddress),
                                      UiAddressHeaderItem(context.getString(R.string.account_addresses_delivery_addresses)))
            if (shippingAddresses.isEmpty()) {
                items.add(UiNoAddressItem())
            } else {
                shippingAddresses.mapTo(items) { UiAddressItem(it) }
            }
            adapter.setItems(items)
            showAddresses()
            hideEmptyState()
        }
    }
}
