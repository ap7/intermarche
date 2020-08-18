package com.intermarche.moninter.data.network.product.details

import android.net.Uri
import com.google.gson.GsonBuilder
import com.intermarche.moninter.domain.INNIT_SCORE_LEVELS_REMOTE_KEY
import com.intermarche.moninter.domain.product.ScoreAdditiveLevel
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.product.ScoreLevelsContainer
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.product.ScoreNutritionLevel
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.empty
import io.reactivex.Single

class ScoreLevelsRepositoryImp(private val remoteConfigContract: RemoteConfigContract) : ScoreLevelsRepository {
    private var nutritionLevel: List<ScoreNutritionLevel> = emptyList()
    private var additiveLevels: List<ScoreAdditiveLevel> = emptyList()
    override fun getScoreLevelByKey(key: String): Single<Optional<ScoreLevel>> {
        return getScoreLevels()
                .map {
                    val scoreLevel = it.firstOrNull { item -> item.key == key }
                    return@map if (scoreLevel != null) Optional(scoreLevel) else empty()
                }
    }

    override fun getScoreLevels(): Single<List<ScoreLevel>> {
        return remoteConfigContract.getRemoteConfigString(INNIT_SCORE_LEVELS_REMOTE_KEY)
                .map {
                    GsonBuilder().create().fromJson(it, ScoreLevelsContainer::class.java).levels
                }.first(emptyList())

    }

    override fun getScoreNutritionInitLevel(): Single<List<ScoreNutritionLevel>> {
        return if (nutritionLevel.isNotEmpty()) {
            Single.just(nutritionLevel)
        } else {
            remoteConfigContract.getRemoteConfigString(INNIT_SCORE_LEVELS_REMOTE_KEY)
                    .map {
                        GsonBuilder().create().fromJson(it, ScoreLevelsContainer::class.java).nutritionLevels
                    }.first(emptyList())
                    .map {
                        nutritionLevel = it
                        it
                    }
        }
    }

    override fun getScoreAdditiveLevel(): Single<List<ScoreAdditiveLevel>> {
        return if (additiveLevels.isNotEmpty()) {
            Single.just(additiveLevels)
        } else {
            remoteConfigContract.getRemoteConfigString(INNIT_SCORE_LEVELS_REMOTE_KEY)
                    .map {
                        GsonBuilder().create().fromJson(it, ScoreLevelsContainer::class.java).additiveLevel
                    }.first(emptyList())
                    .map {
                        additiveLevels = it
                        it
                    }
        }
    }
}