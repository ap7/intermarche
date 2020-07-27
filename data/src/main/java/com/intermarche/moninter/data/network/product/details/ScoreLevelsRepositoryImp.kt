package com.intermarche.moninter.data.network.product.details

import android.net.Uri
import com.google.gson.GsonBuilder
import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.domain.INIT_SCORE_LEVELS_REMOTE_KEY
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.product.ScoreLevelsContainer
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.wording.WordingCache
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.empty
import io.reactivex.Observable
import io.reactivex.Single

class ScoreLevelsRepositoryImp(private val remoteConfigContract: RemoteConfigContract) : ScoreLevelsRepository {

    override fun getScoreLevelByKey(key: String): Single<Optional<ScoreLevel>> {
        return getScoreLevels()
                .map {
                    val scoreLevel = it.firstOrNull { item -> item.key == key }
                    return@map if (scoreLevel != null) Optional(scoreLevel) else empty()
                }
    }

    override fun getScoreLevels(): Single<List<ScoreLevel>> {
        return remoteConfigContract.getRemoteConfigString(INIT_SCORE_LEVELS_REMOTE_KEY)
                .map {
                    GsonBuilder().create().fromJson(it, ScoreLevelsContainer::class.java).levels
                }.first(emptyList())
    }



}