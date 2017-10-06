package com.intermarche.moninter.ui.account

import com.intermarche.moninter.ui.account.loyalty.LoyaltyAssociationActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyCreationFormActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyStoreActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyTosActivity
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
    fun inject(activity: LoyaltyAssociationActivity)
    fun inject(activity: LoyaltyCreationFormActivity)
    fun inject(activity: LoyaltyTosActivity)

    @Subcomponent.Builder
    interface Builder {
        fun signUpModule(module: SignUpModule): SignUpComponent.Builder
        fun build(): SignUpComponent
    }
}
