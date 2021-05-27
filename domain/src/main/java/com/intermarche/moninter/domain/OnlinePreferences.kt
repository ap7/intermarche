package com.intermarche.moninter.domain

import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.checkout.CheckoutData
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.utils.Optional
import io.reactivex.Observable

interface OnlinePreferences {

    fun saveAuthProfile(authProfile: AuthProfile)
    fun getAuthProfile(): AuthProfile?
    fun removeAuthProfile()
    fun containsAuthProfile(): Boolean

    fun saveAccount(account: Account)
    fun getAccount(): Account?
    fun observeAccount(): Observable<Optional<Account>>
    fun removeAccount()
    fun containsAccount(): Boolean

    fun saveLoyaltyStore(store: Store)
    fun getLoyaltyStore(): Store?
    fun removeLoyaltyStore()
    fun containsLoyaltyStore(): Boolean
    fun observeLoyaltyStore(): Observable<StoreStatus>

    fun isAnimationConsentAccepted(animationId: Int): Boolean
    fun saveConsentAnimation(animationId: Int, accepted: Boolean)
    fun getAnimationAcceptedId(): List<Int>?
    fun removeConsentAnimation()

    fun saveStockChanged(productIds: List<String>)
    fun getStockChanged(): List<String>
    fun removeStockChanged()

    fun isSmartConsoQuestionnaireOnBoardingShowed(): Boolean
    fun onSmartConsoQuestionnaireOnBoardingShowed()

    fun isSmartConsoConsetShowed(): Boolean
    fun onSmartConsoConsetShowed()

    fun isHomeRemoteRowHide(id: Int): Boolean
    fun hideHomeRemoteRow(id: Int)

    fun clearSmartConsoPrefences()

    fun saveCheckoutData(checkoutData: CheckoutData)
    fun clearCheckoutData()
    fun getCheckoutData():CheckoutData?
    fun reset()



}
