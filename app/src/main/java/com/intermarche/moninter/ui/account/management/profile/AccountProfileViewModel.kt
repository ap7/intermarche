package com.intermarche.moninter.ui.account.management.profile

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.AccountService
import io.reactivex.Completable


class AccountProfileViewModel(private val accountService: AccountService,
                              val userProfile: UserProfile,
                              val genders: List<Gender>) {

    val form = userProfile.getAccount().let { account ->
        FormModel(isProfessionnal = account?.isPro ?: false,
                  gender = account?.gender,
                  lastName = account?.lastName,
                  firstName = account?.firstName,
                  phone = account?.phone,
                  cellPhone = account?.cellPhone,
                  birthDate = account?.birthDate,
                  companyName = account?.corporation?.companyName,
                  companyId = account?.corporation?.siren,
                  country = account?.address?.country)
    }

    fun updateAccount(): Completable {
        AccountRequestBuilder.createAccount {
            gender = form.gender
            firstName = form.firstName
            lastName = form.lastName
            phone = form.phone
            cellPhone = form.cellPhone
            birthDate = form.birthDate
            if (form.isProfessionnal) {
                corporation {
                    companyName = form.companyName!!
                    siren = form.companyId!!
                }
            }
        }.let {
            return accountService.updateAccount(userProfile.getAuthProfile()?.accountId!!, it)
        }
    }

    data class FormModel(var isProfessionnal: Boolean,
                         var gender: Gender? = null,
                         var firstName: String? = null,
                         var lastName: String? = null,
                         var phone: String? = null,
                         var cellPhone: String? = null,
                         var birthDate: String? = null,
                         var companyName: String? = null,
                         var companyId: String? = null,
                         var country: Account.Country? = null)
}
