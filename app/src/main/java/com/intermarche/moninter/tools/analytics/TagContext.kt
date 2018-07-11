package com.intermarche.moninter.tools.analytics

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers

class TagContext(private val storesManager: UserStoresManager,
                 private val onlinePreferences: OnlinePreferences,
                 val userSession: UserSession) {

    init {
        observePdv()
    }

    fun capture(): Map<TagParam, String> = mapOf(TagParam.CONNECTED to isConnected.toString(),
                                                 TagParam.CUSTOMER_TYPE_CRM to customerTypeCrm.toString(),
                                                 TagParam.PDV_ID to (pdvId ?: ""),
                                                 TagParam.PDV_CP to (pdvZipCode ?: ""))

    //================================================
    // Exposed data
    //================================================

    private val isConnected: Int
        get() = if (userSession.isSignedIn()) 1 else 0
    private val customerTypeCrm: Int
        get() = if (onlinePreferences.getAccount()?.isPro == true) 1 else 0
    private var pdvId: String? = null
    private var pdvZipCode: String? = null


    //================================================
    // Private method
    //================================================

    private fun observePdv() {
        storesManager.observeStoreStatus()
                .subscribeOn(ItmSchedulers.io())
                .subscribe { status ->
                    when (status) {
                        is StorePresent -> {
                            pdvId = status.store.id
                            pdvZipCode = status.store.address.postCode
                        }
                    }
                }
    }
}
