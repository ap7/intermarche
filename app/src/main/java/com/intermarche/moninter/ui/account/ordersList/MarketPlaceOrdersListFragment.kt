package com.intermarche.moninter.ui.account.ordersList

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.viewModels
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.databinding.FragmentAccountOrderdsListWithMarketPlaceBinding
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.marketplace.MkpOrderDetailActivityResultContract
import com.intermarche.moninter.ui.marketplace.MkpOrderDetailResult.OrderCanceled
import com.intermarche.moninter.ui.marketplace.MkpOrderDetailResult.SynchroniseCart
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.SnackbarType
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

/**
 * A placeholder fragment containing a simple view.
 */
class MarketPlaceOrdersListFragment : BaseFragment() {

    @Inject
    lateinit var viewModelFactory: MarketPlaceOrdersListFragmentViewModelFactory

    private val mkpOrderDetailActivityResultLauncher =
        registerForActivityResult(MkpOrderDetailActivityResultContract()) { result ->
            result?.let {
                when (it) {
                    OrderCanceled ->
                        activity?.showAlertDialog {
                            setTitle(MonInterApplication.getStringI18N(R.string.order_mkp_cancellation_success_title))
                            setMessage(MonInterApplication.getStringI18N(R.string.order_mkp_cancellation_success_message))
                            setPositiveButton(R.string.ok) { _, _ ->
                            }
                        }
                    SynchroniseCart -> showSyncCartInformationMessage()
                }
            }
        }

    lateinit var binding: FragmentAccountOrderdsListWithMarketPlaceBinding
    val viewModel by viewModels<MarketPlaceOrdersListFragmentViewModel> { viewModelFactory }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_account_orderds_list_with_market_place,
            container,
            false
        )
        binding.model = viewModel
        viewModel.getNextPage()
        viewModel.clickForOrder.observe(viewLifecycleOwner) {
            mkpOrderDetailActivityResultLauncher.launch(it)
        }
        return binding.root
    }

    private fun showSyncCartInformationMessage() {
        activity?.displaySnackbar(
            getString(R.string.order_relaunch_poduct_successfully_added),
            Snackbar.LENGTH_LONG, SnackbarType.ERROR
        )?.apply {
            setAction(getString(R.string.order_details_see_cart)) {
                dismiss()
                if (isAdded) {
                    goTo(ShoppingCartActivity.createIntent(requireActivity()))
                }
            }
            show()
        }
    }

    companion object {

        @JvmStatic
        fun newInstance(): MarketPlaceOrdersListFragment {
            return MarketPlaceOrdersListFragment()
        }
    }
}
