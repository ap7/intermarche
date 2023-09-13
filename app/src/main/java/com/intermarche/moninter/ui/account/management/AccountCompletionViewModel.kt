package com.intermarche.moninter.ui.account.management

import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.UpdateAccountInformationsUseCase
import com.intermarche.moninter.domain.account.signup.AccountSignupErrorHandler
import com.intermarche.moninter.ui.account.signup.legacy.FullFormModel
import com.intermarche.moninter.ui.account.signup.legacy.FullFormViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import proguard.annotation.Keep

class AccountCompletionViewModel(
    private val updateAccountInformationsUseCase: UpdateAccountInformationsUseCase,
    userProfile: UserProfile,
    form: FullFormModel,
    backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : FullFormViewModel(form, backgroundDispatcher) {

    override val isCreation: Boolean = false

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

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

    override fun isLoyaltySectionValid(): Boolean {
        return true
    }

    override fun onValidateFormCLick() {
        isLoading.set(true)
        viewModelScope.launch(backgroundDispatcher) {
            val request = prepareAccountRequest()
            updateAccountInformationsUseCase.execute(
                request,
            ).onSuccess {
                isLoading.set(false)
                _singleEvent.emit(SingleEvent.AccountCreationSuccess)
            }
                .onFailure {
                    isLoading.set(false)
                    val error = AccountSignupErrorHandler.handleSignupError(it)
                    _singleEvent.emit(SingleEvent.AccountCreationFailure(error))
                }
        }
    }

    @Keep
    sealed class SingleEvent {
        @Keep
        object AccountCreationSuccess : SingleEvent()

        @Keep
        data class AccountCreationFailure(val throwable: Throwable) : SingleEvent()
    }
}
