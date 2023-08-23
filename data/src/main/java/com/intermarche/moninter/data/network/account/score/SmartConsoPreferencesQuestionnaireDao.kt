package com.intermarche.moninter.data.network.account.score

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import io.reactivex.Completable
import io.reactivex.Flowable
import io.reactivex.Single

@Dao
interface SmartConsoPreferencesQuestionnaireDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAnswers(
        vararg smartConsoPreferencesQuestionnaireAnsweredEvents: SmartConsoPreferencesQuestionnaireAnsweredEvent?,
    ): Completable

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAnswer(questionnaireAnsweredEvent: SmartConsoPreferencesQuestionnaireAnsweredEvent): Completable

    @Query("select * from QUESTION_ANSWERS_EVENT where questionId= :questionId AND accountId=:accountId LIMIT 1")
    fun getAnswerByQuestionId(
        questionId: Int,
        accountId: String,
    ): Flowable<SmartConsoPreferencesQuestionnaireAnsweredEvent>

    @Query("select * from QUESTION_ANSWERS_EVENT where accountId=:accountId")
    fun getAllAnswers(accountId: String): Single<List<SmartConsoPreferencesQuestionnaireAnsweredEvent>>

    @Query("select * from QUESTION_ANSWERS_EVENT where accountId=:accountId AND synced=:synced")
    fun getAllAnswers(
        accountId: String,
        synced: Boolean,
    ): Single<List<SmartConsoPreferencesQuestionnaireAnsweredEvent>>

    @Query("delete from QUESTION_ANSWERS_EVENT where accountId=:accountId")
    fun deleteAllAnswers(accountId: String): Int

    @Query("delete from QUESTION_ANSWERS_EVENT where accountId=:accountId AND synced=:synced")
    fun deleteAllSyncedAnswers(accountId: String, synced: Boolean): Int

    @Delete
    fun deleteAnswers(
        vararg smartConsoPreferencesQuestionnaireAnsweredEvents: SmartConsoPreferencesQuestionnaireAnsweredEvent?,
    ): Single<Int>
}
