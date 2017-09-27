package com.intermarche.moninter

import com.intermarche.moninter.ui.RouterActivity
import com.intermarche.moninter.ui.account.SignUpComponent
import com.intermarche.moninter.ui.account.signin.SignInComponent
import com.intermarche.moninter.ui.home.SplashScreenActivity
import com.intermarche.moninter.ui.store.StoreDetailActivity
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(modules = arrayOf(AppModule::class))
interface AppComponent {

    fun signUpComponentBuilder(): SignUpComponent.Builder
    fun signInComponentBuilder(): SignInComponent.Builder

    fun inject(activity: SplashScreenActivity)
    fun inject(activity: RouterActivity)
    fun inject(activity: StoreDetailActivity)
}