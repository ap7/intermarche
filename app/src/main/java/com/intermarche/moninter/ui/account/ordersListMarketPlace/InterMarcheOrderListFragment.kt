package com.intermarche.moninter.ui.account.ordersListMarketPlace

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.databinding.AccountOrdersActivityBinding
import com.intermarche.moninter.databinding.FragmentInterMarcheOrderListBinding
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.account.management.AccountOrdersActivity
import com.intermarche.moninter.ui.account.management.AccountOrdersActivity.Companion
import com.intermarche.moninter.ui.account.management.AccountOrdersViewModel
import com.intermarche.moninter.ui.account.management.AccountOrdersViewModelFactory
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.order.OrderDetailActivity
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
class InterMarcheOrderListFragment : Fragment() {

    private lateinit var binding: FragmentInterMarcheOrderListBinding
    @Inject lateinit var accountOrdersViewModelFactory: AccountOrdersViewModelFactory
    @Inject lateinit var tagManager: TagManager
    var listener: TagManagerInterfaceOrderList? = null
    private lateinit var accountOrderViewModel: AccountOrdersViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        // Inflate the layout for this fragment

        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_inter_marche_order_list, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        injector.appComponent().inject(this)
        accountOrderViewModel = getViewModel {
            accountOrdersViewModelFactory.supply()
        }
        binding.model = accountOrderViewModel
        binding.model?.listener = object : AccountOrdersViewModel.Listener {
            override fun onClick(order: OrderPlaced) {
                if (isAdded) {
                    goTo(OrderDetailActivity.createIntent(requireActivity(), order), AccountOrdersActivity.DETAIL_REQUEST_CODE)
                }
            }

            override fun onDisplayEmptyState() {
                listener?.emptyStateDisplayed()
            }

            override fun onDisplayOrders() {
                listener?.OrdersDislayed()
            }
        }

    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is TagManagerInterfaceOrderList) {
            listener = context
        }
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == Companion.DETAIL_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            accountOrderViewModel.refreshData()
            if (data?.hasExtra(OrderDetailActivity.EXTRA_SYNC_CART_RESULT) == true) {
                activity?.displaySnackbar(getString(R.string.order_relaunch_poduct_successfully_added),
                                          Snackbar.LENGTH_LONG, ERROR)?.apply {
                    setAction(getString(R.string.order_details_see_cart)) {
                        dismiss()
                        if (isAdded) {
                            goTo(ShoppingCartActivity.createIntent(requireActivity()))
                        }
                    }
                    show()
                }
            }
        }
    }


}

interface TagManagerInterfaceOrderList {
    fun emptyStateDisplayed()
    fun OrdersDislayed()
}