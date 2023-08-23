package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.NoAccountFound
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import io.reactivex.Completable
import kotlinx.coroutines.rx2.rxCompletable
import org.threeten.bp.Duration
import org.threeten.bp.LocalDate
import org.threeten.bp.temporal.ChronoUnit
import timber.log.Timber
import java.util.concurrent.atomic.AtomicReference

/**
 * Process an account synchronization : fetch data from network, store it inside local storage.
 */
class SyncAccountInteractor(
    private val syncAccountService: SyncAccountService,
    private val cacheDuration: Duration = Duration.of(30, ChronoUnit.SECONDS),
) {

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
            .ignoreElement()
            .cache() // When user attaches to this completable
            .also { lastTry.set(Pair(System.currentTimeMillis(), it)) }
    }

    fun reinitCache() {
        lastTry.set(Pair(0, Completable.complete()))
    }
}

class UpdateProfileInteractor(
    private val accountService: AccountService,
    private val loyaltyRepository: LoyaltyRepository,
    private val userProfile: UserProfile,
) {
    @Suppress("ReturnCount")
    fun doUpdate(
        lastName: String?,
        firstName: String?,
        gender: Gender,
        phone: String?,
        cellPhone: String?,
        birthDate: LocalDate?,
        companyName: String?,
        companyId: String?,
        removeLoyaltyOnConflict: Boolean = false,
        nif: String?,
    ): Completable {
        val account = userProfile.getAccount() ?: return Completable.error(NoAccountFound())
        val accountId =
            userProfile.getAuthProfile()?.accountId ?: return Completable.error(NoAccountFound())
        val conflictOnLoyalty = when {
            !account.isLoyaltyPending && account.loyaltyCard == null -> false
            account.birthDate != birthDate -> true
            else -> false
        }

        if (conflictOnLoyalty && !removeLoyaltyOnConflict) {
            // Abort because conflict
            return Completable.error(WarningOnLostLoyaltyException())
        }

        return rxCompletable {
            val accountRequest = AccountRequestBuilder.createAccountRequest {
                this.firstName = firstName
                this.lastName = lastName
                this.gender = gender
                this.phone = phone
                this.cellPhone = cellPhone
                this.birthDate = birthDate
                this.nif = nif
                if (companyName != null && companyId != null) {
                    corporation {
                        this.companyName = companyName
                        this.companyId = companyId
                    }
                }
            }
            if (conflictOnLoyalty) {
                loyaltyRepository.deleteLoyaltyCard(
                    accountId,
                    account.firstName,
                    account.lastName,
                    account.loyaltyCard?.cardNumber,
                ).getOrThrow()
            }
            accountService.updateAccountNew(accountId, accountRequest).getOrThrow()
        }
    }

    class WarningOnLostLoyaltyException :
        Exception(
            "Loyalty will be lost because a loyalty-bound data has changed ! Use force=tru" +
                "e to bypass (and lose the loyalty card).",
        )
}
