package com.intermarche.moninter.di

import com.intermarche.moninter.ui.account.legal.notice.AccountLegalNoticeActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFormActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyLinkingActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyStoreActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltySuccessActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyTosActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyTosFragment
import com.intermarche.moninter.ui.account.management.AccountCompletionActivity
import com.intermarche.moninter.ui.account.management.AccountCompletionFragment
import com.intermarche.moninter.ui.account.management.address.AccountAddressesActivity
import com.intermarche.moninter.ui.account.management.credential.AccountChangeMailActivity
import com.intermarche.moninter.ui.account.management.credential.AccountChangePasswordActivity
import com.intermarche.moninter.ui.account.management.credential.AccountCredentialsInfosActivity
import com.intermarche.moninter.ui.account.management.profile.AccountProfileActivity
import com.intermarche.moninter.ui.account.signup.SignUpCredentialsBaseActivity
import com.intermarche.moninter.ui.account.signup.SignUpTypeActivity
import com.intermarche.moninter.ui.account.signup.SignUpTypePartFragment
import com.intermarche.moninter.ui.account.signup.SignUpTypeProFragment
import com.intermarche.moninter.ui.checkout.signup.CheckoutSignUpTypeActivity
import dagger.Subcomponent

@SignUpScope
@Subcomponent(modules = [SignUpModule::class, AccountLegalNoticeModule::class])
interface SignUpComponent {

    fun inject(activity: SignUpCredentialsBaseActivity)
    fun inject(activity: SignUpTypeActivity)

    fun inject(fragment: SignUpTypeProFragment)
    fun inject(fragment: SignUpTypePartFragment)

    fun inject(activity: LoyaltyStoreActivity)
    fun inject(activity: LoyaltyLinkingActivity)
    fun inject(activity: LoyaltyFormActivity)
    fun inject(activity: LoyaltyTosActivity)
    fun inject(loyaltyTosFragment: LoyaltyTosFragment)
    fun inject(activity: LoyaltySuccessActivity)

    fun inject(activity: AccountProfileActivity)
    fun inject(activity: AccountAddressesActivity)
    fun inject(activity: AccountChangePasswordActivity)
    fun inject(activity: AccountCredentialsInfosActivity)
    fun inject(activity: AccountChangeMailActivity)
    fun inject(activity: AccountCompletionActivity)
    fun inject(fragment: AccountCompletionFragment)
    fun inject(activity: CheckoutSignUpTypeActivity)
    fun inject(activity: AccountLegalNoticeActivity)

    @Subcomponent.Builder
    interface Builder {
        fun signUpModule(module: SignUpModule): SignUpComponent.Builder
        fun build(): SignUpComponent
    }
}
