package com.intermarche.moninter.ui.account.signin

import com.intermarche.moninter.ui.welcome.WelcomeActivity
import dagger.Subcomponent

@SignInScope
@Subcomponent(modules = arrayOf(SignInModule::class))
interface SignInComponent {

    fun inject(activity: SignInActivity)
    fun inject(activity: WelcomeActivity)

    @dagger.Subcomponent.Builder
    interface Builder {
        fun signInModule(module: SignInModule): SignInComponent.Builder
        fun build(): SignInComponent
    }
}