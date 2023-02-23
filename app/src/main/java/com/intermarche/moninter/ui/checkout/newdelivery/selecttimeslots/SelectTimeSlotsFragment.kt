package com.intermarche.moninter.ui.checkout.newdelivery.selecttimeslots

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.checkout.newdelivery.SelectTimeSlotsScreen
import com.intermarche.moninter.ui.checkout.shipping.SelectShippingAddressActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.utils.injector
import javax.inject.Inject
import kotlinx.coroutines.launch

class SelectTimeSlotsFragment : BaseFragment() {

    companion object {
        const val RELOAD_DELIVERIES = "RELOAD_DELIVERIES"
    }

    @Inject
    lateinit var viewModelFactory: SelectTimeSlotsViewModelFactory
    private val viewModel: SelectTimeSlotsViewModel by viewModels { viewModelFactory }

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
                SelectTimeSlotsScreen(viewModel = viewModel)
            }
        }

        lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.STARTED) { listenSingleEvents() } }
    }

    private suspend fun listenSingleEvents() {
        viewModel.singleEvent.collect { event ->
            when (event) {
                is SelectTimeSlotsViewModel.SingleEvent.Back -> {
                    findNavController().navigateUp()
                }
                is SelectTimeSlotsViewModel.SingleEvent.GoTo ->
                    findNavController().navigate(event.direction)
                is SelectTimeSlotsViewModel.SingleEvent.SelectShippingAddress ->
                    refreshDeliveriesOnResultLauncher.launch(
                        SelectShippingAddressActivity.createIntent(
                            requireContext(),
                            event.shippingAddress
                        )
                    )
            }
        }
    }

    private val refreshDeliveriesOnResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        setFragmentResult(RELOAD_DELIVERIES, Bundle())
        findNavController().navigateUp()
    }
}
