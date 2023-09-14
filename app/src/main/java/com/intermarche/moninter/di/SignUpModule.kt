package com.intermarche.moninter.di

import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.data.network.termsofservice.TermsOfServiceApi
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.domain.account.AccountIdentityUseCases
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.EmailActivationService
import com.intermarche.moninter.domain.account.UpdateAccountInformationsUseCase
import com.intermarche.moninter.domain.account.UpdateProfileInteractor
import com.intermarche.moninter.domain.account.UpdateSocialAccountUseCase
import com.intermarche.moninter.domain.account.address.UpdateUserBillingAddressUseCase
import com.intermarche.moninter.domain.account.address.UserAddressesRepository
import com.intermarche.moninter.domain.account.defaultCountry
import com.intermarche.moninter.domain.cart.CartsSyncerUseCase
import com.intermarche.moninter.domain.loyalty.CreateLoyaltyCardUseCase
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.VerifyLoyaltyCardUseCase
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.tools.environmentswitch.KeyEnvConfig
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel
import com.intermarche.moninter.ui.account.management.AccountCompletionViewModel
import com.intermarche.moninter.ui.account.management.address.AccountAddressesViewModelFactory
import com.intermarche.moninter.ui.account.management.credential.AccountChangeMailViewModelFactory
import com.intermarche.moninter.ui.account.management.credential.AccountChangePasswordViewModelFactory
import com.intermarche.moninter.ui.account.management.credential.AccountCredentialInfosViewModelFactory
import com.intermarche.moninter.ui.account.management.profile.AccountProfileViewModelFactory
import com.intermarche.moninter.ui.account.signup.legacy.FullFormModel
import com.intermarche.moninter.ui.account.signup.legacy.SignUpViewModel
import dagger.Module
import dagger.Provides

@Module
class SignUpModule {

    @Suppress("LongParameterList")
    @SignUpScope
    @Provides
    fun provideSignUpViewModel(
        accountService: AccountService,
        storesManager: UserStoresManager,
        emailActivationService: EmailActivationService,
        updateSocialAccountUseCase: UpdateSocialAccountUseCase,
        onlinePreferences: OnlinePreferences,
        cartsSyncerUseCase: CartsSyncerUseCase,
        loyaltyCardUseCase: CreateLoyaltyCardUseCase,
        countries: List<Country>,
        genders: List<Gender>,
        tagManager: TagManager,
        keyEnvConfig: KeyEnvConfig,
    ): SignUpViewModel {
        val form =
            FullFormModel(
                defaultCountryCode = defaultCountry.code,
                countries = countries,
                genders = genders,
                tagManager = tagManager,
            )
        return SignUpViewModel(
            accountService, storesManager, form, emailActivationService,
            updateSocialAccountUseCase,
            onlinePreferences,
            createLoyaltyCardUseCase = loyaltyCardUseCase,
            cartsSyncerUseCase = cartsSyncerUseCase,
            tagManager = tagManager,
            captchaKey = keyEnvConfig.recaptchaEnterpriseKey,
        )
    }

    @Suppress("LongParameterList")
    @SignUpScope
    @Provides
    fun provideLoyaltyViewModel(
        accountService: AccountService,
        verifyLoyaltyCardUseCase: VerifyLoyaltyCardUseCase,
        createLoyaltyCardUseCase: CreateLoyaltyCardUseCase,
        userProfile: UserProfile,
        termsOfServiceApi: TermsOfServiceApi,
        urlEnvConfig: UrlEnvConfig,
        countries: List<Country>,
        storesManager: UserStoresManager,
        genders: List<Gender>,
        tagManager: TagManager,
        loyaltyRepository: LoyaltyRepository,
    ): LoyaltyFlowViewModel {
        val form =
            FullFormModel(
                defaultCountryCode = defaultCountry.code,
                countries = countries,
                genders = genders,
                tagManager = tagManager,
            )
        return LoyaltyFlowViewModel(
            accountService,
            verifyLoyaltyCardUseCase,
            createLoyaltyCardUseCase,
            userProfile,
            termsOfServiceApi,
            urlEnvConfig,
            form,
            storesManager,
            loyaltyRepository,
        )
    }

    @SignUpScope
    @Provides
    fun provideAccountProfileViewModelFactory(
        updateProfileInteractor: UpdateProfileInteractor,
        userProfile: UserProfile,
        genders: List<Gender>,
    ): AccountProfileViewModelFactory =
        AccountProfileViewModelFactory(updateProfileInteractor, userProfile, genders)

    @SignUpScope
    @Provides
    fun provideAccountAddressesViewModelFactory(
        addressesRepository: UserAddressesRepository,
        onlinePreferences: OnlinePreferences,
    ): AccountAddressesViewModelFactory =
        AccountAddressesViewModelFactory(addressesRepository, onlinePreferences)

    @SignUpScope
    @Provides
    fun provideAccountChangePasswordViewModelFactory(
        userProfile: UserProfile,
        accountIdentityUseCases: AccountIdentityUseCases,
    ): AccountChangePasswordViewModelFactory =
        AccountChangePasswordViewModelFactory(userProfile, accountIdentityUseCases)

    @SignUpScope
    @Provides
    fun provideAccountCompleteFormViewModel(
        updateAccountInformationsUseCase: UpdateAccountInformationsUseCase,
        updateUserBillingAddressUseCase: UpdateUserBillingAddressUseCase,
        userProfile: UserProfile,
        countries: List<Country>,
        genders: List<Gender>,
        tagManager: TagManager,
    ): AccountCompletionViewModel {
        val form =
            FullFormModel(
                defaultCountryCode = defaultCountry.code,
                countries = countries,
                genders = genders,
                tagManager = tagManager,
            )
        return AccountCompletionViewModel(
            updateAccountInformationsUseCase = updateAccountInformationsUseCase,
            updateUserBillingAddressUseCase = updateUserBillingAddressUseCase,
            userProfile = userProfile,
            form = form,
        )
    }

    @Provides
    fun provideAccountCredentialInfosViewModelFactory(
        userProfile: UserProfile,
        accountIdentityUseCases: AccountIdentityUseCases,
    ): AccountCredentialInfosViewModelFactory =
        AccountCredentialInfosViewModelFactory(
            userProfile,
            accountIdentityUseCases,
        )

    @Provides
    fun provideAccountChangeMailViewModelFactory(accountIdentityUseCases: AccountIdentityUseCases): AccountChangeMailViewModelFactory =
        AccountChangeMailViewModelFactory(accountIdentityUseCases)
}
