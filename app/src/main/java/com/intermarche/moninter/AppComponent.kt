package com.intermarche.moninter

import com.intermarche.moninter.network.NetworkModule
import com.intermarche.moninter.ui.RouterActivity
import com.intermarche.moninter.ui.account.account.AccountActivity
import com.intermarche.moninter.ui.account.account.AccountInfoActivity
import com.intermarche.moninter.ui.account.SignUpComponent
import com.intermarche.moninter.ui.account.loyalty.BarcodeScannerModule
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyPendingActivity
import com.intermarche.moninter.ui.account.signin.SignInComponent
import com.intermarche.moninter.ui.cart.ShoppingCartActivity
import com.intermarche.moninter.ui.home.HomeActivity
import com.intermarche.moninter.ui.home.SplashScreenActivity
import com.intermarche.moninter.ui.search.SearchActivity
import com.intermarche.moninter.ui.store.StoreDetailActivity
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(modules = arrayOf(AppModule::class, NetworkModule::class, BarcodeScannerModule::class))
interface AppComponent {

    fun signUpComponentBuilder(): SignUpComponent.Builder
    fun signInComponentBuilder(): SignInComponent.Builder

    fun inject(activity: SplashScreenActivity)
    fun inject(activity: RouterActivity)
    fun inject(activity: StoreDetailActivity)
    fun inject(activity: StoreLocatorActivity)
    fun inject(activity: SearchActivity)
    fun inject(activity: LoyaltyActivity)
    fun inject(activity: LoyaltyPendingActivity)
    fun inject(activity: AccountActivity)
    fun inject(activity: AccountInfoActivity)
    fun inject(activity: ShoppingCartActivity)
    fun inject(activity: HomeActivity)
}