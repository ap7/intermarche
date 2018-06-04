package com.intermarche.moninter.tools.analytics

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.ext.rx.ItmSchedulers

class TagContext(val localPreferences: LocalPreferences,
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
        localPreferences.observeStore()
                .subscribeOn(ItmSchedulers.io())
                .subscribe({ store ->
                               pdvId = store.value?.id
                               pdvZipCode = store.value?.address?.postCode
                           })
    }
}
