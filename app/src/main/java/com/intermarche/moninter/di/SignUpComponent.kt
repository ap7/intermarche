package com.intermarche.moninter.di

import com.intermarche.moninter.ui.account.management.AccountAddressesActivity
import com.intermarche.moninter.ui.account.management.AccountProfileActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyBarCodeScannerActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFormActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyLinkingActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyStoreActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltySuccessActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyTosActivity
import com.intermarche.moninter.ui.account.management.AccountCompleteFormActivity
import com.intermarche.moninter.ui.account.management.AccountCredentialsActivity
import com.intermarche.moninter.ui.account.signup.SignUpEmailActivity
import com.intermarche.moninter.ui.account.signup.SignUpIdentityActivity
import com.intermarche.moninter.ui.account.signup.SignUpIdentityFormPartFragment
import com.intermarche.moninter.ui.account.signup.SignUpIdentityFormProFragment
import com.intermarche.moninter.ui.account.signup.SignUpProActivity
import dagger.Subcomponent

@SignUpScope
@Subcomponent(modules = arrayOf(SignUpModule::class))
interface SignUpComponent {

    fun inject(activity: SignUpEmailActivity)
    fun inject(activity: SignUpIdentityActivity)
    fun inject(activity: SignUpProActivity)

    fun inject(fragment: SignUpIdentityFormPartFragment)
    fun inject(fragment: SignUpIdentityFormProFragment)

    fun inject(activity: LoyaltyStoreActivity)
    fun inject(activity: LoyaltyLinkingActivity)
    fun inject(activity: LoyaltyFormActivity)
    fun inject(activity: LoyaltyTosActivity)
    fun inject(activity: LoyaltySuccessActivity)
    fun inject(activity: LoyaltyBarCodeScannerActivity)

    fun inject(activity: AccountProfileActivity)
    fun inject(activity: AccountAddressesActivity)
    fun inject(activity: AccountCredentialsActivity)
    fun inject(activity: AccountCompleteFormActivity)

    @Subcomponent.Builder
    interface Builder {
        fun signUpModule(module: SignUpModule): SignUpComponent.Builder
        fun build(): SignUpComponent
    }
}
