package com.intermarche.moninter.ui.account.signin

import dagger.Subcomponent

@SignInScope
@Subcomponent(modules = arrayOf(SignInModule::class))
interface SignInComponent {

    fun inject(activity: SignInActivity)

    @dagger.Subcomponent.Builder
    interface Builder {
        fun signInModule(module: SignInModule): SignInComponent.Builder
        fun build(): SignInComponent
    }
}