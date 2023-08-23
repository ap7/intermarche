package com.intermarche.moninter.data.network.home

import com.google.gson.GsonBuilder
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.remoteconfig.HomeRemoteRowModel
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.remoteconfig.RemoteHomeRowRepo
import com.intermarche.moninter.domain.remoteconfig.resolveHomeRemoteCondition
import io.reactivex.Observable

class RemoteHomeRowRepoImpl(
    val remoteConfigContract: RemoteConfigContract,
    val onlinePreferences: OnlinePreferences,
) : RemoteHomeRowRepo {

    override fun fetchRemoteHomeRowModel(userProperties: MutableMap<String, Any?>): Observable<List<HomeRemoteRowModel>> {
        return remoteConfigContract.getRemoteConfigString("edito").map {
            GsonBuilder().create().fromJson(
                it,
                EditoResponse::class.java,
            ).home.filter { item ->
                item.isEnabled && item.resolveHomeRemoteCondition(
                    userProperties,
                ) && !item.isRowHidden()
            }
        }
    }

    fun HomeRemoteRowModel.isRowHidden(): Boolean {
        return if (removeOnClick) {
            onlinePreferences.isHomeRemoteRowHide(this.id)
        } else {
            false
        }
    }
}
