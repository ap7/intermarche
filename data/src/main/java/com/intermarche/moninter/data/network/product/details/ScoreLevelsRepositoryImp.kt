package com.intermarche.moninter.data.network.product.details

import com.google.gson.GsonBuilder
import com.intermarche.moninter.domain.product.InnitLabelContainer
import com.intermarche.moninter.domain.product.QualityLabel
import com.intermarche.moninter.domain.product.SORT_TYPE_LABELS
import com.intermarche.moninter.domain.product.SORT_TYPE_LABELS.ALPHABETIC
import com.intermarche.moninter.domain.product.SORT_TYPE_LABELS.ORDER
import com.intermarche.moninter.domain.product.ScoreAdditiveLevel
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.product.ScoreLevelsContainer
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.product.ScoreNutritionLevel
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.INNIT_LABELS_REMOTE_KEY
import com.intermarche.moninter.featureflipping.INNIT_SCORE_LEVELS_REMOTE_KEY
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.empty
import io.reactivex.Single

class ScoreLevelsRepositoryImp(private val remoteConfigContract: RemoteConfigContract) :
    ScoreLevelsRepository {
    private var nutritionLevel: List<ScoreNutritionLevel> = emptyList()
    private var additiveLevels: List<ScoreAdditiveLevel> = emptyList()
    private var innitLabels: List<QualityLabel> = emptyList()
    override fun getScoreLevelByKey(key: String): Single<Optional<ScoreLevel>> {
        return getScoreLevels()
            .map {
                val scoreLevel = it.firstOrNull { item -> item.key == key }
                return@map if (scoreLevel != null) Optional(scoreLevel) else empty()
            }
    }

    override fun getScoreLevels(): Single<List<ScoreLevel>> {
        return if (!FeatureFlippingConfig.isGlobalSmartConsoEnabled()) {
            Single.just(emptyList())
        } else {
            remoteConfigContract.getRemoteConfigString(INNIT_SCORE_LEVELS_REMOTE_KEY)
                .map {
                    GsonBuilder().create().fromJson(it, ScoreLevelsContainer::class.java).levels
                }.first(emptyList())
        }
    }

    override fun getScoreNutritionInitLevel(): Single<List<ScoreNutritionLevel>> {
        return if (nutritionLevel.isNotEmpty()) {
            Single.just(nutritionLevel)
        } else {
            remoteConfigContract.getRemoteConfigString(INNIT_SCORE_LEVELS_REMOTE_KEY)
                .map {
                    GsonBuilder().create()
                        .fromJson(it, ScoreLevelsContainer::class.java).nutritionLevels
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
                    GsonBuilder().create()
                        .fromJson(it, ScoreLevelsContainer::class.java).additiveLevel
                }.first(emptyList())
                .map {
                    additiveLevels = it
                    it
                }
        }
    }

    override fun getLabelsByKey(
        keys: IntArray,
        sortTypeLabels: SORT_TYPE_LABELS
    ): Single<List<QualityLabel>> {
        if (innitLabels.isNotEmpty()) {
            return Single.just(
                innitLabels.filter { innitLabel -> innitLabel.key in keys }
                    .sortedBy { it.order }
            )
        }
        return remoteConfigContract.getRemoteConfigString(INNIT_LABELS_REMOTE_KEY)
            .map {
                GsonBuilder().create().fromJson(it, InnitLabelContainer::class.java).labels
            }
            .firstOrError()
            .map { list ->
                innitLabels = list
                val filteredList = list.filter { innitLabel -> innitLabel.key in keys }
                return@map when (sortTypeLabels) {
                    ORDER -> filteredList.sortedBy { it.order }
                    ALPHABETIC -> filteredList.sortedBy { it.display }
                }
            }
            .onErrorReturn {
                emptyList()
            }
    }

    override fun getQualificationsInnit(): Single<List<QualityLabel>> {
        return if (innitLabels.isNotEmpty()) {
            Single.just(
                innitLabels.filter { innitLabel -> innitLabel.order > 0 }
                    .sortedBy { it.order }
            )
        } else {
            remoteConfigContract.getRemoteConfigString(INNIT_LABELS_REMOTE_KEY)
                .map {
                    GsonBuilder().create().fromJson(it, InnitLabelContainer::class.java).labels
                }
                .firstOrError()
                .map { list ->
                    list.filter { it.order > 0 }
                }
                .onErrorReturn {
                    emptyList()
                }
        }
    }
}
