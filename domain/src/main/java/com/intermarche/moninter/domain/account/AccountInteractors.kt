package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account.Gender
import io.reactivex.Completable
import org.threeten.bp.Duration
import org.threeten.bp.LocalDate
import org.threeten.bp.temporal.ChronoUnit
import timber.log.Timber
import java.util.concurrent.atomic.AtomicReference

/**
 * Process an account synchronization : fetch data from network, store it inside local storage.
 */
class SyncAccountInteractor(private val syncAccountService: SyncAccountService,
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

        return syncAccountService.syncUserInfo(squashDataOnFailure = false)
                .cache() // When user attaches to this completable
                .also { lastTry.set(Pair(System.currentTimeMillis(), it)) }
    }
    fun reinitCache(){
        lastTry.set(Pair(0, Completable.complete()))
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

        return accountService.updateAccount(accountId, AccountRequestBuilder.createAccountRequest {
            this.cellPhone = cellPhone
            optins {
                smsItm = true
            }
        })
    }
}

class UpdateProfileInteractor(private val accountService: AccountService, private val userProfile: UserProfile) {

    fun doUpdate(gender: Gender,
                 firstName: String,
                 lastName: String,
                 phone: String?,
                 cellPhone: String?,
                 birthDate: LocalDate?,
                 companyName: String?,
                 siren: String?,
                 removeLoyaltyOnConflict: Boolean = false): Completable {

        val account = userProfile.getAccount()
                ?: return Completable.error(IllegalStateException("An account should be set at that point"))

        val conflictOnLoyalty = when {
            !account.isLoyaltyPending && account.loyaltyCard == null -> false
            account.firstName != firstName || account.lastName != lastName || account.birthDate != birthDate -> true
            else -> false
        }

        if (conflictOnLoyalty && !removeLoyaltyOnConflict) {
            // Abort because conflict
            return Completable.error(WarningOnLostLoyaltyException())
        }

        AccountRequestBuilder.createAccountRequest {
            this.gender = gender
            this.firstName = firstName
            this.lastName = lastName
            this.phone = phone
            this.cellPhone = cellPhone
            this.birthDate = birthDate
            if (companyName != null && siren != null) {
                corporation {
                    this.companyName = companyName
                    this.siren = siren
                }
            }
            if (conflictOnLoyalty) {
                this.loyaltyCardNumber = ""
            }
        }.let {
            return accountService.updateAccount(userProfile.getAuthProfile()?.accountId!!, it)
        }
    }

    class WarningOnLostLoyaltyException : Exception("Loyalty will be lost because a loyalty-bound data has changed ! Use force=true to bypass (and lose the loyalty card).")
}