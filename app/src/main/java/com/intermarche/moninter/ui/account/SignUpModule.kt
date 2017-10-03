package com.intermarche.moninter.ui.account

import android.content.Context
import com.intermarche.moninter.R
import com.intermarche.moninter.data.LocalPreferences
import com.intermarche.moninter.data.account.Account.Country
import com.intermarche.moninter.data.account.Account.Gender
import com.intermarche.moninter.network.account.AccountService
import com.intermarche.moninter.ui.account.SignUpViewModel.SignUpFormModel
import com.intermarche.moninter.ui.account.loyalty.LoyaltyViewModel
import com.intermarche.moninter.ui.account.loyalty.LoyaltyViewModel.LoyaltyCreationFormModel
import dagger.Module
import dagger.Provides

@Module
class SignUpModule {

    @SignUpScope
    @Provides
    fun provideSignUpFormOptins(context: Context): List<SignUpFormModel.OptinValue> {
        return context.resources.getIntArray(R.array.optins_code)
                .zip(context.resources.getStringArray(R.array.optins_label)) { code, label -> SignUpFormModel.OptinValue(code == 1, label) }
    }

    @SignUpScope
    @Provides
    fun provideLoyaltyCreationFormOptins(context: Context): List<LoyaltyCreationFormModel.OptinValue> {
        return context.resources.getIntArray(R.array.optins_code)
                .zip(context.resources.getStringArray(R.array.optins_label)) { code, label -> LoyaltyCreationFormModel.OptinValue(code == 1, label) }
    }

    @SignUpScope
    @Provides
    fun provideSignUpViewModel(accountService: AccountService,
                               userPreferences: LocalPreferences,
                               countries: List<Country>,
                               genders: List<Gender>,
                               optinValues: List<SignUpFormModel.OptinValue>): SignUpViewModel {
        val form = SignUpFormModel(defaultCountry = countries.find { it.code == "FRA" })
        return SignUpViewModel(accountService, userPreferences, form, countries, genders, optinValues, true)
    }

    @SignUpScope
    @Provides
    fun provideLoyaltyViewModel(accountService: AccountService,
                                userPreferences: LocalPreferences,
                                countries: List<Country>,
                                genders: List<Gender>,
                                optinValues: List<LoyaltyCreationFormModel.OptinValue>): LoyaltyViewModel {
        val form = LoyaltyCreationFormModel(defaultCountry = countries.find { it.code == "FRA" })
        return LoyaltyViewModel(accountService, userPreferences, form, countries, genders, optinValues, true)
    }
}