package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.data.network.account.AccountRequestBuilder
import com.intermarche.moninter.data.network.account.AccountService
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.isMobilePhone
import io.reactivex.Completable
import org.threeten.bp.LocalDate


class AccountCompleteFormViewModel(private val accountService: AccountService,
                                   private val userProfile: UserProfile,
                                   val form: CompleteFormModel,
                                   val countries: List<Account.Country>,
                                   val genders: List<Account.Gender>,
                                   val optinValues: List<CompleteFormModel.OptinValue>) {


    val legalSubscriptionBirthDate: LocalDate = LocalDate.now().minusYears(18)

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
            }
        }
    }

    fun updateAccount(): Completable {
        val account = AccountRequestBuilder.createAccount {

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
                mail = form.optinMail?.value ?: false
                sms = form.optinSms?.value ?: false
                email = form.optinEmail?.value ?: false
                shareDetails = form.optinShareDetails?.value ?: false
            }
        }
        return accountService.updateAccount(userProfile.getAuthProfile()?.accountId!!, account)
    }
}
