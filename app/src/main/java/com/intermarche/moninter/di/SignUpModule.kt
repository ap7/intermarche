package com.intermarche.moninter.di

import android.content.Context
import com.google.android.gms.vision.barcode.Barcode
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.domain.account.france
import com.intermarche.moninter.domain.loyalty.VerifyLoyaltyCardUseCase
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel
import com.intermarche.moninter.ui.account.management.address.AccountAddressesViewModelFactory
import com.intermarche.moninter.ui.account.management.AccountCompletionViewModel
import com.intermarche.moninter.ui.account.management.AccountCredentialsViewModel
import com.intermarche.moninter.ui.account.management.AccountProfileViewModel
import com.intermarche.moninter.ui.account.management.AccountProfileViewModel.AccountProfileFormModel
import com.intermarche.moninter.ui.account.signup.FullFormModel
import com.intermarche.moninter.ui.account.signup.OptinValue
import com.intermarche.moninter.ui.account.signup.SignUpViewModel
import dagger.Module
import dagger.Provides
import io.reactivex.subjects.PublishSubject

@Module
class SignUpModule {

    @SignUpScope
    @Provides
    fun provideFullFormOptins(context: Context): List<OptinValue> {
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
        val form = FullFormModel(defaultCountry = countries.france, countries = countries, genders = genders, optinValues = optinValues)
        return SignUpViewModel(accountService, userPreferences, form, true)
    }

    @SignUpScope
    @Provides
    fun provideLoyaltyViewModel(accountService: AccountService,
                                verifyLoyaltyCardUseCase: VerifyLoyaltyCardUseCase,
                                userProfile: UserProfile,
                                barCodeEmitter: PublishSubject<Barcode>,
                                countries: List<Country>,
                                genders: List<Gender>,
                                optinValues: List<OptinValue>): LoyaltyFlowViewModel {
        val form = FullFormModel(defaultCountry = countries.france, countries = countries, genders = genders, optinValues = optinValues)
        return LoyaltyFlowViewModel(accountService, verifyLoyaltyCardUseCase, userProfile, form, barCodeEmitter, true)
    }

    @SignUpScope
    @Provides
    fun provideAccountProfileViewModel(accountService: AccountService,
                                       userProfile: UserProfile,
                                       genders: List<Gender>): AccountProfileViewModel = AccountProfileViewModel(accountService, userProfile, AccountProfileFormModel(), genders)

    @SignUpScope
    @Provides
    fun provideAccountAddressesViewModelFactory(addressesRepository: UserAddressesRepository, onlinePreferences: OnlinePreferences): AccountAddressesViewModelFactory = AccountAddressesViewModelFactory(addressesRepository, onlinePreferences)

    @SignUpScope
    @Provides
    fun provideAccountCredientialsViewModel(accountService: AccountService,
                                            userProfile: UserProfile): AccountCredentialsViewModel = AccountCredentialsViewModel(accountService, userProfile)

    @SignUpScope
    @Provides
    fun provideAccountCompleteFormViewModel(accountService: AccountService,
                                            userProfile: UserProfile,
                                            countries: List<Country>,
                                            genders: List<Gender>,
                                            optinValues: List<OptinValue>): AccountCompletionViewModel {
        val form = FullFormModel(defaultCountry = countries.france, countries = countries, genders = genders, optinValues = optinValues)
        return AccountCompletionViewModel(accountService, userProfile, form)
    }
}