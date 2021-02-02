package com.intermarche.moninter.ui.checkout.delivery

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Observer
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayoutMediator
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_CHECKOUT_DRIVE_STEP
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_CHECKOUT_LIVRAISON_DOMICILE_STEP
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_CHECKOUT_LIVRAISON_STEP
import com.intermarche.moninter.analytics.trackers.google.CHECKOUT_STEP.TUNNEL_STEP_1
import com.intermarche.moninter.databinding.DeliveryMethodsActivityBinding
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.checkout.CheckoutFlowActivity
import com.intermarche.moninter.ui.checkout.CheckoutRecapActivity
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsMainViewModel.DeliveryMethodsNextActivityType
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsMainViewModel.PopupType
import com.intermarche.moninter.ui.checkout.drive24.DeliverySlotsDrive24Fragment
import com.intermarche.moninter.ui.checkout.packages.PackagesSellerActivity
import com.intermarche.moninter.ui.checkout.shipping.CheckoutRecapShippingFragment.Companion.SHOULD_LAUNCH_STEP_ONE_REQUEST_CODE
import com.intermarche.moninter.ui.recap.RecapDeliveryDetailsActivity
import com.intermarche.moninter.ui.store.delivery.UiTimeSlotItem
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject

class DeliveryMethodsActivity : CheckoutFlowActivity(R.layout.delivery_methods_activity),
        DeliverySlotsDrive24Fragment.Callbacks,
        DeliverySlotsFragment.Callbacks {
    override var id: Int? = null
    override var screenNamesList: List<String>? = listOf(SCREEN_EVENT_CHECKOUT_DRIVE_STEP, SCREEN_EVENT_CHECKOUT_LIVRAISON_STEP, SCREEN_EVENT_CHECKOUT_LIVRAISON_DOMICILE_STEP)

    companion object {
        const val INSTRUCTIONS_REQUEST_CODE = 1601
        const val CUMBERSOME_DELETION_RESULT_CODE = 600
        const val DELETE_CLOSED_RAYON_RESULT_CODE = 1606
        const val DELETE_CLOSED_RAYON_RESULT_PARAM = "Delete_closed_rayon_param"

        const val ACTION_REFRESH_STEP_ONE = "action_refresh_step_one"

        fun createIntent(source: Context) = source.intentFor<DeliveryMethodsActivity>()
    }

    @Inject lateinit var viewModelFactory: DeliveryMethodsMainViewModelFactory
    @Inject override lateinit var viewModel: CheckoutViewModel

    private val mainViewModel: DeliveryMethodsMainViewModel by viewModels() { viewModelFactory }

    private lateinit var binding: DeliveryMethodsActivityBinding

    private val compositeDisposable = CompositeDisposable()

    /* ******************* */
    /*      Lifecycle      */
    /* ******************* */

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        when (resultCode) {
            SHOULD_LAUNCH_STEP_ONE_REQUEST_CODE -> mainViewModel.retryStepOne()
            LEAVE_FLOW_RESULT_CODE -> finish()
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
        binding.lifecycleOwner = this

        onViewCreated()
    }

    private fun onViewCreated() {
        mainViewModel.displayPopup.observe(this, Observer {  displayPopup(it) })
        mainViewModel.nextActivityToDisplay.observe(this, Observer { startNextActivity(it) })
        mainViewModel.finishWithResult.observe(this, Observer { (resultCode, intent) ->
            if (intent != null) {
                setResult(resultCode, intent)
            } else {
                setResult(resultCode)
            }
            finish()
        })

        binding.viewModel = mainViewModel
        mainViewModel.deliveryMethodsViewModel.observe(this, Observer { updateViews(it) })
    }

    private fun updateViews(deliveryMethodsViewModel: DeliveryMethodsViewModel) {
        binding.methodsViewModel = deliveryMethodsViewModel

        val adapter = DeliveryMethodsFragmentPagerAdapter(this,
                deliveryMethodsViewModel)

        binding.deliveryMethodsViewpager.adapter = adapter

        TabLayoutMediator(binding.deliveryMethodsTablayout,
                binding.deliveryMethodsViewpager) { tab, position ->
            tab.text = deliveryMethodsViewModel.getTabName(position, this)
        }.attach()

        binding.deliveryMethodsViewpager.currentItem = deliveryMethodsViewModel.getSelectedPageIndex()

        binding.deliveryMethodsViewpager.registerOnPageChangeCallback(
            object: ViewPager2.OnPageChangeCallback() {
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
        viewModel.tearDown()
        injector.releaseCheckoutComponent()
        tagManager.sendCancelTimeSlot()
    }

    /* ***************** */
    /*      Private      */
    /* ***************** */

    private fun startNextActivity(type: DeliveryMethodsNextActivityType) {
        val intent = when (type) {
            DeliveryMethodsNextActivityType.DELIVERY_SERVICE_PROVIDERS ->
                DeliveryServicesProvidersActivity.createIntent(this)
            DeliveryMethodsNextActivityType.MKP_PACKAGES_SELLER ->
                PackagesSellerActivity.createIntent(this)
            DeliveryMethodsNextActivityType.CHECKOUT_RECAP_ACTIVITY ->
                if (FeatureFlippingConfig.isMarketplacev2Enabled()) {
                    RecapDeliveryDetailsActivity.createIntent(this)
                } else {
                    CheckoutRecapActivity.createIntent(this, mainViewModel.showMessageDelete)

                }
        }
        goTo(intent, INSTRUCTIONS_REQUEST_CODE)
    }

    private fun displayPopup(type: PopupType) {
        when(type) {
            PopupType.CLOSED_SHELFS -> tagManager.tagEvent(this,
                    getString(R.string.interaction_shelfs_closed),
                    getString(string.interaction_shelfs_closed_event_label))
        }

        val fragment = when(type) {
            PopupType.CLOSED_SHELFS -> ClosedRayonDialogAlert.newInstance()
        }
        fragment.show(supportFragmentManager, "alert")
    }

    override fun onCumbersomeDeletionClicked() {
        mainViewModel.deleteCumbersomeProducts()
        leaveFlow(CUMBERSOME_DELETION_RESULT_CODE)
    }

    override fun onTimeSlotPicked(item: UiTimeSlotItem, accessMode: AccessMode) {
        mainViewModel.selectTimeSlot(accessMode, item.slot)
    }

    override fun onNeedBagUpdate(newValue: Boolean) {
        mainViewModel.updateNeedBag(newValue)
    }
}


private class DeliveryMethodsFragmentPagerAdapter(activity: FragmentActivity,
      private val viewModel: DeliveryMethodsViewModel) : FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = viewModel.tabsCount

    override fun createFragment(position: Int): Fragment {
        val deliveryMethod = viewModel.getDeliveryMethod(position)

        return when (deliveryMethod.accessMode) {
            AccessMode.DRIVE24 -> DeliverySlotsDrive24Fragment.newInstance(
                    deliveryMethod = deliveryMethod,
                    isInSingleMode = !viewModel.isManyTabs,
                    benefitExpirationDate = viewModel.getBenefitExpirationDate(),
                    cumbersome = viewModel.cumbersome)
            AccessMode.SHIPPING -> DeliverySlotsShippingFragment.newInstance(
                    deliveryMethod = deliveryMethod,
                    isInSingleMode = !viewModel.isManyTabs,
                    benefitExpirationDate = viewModel.getBenefitExpirationDate())
            else -> DeliverySlotsFragment.newInstance(deliveryMethod = deliveryMethod,
                    isInSingleMode = !viewModel.isManyTabs,
                    benefitExpirationDate = viewModel.getBenefitExpirationDate())
        }
    }
}
