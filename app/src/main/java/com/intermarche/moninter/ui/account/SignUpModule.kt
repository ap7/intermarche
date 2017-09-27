package com.intermarche.moninter.ui.account

import android.content.Context
import com.intermarche.moninter.R
import com.intermarche.moninter.data.LocalPreferences
import com.intermarche.moninter.data.account.Account.Country
import com.intermarche.moninter.data.account.Account.Gender
import com.intermarche.moninter.network.account.AccountService
import com.intermarche.moninter.network.account.SignInService
import com.intermarche.moninter.ui.account.SignUpViewModel.SignUpFormModel
import com.intermarche.moninter.ui.account.SignUpViewModel.SignUpFormModel.OptinValue
import com.intermarche.moninter.ui.account.signin.SignInViewModel
import dagger.Module
import dagger.Provides

@Module
class SignUpModule {

    @SignUpScope
    @Provides
    fun provideSignupFormCountries(context: Context): List<Country> {
        return context.resources.getStringArray(R.array.country_code)
                .zip(context.resources.getStringArray(R.array.countries)) { code, label -> Country(code, label) }
    }

    @SignUpScope
    @Provides
    fun provideSignupFormGenders(context: Context): List<Gender> {
        return context.resources.getIntArray(R.array.genders_code)
                .zip(context.resources.getStringArray(R.array.genders_label)) { code, label -> Gender(code, label) }
    }

    @SignUpScope
    @Provides
    fun provideSignupFormOptins(context: Context): List<OptinValue> {
        return context.resources.getIntArray(R.array.optins_code)
                .zip(context.resources.getStringArray(R.array.optins_label)) { code, label -> OptinValue(code == 1, label) }
    }

    @SignUpScope
    @Provides
    fun provideSignUpViewModel(accountService: AccountService,
                               userPreferences: LocalPreferences,
                               countries: List<Country>,
                               genders: List<Gender>,
                               optinValues: List<OptinValue>): SignUpViewModel {
        val form = SignUpFormModel(defaultCountry = countries.find { it.code == "FRA" })
        return SignUpViewModel(accountService, userPreferences, form, countries, genders, optinValues, true)
    }

    @SignUpScope
    @Provides
    fun provideSignInViewModel(signInService: SignInService): SignInViewModel {
        return SignInViewModel(signInService)
    }
}