package com.intermarche.moninter.data.network.dynamicui

import android.graphics.Color
import com.google.gson.Gson
import com.intermarche.moninter.domain.dynamicui.DYNAMIC_UI_TYPE
import com.intermarche.moninter.domain.dynamicui.DynamicUiItem
import com.intermarche.moninter.domain.dynamicui.DynamicUiItem.Position.BOTTOM
import com.intermarche.moninter.domain.dynamicui.DynamicUiItem.Position.CENTER
import com.intermarche.moninter.domain.dynamicui.DynamicUiItem.Position.TOP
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
                    Gson().fromJson(it, DynamicUiJson::class.java)
                }
                .firstOrError()
                .map { dynamicUiJson ->
                    when (dynamicUiType) {
                        DYNAMIC_UI_TYPE.HOME -> dynamicUiJson.homeDynamicUiJson
                        DYNAMIC_UI_TYPE.RAYON -> dynamicUiJson.rayonDynamicUiJson
                    }.first {
                        it.id == categoryId
                    }
                }
                .map {
                    DynamicUiItem(
                            id = it.id,
                            textAlignment = it.textAlignment,
                            textColor = Color.parseColor("#${it.textColor}"),
                            fontSize = it.fontSize,
                            isBold = it.isBold,
                            textPosition = when (it.textPosition) {
                                "top" -> TOP
                                "bottom" -> BOTTOM
                                "center" -> CENTER
                                else -> null
                            },
                            backgroundImage = it.backgroundImage,
                            gridImage = it.gridImage
                    )
                }

    }
}
