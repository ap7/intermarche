package com.intermarche.moninter.ui.checkout.delivery

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.style.ImageSpan
import android.view.View
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.ui.account.management.address.EditShippingAddressActivity
import com.intermarche.moninter.ui.checkout.shipping.SelectShippingAddressActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.SnackbarType
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.injector
import javax.inject.Inject
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class DeliverySlotsShippingFragment : DeliverySlotsFragment() {

    companion object {
        fun newInstance(
            deliveryMethod: DeliveryMethod,
            isInSingleMode: Boolean
        ): DeliverySlotsShippingFragment {
            val bundle = createBundle(deliveryMethod, isInSingleMode)
            return DeliverySlotsShippingFragment().apply { arguments = bundle }
        }

        private const val REQUEST_CODE_CREATE_ADDRESS = 3
        private const val REQUEST_CODE_CHOOSE_ADDRESS = 5
    }

    @Inject lateinit var viewModelFactory: DeliverySlotsShippingViewModelFactory
    private val viewModel: DeliverySlotsShippingViewModel by viewModels { viewModelFactory }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (!isInEmptyState) {
            initShippingView(view)
        }
    }

    private fun initShippingView(view: View) {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.singleEvent.collect {
                    when (it) {
                        is DeliverySlotsShippingViewModel.SingleEvent.ChooseAnotherAddress ->
                            onChooseAnotherAddress(it.activeAddress)
                        is DeliverySlotsShippingViewModel.SingleEvent.CreateAddress ->
                            onCreateAddress(it.address)
                        is DeliverySlotsShippingViewModel.SingleEvent.ReloadSlots ->
                            activityViewModel.retryStepOne()
                        is DeliverySlotsShippingViewModel.SingleEvent.ShowError ->
                            requireActivity().displaySnackbar(
                                messageString = it.throwable.toCommonErrorString(resources)
                            )
                    }
                }
            }
        }

        initShippingOffered()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.state.map { it.type == DeliverySlotsShippingUiState.Type.OK }
                    .collect { showTimeSlots ->
                        isInEmptyState = !showTimeSlots
                        if (showTimeSlots) viewManager?.showTimeSlots()
                        else viewManager?.showEmptyView()
                        activityViewModel.setCartFooterVisible(!isInEmptyState)
                    }
            }
        }

        view.findViewById<ComposeView>(R.id.delivery_empty_view).setContent {
            MonInterTheme {
                viewModel.apply {
                    val state = state.collectAsState()
                    DeliverySlotsShippingView(
                        state = state.value,
                        onClickVerifyAddress = ::onClickVerifyAddress,
                        onSelectSuggestion = ::onSelectSuggestion,
                        onClickExpandSuggestions = ::onClickExpandSuggestions,
                        onSelectSupplement = ::onSelectSupplement,
                        onClickCancelRectifyAddress = ::onClickCancelRectifyAddress,
                        onClickValidateAddress = ::onClickValidateAddress,
                        onClickEditAddress = ::onClickEditAddress,
                        onDismissAddressNotFoundPopup = ::onDismissAddressNotFoundPopup,
                    )
                }
            }
        }
        viewModel.getCandidateShippingAddresses()
    }

    private fun initShippingOffered() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                if (activityViewModel.isShippingOffered()) {
                    val spanBuilder = SpannableStringBuilder()
                    spanBuilder.append("  ")
                    spanBuilder.setSpan(ImageSpan(requireContext(), R.drawable.ic_shipping_offered), 0, 1, 0)
                    spanBuilder.append(MonInterApplication.getStringI18N(R.string.delivery_shipping_offered_message))
                    requireActivity().displaySnackbar(
                        messageCharSequence = spanBuilder,
                        duration = Snackbar.LENGTH_LONG,
                        snackbarType = SnackbarType.POSITIVE
                    )
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode != Activity.RESULT_OK) return

        when (requestCode) {
            REQUEST_CODE_CHOOSE_ADDRESS, REQUEST_CODE_CREATE_ADDRESS -> activityViewModel.retryStepOne()
        }
    }

    override fun inject() {
        requireActivity().injector.checkoutComponent().inject(this)
    }

    fun onCreateAddress(templateAddress: UserAddress?) {
        startActivityForResult(
            EditShippingAddressActivity.createIntent(
                requireContext(),
                templateAddress,
                isMainAddress = true,
                restrictToCurrentStore = true
            ),
            REQUEST_CODE_CREATE_ADDRESS
        )
    }

    fun onChooseAnotherAddress(current: UserAddress?) {
        startActivityForResult(
            SelectShippingAddressActivity.createIntent(
                requireContext(),
                current
            ),
            REQUEST_CODE_CHOOSE_ADDRESS
        )
    }
}
