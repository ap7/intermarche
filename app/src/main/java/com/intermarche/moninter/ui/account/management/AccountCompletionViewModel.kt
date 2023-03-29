package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.AccountRequest
import com.intermarche.moninter.domain.account.UpdateAccountInformationsUseCase
import com.intermarche.moninter.ui.account.signup.FullFormModel
import com.intermarche.moninter.ui.account.signup.FullFormViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AccountCompletionViewModel(
    private val updateAccountInformationsUseCase: UpdateAccountInformationsUseCase,
    userProfile: UserProfile,
    form: FullFormModel,
    backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : FullFormViewModel(form, backgroundDispatcher) {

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

    override suspend fun sendRequest(account: AccountRequest): Result<Unit> {
        return withContext(backgroundDispatcher) {
            updateAccountInformationsUseCase.execute(
                account
            )
        }
    }
}
