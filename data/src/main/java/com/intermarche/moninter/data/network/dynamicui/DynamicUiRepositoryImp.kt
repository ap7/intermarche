package com.intermarche.moninter.data.network.dynamicui

import android.annotation.SuppressLint
import com.google.gson.Gson
import com.intermarche.moninter.domain.dynamicui.DYNAMIC_UI_TYPE
import com.intermarche.moninter.domain.dynamicui.DynamicUiItem
import com.intermarche.moninter.domain.dynamicui.DynamicUiRepository
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.DYNAMIC_UI_KEY
import io.reactivex.Single

class DynamicUiRepositoryImp(val remoteConfigContract: RemoteConfigContract) : DynamicUiRepository {
    override fun getCategoryDynamicUi(categoryId: String, dynamicUiType: DYNAMIC_UI_TYPE): Single<DynamicUiItem> {
        return remoteConfigContract.getRemoteConfigString(DYNAMIC_UI_KEY)
                .subscribeOn(ItmSchedulers.io())
                .map {
                    Gson().fromJson(it,DynamicUiJson::class.java)
                }
                .firstOrError()
                .map { dynamicUiJson ->
                    when(dynamicUiType){
                        DYNAMIC_UI_TYPE.HOME -> dynamicUiJson.homeDynamicUiJson
                        DYNAMIC_UI_TYPE.RAYON -> dynamicUiJson.rayonDynamicUiJson
                    }.first{
                        it.id==categoryId
                    }
                }
                .map {
                    DynamicUiItem(
                            id = it.id,textAlignment =it.textAlignment,textColor = it.textColor,fontSize = it.fontSize,isBold = it.isBold
                    )
                }

    }
}
