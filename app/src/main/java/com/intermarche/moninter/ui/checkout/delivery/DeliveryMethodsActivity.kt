package com.intermarche.moninter.ui.checkout.delivery

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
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
import com.intermarche.moninter.data.cart.EmptyShoppingCartException
import com.intermarche.moninter.data.network.UnauthorizedException
import com.intermarche.moninter.databinding.DeliveryMethodsActivityBinding
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.checkout.*
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsViewModel.DeliveryMethodsNextActivityType
import com.intermarche.moninter.ui.checkout.drive24.DeliverySlotsDrive24Fragment
import com.intermarche.moninter.ui.checkout.packages.PackagesSellerActivity
import com.intermarche.moninter.ui.checkout.shipping.CheckoutRecapShippingFragment.Companion.SHOULD_LAUNCH_STEP_ONE_REQUEST_CODE
import com.intermarche.moninter.ui.store.delivery.UiTimeSlotItem
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import javax.inject.Inject

class DeliveryMethodsActivity : CheckoutFlowActivity(R.layout.delivery_methods_activity),
        DeliverySlotsDrive24Fragment.Callbacks,
        DeliverySlotsFragment.Callbacks,
        BaseDeliveryAlertDialogViewModel.OnDialogClickListener {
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

    @Inject lateinit var viewModelFactory: DeliveryMethodsViewModelFactory
    @Inject override lateinit var viewModel: CheckoutViewModel
    @Inject lateinit var shoppingCart: ShoppingCart

    lateinit var deliveryMethodsViewModel: DeliveryMethodsViewModel

    private var benefitExpirationDialog: DialogFragment? = null
    private var closedRayonAlertDialog: DialogFragment? = null

    private lateinit var binding: DeliveryMethodsActivityBinding

    private val compositeDisposable = CompositeDisposable()

    /* ******************* */
    /*      Lifecycle      */
    /* ******************* */


    override fun injectAndInit(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
        binding = DataBindingUtil.bind<DeliveryMethodsActivityBinding>(findViewById(R.id.root))!!
        binding.lifecycleOwner = this

        deliveryMethodsViewModel = getViewModel { viewModelFactory.supply() }

        onViewCreated()
    }

    private fun onViewCreated() {
        binding.viewModel = deliveryMethodsViewModel

        deliveryMethodsViewModel.nextActivityToDisplay.observe(this,
                Observer { startNextActivity(it) })

        binding.executePendingBindings()

        updateViews()
    }

    private fun updateViews() {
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

    override fun onPause() {
        benefitExpirationDialog?.dismiss()
        super.onPause()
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

    private fun startNextActivity(type: DeliveryMethodsViewModel.DeliveryMethodsNextActivityType) {
        val intent = when(type) {
            DeliveryMethodsNextActivityType.DELIVERY_SERVICE_PROVIDERS ->
                DeliveryServicesProvidersActivity.createIntent(this)
                DeliveryMethodsNextActivityType.MKP_PACKAGES_SELLER ->
                    PackagesSellerActivity.createIntent(this)
                DeliveryMethodsNextActivityType.CHECKOUT_RECAP_ACTIVITY ->
                    CheckoutRecapActivity.createIntent(this, deliveryMethodsViewModel.showMessageDelete)
        }
        goTo(intent, INSTRUCTIONS_REQUEST_CODE)
    }

    override fun onCumbersomeDeletionClicked() {
        viewModel.deleteCumbersomeProducts()
        leaveFlow(CUMBERSOME_DELETION_RESULT_CODE)
    }

    override fun onTimeSlotPicked(item: UiTimeSlotItem, showMessageDelete: Boolean, accessMode: AccessMode) {
        if (!FeatureFlippingConfig.isExpiredAdvantagesTimeslotEnabled() &&
                !deliveryMethodsViewModel.validateBenefitExpiration(item.slot)
                    {  showBenefitExpirationDialog(item) }) return

        if (item.closedRayons.isNotEmpty()) {
            showClosedRayonDialog(item, accessMode)
            return
        }

        deliveryMethodsViewModel.updateTimeSlotAndGoNextStep(item.slot, showMessageDelete)
    }

    override fun onNeedBagUpdate(newValue: Boolean) {
        viewModel.updateNeedBag(newValue)
    }


    override fun onCancel() {
        //NothingToDo
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        when (resultCode) {
            SHOULD_LAUNCH_STEP_ONE_REQUEST_CODE -> stepOne()
            LEAVE_FLOW_RESULT_CODE -> finish()
        }
        super.onActivityResult(requestCode, resultCode, data)
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        if (intent?.action == ACTION_REFRESH_STEP_ONE) {
            stepOne()
        }
    }

    private fun stepOne() {
        compositeDisposable += deliveryMethodsViewModel.retryStepOne()
            .subscribe({ updateViews() }, { Timber.e(it) })
    }

    private fun showBenefitExpirationDialog(item: UiTimeSlotItem) {
        tagManager.tagEvent(this, getString(R.string.interaction_advantages_expired), getString(string.interaction_advantages_expired_event_label))
        benefitExpirationDialog = LoyaltyBenefitExpirationDialogFragment.newInstance(viewModel.loyaltyBenefitExpirationItemList(item.slot.start),
                viewModel.loyaltyBenefitAmountExpired(item.slot.start),
                item.slot)
                .also { it.show(supportFragmentManager, "alert") }

    }

    private fun showClosedRayonDialog(item: UiTimeSlotItem, accessMode: AccessMode?) {
        tagManager.tagEvent(this, getString(R.string.interaction_shelfs_closed), getString(string.interaction_shelfs_closed_event_label))

        val listOfEan = item.closedRayons.flatMap { it.productsIds ?: emptyList() }.distinct()
        val listOfLabels = item.closedRayons.map { it.labelRayon ?: "" }.distinct()
        closedRayonAlertDialog = ClosedRayonDialogAlert.newInstance(listOfLabels,
                viewModel.closedRayonsItemList(listOfEan),
                item.slot,
                accessMode

        ).also { it.show(supportFragmentManager, "alert") }
    }

    override fun onConfirm(timeSlot: TimeSlot, items: List<Item>, isClosedRyaon: Boolean, accessMode: AccessMode?) {
        if (isClosedRyaon) {
            if (!FeatureFlippingConfig.isExpiredAdvantagesTimeslotEnabled()
                && !deliveryMethodsViewModel.validateBenefitExpiration(timeSlot)
                    { showBenefitExpirationDialog(UiTimeSlotItem(timeSlot, timeSlot.rayonTimeSlots))})
                return
            compositeDisposable += deliveryMethodsViewModel.retryStepOne(items, accessMode)
                .subscribe({
                    updateViews()

                    val timeSlot = deliveryMethodsViewModel.getFreshTimeSlot(timeSlot.id)
                    val am = accessMode ?: deliveryMethodsViewModel.accessMode
                    if (timeSlot != null && am != null) {
                           onTimeSlotPicked(UiTimeSlotItem(timeSlot, emptyList()), true, am)
                    }
                },
                {
                    if (it is MinModeOrderAmountException) {
                        updateViews()
                    } else {
                        handelErrorRetryStepOne(it)
                    }
                })
        } else {
            deliveryMethodsViewModel.updateTimeSlotAndGoNextStep(timeSlot)
        }
    }

    private fun handelErrorRetryStepOne(throwable: Throwable) {
        if (throwable is UnauthorizedException) {
            Timber.d("Token initialize failed, user will be logged out")
            return
        }
        if (throwable is EmptyShoppingCartException) {
            setResult(Activity.RESULT_CANCELED)
            finish()
        } else {
            val intent = Intent()
            intent.putExtra(DELETE_CLOSED_RAYON_RESULT_PARAM, throwable)
            setResult(DELETE_CLOSED_RAYON_RESULT_CODE, intent)
            finish()
        }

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
                    benefitExpirationDate = viewModel.benefitExpirationDate,
                    cumbersome = viewModel.cumbersome)
            AccessMode.SHIPPING -> DeliverySlotsShippingFragment.newInstance(
                    deliveryMethod = deliveryMethod,
                    isInSingleMode = !viewModel.isManyTabs,
                    benefitExpirationDate = viewModel.benefitExpirationDate)
            else -> DeliverySlotsFragment.newInstance(deliveryMethod = deliveryMethod,
                    isInSingleMode = !viewModel.isManyTabs,
                    benefitExpirationDate = viewModel.benefitExpirationDate)
        }
    }
}
