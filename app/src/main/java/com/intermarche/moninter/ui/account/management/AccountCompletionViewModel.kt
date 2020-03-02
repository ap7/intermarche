package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.isMobilePhone
import com.intermarche.moninter.ui.account.signup.FullFormModel
import io.reactivex.Completable


class AccountCompletionViewModel(private val accountService: AccountService,
                                 private val userProfile: UserProfile,
                                 val form: FullFormModel) {

    init {
        userProfile.getAccount()?.let { account ->
            form.apply {
                lastName = account.lastName
                firstName = account.firstName
                birthDate = account.birthDate
                gender = account.gender
                account.address?.let {
                    address = it.address
                    building = it.building
                    sublocality = it.sublocality
                    postCode = it.zipCode
                    city = it.city
                    country = it.country
                }
                email = account.email
                phone = account.cellPhone ?: account.phone
                optinEmail = account.optins?.email
                optinShareDetails = account.optins?.shareDetails
                optinGroupement = account.optins?.groupement
                optinSms = account.optins?.sms
                optinMail = account.optins?.mail
            }
        }
    }

    fun updateAccount(): Completable {
        val account = AccountRequestBuilder.createAccountRequest {

            loyaltyCardNumber = form.loyaltyCardNumber
            loyaltyStoreId = form.loyaltyStoreId
            gender = form.gender
            firstName = form.firstName
            lastName = form.lastName
            birthDate = form.birthDate
            email = form.email
            password = form.password
            address = form.address
            sublocality = form.sublocality
            building = form.building
            postCode = form.postCode
            city = form.city
            country = form.country

            form.phone?.let {
                if (it.isMobilePhone(form.country)) {
                    cellPhone = it
                } else {
                    phone = it
                }
            }

            optins {
                mail = form.optinMail ?: false
                sms = form.optinSms ?: false
                email = form.optinEmail ?: false
                shareDetails = form.optinShareDetails ?: false
                groupement = form.optinGroupement ?: false
            }
        }
        return accountService.updateAccount(userProfile.getAuthProfile()?.accountId!!, account)
    }
}
