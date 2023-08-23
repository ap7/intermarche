package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.SnackbarDuration
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.account.management.address.EditShippingAddressActivity
import com.intermarche.moninter.ui.checkout.newdelivery.DeliveryActivity
import com.intermarche.moninter.ui.checkout.newdelivery.DeliveryActivity.Companion.DELIVERY_ERROR
import com.intermarche.moninter.ui.checkout.newdelivery.DeliveryActivity.Companion.DELIVERY_ERROR_PARAM
import com.intermarche.moninter.ui.checkout.newdelivery.selecttimeslots.SelectTimeSlotsFragment
import com.intermarche.moninter.ui.checkout.shipping.SelectShippingAddressActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.utils.SnackBarComposeDataHolder
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.injector
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class ChooseDeliveryModeFragment : BaseFragment() {
    @Inject
    lateinit var viewModelFactory: ChooseDeliveryModeViewModelFactory
    private val viewModel: ChooseDeliveryModeViewModel by viewModels { viewModelFactory }
    private val snackbarMessages = MutableSharedFlow<SnackBarComposeDataHolder>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requireActivity().onBackPressedDispatcher.addCallback(this) {
            lifecycleScope.launch {
                handleSingleEvents(ChooseDeliveryModeViewModel.SingleEvent.BackToCart())
            }
        }

        setFragmentResultListener(SelectTimeSlotsFragment.RELOAD_DELIVERIES, { key, bundle ->
            viewModel.refreshDeliveries()
        })
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.singleEvent.collect(::handleSingleEvents)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        injector.checkoutComponent().inject(this)
        return inflater.inflate(R.layout.generic_compose_view, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<ComposeView>(R.id.compose_view).setContent {
            MonInterTheme {
                ChooseDeliveryModeScreen(
                    viewModel = viewModel,
                    snackbarData = snackbarMessages,
                )
            }
        }
    }

    private suspend fun handleSingleEvents(event: ChooseDeliveryModeViewModel.SingleEvent) {
        when (event) {
            is ChooseDeliveryModeViewModel.SingleEvent.BackToCart -> {
                event.error?.let { error ->
                    activity?.setResult(
                        DELIVERY_ERROR,
                        activity?.intent?.apply { putExtra(DELIVERY_ERROR_PARAM, error) },
                    )
                } ?: run {
                    activity?.setResult(
                        if (event.reloadDeliveries) {
                            DeliveryActivity.RESULT_RELOAD_DELIVERIES
                        } else {
                            AppCompatActivity.RESULT_CANCELED
                        },
                    )
                }
                injector.releaseCheckoutComponent()
                activity?.finish()
            }
            is ChooseDeliveryModeViewModel.SingleEvent.CreateShippingAddress -> {
                refreshDeliveriesOnResultLauncher.launch(
                    EditShippingAddressActivity.createIntent(
                        requireContext(),
                        event.address,
                        isMainAddress = true,
                        restrictToCurrentStore = true,
                        isFromCheckout = true,
                    ),
                )
            }
            is ChooseDeliveryModeViewModel.SingleEvent.SelectShippingAddress -> {
                refreshDeliveriesOnResultLauncher.launch(
                    SelectShippingAddressActivity.createIntent(
                        requireContext(),
                        event.shippingAddress,
                    ),
                )
            }
            is ChooseDeliveryModeViewModel.SingleEvent.ToastError -> {
                snackbarMessages.emit(
                    SnackBarComposeDataHolder(
                        event.throwable.toCommonErrorString(resources, isWriteOperation = true),
                        SnackbarDuration.Long,
                    ),
                )
            }
            is ChooseDeliveryModeViewModel.SingleEvent.ToastPositive ->
                snackbarMessages.emit(SnackBarComposeDataHolder(getString(event.messageRes)))
            is ChooseDeliveryModeViewModel.SingleEvent.ReloadDeliveries -> {}
            is ChooseDeliveryModeViewModel.SingleEvent.GoTo -> {
                findNavController().navigate(event.direction)
            }
        }
    }

    val refreshDeliveriesOnResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        viewModel.refreshDeliveries()
    }
}
