package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.OnlinePreferences
import io.reactivex.Completable
import org.threeten.bp.Duration
import org.threeten.bp.temporal.ChronoUnit
import timber.log.Timber
import java.util.concurrent.atomic.AtomicReference

/**
 * Process an account synchronization : fetch data from network, store it inside local storage.
 */
class SyncAccountInteractor(private val itmConnectService: ItmConnectService,
                            private val cacheDuration: Duration = Duration.of(30, ChronoUnit.SECONDS)) {

    private val lastTry = AtomicReference<Pair<Long, Completable>>(Pair(0, Completable.complete()))

    /**
     * Process an account synchronization : fetch data from network, store it inside local storage.
     * - If a sync is already in progress, this call will attach to the ongoing sync.
     * - If a recent sync on the same account was processed, this will return the last complete state
     * - In any other case, will trigger a new sync
     */
    fun doSync(): Completable {
        val (lastTryTimestamp, lastCompletable) = lastTry.get()

        if (lastTryTimestamp + cacheDuration.toMillis() > System.currentTimeMillis()) {
            Timber.i("Attaching to last completable as last invocation is recent")
            return lastCompletable
        }

        return itmConnectService.loadUserInfo(squashDataOnFailure = false)
                .cache() // When user attaches to this completable
                .also { lastTry.set(Pair(System.currentTimeMillis(), it)) }
    }
}

/**
 * Interactor to submit at the same time :
 * - the user's cell phone number
 * - the user's choice to activate the SMS optin
 * This atomicity is interesting to guarantee conformity with GRPD : cell number is not saved if optin activation fails
 */
class SubmitSmsOptinAndPhoneInteractor(private val onlinePreferences: OnlinePreferences, private val accountService: AccountService) {
    fun activateSmsOptinWithPhone(cellPhone: String): Completable {
        val accountId = onlinePreferences.getAuthProfile()?.accountId
                ?: return Completable.error(IllegalStateException("An account should exist at that point !"))

        return accountService.updateAccount(accountId, AccountRequestBuilder.createAccount {
            this.cellPhone = cellPhone
            optins {
                sms = true
            }
        })
    }
}