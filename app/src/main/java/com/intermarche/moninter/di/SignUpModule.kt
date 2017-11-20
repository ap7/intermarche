package com.intermarche.moninter.di

import android.content.Context
import com.google.android.gms.vision.barcode.Barcode
import com.intermarche.moninter.R
import com.intermarche.moninter.data.network.account.AccountService
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.ui.account.loyalty.LoyaltyViewModel
import com.intermarche.moninter.ui.account.loyalty.LoyaltyViewModel.LoyaltyFormModel
import com.intermarche.moninter.ui.account.management.AccountAddressesViewModel
import com.intermarche.moninter.ui.account.management.AccountCompleteFormViewModel
import com.intermarche.moninter.ui.account.management.AccountCompleteFormViewModel.CompleteFormModel
import com.intermarche.moninter.ui.account.management.AccountCredentialsViewModel
import com.intermarche.moninter.ui.account.management.AccountProfileViewModel
import com.intermarche.moninter.ui.account.management.AccountProfileViewModel.AccountProfileFormModel
import com.intermarche.moninter.ui.account.signup.SignUpViewModel
import com.intermarche.moninter.ui.account.signup.SignUpViewModel.SignUpFormModel
import dagger.Module
import dagger.Provides
import io.reactivex.subjects.PublishSubject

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
    fun provideLoyaltyCreationFormOptins(context: Context): List<LoyaltyFormModel.OptinValue> {
        return context.resources.getIntArray(R.array.optins_code)
                .zip(context.resources.getStringArray(R.array.optins_label)) { code, label -> LoyaltyFormModel.OptinValue(code == 1, label) }
    }

    @SignUpScope
    @Provides
    fun provideSignUpViewModel(accountService: AccountService,
                               userPreferences: LocalPreferences,
                               countries: List<Country>,
                               genders: List<Gender>,
                               optinValues: List<SignUpFormModel.OptinValue>): SignUpViewModel {
        val form = SignUpFormModel(defaultCountry = countries.find { it.code == Country.FRANCE_CODE })
        return SignUpViewModel(accountService, userPreferences, form, countries, genders, optinValues, true)
    }

    @SignUpScope
    @Provides
    fun provideLoyaltyViewModel(accountService: AccountService,
                                userProfile: UserProfile,
                                barCodeEmitter: PublishSubject<Barcode>,
                                countries: List<Country>,
                                genders: List<Gender>,
                                optinValues: List<LoyaltyFormModel.OptinValue>): LoyaltyViewModel {
        val form = LoyaltyFormModel(defaultCountry = countries.find { it.code == Country.FRANCE_CODE })
        return LoyaltyViewModel(accountService, userProfile, form, barCodeEmitter, countries, genders, optinValues, true)
    }

    @SignUpScope
    @Provides
    fun provideAccountProfileViewModel(accountService: AccountService,
                                       userProfile: UserProfile,
                                       genders: List<Gender>): AccountProfileViewModel = AccountProfileViewModel(accountService, userProfile, AccountProfileFormModel(), genders)

    @SignUpScope
    @Provides
    fun provideAccountAddressesViewModel(userProfile: UserProfile): AccountAddressesViewModel = AccountAddressesViewModel(userProfile)

    @SignUpScope
    @Provides
    fun provideAccountCredientialsViewModel(accountService: AccountService,
                                           userProfile: UserProfile): AccountCredentialsViewModel = AccountCredentialsViewModel(accountService, userProfile)

    @SignUpScope
    @Provides
    fun provideAccountCompleteFormOptins(context: Context): List<CompleteFormModel.OptinValue> {
        return context.resources.getIntArray(R.array.optins_code)
                .zip(context.resources.getStringArray(R.array.optins_label)) { code, label -> CompleteFormModel.OptinValue(code == 1, label) }
    }

    @SignUpScope
    @Provides
    fun provideAccountCompleteFormViewModel(accountService: AccountService,
                                            userProfile: UserProfile,
                                            barCodeEmitter: PublishSubject<Barcode>,
                                            countries: List<Country>,
                                            genders: List<Gender>,
                                            optinValues: List<CompleteFormModel.OptinValue>): AccountCompleteFormViewModel {
        val form = CompleteFormModel(defaultCountry = countries.find { it.code == Country.FRANCE_CODE })
        return AccountCompleteFormViewModel(accountService, userProfile, form, barCodeEmitter, countries, genders, optinValues)
    }
}