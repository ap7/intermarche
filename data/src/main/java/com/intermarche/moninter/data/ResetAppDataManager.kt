package com.intermarche.moninter.data

import android.content.Context
import com.intermarche.moninter.data.local.MonInterDatabase
import com.intermarche.moninter.data.network.account.newsletter.LocalNewsletterOptionsStorage
import com.intermarche.moninter.data.network.account.score.SmartConsoPreferencesQuestionnaireDataBase
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.ResetAppDataManager
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Completable

class ResetAppDataManagerImp(
        private val onlinePreferences: OnlinePreferences,
        private val preferencesStorage: PreferencesStorage,
        private val monInterDatabase: MonInterDatabase,
        private val smartConsoDatabase: SmartConsoPreferencesQuestionnaireDataBase,
        private val userLocalStoreRepository: UserLocalStoreRepository,
        private val localNewsletterOptionsStorage: LocalNewsletterOptionsStorage) : ResetAppDataManager {

    override fun clearData(context: Context): Completable {
        return Completable.fromCallable {
            onlinePreferences.reset()
            monInterDatabase.clearAllTables()
            smartConsoDatabase.clearAllTables()
            preferencesStorage.clear()
            userLocalStoreRepository.clear()
            localNewsletterOptionsStorage.clear()
            context.cacheDir.deleteRecursively()
        }.subscribeOn(ItmSchedulers.io())

    }
}
