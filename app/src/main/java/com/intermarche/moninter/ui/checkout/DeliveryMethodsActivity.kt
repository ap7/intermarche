package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.ui.checkout.drive24.DeliverySlotsDrive24Fragment
import com.intermarche.moninter.ui.store.delivery.UiTimeSlotItem
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import javax.inject.Inject

class DeliveryMethodsActivity : CheckoutFlowActivity(R.layout.delivery_methods_activity),
        DeliverySlotsDrive24Fragment.Callbacks,
        DeliverySlotsFragment.Callbacks,
        BaseDeliveryAlertDialogViewModel.OnDialogClickListener {
    override fun onConfirm(timeSlot: TimeSlot, items: List<Item>, isClosedRyaon: Boolean) {
        if (isClosedRyaon) {
            if (!validateBenefitExpiration(UiTimeSlotItem(timeSlot, timeSlot.rayonTimeSlots))) return
        } else {
            updateTimeSlotAndGoNextStep(timeSlot)

        }
    }


    companion object {
        private const val INSTRUCTIONS_REQUEST_CODE = 1601
        const val CUMBERSOME_DELETION_RESULT_CODE = 600
        private const val DELIVERY_METHODS_PARAM = "DELIVERY_METHODS_PARAM"
        private const val CART_SUMMARY_PARAM = "CART_SUMMARY_PARAM"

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


    /* ******************* */
    /*      Lifecycle      */
    /* ******************* */

    override fun injectAndInit(savedInstanceState: Bundle?) {
        val checkoutResponse = intent.getParcelableExtra<DeliveryMethods>(DELIVERY_METHODS_PARAM)
        val cartSummary = intent.getParcelableExtra<ShoppingCartSummary>(CART_SUMMARY_PARAM)

        injector.initializeCheckoutComponent(checkoutResponse, cartSummary).inject(this)

        viewManager = DeliveryMethodsViewManager(view = rootView,
                                                 supportFragmentManager = supportFragmentManager,
                                                 sortedDeliveryMethods = viewModel.sortedDeliveryMethodList,
                                                 isInSingleMode = viewModel.isSingleMode,
                                                 cartSummary = viewModel.shoppingCartSummary,
                                                 benefitExpirationDate = viewModel.loyaltyBenefitExpirationDate,
                                                 cumbersome = viewModel.cumbersomeProducts,
                                                 tagManager = tagManager)

        tagManager.sendEnterCheckout(cartSummary.price, cartSummary.itemCount, shoppingCart.cartId, shoppingCart.getItems().toList())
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

    override fun onTimeSlotPicked(item: UiTimeSlotItem) {
        if (!validateBenefitExpiration(item)) return

        if (item.closedRayons.isNotEmpty()) {
            showClosedRayonDialog(item)
            return
        }
        updateTimeSlotAndGoNextStep(item.slot)

    }


    override fun onCancel() {
        //NothingToDo
    }

    private fun updateTimeSlotAndGoNextStep(slot: TimeSlot) {
        val deliveryMethod = viewModel.sortedDeliveryMethodList[viewManager.activeTabIndex]
        viewModel.updateSlot(deliveryMethod, slot)
        tagManager.sendTimeSlotChosen()
        goTo(CheckoutRecapActivity.createIntent(this@DeliveryMethodsActivity), INSTRUCTIONS_REQUEST_CODE)
    }

    private fun validateBenefitExpiration(item: UiTimeSlotItem): Boolean {
        return viewModel.loyaltyBenefitExpirationDate?.let {
            if (it.isBefore(item.slot.start)) {
                showBenefitExpirationDialog(item)
                false
            } else true
        } ?: true
    }

    private fun showBenefitExpirationDialog(item: UiTimeSlotItem) {
        benefitExpirationDialog = LoyaltyBenefitExpirationDialogFragment.newInstance(viewModel.loyaltyBenefitExpirationItemList(item.slot.start),
                                                                                     viewModel.loyaltyBenefitAmountExpired(item.slot.start),
                                                                                     item.slot)
                .also { it.show(supportFragmentManager, "alert") }

    }

    private fun showClosedRayonDialog(item: UiTimeSlotItem) {
        val listOfEan = item.closedRayons.flatMap { it.productsIds ?: emptyList() }.distinct()
        val listOfLabels = item.closedRayons.map { it.labelRayon ?: "" }.distinct()
        closedRayonAlertDialog = ClosedRayonDialogAlert.newInstance(listOfLabels,
                                                                    viewModel.closedRayonsItemList(listOfEan),
                                                                    item.slot
        ).also { it.show(supportFragmentManager, "alert") }
    }

}