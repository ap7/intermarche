package com.intermarche.moninter.ui.account.loyalty

import com.intermarche.moninter.core.fullStoreName
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ui.store.StoreECommerceServicesViewModel

class LoyaltyStoreSummaryViewModel(store: Store, private val onMoreDetails: () -> Unit) {

    val name = store.fullStoreName
    val services = StoreECommerceServicesViewModel(store.eCommerceServices)

    fun onShowMoreDetails() = onMoreDetails()
}