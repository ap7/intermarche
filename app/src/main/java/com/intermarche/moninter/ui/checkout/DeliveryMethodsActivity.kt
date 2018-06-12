package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.os.Bundle
import android.support.v7.app.AlertDialog
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.checkout.drive24.DeliveryDrive24Fragment
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import javax.inject.Inject

class DeliveryMethodsActivity : CheckoutFlowActivity(R.layout.delivery_methods_activity), DeliveryDrive24Fragment.Callbacks {

    companion object {
        private const val INSTRUCTIONS_REQUEST_CODE = 1601
        const val CUMBERSOME_DELETION_RESULT_CODE = 600
        fun createIntent(source: Context) = source.intentFor<DeliveryMethodsActivity>()
    }

    @Inject override lateinit var viewModel: CheckoutViewModel

    private lateinit var layoutManager: DeliveryMethodsViewManager
    private var dialog: AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
        viewModel.shouldResetCheckoutFlow = false
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        layoutManager = DeliveryMethodsViewManager(rootView,
                                                   supportFragmentManager,
                                                   viewModel.sortedAccessModeList,
                                                   viewModel.isSingleMode)

        initCheckoutFooter(actionNameResource = R.string.delivery_cart_footer_next_action,
                           isDisplayingCartSummary = true) { validateDeliveryMethod() }
    }

    override fun onPause() {
        dialog?.dismiss()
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

    private fun validateDeliveryMethod() {
        val accessMode = viewModel.sortedAccessModeList[layoutManager.activeTabIndex]
        val validationResult = viewModel.validateDeliveryMethod(accessMode)
        if (validationResult.value) {
            viewModel.updateDeliveryMethod(viewModel.deliveryMethods[accessMode]!!)
            goTo(CheckoutInstructionsActivity.createIntent(this@DeliveryMethodsActivity), INSTRUCTIONS_REQUEST_CODE)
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

}