package com.intermarche.moninter.ui.checkout.packages

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.fragment.app.commit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Observer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.trackers.google.CheckoutStep.MKP_PACKAGE_CHOICE
import com.intermarche.moninter.databinding.ActivityPackagesBinding
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.cart.view.CheckoutFooter
import com.intermarche.moninter.ui.checkout.CheckoutFlowActivity
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsActivity.Companion.SHOULD_LAUNCH_STEP_ONE_REQUEST_CODE
import com.intermarche.moninter.ui.checkout.recap.RecapAddressActivity
import com.intermarche.moninter.ui.checkout.recap.RecapDeliveryDetailsActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import kotlinx.coroutines.launch
import javax.inject.Inject

class PackagesSellerActivity : CheckoutFlowActivity(R.layout.activity_packages) {
    companion object {
        fun createIntent(source: Context): Intent =
            Intent(source, PackagesSellerActivity::class.java)
    }

    @Inject
    lateinit var viewModelFactory: PackagesSellerMainViewModelFactory
    private val mainViewModel by viewModels<PackagesSellerMainViewModel>() { viewModelFactory }

    override fun injectAndInit(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
    }

    val binding by bind<ActivityPackagesBinding>(R.id.packages_activity)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.model = mainViewModel
        binding.lifecycleOwner = this

        mainViewModel.nextRedirection.observe(
            this,
            Observer {
                when (it) {
                    is NextSellerRedirection -> {
                        navigateToNextSeller(cartSeller = it.seller, isFirst = it.isFirst)
                    }
                    RecapDelivery -> {
                        val intent = if (mainViewModel.chooseDeliveryUseCase.isRecapForOneCart()) {
                            RecapAddressActivity.createIntent(this)
                        } else {
                            RecapDeliveryDetailsActivity.createIntent(this)
                        }
                        goTo(intent, 1)
                    }
                    RecapAddress -> goTo(RecapAddressActivity.createIntent(this), 1)
                    Finish -> finish()
                }
            },
        )

        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                mainViewModel.doOnStart()
            }
        }

        val bottomSheetBehaviour = BottomSheetBehavior.from(binding.cartFooter)
        binding.cartFooter.setContent {
            MonInterTheme {
                val state = mainViewModel.state.collectAsStateWithLifecycle()

                CheckoutFooter(
                    state = state.value,
                    bottomSheetBehaviour = bottomSheetBehaviour,
                )
            }
        }
    }

    override fun onResume() {
        tagContext.updateCheckoutStep(MKP_PACKAGE_CHOICE)
        super.onResume()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (resultCode == SHOULD_LAUNCH_STEP_ONE_REQUEST_CODE) {
            setResult(SHOULD_LAUNCH_STEP_ONE_REQUEST_CODE)
            finish()
        } else {
            super.onActivityResult(requestCode, resultCode, data)
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        mainViewModel.onBack()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    private fun navigateToNextSeller(cartSeller: CartSeller, isFirst: Boolean) {
        supportFragmentManager.commit {
            if (isFirst) {
                add(
                    R.id.root_packages,
                    PackagesSellerFragment.newInstance(cartSeller = cartSeller),
                )
            } else {
                replace(
                    R.id.root_packages,
                    PackagesSellerFragment.newInstance(cartSeller = cartSeller),
                )
            }
            setReorderingAllowed(true)
            if (!isFirst) addToBackStack(cartSeller.id)
        }
    }

    override var id: Int? = null

    override var screenNamesList: List<String>? = null
}

sealed class NextPackagesSellerRedirection
object RecapDelivery : NextPackagesSellerRedirection()
object RecapAddress : NextPackagesSellerRedirection()
data class NextSellerRedirection(val seller: CartSeller, val isFirst: Boolean) :
    NextPackagesSellerRedirection()

object Finish : NextPackagesSellerRedirection()
