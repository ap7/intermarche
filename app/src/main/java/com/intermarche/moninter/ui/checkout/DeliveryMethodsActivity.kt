package com.intermarche.moninter.ui.checkout

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_CHECKOUT_DRIVE_STEP
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_CHECKOUT_LIVRAISON_DOMICILE_STEP
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_CHECKOUT_LIVRAISON_STEP
import com.intermarche.moninter.analytics.trackers.google.CHECKOUT_STEP.TUNNEL_STEP_1
import com.intermarche.moninter.data.cart.EmptyShoppingCartException
import com.intermarche.moninter.data.network.UnauthorizedException
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.checkout.drive24.DeliverySlotsDrive24Fragment
import com.intermarche.moninter.ui.checkout.shipping.CheckoutRecapShippingFragment.Companion.SHOULD_LAUNCH_STEP_ONE_REQUEST_CODE
import com.intermarche.moninter.ui.store.delivery.UiTimeSlotItem
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.android.synthetic.main.delivery_methods_activity.*
import timber.log.Timber
import javax.inject.Inject

class DeliveryMethodsActivity : CheckoutFlowActivity(R.layout.delivery_methods_activity),
        DeliverySlotsDrive24Fragment.Callbacks,
        DeliverySlotsFragment.Callbacks,
        BaseDeliveryAlertDialogViewModel.OnDialogClickListener {
    override var id: Int? = R.id.delivery_methods_viewpager
    override var screenNamesList: List<String>? = listOf(SCREEN_EVENT_CHECKOUT_DRIVE_STEP, SCREEN_EVENT_CHECKOUT_LIVRAISON_STEP, SCREEN_EVENT_CHECKOUT_LIVRAISON_DOMICILE_STEP)

    companion object {
        const val INSTRUCTIONS_REQUEST_CODE = 1601
        const val CUMBERSOME_DELETION_RESULT_CODE = 600
        const val DELETE_CLOSED_RAYON_RESULT_CODE = 1606
        const val DELETE_CLOSED_RAYON_RESULT_PARAM = "Delete_closed_rayon_param"
        private const val DELIVERY_METHODS_PARAM = "DELIVERY_METHODS_PARAM"
        private const val CART_SUMMARY_PARAM = "CART_SUMMARY_PARAM"

        const val ACTION_REFRESH_STEP_ONE = "action_refresh_step_one"

        fun createIntent(source: Context,
                         deliveryMethods: DeliveryMethods,
                         cartSummary: ShoppingCartSummary) = source.intentFor<DeliveryMethodsActivity>().apply {
            putExtra(DELIVERY_METHODS_PARAM, deliveryMethods)
            putExtra(CART_SUMMARY_PARAM, cartSummary)
        }
    }

    @Inject override lateinit var viewModel: CheckoutViewModel
    @Inject lateinit var shoppingCart: ShoppingCart

    private lateinit var viewManager: DeliveryMethodsViewManager
    private var benefitExpirationDialog: DialogFragment? = null
    private var closedRayonAlertDialog: DialogFragment? = null

    private val compositeDisposable = CompositeDisposable()

    /* ******************* */
    /*      Lifecycle      */
    /* ******************* */

    private lateinit var checkoutResponse: DeliveryMethods

    override fun injectAndInit(savedInstanceState: Bundle?) {
        checkoutResponse = intent.getParcelableExtra<DeliveryMethods>(DELIVERY_METHODS_PARAM)
        val cartSummary = intent.getParcelableExtra<ShoppingCartSummary>(CART_SUMMARY_PARAM)
        injector.initializeCheckoutComponent(checkoutResponse, cartSummary).inject(this)
        viewModel.saveStartTime()
        setData()

        tagManager.sendEnterCheckout(cartSummary.price, cartSummary.itemCount, shoppingCart.cartId, shoppingCart.getItems().toList())
    }

    private fun setData() {
        viewManager = DeliveryMethodsViewManager(view = rootView,
                                                 supportFragmentManager = supportFragmentManager,
                                                 sortedDeliveryMethods = viewModel.sortedDeliveryMethodList,
                                                 isInSingleMode = viewModel.isSingleMode,
                                                 cartSummary = viewModel.shoppingCartSummary,
                                                 benefitExpirationDate = viewModel.loyaltyBenefitExpirationDate,
                                                 cumbersome = viewModel.cumbersomeProducts,
                                                 tagManager = tagManager)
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

    override fun onCumbersomeDeletionClicked() {
        viewModel.deleteCumbersomeProducts()
        leaveFlow(CUMBERSOME_DELETION_RESULT_CODE)
    }

    override fun onTimeSlotPicked(item: UiTimeSlotItem, showMessageDelete: Boolean, accessMode: AccessMode?) {
        if (!FeatureFlippingConfig.isExpiredAdvantagesTimeslotEnabled() && !validateBenefitExpiration(item)) return

        if (item.closedRayons.isNotEmpty()) {
            showClosedRayonDialog(item, accessMode)
            return
        }
        updateTimeSlotAndGoNextStep(item.slot, showMessageDelete)
    }

    override fun onNeedBagUpdate(newValue: Boolean) {
        viewModel.updateNeedBag(newValue)
    }


    override fun onCancel() {
        //NothingToDo
    }

    private fun updateTimeSlotAndGoNextStep(slot: TimeSlot, showMessageDelete: Boolean = false) {
        val deliveryMethod = viewModel.sortedDeliveryMethodList[viewManager.activeTabIndex]
        viewModel.updateSlot(deliveryMethod, slot)
        tagManager.sendTimeSlotChosen()
        val servicesProviders = slot.serviceProviders
        tagContext.updateStoreSelectedSlotDeliveryPartners(viewModel.getDeliveryServicesProvidersMetaDatas(), servicesProviders)
        if (servicesProviders.size > 1 && FeatureFlippingConfig.isLadEnabled()) {
            goTo(DeliveryServicesProvidersActivity.createIntent(this), INSTRUCTIONS_REQUEST_CODE)
        } else {
            goTo(CheckoutRecapActivity.createIntent(this@DeliveryMethodsActivity, showMessageDelete), INSTRUCTIONS_REQUEST_CODE)
        }
    }

    private fun validateBenefitExpiration(item: UiTimeSlotItem): Boolean {
        return viewModel.loyaltyBenefitExpirationDate?.let {
            if (it.isBefore(item.slot.start)) {
                showBenefitExpirationDialog(item)
                false
            } else true
        } ?: true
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
        compositeDisposable += viewModel.retryStepOne()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe { progress_deleting.show(true) }
                .doFinally { progress_deleting.go(true) }
                .subscribe({
                               val currentPositionViewPager = delivery_methods_viewpager?.currentItem
                               setData()
                               stayInSamePosition(currentPositionViewPager)
                           }, {
                               Timber.e(it)
                           })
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
        val currentPositionViewPager = delivery_methods_viewpager?.currentItem
        if (isClosedRyaon) {
            if (!FeatureFlippingConfig.isExpiredAdvantagesTimeslotEnabled() && !validateBenefitExpiration(UiTimeSlotItem(timeSlot, timeSlot.rayonTimeSlots)))
                return
            compositeDisposable += viewModel.retryStepOne(items, accessMode)
                    .doOnSubscribe { progress_deleting.show(true) }
                    .doFinally { progress_deleting.go(true) }
                    .map { deliveries ->
                        val deliveryMethods = deliveries.itmDeliveryMethods?.let {
                            checkoutResponse = it
                            it.deliveryMethods.values.flatMap { it.daysList }.flatMap { it.timeSlots }
                        }
                        deliveryMethods ?: throw Throwable()
                    }
                    .flatMap {
                        Observable.fromIterable(it)
                    }
                    .filter {
                        it.id == timeSlot.id
                    }
                    .subscribe({
                                   setData()
                                   stayInSamePosition(currentPositionViewPager)
                                   onTimeSlotPicked(UiTimeSlotItem(it, emptyList()), true, accessMode)
                               }, {
                                   if (it is MinModeOrderAmountException) {
                                       setData()
                                       stayInSamePosition(currentPositionViewPager)
                                   } else {
                                       handelErrorRetryStepOne(it)
                                   }
                               })
        } else {
            updateTimeSlotAndGoNextStep(timeSlot)
        }
    }

    private fun stayInSamePosition(position: Int?) {
        position?.let {
            if (it < viewModel.sortedDeliveryMethodList.size) {
                delivery_methods_viewpager.currentItem = it
            }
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
