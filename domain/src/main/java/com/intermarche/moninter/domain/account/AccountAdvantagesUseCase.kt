package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.advantages.AdvantagesRepository
import com.intermarche.moninter.domain.advantages.BenefitsAdvantages
import com.intermarche.moninter.domain.checkout.UserNotConnectedException
import com.intermarche.moninter.domain.coupon.GetUserCouponsInteractor
import com.intermarche.moninter.domain.coupon.StoreCoupons
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyWallet
import com.intermarche.moninter.domain.loyalty.toLoyaltyIdentifiers
import com.intermarche.moninter.domain.remoteParams.RemoteParamsRepository
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.utils.runSuspendCatching
import io.reactivex.Maybe
import io.reactivex.Single
import kotlinx.coroutines.rx2.await
import org.threeten.bp.ZonedDateTime

@Suppress("LongParameterList", "TooManyFunctions")
class AccountAdvantagesUseCase(
    private val loyaltyRepository: LoyaltyRepository,
    private val advantagesRepository: AdvantagesRepository,
    private val couponsInteractor: GetUserCouponsInteractor,
    private val userProfile: UserProfile,
    private val accountService: AccountService,
    private val remoteParamsRepository: RemoteParamsRepository,
    private val now: Now,
) {

    fun getLoyaltyStatus(forceRefresh: Boolean = false): Single<LoyaltyStatus> {
        return Maybe.fromCallable {
            val localAccount = userProfile.getAccount()
            val accountId = userProfile.getAuthProfile()?.accountId
            if (localAccount == null || accountId == null) {
                null
            } else {
                Pair(localAccount, accountId)
            }
        }.flatMapSingleElement { (localAccount, accountId) ->
            if (localAccount.isLoyaltyPending || forceRefresh) {
                accountService.fetchAccount(accountId).subscribeOn(ItmSchedulers.io())
            } else {
                Single.just(localAccount)
            }
        }.map { account ->
            when {
                account.isPro -> LoyaltyStatus.Pro
                account.isLoyaltyPending -> LoyaltyStatus.Activating
                account.loyaltyCard == null -> LoyaltyStatus.None
                else -> LoyaltyStatus.Card(account)
            }
        }.switchIfEmpty(Single.just(LoyaltyStatus.SignedOut))
    }

    fun getLoyaltyInfos(account: Account): Single<LoyaltyState> = Single.fromCallable {
        account.toLoyaltyIdentifiers()
    }.flatMap {
        loyaltyRepository.getLoyaltyInfos(
            loyaltyIdentifiers = it,
            dateTime = ZonedDateTime.now(),
            forceLoad = true,
        )
    }

    suspend fun getStoreVoucher(): Result<StoreCoupons> =
        runSuspendCatching {
            couponsInteractor.getAllCoupons().map { listStoreCoupons ->
                listStoreCoupons.first {
                    it.storeId == (userProfile.getAccount()?.storeId ?: "")
                }
            }.await()
        }

    fun getCurrentMonth(): Single<Int> {
        return Single.just(
            now.localDate().month.ordinal,
        )
    }

    fun getUserDisplayName(): Single<String> {
        return Single.fromCallable {
            userProfile.getAccount()?.firstName ?: ""
        }
    }

    suspend fun getWalletActivationID(userId: String): Result<LoyaltyWallet> {
        return loyaltyRepository.getWalletActivationUrl(userId)
    }

    suspend fun getWinningChallengesUrl(dateInstall: String): Result<String> {
        runSuspendCatching {
            return remoteParamsRepository.getWinningChallengesUrl()?.takeUnless { it.isBlank() }
                ?.let { url ->
                    userProfile.getAccount()?.let { account ->
                        loyaltyRepository.getLoyaltyData(account).getOrNull()
                            ?.takeUnless { it.cardToken.isBlank() }?.let { data ->
                                Result.success(
                                    "$url?source=app_android&" +
                                        "card_token=${data.cardToken}&" +
                                        "sourced_at=$dateInstall",
                                )
                            }
                    }
                } ?: kotlin.run {
                Result.failure(Throwable("Error while fetching URL components"))
            }
        }
    }

    suspend fun getInstantWinAppUrl(): Result<String> {
        runSuspendCatching {
            return remoteParamsRepository.getInstantWinGameUrl()?.takeUnless { it.isBlank() }
                ?.let { url ->
                    userProfile.getAccount()?.let { account ->
                        loyaltyRepository.getLoyaltyData(account).getOrNull()
                            ?.let { data ->
                                Result.success(
                                    "$url?email=${data.email}&" +
                                        "card=${data.cardToken}&firstname=${data.firstName}",
                                )
                            }
                    }
                } ?: kotlin.run {
                Result.failure(Throwable("Error while fetching URL components"))
            }
        }
    }

    suspend fun getEVouchersUrl(): Result<String> {
        runSuspendCatching {
            val storeId = userProfile.getAccount()?.storeId
            val account = userProfile.getAccount()
            val url = remoteParamsRepository.getEVouchersUrl()?.takeUnless { it.isBlank() }
            return if (storeId != null && account != null && !url.isNullOrBlank()) {
                loyaltyRepository.getLoyaltyData(account).getOrNull()
                    ?.takeUnless { it.cardToken.isBlank() }?.let { data ->
                        Result.success(
                            "$url?source=app_android&" +
                                "card_token=${data.cardToken}&store_external_ref=$storeId",
                        )
                    } ?: Result.failure(Throwable("Error while fetching URL components"))
            } else {
                Result.failure(Throwable("Error while fetching URL components"))
            }
        }
    }

    suspend fun getGamesRulesUrl(): Result<String> {
        runSuspendCatching {
            return remoteParamsRepository.getInstantGameRulesUrl()?.takeUnless { it.isBlank() }
                ?.let { url -> Result.success(url) } ?: kotlin.run {
                Result.failure(Throwable("Error while fetching URL components"))
            }
        }
    }

    suspend fun getGamesHowToPlayUrl(): Result<String> {
        runSuspendCatching {
            return remoteParamsRepository.getInstantGameHowToPlayUrl()?.takeUnless { it.isBlank() }
                ?.let { url -> Result.success(url) } ?: kotlin.run {
                Result.failure(Throwable("Error while fetching URL components"))
            }
        }
    }

    suspend fun getBenefits(): Result<BenefitsAdvantages> {
        runSuspendCatching {
            return userProfile.getAuthProfile()?.accountId?.let {
                advantagesRepository.getBenefits(it)
            } ?: kotlin.run {
                Result.failure(UserNotConnectedException())
            }
        }
    }

    suspend fun forceDeleteCard(): Result<Unit> {
        runSuspendCatching {
            val userAccount = userProfile.getAccount()
            return userProfile.getAuthProfile()?.accountId?.let { accountId ->
                loyaltyRepository.deleteLoyaltyCard(
                    accountId,
                    firstName = userAccount?.firstName,
                    lastName = userAccount?.lastName,
                    oldCartNumber = userAccount?.loyaltyCard?.cardNumber,
                )
            } ?: run {
                Result.failure(UserNotConnectedException())
            }
        }
    }
}

sealed class LoyaltyStatus {
    class Card(val account: Account) : LoyaltyStatus()
    object Pro : LoyaltyStatus()
    object None : LoyaltyStatus()
    object Activating : LoyaltyStatus()
    object SignedOut : LoyaltyStatus()
}
