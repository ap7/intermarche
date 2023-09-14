package com.intermarche.moninter.ui.account.management

import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.UpdateAccountInformationsUseCase
import com.intermarche.moninter.domain.account.address.UpdateUserBillingAddressUseCase
import com.intermarche.moninter.domain.account.address.UserAddress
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
    private val userProfile: UserProfile,
    private val updateAccountInformationsUseCase: UpdateAccountInformationsUseCase,
    private val updateUserBillingAddressUseCase: UpdateUserBillingAddressUseCase,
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
        if (isBillingAddressCreationNeeded()) {
            createBillingAddress()
        } else {
            updateAccount()
        }
    }

    private fun createBillingAddress() {
        isLoading.set(true)
        viewModelScope.launch(backgroundDispatcher) {
            updateUserBillingAddressUseCase.execute(
                id = UserAddress.ID_ADDRESS_IN_CREATION,
                mainAddress = form.address!!,
                building = form.building,
                cityName = form.city!!,
                country = form.country!!,
                postCode = form.postCode!!,
                postBox = form.sublocality,
            ).onSuccess {
                _singleEvent.emit(SingleEvent.CreateBillingAddressSuccess)
            }.onFailure {
                isLoading.set(false)
                _singleEvent.emit(SingleEvent.CreateBillingAddressFailure(it))
            }
        }
    }

    fun updateAccount() {
        isLoading.set(true)
        viewModelScope.launch(backgroundDispatcher) {
            if (isUpdateAccountNeeded()) {
                val request = prepareAccountRequest()
                updateAccountInformationsUseCase.execute(
                    request,
                ).onSuccess {
                    isLoading.set(false)
                    _singleEvent.emit(SingleEvent.FinishWithSuccess)
                }.onFailure {
                    isLoading.set(false)
                    val error = AccountSignupErrorHandler.handleSignupError(it)
                    _singleEvent.emit(SingleEvent.AccountCreationFailure(error))
                }
            } else {
                isLoading.set(false)
                _singleEvent.emit(SingleEvent.FinishWithSuccess)
            }
        }
    }

    private fun isBillingAddressCreationNeeded() = userProfile.getAccount()?.address == null &&
        form.address != null &&
        form.postCode != null &&
        form.city != null &&
        form.country != null

    private fun isUpdateAccountNeeded(): Boolean {
        val account = userProfile.getAccount()
        return account?.firstName != form.firstName ||
            account?.lastName != form.lastName ||
            account?.gender != form.gender ||
            (account?.phone != form.phone && account?.cellPhone != form.phone)
    }

    @Keep
    sealed class SingleEvent {
        @Keep
        object FinishWithSuccess : SingleEvent()

        @Keep
        data class AccountCreationFailure(val throwable: Throwable) : SingleEvent()

        @Keep
        object CreateBillingAddressSuccess : SingleEvent()

        @Keep
        data class CreateBillingAddressFailure(val throwable: Throwable) : SingleEvent()
    }
}
