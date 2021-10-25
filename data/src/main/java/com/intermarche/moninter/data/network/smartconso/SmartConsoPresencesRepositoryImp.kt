package com.intermarche.moninter.data.network.smartconso

import android.annotation.SuppressLint
import com.intermarche.moninter.data.local.UserCacheService
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.ServiceNotFoundException
import com.intermarche.moninter.data.network.account.score.SmartConsoPreferencesQuestionnaireAnsweredEvent
import com.intermarche.moninter.data.network.account.score.SmartConsoPreferencesQuestionnaireAnsweredJson
import com.intermarche.moninter.data.network.account.score.SmartConsoPreferencesQuestionnaireAnsweredValueJson
import com.intermarche.moninter.data.network.account.score.SmartConsoPreferencesQuestionnaireDao
import com.intermarche.moninter.data.network.account.score.toDomaine
import com.intermarche.moninter.data.network.account.score.toEntityDb
import com.intermarche.moninter.data.network.account.score.toJson
import com.intermarche.moninter.domain.score.SmartConsoPreferencesAnsweredValue
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesRepository
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferences
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.log.ExceptionReporter
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import timber.log.Timber

class SmartConsoPresencesRepositoryImp(private val smartConsoPrefrencesApi: SmartConsoPreferencesApi, private val questionnaireDao: SmartConsoPreferencesQuestionnaireDao, val exceptionReporter: ExceptionReporter, private val userCacheService: UserCacheService) : SmartConsoPreferencesRepository {

    override fun getSmartConsoPreferencesResponse(accountId: String, questionnaireId: Int): Single<SmartConsoPreferences> {
        return smartConsoPrefrencesApi.getSmartConsoPreferences(accountId, questionnaireId)
                .map {
                    if (it.responses?.isEmpty() != false) {
                        // Empty list from server means our local saved answers are not up to date, and we need to delete them
                        questionnaireDao.deleteAllSyncedAnswers(accountId, true)
                    }
                    it.responses?.map { it.toEntityDb(accountId = accountId, synced = true) }
                            ?: emptyList()
                }.flatMapCompletable {
                    val arrayItem = Array<SmartConsoPreferencesQuestionnaireAnsweredEvent>(it.size) { index -> it[index] }
                    questionnaireDao.insertAnswers(*arrayItem)
                }.toSingleDefault(true)
                .flatMap {
                    questionnaireDao.getAllAnswers(accountId)
                            .map {
                                SmartConsoPreferences(questionnaireId, answers = it.map { it.toDomaine() })
                            }
                }.onErrorResumeNext {
                    Timber.e(it.toString())
                    if(it is ServiceNotFoundException){
                        Observable.fromCallable {
                            questionnaireDao.deleteAllAnswers(accountId)
                        }
                                .subscribeOn(ItmSchedulers.io())
                                .observeOn(ItmSchedulers.mainThread()).subscribe({
                                                                                     Timber.d("deleted row $it")

                                                                                 }, {
                                                                                     Timber.e(it.toString())

                                                                                 })
                        return@onErrorResumeNext Single.error(it)

                    }else{
                        questionnaireDao.getAllAnswers(accountId)
                                .map {
                                    SmartConsoPreferences(questionnaireId, answers = it.map { it.toDomaine() })
                                }
                    }

                }

    }

    override fun insertNewAnswersInDb(synced: Boolean, items: List<SmartConsoPreferencesAnsweredValue>, accountId: String): Completable {
        val arrayItem = Array<SmartConsoPreferencesQuestionnaireAnsweredEvent>(items.size) { index -> items[index].toEntityDb(accountId, synced = synced) }
        return questionnaireDao.insertAnswers(*arrayItem)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
    }

    override fun sendStoredSmartConsoPreferencesResponses(accountId: String, questionnaireId: Int): Single<Boolean> {
        val unsyncedAnswersObservable = questionnaireDao.getAllAnswers(accountId, synced = false).flatMap { localAnswers ->
            Single.just(localAnswers.map { it.toJson() })
        }

        val answersSyncedResponseObservable = unsyncedAnswersObservable.flatMap { list ->
            smartConsoPrefrencesApi.sendSmartConsoPreferences(accountId, SmartConsoPreferencesQuestionnaireAnsweredJson(questionnaireId, list))
                    .map { it.toDomaine() }
        }

        return answersSyncedResponseObservable.flatMap {
            insertAnswersInDb(true, it.answers ?: emptyList(), accountId)
            deleteSyncedPreferences(accountId)
            Single.just(true)
        }.subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread())
    }

    @SuppressLint("CheckResult")
    override fun sendSmartConsoPreferencesResponse(accountId: String, questionnaireId: Int, questionnaireAnsweredValue: List<SmartConsoPreferencesAnsweredValue>): Single<SmartConsoPreferences> {
        return questionnaireDao.getAllAnswers(accountId, synced = false).flatMap { localAnsewers ->
            if (questionnaireAnsweredValue.isNotEmpty()) {
                val answers: MutableList<SmartConsoPreferencesQuestionnaireAnsweredValueJson> = mutableListOf()
                answers.addAll(questionnaireAnsweredValue.map { it.toJson() })
                answers.addAll(localAnsewers.filterNot { it.questionId in questionnaireAnsweredValue.map { it.questionId } }.filter { !it.synced }.map { it.toJson() })
                Single.just(answers)
            } else {
                Single.just(localAnsewers.map { it.toJson() })
            }
        }.flatMap { list ->
            return@flatMap if (list.isEmpty()) Single.error(Throwable("EMPTY List"))
            else smartConsoPrefrencesApi.sendSmartConsoPreferences(accountId, SmartConsoPreferencesQuestionnaireAnsweredJson(questionnaireId, list))
                    .map { it.toDomaine() }
        }
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .doOnError {
                    if (it is BadRequestException) exceptionReporter.reportException(it, "error 400 smartconso questionnaire")
                    insertAnswersInDb(false, questionnaireAnsweredValue, accountId)
                }
                .doAfterSuccess {remotePreferences ->
                    insertAnswersInDb(true, remotePreferences.answers ?: emptyList(), accountId)
                    val remoteQuestionnaireIds = remotePreferences.answers?.map { it.questionId }?: emptyList()
                    if (remoteQuestionnaireIds.isEmpty()){
                        dropUserDataBase(accountId)
                    }else{
                        Observable.fromIterable(questionnaireAnsweredValue)
                                .filter {
                                    it.questionId !in remoteQuestionnaireIds
                                }
                                .map {
                                    it.toEntityDb(accountId ,synced = true)
                                }
                                .toList()
                                .map {
                                    it.toList().filterNotNull()
                                }
                                .flatMap {
                                    questionnaireDao.deleteAnswers(*it.toTypedArray())

                                }
                                .subscribeOn(ItmSchedulers.io())
                                .observeOn(ItmSchedulers.io())
                                .subscribe({
                                    Timber.d("extra ${it} event questionnaire deleted")
                                           },{
                                    Timber.e(it.toString())

                                })
                        dropUserCache()
                    }

                }


    }

    @SuppressLint("CheckResult")
    fun insertAnswersInDb(synced: Boolean, items: List<SmartConsoPreferencesAnsweredValue>, accountId: String) {

        val arrayItem = Array<SmartConsoPreferencesQuestionnaireAnsweredEvent>(items.size) { index -> items[index].toEntityDb(accountId, synced = synced) }
        questionnaireDao.insertAnswers(*arrayItem)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                               Timber.d("event questionnaire insert")
                           }, {
                               Timber.e(it.toString())
                           })
    }


    override fun deletePreferences(accountId: String, questionnaireId: Int): Completable {
        return smartConsoPrefrencesApi.deletSmartConsoPreferences(accountId, questionnaireId).doOnComplete {
            dropUserDataBase(accountId)

        }
    }

    @SuppressLint("CheckResult")
    private fun  dropUserDataBase(accountId: String){Single.fromCallable {
                questionnaireDao.deleteAllAnswers(accountId)
            }.subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread()).subscribe({
                                                                             Timber.d("deleted row $it")
                                                                             dropUserCache()

                                                                     }, {
                                                                         Timber.e(it.toString())

                                                                     })
    }

    @SuppressLint("CheckResult")
    override fun deleteSyncedPreferences(accountId: String) {
        Single.fromCallable {
            questionnaireDao.deleteAllSyncedAnswers(accountId, true)
        }.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread()).subscribe({
                    Timber.d("deleted row $it")
                    dropUserCache()
                }, {
                    Timber.e(it.toString())
                })
    }

    private fun dropUserCache (){
        userCacheService.dropUserCache()
    }

}
