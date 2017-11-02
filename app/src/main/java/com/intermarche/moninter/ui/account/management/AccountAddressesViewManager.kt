package com.intermarche.moninter.ui.account.management

import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.Binder
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate.Item
import com.intermarche.moninter.utils.unsafeLazy


class AccountAddressesViewManager(private val view: RecyclerView) {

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

    fun show() {
        view.visibility = View.VISIBLE
    }

    fun setData(items: Collection<Item>) {
        adapter.setItems(items.toList())
    }
}
