package com.intermarche.moninter

import com.intermarche.moninter.ui.account.SignUpComponent
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(modules = arrayOf(AppModule::class))
interface AppComponent {

    fun signUpComponentBuilder(): SignUpComponent.Builder
}