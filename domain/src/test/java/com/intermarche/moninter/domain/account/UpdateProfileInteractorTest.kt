package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.domain.account.UpdateProfileInteractor.WarningOnLostLoyaltyException
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import io.reactivex.Completable
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.LocalDate

@RunWith(MockitoJUnitRunner::class)
class UpdateProfileInteractorTest {

    @Mock private lateinit var accountService: AccountService
    @Mock private lateinit var userProfile: UserProfile
    private lateinit var interactor: UpdateProfileInteractor

    @Before
    fun setUp() {
        interactor = UpdateProfileInteractor(accountService, userProfile)
    }

    @Test
    fun should_update_account_when_pro() {
        // Given
        given(userProfile.getAuthProfile()).willReturn(Data.authProfile)
        given(accountService.updateAccount(eq(Data.authProfile.accountId), any())).willReturn(Completable.complete())
        given(userProfile.getAccount()).willReturn(Data.proAccount)

        // When
        val test = interactor.doUpdate(gender = Gender(0, "H"),
                                       lastName = "lastName",
                                       firstName = "firstName",
                                       phone = "PHONE",
                                       cellPhone = "CELLPHONE",
                                       birthDate = LocalDate.of(2018, 1, 1),
                                       companyName = "myCompany",
                                       siren = "mySiren").test()

        // Then
        test.assertComplete()
                .assertNoErrors()

        verify(accountService).updateAccount(eq(Data.authProfile.accountId), argThat {
            it.firstName == "firstName" && it.lastName == "lastName" && it.phone == "PHONE" && it.cellPhone == "CELLPHONE"
                    && it.birthDate == "01/01/2018"
                    && it.corporation.let { it != null && it.companyName == "myCompany" && it.siren == "mySiren" }
        })
    }

    @Test
    fun should_update_account_when_part_without_card() {
        // Given
        given(userProfile.getAuthProfile()).willReturn(Data.authProfile)
        given(accountService.updateAccount(eq(Data.authProfile.accountId), any())).willReturn(Completable.complete())
        given(userProfile.getAccount()).willReturn(Data.partAccount.copy(firstName = "SomeFirstName", isLoyaltyPending = false, loyaltyCard = null))

        // When
        val test = interactor.doUpdate(gender = Gender(0, "H"),
                                       lastName = "lastName",
                                       firstName = "firstName",
                                       phone = "PHONE",
                                       cellPhone = "CELLPHONE",
                                       birthDate = LocalDate.of(2018, 1, 1),
                                       companyName = null,
                                       siren = null).test()

        // Then
        test.assertComplete()
                .assertNoErrors()

        verify(accountService).updateAccount(eq(Data.authProfile.accountId), argThat {
            it.firstName == "firstName" && it.lastName == "lastName" && it.phone == "PHONE" && it.cellPhone == "CELLPHONE"
                    && it.birthDate == "01/01/2018"
                    && it.corporation == null
        })
    }

    @Test
    fun should_throw_exception_when_part_with_card_and_firstname_changed() {
        // Given
        given(userProfile.getAccount()).willReturn(Data.partAccount.copy(firstName = "SomeFirstName", isLoyaltyPending = false, loyaltyCard = Data.loyaltyCard))

        // When
        val test = interactor.doUpdate(gender = Gender(0, "H"),
                                       lastName = "lastName",
                                       firstName = "anotherFirstName", // Different from account data
                                       phone = "PHONE",
                                       cellPhone = "CELLPHONE",
                                       birthDate = LocalDate.of(2018, 1, 1),
                                       companyName = null,
                                       siren = null).test()

        // Then
        verify(accountService, never()).updateAccount(any(), any())
        test.assertError(WarningOnLostLoyaltyException::class.java)
    }

    @Test
    fun should_remove_loyalty_card_when_part_with_card_and_firstname_changed_and_force_flag_is_true() {
        // Given
        given(userProfile.getAuthProfile()).willReturn(Data.authProfile)
        given(accountService.updateAccount(eq(Data.authProfile.accountId), any())).willReturn(Completable.complete())
        given(userProfile.getAccount()).willReturn(Data.partAccount.copy(firstName = "SomeFirstName", isLoyaltyPending = false, loyaltyCard = Data.loyaltyCard))

        // When
        val test = interactor.doUpdate(gender = Gender(0, "H"),
                                       lastName = "lastName",
                                       firstName = "anotherFirstName", // Different from account data
                                       phone = "PHONE",
                                       cellPhone = "CELLPHONE",
                                       birthDate = LocalDate.of(2018, 1, 1),
                                       companyName = null,
                                       siren = null,
                                       removeLoyaltyOnConflict = true).test()

        // Then
        verify(accountService).updateAccount(eq(Data.authProfile.accountId), argThat {
            it.firstName == "anotherFirstName" && it.lastName == "lastName" && it.phone == "PHONE" && it.cellPhone == "CELLPHONE"
                    && it.birthDate == "01/01/2018"
                    && it.corporation == null
                    && it.loyaltyCardNumber == ""
        })
        test.assertComplete()
    }
}