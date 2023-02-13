package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.SnackbarDuration
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.account.management.address.EditShippingAddressActivity
import com.intermarche.moninter.ui.checkout.newdelivery.DeliveryActivity
import com.intermarche.moninter.ui.checkout.newdelivery.DeliveryActivity.Companion.DELIVERY_ERROR
import com.intermarche.moninter.ui.checkout.newdelivery.DeliveryActivity.Companion.DELIVERY_ERROR_PARAM
import com.intermarche.moninter.ui.checkout.shipping.SelectShippingAddressActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.utils.SnackBarComposeDataHolder
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.injector
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch

class ChooseDeliveryModeFragment : BaseFragment() {
    @Inject
    lateinit var viewModelFactory: ChooseDeliveryModeViewModelFactory
    private val viewModel: ChooseDeliveryModeViewModel by viewModels { viewModelFactory }
    private val snackbarMessages = MutableSharedFlow<SnackBarComposeDataHolder>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        injector.checkoutComponent().inject(this)
        return inflater.inflate(R.layout.generic_compose_view, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<ComposeView>(R.id.compose_view).setContent {
            MonInterTheme {
                ChooseDeliveryModeScreen(
                    viewModel = viewModel, snackbarData = snackbarMessages
                )
            }
        }

        lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.STARTED) { listenSingleEvents() } }
    }

    private suspend fun listenSingleEvents() {
        viewModel.singleEvent.collect {
            when (it) {
                is ChooseDeliveryModeViewModel.SingleEvent.BackToCart -> {
                    it.error?.let { error ->
                        activity?.setResult(
                            DELIVERY_ERROR,
                            activity?.intent?.apply { putExtra(DELIVERY_ERROR_PARAM, error) }
                        )
                    } ?: run {
                        activity?.setResult(
                            if (it.reloadDeliveries)
                                DeliveryActivity.RESULT_RELOAD_DELIVERIES
                            else AppCompatActivity.RESULT_CANCELED
                        )
                    }
                    activity?.finish()
                }
                is ChooseDeliveryModeViewModel.SingleEvent.CreateShippingAddress -> {
                    refreshDeliveriesOnResultLauncher.launch(
                        EditShippingAddressActivity.createIntent(
                            requireContext(),
                            it.address,
                            isMainAddress = true,
                            restrictToCurrentStore = true
                        )
                    )
                }
                is ChooseDeliveryModeViewModel.SingleEvent.SelectShippingAddress -> {
                    refreshDeliveriesOnResultLauncher.launch(
                        SelectShippingAddressActivity.createIntent(
                            requireContext(),
                            it.shippingAddress
                        )
                    )
                }
                is ChooseDeliveryModeViewModel.SingleEvent.ToastError -> {
                    snackbarMessages.emit(
                        SnackBarComposeDataHolder(
                            it.throwable.toCommonErrorString(resources, isWriteOperation = true),
                            SnackbarDuration.Long
                        )
                    )
                }
                is ChooseDeliveryModeViewModel.SingleEvent.ToastPositive ->
                    snackbarMessages.emit(SnackBarComposeDataHolder(getString(it.messageRes)))
                is ChooseDeliveryModeViewModel.SingleEvent.ReloadDeliveries -> {}
            }
        }
    }

    val refreshDeliveriesOnResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshDeliveries()
    }
}
