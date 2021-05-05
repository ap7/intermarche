package com.intermarche.moninter.domain.bilanconso

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesQuestionnaireRepository
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Observable
import io.reactivex.Single
import timber.log.Timber
import java.util.*
import kotlin.collections.HashMap

class ReportsUseCase(val repository: BilanConsoReportsRepository, val userProfile: UserProfile,
                     private val scoreLevelsRepository: ScoreLevelsRepository,
                     private val smartConsoPreferencesRepository: SmartConsoPreferencesRepository,
                     private val questionnairePreferencesRepository: SmartConsoPreferencesQuestionnaireRepository) {

    private fun getAccountId() = userProfile.getAuthProfile()?.accountId ?: ""

    fun getReportsForMonth(): Single<BilanConsoReports> {
        return repository.getReportsByMonths(getAccountId(), 1).subscribeOn(ItmSchedulers.io()).observeOn(ItmSchedulers.mainThread())
    }

    fun getReportsForTrimester(): Single<BilanConsoReports> {
        return repository.getReportsByMonths(getAccountId(), 3).subscribeOn(ItmSchedulers.io()).observeOn(ItmSchedulers.mainThread())
    }

    fun getReportsForYear(): Single<BilanConsoReports> {
        return repository.getReportsByYear(getAccountId(), Calendar.getInstance().get(Calendar.YEAR)).subscribeOn(ItmSchedulers.io()).observeOn(ItmSchedulers.mainThread())
    }

    fun getReportsForLastYear(): Single<BilanConsoReports> {
        return repository.getReportsByYear(getAccountId(), Calendar.getInstance().apply { add(Calendar.YEAR, -1) }.get(Calendar.YEAR)).subscribeOn(ItmSchedulers.io()).observeOn(ItmSchedulers.mainThread())
    }

    fun getScoreStatus(): Single<Boolean> {
        var numberOfMandatoryQuestion = 0
        return userProfile.getAuthProfile()?.accountId?.let { accountId ->
            questionnairePreferencesRepository.getQuestionnaire()
                    .map { smartConsoPreferencesQuestionnaire ->
                        numberOfMandatoryQuestion = smartConsoPreferencesQuestionnaire.smartConsoPreferencesQuestions.filter { it.mandatory }.count()
                        smartConsoPreferencesQuestionnaire.questionnaireId
                    }
                    .flatMap {
                        smartConsoPreferencesRepository.getSmartConsoPreferencesResponse(accountId = accountId, questionnaireId = it)
                    }
                    .map {
                        (it.answers?.size ?: 0) >= numberOfMandatoryQuestion
                    }
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
        } ?: Single.just(false)
    }

    fun getMapByScoreAndProducts(currentReports: BilanConsoReports): Single<HashMap<ScoreLevel, Int>> {
        val mapScoreQuantity: HashMap<ScoreLevel, Int> = HashMap()
        return scoreLevelsRepository.getScoreLevels()
                .flatMapObservable {
                    Observable.fromIterable(it.reversed())
                }
                .filter { score ->
                    score.max != null && score.color != null && score.labelHeader != null && currentReports.score.any { it.id == score.key }
                }.map { score ->
                    Pair(score, currentReports.score.first { it.id == score.key }.totalQuantity)
                }.toList()
                .map { list ->
                    list.sortByDescending {
                        it.second
                    }
                    list.forEach {
                        mapScoreQuantity[it.first] = it.second
                    }
                    mapScoreQuantity
                }
    }
}
