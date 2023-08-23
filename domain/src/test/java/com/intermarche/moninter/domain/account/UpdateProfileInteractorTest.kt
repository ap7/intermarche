package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.domain.account.UpdateProfileInteractor.WarningOnLostLoyaltyException
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.never
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.LocalDate

@RunWith(MockitoJUnitRunner::class)
class UpdateProfileInteractorTest {

    @Mock
    private lateinit var accountService: AccountService

    @Mock
    private lateinit var loyaltyRepository: LoyaltyRepository

    @Mock
    private lateinit var userProfile: UserProfile
    private lateinit var interactor: UpdateProfileInteractor

    @Before
    fun setUp() {
        interactor = UpdateProfileInteractor(accountService, loyaltyRepository, userProfile)
    }

    @Test
    fun should_update_account_when_pro() = runTest {
        // Given
        given(userProfile.getAuthProfile()).willReturn(Data.authProfile)
        given(accountService.updateAccountNew(eq(Data.authProfile.accountId), any())).willReturn(
            Result.success(Unit),
        )
        given(userProfile.getAccount()).willReturn(Data.proAccount)

        // When
        val test = interactor.doUpdate(
            lastName = "Smith",
            firstName = "John",
            gender = Gender(0, "H"),
            phone = "PHONE",
            cellPhone = "CELLPHONE",
            birthDate = LocalDate.of(2018, 1, 1),
            companyName = "myCompany",
            companyId = "mySiren",
            nif = null,
        ).test()
        test.awaitTerminalEvent()

        // Then
        test.assertComplete()
            .assertNoErrors()

        verify(accountService).updateAccountNew(
            eq(Data.authProfile.accountId),
            argThat {
                it.phone == "PHONE" && it.cellPhone == "CELLPHONE" && it.birthDate == "01/01/2018" &&
                    it.corporation.let { it != null && it.companyName == "myCompany" && it.companyId == "mySiren" }
            },
        )
    }

    @Test
    fun should_update_account_when_part_without_card() = runTest {
        // Given
        given(userProfile.getAuthProfile()).willReturn(Data.authProfile)
        given(accountService.updateAccountNew(eq(Data.authProfile.accountId), any())).willReturn(
            Result.success(Unit),
        )
        given(userProfile.getAccount()).willReturn(
            accountFixture.copy(
                firstName = "SomeFirstName",
                isLoyaltyPending = false,
                loyaltyCard = null,
            ),
        )

        // When
        val test = interactor.doUpdate(
            lastName = "Smith",
            firstName = "John",
            gender = Gender(0, "H"),
            phone = "PHONE",
            cellPhone = "CELLPHONE",
            birthDate = LocalDate.of(2018, 1, 1),
            companyName = null,
            companyId = null,
            nif = null,
        ).test()
        test.awaitTerminalEvent()

        // Then
        test.assertComplete()
            .assertNoErrors()

        verify(accountService).updateAccountNew(
            eq(Data.authProfile.accountId),
            argThat {
                it.phone == "PHONE" && it.cellPhone == "CELLPHONE" && it.birthDate == "01/01/2018" &&
                    it.corporation == null
            },
        )
    }

    @Test
    fun should_throw_exception_when_part_with_card_and_birthdate_changed() = runTest {
        // Given
        given(userProfile.getAuthProfile()).willReturn(Data.authProfile)
        given(userProfile.getAccount()).willReturn(
            accountFixture.copy(
                birthDate = LocalDate.of(
                    2000,
                    1,
                    1,
                ),
                isLoyaltyPending = false,
                loyaltyCard = Data.loyaltyCard,
            ),
        )

        // When
        val test = interactor.doUpdate(
            lastName = "Smith",
            firstName = "John",
            gender = Gender(0, "H"),
            phone = "PHONE",
            cellPhone = "CELLPHONE",
            birthDate = LocalDate.of(2018, 1, 1), // Different from account data
            companyName = null,
            companyId = null,
            nif = null,
        ).test()

        // Then
        verify(accountService, never()).updateAccountNew(any(), any())
        test.assertError(WarningOnLostLoyaltyException::class.java)
    }

    @Test
    fun should_remove_loyalty_card_when_part_with_card_and_firstname_changed_and_force_flag_is_true() =
        runTest {
            // Given
            given(userProfile.getAuthProfile()).willReturn(Data.authProfile)
            given(
                accountService.updateAccountNew(
                    eq(Data.authProfile.accountId),
                    any(),
                ),
            ).willReturn(
                Result.success(Unit),
            )
            given(
                loyaltyRepository.deleteLoyaltyCard(
                    eq(Data.authProfile.accountId),
                    any(),
                    any(),
                    any(),
                ),
            ).willReturn(
                Result.success(Unit),
            )
            given(userProfile.getAccount()).willReturn(
                accountFixture.copy(
                    firstName = "SomeFirstName",
                    isLoyaltyPending = false,
                    loyaltyCard = Data.loyaltyCard,
                ),
            )

            // When
            val test = interactor.doUpdate(
                lastName = "Smith",
                firstName = "John",
                gender = Gender(0, "H"),
                phone = "PHONE",
                cellPhone = "CELLPHONE",
                birthDate = LocalDate.of(2018, 1, 1),
                companyName = null,
                companyId = null,
                removeLoyaltyOnConflict = true,
                nif = null,
            ).test()
            test.awaitTerminalEvent()

            // Then
            verify(loyaltyRepository).deleteLoyaltyCard(
                eq(Data.authProfile.accountId),
                eq("SomeFirstName"),
                eq(accountFixture.lastName),
                eq(Data.loyaltyCard.cardNumber),
            )
            verify(accountService).updateAccountNew(
                eq(Data.authProfile.accountId),
                argThat {
                    it.phone == "PHONE" && it.cellPhone == "CELLPHONE" && it.birthDate == "01/01/2018" &&
                        it.corporation == null && it.loyaltyCardNumber == null
                },
            )
            test.assertComplete()
        }
}
