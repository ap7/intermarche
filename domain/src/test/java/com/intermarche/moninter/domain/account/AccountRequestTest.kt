package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.account.Account.Corporation
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.domain.account.Account.OptOuts
import com.intermarche.moninter.domain.account.Account.Optins
import com.intermarche.moninter.domain.featureflipping.Feature
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.utils.mock
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.threeten.bp.LocalDate

class AccountRequestTest {

    @Before
    fun init() {
        LocalFeatureFlipping.init(mock())
        LocalFeatureFlipping.appFeatures = listOf(Feature(featureId = FeatureFlippingIds.CONSENT_MANAGEMENT_ID, featureName = "", isEnabled = false))
    }

    @Test
    fun test_account_request_builder() {

        // Given
        val account = AccountRequestBuilder.createAccountRequest {
            lastName = "RED"
            firstName = "ALAIN"
            birthDate = LocalDate.of(1970, 1, 1)
            loyaltyCardNumber = "123456789"
            isPro = true
            email = "alain@red.com"
            password = "123456"
            gender = Gender(1, "Madame")
            phone = "0123456789"
            cellPhone = "0612345678"
            address = "30 rue du Chemin Vert"
            building = "A"
            sublocality = ""
            city = "Paris"
            postCode = "75011"
            country = Country("251", "FRANCE")
            optins {
                mail = true
                sms = true
                email = true
                shareDetails = true
                phone = false
                groupement=true
                emailItm = true
                smsItm = true
                emailPartner = true
                smsPartner = true
            }
            optouts {
                communication = true
                navigation = true
                cibling = true
            }
            corporation {
                companyName = "RED"
                siren = "1234567890"
            }
            storeId = "012345"
            loyaltyStoreId = "012345"
            loyaltyCardStatus = 1
            isCreatingLoyaltyCard = false
        }

        // Then
        Assert.assertEquals(account, expectedAccountRequest)
    }
}

private val expectedAccountRequest = AccountRequest(isPro = true,
                                                    email = "alain@red.com",
                                                    password = "123456",
                                                    firstName = "ALAIN",
                                                    lastName = "RED",
                                                    birthDate = "01/01/1970",
                                                    gender = Gender(1, "Madame"),
                                                    floor = null,
                                                    phone = "0123456789",
                                                    cellPhone = "0612345678",
                                                    address = "30 rue du Chemin Vert",
                                                    building = "A",
                                                    sublocality = "",
                                                    city = "Paris",
                                                    postCode = "75011",
                                                    country = Country("251", "FRANCE"),
                                                    corporation = Corporation("RED", "1234567890"),
                                                    optins = Optins(email = true, sms = true, mail = true, groupement = true, shareDetails = true, emailItm = null, smsItm = null, emailPartner = null, smsPartner = null),
                                                    optouts = null,
                                                    storeId = "012345",
                                                    loyaltyCardNumber = "123456789",
                                                    loyaltyStoreId = "012345",
                                                    loyaltyCardStatus = 1,
                                                    isCreatingLoyaltyCard = false,
                                                    oldPassword = null,
                                                    activeCard = null,
                                                    attachLSCard = null)
