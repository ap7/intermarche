package com.intermarche.moninter.domain.product

import com.intermarche.moninter.utils.Optional
import io.reactivex.Single

interface ScoreLevelsRepository {
    fun getScoreLevelByKey(key: String): Single<Optional<ScoreLevel>>
    fun getScoreLevels(): Single<List<ScoreLevel>>
    fun getScoreNutritionInitLevel(): Single<List<ScoreNutritionLevel>>
    fun getScoreAdditiveLevel(): Single<List<ScoreAdditiveLevel>>
    fun getQualificationsInnit(): Single<List<QualityLabel>>
    fun getLabelsByKey(keys: IntArray, sortTypeLabels: SortTypeLabels): Single<List<QualityLabel>>
}

enum class SortTypeLabels {
    ORDER, ALPHABETIC
}
