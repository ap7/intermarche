package com.intermarche.moninter.domain.product

import android.net.Uri
import com.intermarche.moninter.utils.Optional
import io.reactivex.Single

interface ScoreLevelsRepository {
    fun getScoreLevelByKey(key: String): Single<Optional<ScoreLevel>>
    fun getScoreLevels(): Single<List<ScoreLevel>>
    fun getScoreNutritionInitLevel(): Single<List<ScoreNutritionLevel>>
    fun getScoreAdditiveLevel(): Single<List<ScoreAdditiveLevel>>
}

