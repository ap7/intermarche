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

    fun capture(): TagContextParams = Params(isConnected = isConnected,
                                             customerTypeCrm = customerTypeCrm,
                                             pdvId = pdvId ?: "",
                                             pdvZipCode = pdvZipCode ?: "")

    //================================================
    // Exposed data
    //================================================

    private val isConnected: Int
        get() = if (userSession.isSignedIn()) 1 else 0
    private val customerTypeCrm: Int
        get() = if (onlinePreferences.getAccount()?.isPro == true) 1 else 0
    private var pdvId: String? = null
    private var pdvZipCode: String? = null


    private data class Params(val isConnected: Int,
                              val customerTypeCrm: Int,
                              val pdvId: String,
                              val pdvZipCode: String) : TagContextParams {

        override operator fun get(tagContextParam: TagContextParam): String {
            return when (tagContextParam) {
                TagContextParam.CONNECTED -> isConnected.toString()
                TagContextParam.PDV_ID -> pdvId
                TagContextParam.CUSTOMER_TYPE_CRM -> customerTypeCrm.toString()
                TagContextParam.PDV_CP -> pdvZipCode
            }
        }
    }


    //================================================
    // Private method
    //================================================

    private fun observePdv() {
        localPreferences.observeStore()
                .subscribeOn(ItmSchedulers.io())
                .subscribe({ store ->
                               pdvId = store.id
                               pdvZipCode = store.address.postCode
                           })
    }
}

enum class TagContextParam {
    CONNECTED,
    PDV_ID,
    CUSTOMER_TYPE_CRM,
    PDV_CP
}
