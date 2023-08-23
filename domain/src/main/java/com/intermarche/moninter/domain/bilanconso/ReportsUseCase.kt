package com.intermarche.moninter.domain.bilanconso

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesQuestionnaireRepository
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Observable
import io.reactivex.Single
import kotlinx.coroutines.rx2.await
import java.util.Calendar

class ReportsUseCase(
    val repository: BilanConsoReportsRepository,
    val userProfile: UserProfile,
    private val scoreLevelsRepository: ScoreLevelsRepository,
    private val smartConsoPreferencesRepository: SmartConsoPreferencesRepository,
    private val questionnairePreferencesRepository: SmartConsoPreferencesQuestionnaireRepository,
) {

    private fun getAccountId() = userProfile.getAuthProfile()?.accountId ?: ""

    fun getReportsForMonth(): Single<BilanConsoReports> {
        return repository.getReportsByMonths(getAccountId(), 1).subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
    }

    fun getReportsForTrimester(): Single<BilanConsoReports> {
        return repository.getReportsByMonths(getAccountId(), 3).subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
    }

    fun getReportsForYear(): Single<BilanConsoReports> {
        return repository.getReportsByYear(
            getAccountId(),
            Calendar.getInstance().get(Calendar.YEAR),
        ).subscribeOn(ItmSchedulers.io()).observeOn(ItmSchedulers.mainThread())
    }

    fun getReportsForLastYear(): Single<BilanConsoReports> {
        return repository.getReportsByYear(
            getAccountId(),
            Calendar.getInstance().get(Calendar.YEAR) - 1,
        ).subscribeOn(ItmSchedulers.io()).observeOn(ItmSchedulers.mainThread())
    }

    fun getScoreStatus(): Single<Boolean> {
        var numberOfMandatoryQuestion = 0
        return userProfile.getAuthProfile()?.accountId?.let { accountId ->
            questionnairePreferencesRepository.getQuestionnaire()
                .map { smartConsoPreferencesQuestionnaire ->
                    numberOfMandatoryQuestion =
                        smartConsoPreferencesQuestionnaire.smartConsoPreferencesQuestions.filter { it.mandatory }
                            .count()
                    smartConsoPreferencesQuestionnaire.questionnaireId
                }
                .flatMap {
                    smartConsoPreferencesRepository.getSmartConsoPreferencesResponse(
                        accountId = accountId,
                        questionnaireId = it,
                    )
                }
                .map {
                    (it.first.answers?.size ?: 0) >= numberOfMandatoryQuestion
                }
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
        } ?: Single.just(false)
    }

    suspend fun isCustomScore(): Boolean {
        userProfile.getAuthProfile()?.accountId?.let { accountId ->
            val form = questionnairePreferencesRepository.getForm().await()
            val mandatoryQuestions = form.steps.sumOf { it.questions.count { it.mandatory } }
            val answers = smartConsoPreferencesRepository.getSmartConsoPreferencesResponse(
                accountId,
                form.questionnaireId,
            ).await().first.answers?.size ?: 0
            return answers >= mandatoryQuestions
        }
        return false
    }

    fun getMapByScoreAndProducts(currentReports: BilanConsoReports): Single<List<Pair<ScoreLevel, BilanConsoReportEntry>>> {
        val qualityComparator =
            compareByDescending<Pair<ScoreLevel, BilanConsoReportEntry>> { it.first.max }
        return scoreLevelsRepository.getScoreLevels()
            .flatMapObservable {
                Observable.fromIterable(it.reversed())
            }
            .filter { score ->
                score.max != null && score.color != null && score.labelHeader != null && currentReports.getReportType(
                    BilanConsoReports.ReportType.SCORE,
                ).reports.any { it.id == score.key }
            }.map { score ->
                val report =
                    currentReports.getReportType(BilanConsoReports.ReportType.SCORE).reports.first { it.id == score.key }
                Pair(score, report)
            }.toList()
            .map { list ->
                list.sortWith(qualityComparator)
                list
            }
    }
}
