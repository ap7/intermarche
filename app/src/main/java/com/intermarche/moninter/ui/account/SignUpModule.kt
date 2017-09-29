package com.intermarche.moninter.ui.account

import com.intermarche.moninter.data.LocalPreferences
import com.intermarche.moninter.data.account.Account.Country
import com.intermarche.moninter.data.account.Account.Gender
import com.intermarche.moninter.network.account.AccountService
import com.intermarche.moninter.ui.account.SignUpViewModel.SignUpFormModel
import com.intermarche.moninter.ui.account.SignUpViewModel.SignUpFormModel.OptinValue
import dagger.Module
import dagger.Provides

@Module
class SignUpModule {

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
}