package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.coupon.GetUserCouponsInteractor
import com.intermarche.moninter.domain.coupon.StoreCoupons
import com.intermarche.moninter.domain.discount.GetUserDiscountCodesInteractor
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyWallet
import com.intermarche.moninter.domain.loyalty.toLoyaltyIdentifiers
import com.intermarche.moninter.domain.loyalty.voucher.GetUserVouchersInteractor
import com.intermarche.moninter.domain.remoteParams.RemoteParamsRepository
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.utils.runSuspendCatching
import io.reactivex.Maybe
import io.reactivex.Single
import org.threeten.bp.ZonedDateTime

@Suppress("LongParameterList")
class AccountAdvantagesUseCase(
    private val loyaltyRepository: LoyaltyRepository,
    private val couponsInteractor: GetUserCouponsInteractor,
    private val discountCodeInteractor: GetUserDiscountCodesInteractor,
    private val userVouchers: GetUserVouchersInteractor,
    private val userProfile: UserProfile,
    private val accountService: AccountService,
    private val remoteParamsRepository: RemoteParamsRepository,
    private val now: Now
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
            forceLoad = true
        )
    }

    fun getAllVouchersInfos(): Single<VouchersAdvantagesData> {
        return couponsInteractor.getAllCoupons().map { listStoreCoupons ->
            val matchingVoucher = listStoreCoupons.firstOrNull {
                it.storeId == userProfile.getAccount()?.storeId ?: ""
            }
            val nbVouchers = matchingVoucher?.coupons?.size ?: 0
            var closestUsageDate: ZonedDateTime? = null
            var vouchersUsableCount = 0
            matchingVoucher?.coupons?.forEach { coupon ->
                closestUsageDate?.let {
                    if (coupon.endDate.isEqual(it)) vouchersUsableCount++
                }
                if (closestUsageDate == null || coupon.endDate.isBefore(closestUsageDate)
                ) {
                    vouchersUsableCount = 1
                    closestUsageDate = coupon.endDate
                }
            }
            VouchersAdvantagesData(
                nbVouchers,
                matchingVoucher,
                closestUsageDate,
                vouchersUsableCount
            )
        }
    }

    fun getCurrentMonth(): Single<Int> {
        return Single.just(
            now.localDate().month.ordinal
        )
    }

    fun getUserDisplayName(): Single<String> {
        return Single.fromCallable {
            userProfile.getAccount()?.firstName ?: ""
        }
    }

    fun getUserVoucherNumber(): Single<Int> {
        return userVouchers.getUserVouchers(true).map { it.available.size }
    }

    fun getDiscountCodes(): Single<VouchersAdvantagesData> {
        return discountCodeInteractor.execute().map { listBenefits ->
            val nbCodes = listBenefits.size
            var closestUsageDate: ZonedDateTime? = null
            var codesUsableCount = 0
            listBenefits.forEach { code ->
                closestUsageDate?.let {
                    if (code.endDate?.isEqual(it) == true) codesUsableCount++
                }
                if (closestUsageDate == null || code.endDate?.isBefore(closestUsageDate) == true) {
                    codesUsableCount = 1
                    closestUsageDate = code.endDate
                }
            }
            VouchersAdvantagesData(
                nbCodes,
                null,
                closestUsageDate,
                codesUsableCount
            )
        }
    }

    suspend fun getWalletActivationID(userId: String): Result<LoyaltyWallet> {
        return loyaltyRepository.getWalletActivationUrl(userId)
    }

    suspend fun getWinningChallengesUrl(): Result<String> {
        runSuspendCatching {
            return remoteParamsRepository.getWinningChallengesUrl()?.takeUnless { it.isBlank() }
                ?.let { url ->
                    userProfile.getAuthProfile()?.accountId?.takeUnless { it.isBlank() }
                        ?.let { accountId ->
                            loyaltyRepository.getLoyaltyToken(accountId).getOrNull()
                                ?.takeUnless { it.isBlank() }?.let { token ->
                                    Result.success("$url?card_token=$token")
                                }
                        }
                } ?: kotlin.run {
                Result.failure(Throwable("Error while fetching URL components"))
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

data class VouchersAdvantagesData(
    val nbVouchers: Int,
    val storeCoupons: StoreCoupons?,
    val dateEndUsage: ZonedDateTime?,
    val nbVouchersUsage: Int
)
