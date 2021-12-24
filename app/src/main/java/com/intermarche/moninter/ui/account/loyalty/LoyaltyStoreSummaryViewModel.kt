package com.intermarche.moninter.ui.account.loyalty

import com.intermarche.moninter.core.longAddress
import com.intermarche.moninter.core.postCodeCity
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.ui.store.StoreECommerceServicesViewModel

class LoyaltyStoreSummaryViewModel(store: Store, private val onMoreDetails: () -> Unit) {

    val name = store.fullStoreName
    val address = "${store.longAddress}\n${store.postCodeCity}"
    val services = StoreECommerceServicesViewModel(store.eCommerceServices)

    fun onShowMoreDetails() = onMoreDetails()
}
