package com.intermarche.moninter.di

import com.intermarche.moninter.ui.account.loyalty.LoyaltyBarCodeScannerActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFormActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyLinkingActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyStoreActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltySuccessActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyTosActivity
import com.intermarche.moninter.ui.account.management.AccountCompletionActivity
import com.intermarche.moninter.ui.account.management.AccountCompletionFragment
import com.intermarche.moninter.ui.account.management.AccountCredentialsActivity
import com.intermarche.moninter.ui.account.management.address.AccountAddressesActivity
import com.intermarche.moninter.ui.account.management.profile.AccountProfileActivity
import com.intermarche.moninter.ui.account.signup.SignUpCredentialsBaseActivity
import com.intermarche.moninter.ui.account.signup.SignUpTypeActivity
import com.intermarche.moninter.ui.account.signup.SignUpTypePartMinimumFragment
import com.intermarche.moninter.ui.account.signup.SignUpTypePartFragment
import com.intermarche.moninter.ui.account.signup.SignUpTypeProBaseActivity
import com.intermarche.moninter.ui.account.signup.SignUpTypeProBaseFragment
import com.intermarche.moninter.ui.checkout.signup.CheckoutSignUpTypeActivity
import com.intermarche.moninter.ui.checkout.signup.CheckoutSignUpTypePartFragment
import dagger.Subcomponent

@SignUpScope
@Subcomponent(modules = [SignUpModule::class])
interface SignUpComponent {

    fun inject(activity: SignUpCredentialsBaseActivity)
    fun inject(activity: SignUpTypeActivity)
    fun inject(activity: SignUpTypeProBaseActivity)

    fun inject(fragment: SignUpTypeProBaseFragment)
    fun inject(fragment: SignUpTypePartMinimumFragment)
    fun inject(fragment: SignUpTypePartFragment)

    fun inject(activity: LoyaltyStoreActivity)
    fun inject(activity: LoyaltyLinkingActivity)
    fun inject(activity: LoyaltyFormActivity)
    fun inject(activity: LoyaltyTosActivity)
    fun inject(activity: LoyaltySuccessActivity)
    fun inject(activity: LoyaltyBarCodeScannerActivity)

    fun inject(activity: AccountProfileActivity)
    fun inject(activity: AccountAddressesActivity)
    fun inject(activity: AccountCredentialsActivity)
    fun inject(activity: AccountCompletionActivity)
    fun inject(fragment: AccountCompletionFragment)

    fun inject(activity: CheckoutSignUpTypeActivity)
    fun inject(fragment: CheckoutSignUpTypePartFragment)

    @Subcomponent.Builder
    interface Builder {
        fun signUpModule(module: SignUpModule): SignUpComponent.Builder
        fun build(): SignUpComponent
    }
}
