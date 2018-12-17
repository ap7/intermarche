package com.intermarche.moninter.ui.account.management.profile

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Account.Corporation
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.domain.account.Floor.FLOOR_2
import com.intermarche.moninter.domain.account.UpdateProfileInteractor
import com.intermarche.moninter.ui.account.management.profile.AccountProfileViewModel.FormModel
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.LocalDate

@RunWith(MockitoJUnitRunner::class)
class AccountProfileViewModelTest {

    @Mock private lateinit var interactor: UpdateProfileInteractor
    @Mock private lateinit var userProfile: UserProfile
    @Mock private lateinit var genders: List<Gender>

    private val model by lazy {
        AccountProfileViewModel(interactor, userProfile, genders)
    }

    @Test
    fun should_not_return_missing_info_when_account_is_pro_and_no_birthdate() {
        //Given
        given(userProfile.getAccount()).willReturn(proAccount("012345678"))
        val model = AccountProfileViewModel(interactor, userProfile, genders)

        //When
        model.updateAccount(false)

        //Then
        verify(interactor, once()).doUpdate(any(), any(), any(), any(), any(), any(), any(), any(), any())
    }


    @Test
    fun should_return_missingField_when_is_perso_and_no_birthdate() {
        //Given
        //Given
        given(userProfile.getAccount()).willReturn(persoAccount(null))
        val model = AccountProfileViewModel(interactor, userProfile, genders)
        //When
        val test = model.updateAccount(false).test()

        //Then
        test.assertError() {
            it is IllegalStateException
        }
        verify(interactor, never()).doUpdate(any(), any(), any(), any(), any(), any(), any(), any(), any())

    }

    fun persoAccount(birthDate: LocalDate? = null) = Account(isPro = false,
                                                             email = "a@a.com",
                                                             password = "azazazaz",
                                                             gender = Gender(1, "Madame"),
                                                             firstName = "firstName",
                                                             lastName = "lastName",
                                                             phone = "0100000000",
                                                             cellPhone = "0700000000",
                                                             birthDate = birthDate,
                                                             address = BillingAddress("34 rue du chemin vert", "75011", "Paris", Country(Country.FRANCE_CODE, "France"), null, null, FLOOR_2),
                                                             optins = null,
                                                             corporation = null,
                                                             storeId = null,
                                                             driveStoreId = null,
                                                             isLoyaltyPending = false,
                                                             loyaltyCard = null)

    fun proAccount(companyId: String = "012345678") = Account(isPro = true,
                                                              email = "a@a.com",
                                                              password = "azazazaz",
                                                              gender = Gender(1, "Madame"),
                                                              firstName = "firstName",
                                                              lastName = "lastName",
                                                              phone = "0100000000",
                                                              cellPhone = "0700000000",
                                                              birthDate = null,
                                                              address = BillingAddress("34 rue du chemin vert", "75011", "Paris", Country(Country.FRANCE_CODE, "France"), null, null, FLOOR_2),
                                                              optins = null,
                                                              corporation = Corporation("CompanyName", companyId),
                                                              storeId = null,
                                                              driveStoreId = null,
                                                              isLoyaltyPending = false,
                                                              loyaltyCard = null)

    fun getFormModelAccount(companyId: String = "012345678") = FormModel(isProfessionnal = true,
                                                                         gender = Gender(1, "Madame"),
                                                                         firstName = "firstName",
                                                                         lastName = "lastName",
                                                                         phone = "0100000000",
                                                                         cellPhone = "0700000000",
                                                                         birthDate = null,
                                                                         companyName = "CompanyName",
                                                                         companyId = companyId,
                                                                         country = Country("FRA", "France"))


}