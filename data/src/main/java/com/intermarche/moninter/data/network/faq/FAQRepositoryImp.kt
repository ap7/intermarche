package com.intermarche.moninter.data.network.faq

import com.google.gson.GsonBuilder
import com.intermarche.moninter.domain.FAQ_REMOTE_KEY
import com.intermarche.moninter.domain.faq.FAQRepository
import com.intermarche.moninter.domain.faq.FAQResponse
import com.intermarche.moninter.domain.product.ScoreNutritionLevel
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import io.reactivex.Single

class FAQRepositoryImp(private val remoteConfigContract: RemoteConfigContract) : FAQRepository {

    override fun getFAQ(): Single<FAQResponse> {
        return remoteConfigContract.getRemoteConfigString(FAQ_REMOTE_KEY).map {
            GsonBuilder().create().fromJson(it, FAQResponse::class.java)
        }.firstOrError()
    }
}
