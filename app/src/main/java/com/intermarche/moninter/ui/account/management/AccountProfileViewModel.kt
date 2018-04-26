package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.AccountService
import io.reactivex.Completable
import org.threeten.bp.LocalDate


class AccountProfileViewModel(private val accountService: AccountService,
                              val userProfile: UserProfile,
                              val form: AccountProfileFormModel,
                              val genders: List<Gender>) {

    init {
        userProfile.getAccount()?.let { account ->
            form.apply {
                gender = account.gender
                lastName = account.lastName
                firstName = account.firstName
                phone = account.phone
                cellPhone = account.cellPhone
                birthDate = account.birthDate
                country = account.address?.country
            }
        }
    }

    val legalSubscriptionBirthDate: LocalDate = LocalDate.now().minusYears(18)

    fun updateAccount(): Completable {
        AccountRequestBuilder.createAccount {
            gender = form.gender
            firstName = form.firstName
            lastName = form.lastName
            phone = form.phone
            cellPhone = form.cellPhone
            birthDate = form.birthDate
        }.let {
            return accountService.updateAccount(userProfile.getAuthProfile()?.accountId!!, it)
        }
    }

    data class AccountProfileFormModel(
            var gender: Gender? = null,
            var firstName: String? = null,
            var lastName: String? = null,
            var phone: String? = null,
            var cellPhone: String? = null,
            var birthDate: String? = null,
            var country: Account.Country? = null)

}
