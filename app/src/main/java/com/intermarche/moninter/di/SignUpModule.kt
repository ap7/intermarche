package com.intermarche.moninter.di

import com.google.android.gms.vision.barcode.Barcode
import com.intermarche.moninter.data.network.termsofservice.TermsOfServiceApi
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.UpdateProfileInteractor
import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.domain.account.france
import com.intermarche.moninter.domain.loyalty.VerifyLoyaltyCardUseCase
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel
import com.intermarche.moninter.ui.account.management.AccountCompletionViewModel
import com.intermarche.moninter.ui.account.management.AccountCredentialsViewModel
import com.intermarche.moninter.ui.account.management.address.AccountAddressesViewModelFactory
import com.intermarche.moninter.ui.account.management.profile.AccountProfileViewModelFactory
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
    fun provideSignUpViewModel(accountService: AccountService,
                               storesManager: UserStoresManager,
                               countries: List<Country>,
                               genders: List<Gender>,
                               optinValues: List<OptinValue>): SignUpViewModel {
        val form = FullFormModel(defaultCountry = countries.france, countries = countries, genders = genders, optinValues = optinValues)
        return SignUpViewModel(accountService, storesManager, form, true)
    }

    @SignUpScope
    @Provides
    fun provideLoyaltyViewModel(accountService: AccountService,
                                verifyLoyaltyCardUseCase: VerifyLoyaltyCardUseCase,
                                userProfile: UserProfile,
                                termsOfServiceApi: TermsOfServiceApi,
                                urlEnvConfig: UrlEnvConfig,
                                barCodeEmitter: PublishSubject<Barcode>,
                                countries: List<Country>,
                                storesManager: UserStoresManager,
                                genders: List<Gender>,
                                optinValues: List<OptinValue>,
                                tagManager: TagManager): LoyaltyFlowViewModel {
        val form = FullFormModel(defaultCountry = countries.france, countries = countries, genders = genders, optinValues = optinValues)
        return LoyaltyFlowViewModel(accountService, verifyLoyaltyCardUseCase, userProfile, termsOfServiceApi, urlEnvConfig, form, barCodeEmitter, storesManager, true, tagManager)
    }


    @SignUpScope
    @Provides
    fun provideAccountProfileViewModelFactory(updateProfileInteractor: UpdateProfileInteractor,
                                              userProfile: UserProfile,
                                              genders: List<Gender>): AccountProfileViewModelFactory = AccountProfileViewModelFactory(updateProfileInteractor, userProfile, genders)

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