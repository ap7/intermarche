package com.intermarche.moninter.ui.checkout.packages

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.SellerPackagesFragmentBinding
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.ui.checkout.CheckoutFlowFragment
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
import com.intermarche.moninter.utils.injector
import timber.log.Timber
import javax.inject.Inject

class PackagesSellerFragment : CheckoutFlowFragment() {
    companion object {
        const val SELLER_KEY = "SELLER_ID"
        fun newInstance(cartSeller: SynchronizedItems.CartSeller): PackagesSellerFragment {
            val packagesSellerFragment = PackagesSellerFragment()
            val args = Bundle()
            args.putParcelable(SELLER_KEY, cartSeller)
            packagesSellerFragment.arguments = args
            return packagesSellerFragment
        }
    }

    private val mainViewModel by activityViewModels<PackagesSellerMainViewModel>()

    override fun inject() {
        requireActivity().injector.checkoutComponent().inject(this)
    }

    lateinit var binding: SellerPackagesFragmentBinding
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.seller_packages_fragment, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        arguments?.getParcelable<SynchronizedItems.CartSeller>(SELLER_KEY)?.let { cartSeller ->
                val sellerPackagesViewModel = SellerPackagesViewModel(cartSeller, mainViewModel,
                    mainViewModel.totalCommandUseCase, mainViewModel.chooseDeliveryUseCase)
                lifecycle.addObserver(sellerPackagesViewModel)

                activity?.let { fragmentActivity ->
                    sellerPackagesViewModel.onAllPackedPicked.observe(fragmentActivity, Observer {
                        mainViewModel.nextEnabled.value = it
                    })
                }
                binding.model = sellerPackagesViewModel
            }
    }
}
