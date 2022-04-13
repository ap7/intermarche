package com.intermarche.moninter.ui.account.ordersList

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.FragmentInterMarcheOrderListBinding
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.account.management.AccountOrdersViewModel
import com.intermarche.moninter.ui.account.management.AccountOrdersViewModelFactory
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.galleries.GalleriesActivity
import com.intermarche.moninter.ui.order.itm.OrderDetailActivity
import com.intermarche.moninter.ui.order.itm.OrderDetailActivity.Companion.REFRESH_ITM_ORDERS_LIST
import com.intermarche.moninter.utils.SnackbarType.ERROR
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

/**
 * A simple [Fragment] subclass.
 * Activities that contain this fragment must implement the
 * [InterMarcheOrderListFragment.OnFragmentInteractionListener] interface
 * to handle interaction events.
 * Use the [InterMarcheOrderListFragment.newInstance] factory method to
 * create an instance of this fragment.
 *
 */
class InterMarcheOrderListFragment : BaseFragment() {

    private lateinit var binding: FragmentInterMarcheOrderListBinding

    @Inject
    lateinit var accountOrdersViewModelFactory: AccountOrdersViewModelFactory
    var listener: TagManagerInterfaceOrderList? = null
    private lateinit var accountOrderViewModel: AccountOrdersViewModel

    val orderDetailActivityLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == Activity.RESULT_OK) {
                val data = it?.data
                if (data?.hasExtra(REFRESH_ITM_ORDERS_LIST) == true) {
                    accountOrderViewModel.refreshData()
                }
                if (data?.hasExtra(OrderDetailActivity.EXTRA_SYNC_CART_RESULT) == true) {
                    activity?.displaySnackbar(
                        message = getString(R.string.order_relaunch_poduct_successfully_added),
                        duration = Snackbar.LENGTH_LONG,
                        snackbarType = ERROR,
                        actionLabel = R.string.order_details_see_cart
                    ) { snackbar ->
                        snackbar.dismiss()
                        if (isAdded) {
                            goTo(ShoppingCartActivity.createIntent(requireActivity()))
                        }
                    }
                }
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment

        binding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_inter_marche_order_list,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        accountOrderViewModel = getViewModel {
            accountOrdersViewModelFactory.supply()
        }
        binding.model = accountOrderViewModel
        binding.model?.listener = object : AccountOrdersViewModel.Listener {
            override fun onClick(order: OrderPlaced) {
                if (isAdded) {
                    orderDetailActivityLauncher.launch(
                        OrderDetailActivity
                            .createIntent(requireActivity(), order.orderNumber)
                    )
                }
            }

            override fun onDisplayEmptyState() {
                listener?.emptyStateDisplayed()
            }

            override fun onDisplayOrders() {
                listener?.OrdersDislayed()
            }
        }
        accountOrderViewModel.onGoToPromoClick.observe(viewLifecycleOwner) {
            tagManager.tagGoToPromosFromEmptyOrderHistory()
            goTo(GalleriesActivity.createIntent(requireContext(), isFromUniverses = false))
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
        if (context is TagManagerInterfaceOrderList) {
            listener = context
        }
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }
}

interface TagManagerInterfaceOrderList {
    fun emptyStateDisplayed()
    fun OrdersDislayed()
}
