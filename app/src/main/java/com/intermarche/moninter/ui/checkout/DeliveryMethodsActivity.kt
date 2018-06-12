package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.os.Bundle
import android.support.v4.app.DialogFragment
import android.support.v7.app.AlertDialog
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.checkout.drive24.DeliverySlotsDrive24Fragment
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.store.delivery.UiTimeSlotItem
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import javax.inject.Inject

class DeliveryMethodsActivity : CheckoutFlowActivity(R.layout.delivery_methods_activity),
        DeliverySlotsDrive24Fragment.Callbacks,
        DeliverySlotsFragment.Callbacks {

    companion object {
        private const val INSTRUCTIONS_REQUEST_CODE = 1601
        const val CUMBERSOME_DELETION_RESULT_CODE = 600
        fun createIntent(source: Context) = source.intentFor<DeliveryMethodsActivity>()
    }

    @Inject override lateinit var viewModel: CheckoutViewModel

    private lateinit var layoutManager: DeliveryMethodsViewManager
    private var dialog: AlertDialog? = null
    private var benefitExpirationDialog: DialogFragment? = null


    /* ******************* */
    /*      Lifecycle      */
    /* ******************* */

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
        viewModel.shouldResetCheckoutFlow = false
        super.onCreate(savedInstanceState)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        layoutManager = DeliveryMethodsViewManager(view = rootView,
                                                   supportFragmentManager = supportFragmentManager,
                                                   sortedDeliveryMethods = viewModel.sortedDeliveryMethodList,
                                                   isInSingleMode = viewModel.isSingleMode,
                                                   cartSummary = viewModel.shoppingCartSummary,
                                                   benefitExpirationDate = viewModel.loyaltyBenefitExpirationDate,
                                                   cumbersome = viewModel.cumbersomeProducts)

    }

    override fun onPause() {
        dialog?.dismiss()
        benefitExpirationDialog?.dismiss()
        super.onPause()
    }

    override fun onSupportNavigateUp(): Boolean {
        viewModel.tearDown()
        injector.releaseCheckoutComponent()
        return finish().let { true }
    }

    override fun onBackPressed() {
        viewModel.tearDown()
        injector.releaseCheckoutComponent()
        super.onBackPressed()
    }

    /* ***************** */
    /*      Private      */
    /* ***************** */

    @Deprecated("Done later in the flow")
    private fun validateDeliveryMethod() {
        val deliveryMethod = viewModel.sortedDeliveryMethodList[layoutManager.activeTabIndex]
        val validationResult = viewModel.validateDeliveryMethod(deliveryMethod.accessMode)
        if (validationResult.value) {
            goTo(CheckoutRecapActivity.createIntent(this@DeliveryMethodsActivity), INSTRUCTIONS_REQUEST_CODE)
        } else {
            dialog = showAlertDialog {
                setTitle(R.string.delivery_fragment_validation_err_dialog_title)
                setIcon(R.drawable.img_warning)
                setMessage(validationResult.message)
                setPositiveButton(R.string.delivery_fragment_validation_err_dialog_ok) { dialog, _ -> dialog.dismiss() }
            }
        }
    }

    override fun onCumbersomeDeletionClicked() {
        viewModel.deleteCumbersomeProducts()
        leaveFlow(CUMBERSOME_DELETION_RESULT_CODE)
    }

    override fun onTimeSlotPicked(item: UiTimeSlotItem) {

        if (!validateBenefitExpiration(item)) return

        val deliveryMethod = viewModel.sortedDeliveryMethodList[layoutManager.activeTabIndex]
        viewModel.updateSlot(deliveryMethod, item.slot)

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
        benefitExpirationDialog = DeliveryAlertDialogFragment.newInstance(viewModel.loyaltyBenefitExpirationItemList(item.slot.start),
                                                                          viewModel.loyaltyBenefitAmountExpired(item.slot.start),
                                                                          item.slot)
                .also { it.show(supportFragmentManager, "alert") }

    }


}