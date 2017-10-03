package com.intermarche.moninter.ui.account

import com.intermarche.moninter.ui.account.loyalty.LoyaltyAssociationActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyCreationFormActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyStoreActivity
import dagger.Subcomponent

@SignUpScope
@Subcomponent(modules = arrayOf(SignUpModule::class))
interface SignUpComponent {

    fun inject(activity: SignUpEmailActivity)
    fun inject(activity: SignUpIdentityActivity)
    fun inject(activity: SignUpProActivity)

    fun inject(activity: LoyaltyStoreActivity)
    fun inject(activity: LoyaltyAssociationActivity)
    fun inject(activity: LoyaltyCreationFormActivity)

    fun inject(fragment: SignUpIdentityFormPartFragment)
    fun inject(fragment: SignUpIdentityFormProFragment)

    @Subcomponent.Builder
    interface Builder {
        fun signUpModule(module: SignUpModule): SignUpComponent.Builder
        fun build(): SignUpComponent
    }
}
