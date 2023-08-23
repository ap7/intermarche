package com.intermarche.moninter.domain.dmp

import android.os.Bundle
import com.intermarche.moninter.domain.UniqueIdGenerator
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Completable
import org.json.JSONObject

class DmpTagUseCase(
    private val dmpRepository: DmpRepository,
    private val uniqueIdGenerator: UniqueIdGenerator,
) {

    fun sendTag(
        conset: String?,
        grpd: Boolean,
        bundle: Bundle,
        userIdSha256: String?,
        userIdRcuSha256: String?,
        eventType: String,
    ): Completable {
        val bundleToSend = Bundle(bundle)
        if (userIdRcuSha256 != null) {
            bundleToSend.putString("user_id_rcu_sha256", userIdRcuSha256)
            bundleToSend.putString("ID_RCU_C", userIdRcuSha256)
            bundleToSend.putString("ID_RCU_T", userIdRcuSha256)
            bundleToSend.putString("ID_RCU_V", userIdRcuSha256)
        }
        if (userIdSha256 != null) {
            bundleToSend.putString("user_id_sha256", userIdSha256)
            bundleToSend.putString("ID_RC", userIdSha256)
            bundleToSend.putString("ID_RC_T", userIdSha256)
            bundleToSend.putString("ID_RC_C", userIdSha256)
        }
        bundleToSend.putString("event", eventType)
        bundleToSend.putString("site", "inapp")
        return uniqueIdGenerator.getAdvertisingId()
            .flatMapCompletable {
                dmpRepository.sendTag(it, bundleToSend.toJson().toString(), conset, grpd)
            }
            .subscribeOn(ItmSchedulers.io())
    }
}

fun Bundle.toJson(): JSONObject {
    val jsonObject = JSONObject()
    this.keySet().forEach { key ->
        val value = this.get(key)
        if (key != null && value != null) {
            val warpedValue = JSONObject.wrap(
                when (value) {
                    is Bundle -> value.toJson()
                    is Array<*> -> value.mapNotNull { if (it is Bundle) it.toJson() else it }
                    is ArrayList<*> -> value.mapNotNull { if (it is Bundle) it.toJson() else it }
                    else -> value
                },
            )
            jsonObject.put(key, warpedValue)
        }
    }
    return jsonObject
}
