package com.intermarche.moninter.ui.account

import dagger.Subcomponent

@SignUpScope
@Subcomponent(modules = arrayOf(SignUpModule::class))
interface SignUpComponent {

    fun inject(activity: SignUpEmailActivity)
    fun inject(activity: SignUpIdentityActivity)
    fun inject(activity: SignUpProActivity)

    fun inject(fragment: SignUpIdentityFormPartFragment)
    fun inject(fragment: SignUpIdentityFormProFragment)

    @Subcomponent.Builder
    interface Builder {
        fun signUpModule(module: SignUpModule): SignUpComponent.Builder
        fun build(): SignUpComponent
    }
}
