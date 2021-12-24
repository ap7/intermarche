package com.intermarche.moninter.domain

import android.content.Context
import io.reactivex.Completable

class ResetAppDataUseCase(private val manager: ResetAppDataManager) {

    fun execute(context: Context): Completable {
        return manager.clearData(context)
    }
}

interface ResetAppDataManager {
    fun clearData(context: Context): Completable
}
