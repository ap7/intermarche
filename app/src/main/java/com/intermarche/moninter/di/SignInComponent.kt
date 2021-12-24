package com.intermarche.moninter.di

import com.intermarche.moninter.ui.account.management.AccountNotConnectedFragment
import com.intermarche.moninter.ui.account.signin.LegacySignInActivity
import com.intermarche.moninter.ui.welcome.WelcomeActivity
import dagger.Subcomponent

@SignInScope
@Subcomponent(modules = arrayOf(SignInModule::class))
interface SignInComponent {

    fun inject(activity: LegacySignInActivity)
    fun inject(activity: WelcomeActivity)
    fun inject(activity: AccountNotConnectedFragment)

    @dagger.Subcomponent.Builder
    interface Builder {
        fun signInModule(module: SignInModule): Builder
        fun build(): SignInComponent
    }
}
