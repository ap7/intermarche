package com.intermarche.moninter.data.network.account.score

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [SmartConsoPreferencesQuestionnaireAnsweredEvent::class],
    version = 1,
    exportSchema = false,
)
abstract class SmartConsoPreferencesQuestionnaireDataBase : RoomDatabase() {
    abstract fun questionnaireDab(): SmartConsoPreferencesQuestionnaireDao
}
