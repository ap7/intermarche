package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.AccountRequest
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.ui.account.signup.FullFormModel
import com.intermarche.moninter.ui.account.signup.FullFormViewModel
import io.reactivex.Completable

class AccountCompletionViewModel(
    accountService: AccountService,
    private val userProfile: UserProfile,
    form: FullFormModel
) : FullFormViewModel(accountService, form) {

    override val isCreation: Boolean = false

    init {
        form.setupForm()

        userProfile.getAccount()?.let { account ->
            form.apply {
                lastName = account.lastName
                firstName = account.firstName
                birthDate = account.birthDate
                account.gender?.label?.let {
                    selectedGender = it
                }
                account.address?.let {
                    address = it.address
                    building = it.building
                    sublocality = it.sublocality
                    postCode = it.zipCode
                    city = it.city
                    countryBindable = it.country.label
                }
                email = account.email
                phone = account.cellPhone ?: account.phone
                optinEmailPartner = account.optins?.emailPartner
                optinSmsPartner = account.optins?.smsPartner
                optinEmailItm = account.optins?.emailItm
                optinSmsItm = account.optins?.smsItm
            }
        }
    }

    override fun sendRequest(account: AccountRequest): Completable {
        return userProfile.getAuthProfile()?.accountId?.let { accountId ->
            accountService.updateAccount(
                accountId,
                account.copy(email = null, password = null)
            )
        } ?: run {
            Completable.error(Exception("Erreur interne"))
        }
    }
}
