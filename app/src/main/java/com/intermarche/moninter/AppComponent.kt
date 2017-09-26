package com.intermarche.moninter

import com.intermarche.moninter.ui.RouterActivity
import com.intermarche.moninter.ui.account.SignInActivity
import com.intermarche.moninter.ui.account.SignUpComponent
import com.intermarche.moninter.ui.account.loyalty.LoyaltyStoreActivity
import com.intermarche.moninter.ui.home.SplashScreenActivity
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(modules = arrayOf(AppModule::class))
interface AppComponent {

    fun signUpComponentBuilder(): SignUpComponent.Builder

    fun inject(activity: SplashScreenActivity)
    fun inject(activity: SignInActivity)
    fun inject(activity: RouterActivity)
    fun inject(activity: LoyaltyStoreActivity)
}