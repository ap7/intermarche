package com.intermarche.moninter.ui.checkout.shipping

import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.Lifecycle.Event.ON_CREATE
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.domain.account.CandidateUserAddress
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.account.UserAddressInfo
import com.intermarche.moninter.domain.account.UserInfo
import com.intermarche.moninter.domain.checkout.CheckoutAddressesUseCase
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.rxkotlin.plusAssign
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.nullIfEmpty
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.subjects.BehaviorSubject
import timber.log.Timber

class DeliveryShippingViewModelFactory(
        private val checkoutAddressesUseCase: CheckoutAddressesUseCase,
        private val chooseDeliveryUseCase: ChooseDeliveryUseCase
        ) {
    fun supply() = CheckoutShippingAddressViewModel(checkoutAddressesUseCase, chooseDeliveryUseCase)
}

/**
 * View Model of the shipping step inside the checkout workflow.
 */
class CheckoutShippingAddressViewModel(
        private val checkoutAddressesUseCase: CheckoutAddressesUseCase,
        private val chooseDeliveryUseCase: ChooseDeliveryUseCase
        ) : ViewModel(), LifecycleObserver {

    private val compositeDisposable = CompositeDisposable()

    /* *********************************************
     * Exposed
     * *********************************************/
    val deliveryAddress = ObservableField<UserAddressViewModel>()
    val isLoading = ObservableBoolean(false)
    val emptyState = ObservableField<EmptyStateViewModel>()
    val goToCartObserver = MutableLiveData<Unit>()


    fun  isEditAddressRestrictedToStore() = checkoutAddressesUseCase.isEditAddressRestrictedToStore()
    /**
     * Force address changed (manual user operation)
     */
    fun onMainAddressUpdated() {
        refreshData()
    }

    /**
     * Update instructions
     */
    fun updateShippingInstructions(instructions: String?) {
        deliveryAddress.get()?.updateInstructions(instructions.nullIfEmpty())
    }

    /**
     * Update instructions switch state
     */
    fun updateInstructionsSwitch(isOn: Boolean) {
        deliveryAddress.get()?.updateInstructionsSwitch(isOn)
    }

    /**
     * Retrocomp observer to connect with huge checkout ViewModel
     */
    fun observeAddress(): Observable<Optional<UserAddress>> = deliveryAddressSubject.distinctUntilChanged()

    /**
     * Retrocomp observer to connect with huge checkout ViewModel
     */
    fun observeShippingInstructions(): Observable<String> = shippingInstructionsSubject

    /**
     * Retrocomp observer to connect with huge checkout ViewModel
     */
    fun observeInstructionsSwitch(): Observable<Boolean> = shippingInstructionsSwitchSubject

    /**
     * When user presses button to change address
     */
    fun onEditShippingAddress() = listeners.forEach { it.onChooseAnotherAddress(deliveryAddressSubject.value?.value) }

    /* *********************************************
     * Internal
     * *********************************************/
    private val deliveryAddressSubject = BehaviorSubject.createDefault<Optional<UserAddress>>(empty())

    private val shippingInstructionsSubject = BehaviorSubject.create<String>()

    private val shippingInstructionsSwitchSubject = BehaviorSubject.create<Boolean>()

    private fun updateAddress(address1: Optional<UserAddress>) {
        address1.value?.let {
            val userAddressViewModel = UserAddressViewModel(it)
            userAddressViewModel.observeInstructionsChange()
            compositeDisposable += userAddressViewModel.observeInstructionsChange().subscribe({ res ->
                                                                                                  shippingInstructionsSubject.onNext(res)
                                                                                              }, { throwable ->
                                                                                                  Timber.e(throwable)
                                                                                                  CrashlyticsExceptionReporter.reportNotFatalException(throwable, "${this::class.java.simpleName}.observeInstructionsChange()")

                                                                                              })

            compositeDisposable += userAddressViewModel.observeInstructionSwitch().subscribe({
                                                                                                 shippingInstructionsSwitchSubject.onNext(it)
                                                                                             }, {
                                                                                                 Timber.e(it)
                                                                                                 CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeInstructionSwitch()")

                                                                                             })

            checkoutAddressesUseCase.pickedShippingAddress = it
            deliveryAddress.set(userAddressViewModel)

        } ?: deliveryAddress.set(null)

    }

    init {
        compositeDisposable += deliveryAddressSubject.subscribe(::updateAddress)
    }

    /* *********************************************
     * Other
     * *********************************************/

    /**
     * Force fetch default address. This is done at viewModel init time, but for some reason this could be re-processed
     * if necessary (network error, etc...)
     */
    @OnLifecycleEvent(ON_CREATE)
    fun refreshData() {
        if (isLoading.get()){
            return
        }
        if (!chooseDeliveryUseCase.getMaxVolumeExceeded().isNullOrBlank()) {
            emptyState.set(EmptyStateViewModel(titleRes = R.string.information,
                                               isScrollable = true,
                                               infoRes = R.string.payment_max_volume_error_empty_state,
                                               infoArgs = arrayOf("${chooseDeliveryUseCase.getMaxVolumeExceeded()} L"),
            actions = listOf(ActionViewModel(
                    actionRes = R.string.payment_max_volume_cta,
                    onClick = { goToCartObserver.postValue(Unit) }
            ))))
            return
        }
        emptyState.set(null)
        isLoading.set(true)
        compositeDisposable += checkoutAddressesUseCase.getCandidatesShippingAddresses()
                .subscribeOn(ItmSchedulers.io())
                .doFinally { isLoading.set(false) }
                .subscribe(
                        ::setDefaultAddress,
                        ::manageError
                )
    }

    private fun setDefaultAddress(result: Pair<List<CandidateUserAddress>, BillingAddress?>) {
        val (addresses, shippableBillingAddress) = result
        when {
            addresses.isEmpty() && shippableBillingAddress != null -> showConvertBillingAddress(shippableBillingAddress)
            addresses.isEmpty() -> showNoAddress()
            addresses[0].isDelivered -> showPrincipalAddress(addresses[0])
            addresses.any { it.isDelivered } -> showSelectOtherAddress()
            else -> showNoAvailableAddress()
        }

    }

    private fun showPrincipalAddress(candidateUserAddress: CandidateUserAddress) {
        deliveryAddressSubject.onNext(Optional(candidateUserAddress.userAddress))
        emptyState.set(null)
    }


    private fun showNoAddress() {
        deliveryAddressSubject.onNext(empty())
        emptyState.set(EmptyStateViewModel(titleRes = R.string.delivery_shipping_address_no_address_state,
                                           imageRes = R.drawable.img_shipping,
                                           actions = listOf(
                                                   ActionViewModel(
                                                           actionRes = R.string.delivery_shipping_address_add_address,
                                                           onClick = { listeners.forEach { it.onCreateAddress() } }
                                                   )
                                           )))
    }

    private fun showNoAvailableAddress() {
        deliveryAddressSubject.onNext(empty())
        emptyState.set(EmptyStateViewModel(titleRes = R.string.delivery_shipping_address_no_delivered_address_state,
                                           imageRes = R.drawable.img_shipping,
                                           actions = listOf(
                                                   ActionViewModel(
                                                           actionRes = R.string.delivery_shipping_address_add_address,
                                                           onClick = { listeners.forEach { it.onCreateAddress() } }
                                                   )
                                           )))
    }

    private fun showConvertBillingAddress(shippableBillingAddress: BillingAddress) {
        deliveryAddressSubject.onNext(empty())
        emptyState.set(EmptyStateViewModel(titleRes = R.string.delivery_shipping_address_convert_billing_address_title,
                                           imageRes = R.drawable.img_shipping,
                                           infoRes = R.string.delivery_shipping_address_convert_billing_address_body,
                                           actions = listOf(
                                                   ActionViewModel(
                                                           actionRes = R.string.delivery_shipping_address_convert_billing_address_action,
                                                           onClick = { listeners.forEach { it.onCreateAddress(shippableBillingAddress.toUserAddressTemplate()) } }
                                                   ),
                                                   ActionViewModel(
                                                           actionRes = R.string.delivery_shipping_address_add_address,
                                                           isPrimary = false,
                                                           onClick = { listeners.forEach { it.onCreateAddress() } }
                                                   )
                                           )))

    }

    private fun manageError(throwable: Throwable) {
        Timber.e(throwable, "Could not fetch user addresses")
        deliveryAddressSubject.onNext(empty())
        emptyState.set(EmptyStateViewModel(titleRes = throwable.toCommonErrorStringRes(),
                                           actions = listOf(
                                                   ActionViewModel(
                                                           actionRes = R.string.retry,
                                                           isPrimary = false,
                                                           onClick = ::refreshData
                                                   )
                                           )))
    }


    private fun showSelectOtherAddress() {
        deliveryAddressSubject.onNext(empty())
        emptyState.set(EmptyStateViewModel(titleRes = R.string.delivery_shipping_address_principal_not_served,
                                           imageRes = R.drawable.img_shipping,
                                           actions = listOf(
                                                   ActionViewModel(
                                                           actionRes = R.string.delivery_shipping_address_choose_other,
                                                           onClick = { listeners.forEach { it.onChooseAnotherAddress() } }
                                                   )
                                           )

        ))
    }


    /* *********************************************
     * Lifecycle
     * *********************************************/

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

    /* *********************************************
     * Callbacks
     * *********************************************/

    /**
     * ViewModel Callbacks
     */
    private val listeners = mutableListOf<Listener>()

    fun addListener(listener: Listener) {
        listeners += listener
    }

    fun removeListener(listener: Listener) {
        listeners -= listener
    }


    interface Listener {
        /**
         * Invoked when user presses the address cell for edition.
         */
        fun onCreateAddress(templateAddress: UserAddress? = null)

        /**
         * Invoked when user wants to choose another address
         */
        fun onChooseAnotherAddress(current: UserAddress? = null)
    }
}

private fun BillingAddress.toUserAddressTemplate(): UserAddress =
        UserAddress(label = "",
                    isMainAddress = true,
                    userInfo = UserInfo(
                            firstName = "",
                            lastName = "",
                            mobilePhoneNumber = null,
                            homePhoneNumber = null
                    ),
                    addressInfo = UserAddressInfo(
                            floor = this.floor,
                            cityName = this.city,
                            zipCode = this.zipCode,
                            adviceForDeliveryMan = null,
                            digiCode = null,
                            hasElevator = false,
                            isFlat = false,
                            isGroundFloor = true,
                            country = this.country,
                            postBox = this.sublocality,
                            mainAddress = this.address,
                            building = this.building
                    ))
