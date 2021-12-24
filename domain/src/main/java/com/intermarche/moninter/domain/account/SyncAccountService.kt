package com.intermarche.moninter.domain.account

import io.reactivex.Completable

/**
 * This service reloads user's data upon token changes.
 * It will listen token changes then fetch user's account data and update local storage accordingly.
 */
interface SyncAccountService {
    fun syncUserInfo(squashDataOnFailure: Boolean = true): Completable
}
