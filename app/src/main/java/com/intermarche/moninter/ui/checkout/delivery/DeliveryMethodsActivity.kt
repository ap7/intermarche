package com.intermarche.moninter.ui.checkout.delivery

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_COLLAPSED
import com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_HIDDEN
import com.google.android.material.tabs.TabLayoutMediator
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_CHECKOUT_DRIVE_STEP
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_CHECKOUT_LIVRAISON_DOMICILE_STEP
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_CHECKOUT_LIVRAISON_STEP
import com.intermarche.moninter.analytics.trackers.google.CHECKOUT_STEP.TUNNEL_STEP_1
import com.intermarche.moninter.databinding.DeliveryMethodsActivityBinding
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.ui.cart.view.CheckoutFooter
import com.intermarche.moninter.ui.checkout.CheckoutFlowActivity
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsRedirections.DeliveryServiceProviders
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsRedirections.MKPPackagesSeller
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsRedirections.RecapAddress
import com.intermarche.moninter.ui.checkout.drive24.DeliverySlotsDrive24Fragment
import com.intermarche.moninter.ui.checkout.packages.PackagesSellerActivity
import com.intermarche.moninter.ui.checkout.recap.RecapAddressActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject
import kotlinx.coroutines.launch

class DeliveryMethodsActivity :
    CheckoutFlowActivity(R.layout.delivery_methods_activity, remoteConfigFetchEnabled = true) {
    override var id: Int? = null
    override var screenNamesList: List<String>? = listOf(
        SCREEN_EVENT_CHECKOUT_DRIVE_STEP,
        SCREEN_EVENT_CHECKOUT_LIVRAISON_STEP,
        SCREEN_EVENT_CHECKOUT_LIVRAISON_DOMICILE_STEP
    )

    companion object {
        const val INSTRUCTIONS_REQUEST_CODE = 1601
        const val SHOULD_LAUNCH_STEP_ONE_REQUEST_CODE = 1738
        const val CUMBERSOME_DELETION_RESULT_CODE = 600
        const val DELETE_CLOSED_RAYON_RESULT_CODE = 1606
        const val DELETE_CLOSED_RAYON_RESULT_PARAM = "Delete_closed_rayon_param"
        const val ACTION_REFRESH_STEP_ONE = "action_refresh_step_one"

        fun createIntent(source: Context) = source.intentFor<DeliveryMethodsActivity>()
    }

    @Inject
    lateinit var viewModelFactory: DeliveryMethodsMainViewModelFactory

    private val mainViewModel: DeliveryMethodsMainViewModel by viewModels() { viewModelFactory }

    private lateinit var binding: DeliveryMethodsActivityBinding

    private val compositeDisposable = CompositeDisposable()

    /* ******************* */
    /*      Lifecycle      */
    /* ******************* */

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        when (resultCode) {
            SHOULD_LAUNCH_STEP_ONE_REQUEST_CODE -> mainViewModel.retryStepOne()
        }
        super.onActivityResult(requestCode, resultCode, data)
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        if (intent?.action == ACTION_REFRESH_STEP_ONE) {
            mainViewModel.retryStepOne()
        }
    }

    override fun injectAndInit(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
        binding = DataBindingUtil.bind<DeliveryMethodsActivityBinding>(findViewById(R.id.root))!!
        binding.viewModel = mainViewModel
        binding.lifecycleOwner = this
        lifecycle.addObserver(mainViewModel)

        onViewCreated()
    }

    private fun onViewCreated() {
        mainViewModel.deliveryMethodsViewModel.observe(this, Observer { updateViews(it) })
        mainViewModel.onCumbersomeDeletionEvent.observe(
            this,
            Observer {
                leaveFlow(CUMBERSOME_DELETION_RESULT_CODE)
            }
        )
        mainViewModel.actionNavigate.observe(this, ::navigate)
        mainViewModel.finishWithResult.observe(
            this,
            Observer { (resultCode, synchronizedItems) ->
                synchronizedItems?.let {
                    val intent = Intent()
                    intent.putExtra(DELETE_CLOSED_RAYON_RESULT_PARAM, synchronizedItems)
                    setResult(resultCode, intent)
                } ?: setResult(resultCode)
                finish()
            }
        )

        val bottomSheetBehaviour = BottomSheetBehavior.from(binding.cartFooter)

        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                mainViewModel.state.collect { state ->
                    when {
                        state.isCartFooterVisible && bottomSheetBehaviour.state == STATE_HIDDEN ->
                            bottomSheetBehaviour.state = STATE_COLLAPSED
                        !state.isCartFooterVisible && bottomSheetBehaviour.state != STATE_HIDDEN ->
                            bottomSheetBehaviour.state = STATE_HIDDEN
                    }
                }
            }
        }

        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { mainViewModel.doWhenStarted() }
        }

        binding.cartFooter.setContent {
            MonInterTheme {
                val state = mainViewModel.state.collectAsState()

                CheckoutFooter(
                    state = state.value.footerUiState,
                    bottomSheetBehaviour = bottomSheetBehaviour
                )
            }
        }
    }

    private fun updateViews(deliveryMethodsViewModel: DeliveryMethodsViewModel) {
        binding.methodsViewModel = deliveryMethodsViewModel

        val adapter = DeliveryMethodsFragmentPagerAdapter(
            this,
            deliveryMethodsViewModel
        )

        binding.deliveryMethodsViewpager.adapter = adapter

        TabLayoutMediator(
            binding.deliveryMethodsTablayout,
            binding.deliveryMethodsViewpager
        ) { tab, position ->
            tab.text = deliveryMethodsViewModel.getTabName(position, this)
        }.attach()

        binding.deliveryMethodsViewpager.currentItem =
            deliveryMethodsViewModel.getSelectedPageIndex()

        binding.deliveryMethodsViewpager.registerOnPageChangeCallback(
            object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    deliveryMethodsViewModel.onPageSelected(position)
                }
            })
    }

    override fun onSupportNavigateUp(): Boolean {
        clear()
        return finish().let { true }
    }

    override fun onBackPressed() {
        clear()
        super.onBackPressed()
    }

    override fun onResume() {
        tagContext.updateCheckoutStep(TUNNEL_STEP_1)
        super.onResume()
    }

    override fun onStop() {
        compositeDisposable.clear()
        super.onStop()
    }

    fun clear() {
        injector.releaseCheckoutComponent()
        tagManager.sendCancelTimeSlot()
    }

    /* ***************** */
    /*      Private      */
    /* ***************** */

    private fun navigate(redirection: DeliveryMethodsRedirections) {
        when (redirection) {
            is DeliveryServiceProviders -> {
                goTo(
                    DeliveryServicesProvidersActivity.createIntent(this),
                    INSTRUCTIONS_REQUEST_CODE
                )
            }
            is MKPPackagesSeller -> {
                if (redirection.doFinish) {
                    finish()
                    goTo(PackagesSellerActivity.createIntent(this))
                } else goTo(PackagesSellerActivity.createIntent(this), INSTRUCTIONS_REQUEST_CODE)
            }
            is RecapAddress -> {
                goTo(
                    RecapAddressActivity.createIntent(this),
                    INSTRUCTIONS_REQUEST_CODE
                )
            }
            is DeliveryMethodsRedirections.PopupBag ->
                OwnBagsDialogFragment.newInstance().show(supportFragmentManager, "alert")
            is DeliveryMethodsRedirections.ClosedShelf -> {
                tagManager.tagEvent(
                    getString(R.string.interaction_shelfs_closed),
                    getString(string.interaction_shelfs_closed_event_label)
                )
                ClosedRayonDialogAlert.newInstance().show(supportFragmentManager, "alert")
            }
            is DeliveryMethodsRedirections.BackToCart -> onBackPressed()
        }
    }
}

private class DeliveryMethodsFragmentPagerAdapter(
    activity: FragmentActivity,
    private val viewModel: DeliveryMethodsViewModel
) : FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = viewModel.tabsCount

    override fun createFragment(position: Int): Fragment {
        val deliveryMethod = viewModel.getDeliveryMethod(position)

        return when (deliveryMethod.accessMode) {
            AccessMode.DRIVE24 -> DeliverySlotsDrive24Fragment.newInstance(
                deliveryMethod = deliveryMethod,
                isInSingleMode = !viewModel.isManyTabs,
                cumbersome = viewModel.cumbersome
            )
            AccessMode.SHIPPING -> DeliverySlotsShippingFragment.newInstance(
                deliveryMethod = deliveryMethod,
                isInSingleMode = !viewModel.isManyTabs
            )
            else -> DeliverySlotsFragment.newInstance(
                deliveryMethod = deliveryMethod,
                isInSingleMode = !viewModel.isManyTabs
            )
        }
    }
}
