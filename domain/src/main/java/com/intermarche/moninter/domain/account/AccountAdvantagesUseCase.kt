package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.coupon.GetUserCouponsInteractor
import com.intermarche.moninter.domain.coupon.StoreCoupons
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.toLoyaltyIdentifiers
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Maybe
import io.reactivex.Single
import io.reactivex.SingleSource
import org.threeten.bp.ZonedDateTime

class AccountAdvantagesUseCase(
    private val loyaltyRepository: LoyaltyRepository,
    private val couponsInteractor: GetUserCouponsInteractor,
    private val userProfile: UserProfile,
    private val accountService: AccountService,
    private val now: Now
) {

    fun getLoyaltyStatus(): Single<LoyaltyStatus> {
        return Maybe.fromCallable {
            val localAccount = userProfile.getAccount()
            val accountId = userProfile.getAuthProfile()?.accountId
            if (localAccount == null || accountId == null) {
                null
            } else {
                Pair(localAccount, accountId)
            }
        }.flatMapSingleElement { (localAccount, accountId) ->
            if (localAccount.isLoyaltyPending) {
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
        }.switchIfEmpty(SingleSource { LoyaltyStatus.SignedOut })
    }

    fun getLoyaltyInfos(account: Account): Single<LoyaltyState> {
        return loyaltyRepository.getLoyaltyInfos(
            loyaltyIdentifiers = account.toLoyaltyIdentifiers()!!,
            dateTime = ZonedDateTime.now(),
            forceLoad = true
        )
    }

    fun getVouchersInfosForStore(): Maybe<StoreCoupons> {
        return couponsInteractor.getAllCoupons().flatMapMaybe { listStoreCoupons ->
            Maybe.fromCallable {
                listStoreCoupons.firstOrNull {
                    it.storeId == userProfile.getAccount()?.storeId ?: ""
                }
            }
        }
    }

    fun getCurrentMonth(): Single<Int> {
        return Single.just(
            now.localDate().month.ordinal
        )
    }

    fun getUserDisplayName(): Single<String> {
        return Single.fromCallable {
            userProfile.getAccount()?.fullName ?: ""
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
