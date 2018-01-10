package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.os.Bundle
import android.support.v7.app.AlertDialog
import com.intermarche.moninter.R
import com.intermarche.moninter.R.id
import com.intermarche.moninter.R.string
import com.intermarche.moninter.ui.shared.views.FooterCartView
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import javax.inject.Inject

class DeliveryMethodsActivity : CheckoutFlowActivity(R.layout.delivery_methods_activity) {

    companion object {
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
                                                   viewModel.sortedDeliveryMethodList,
                                                   viewModel.isSingleMode)

        initCheckoutFooter(actionNameResource = R.string.delivery_cart_footer_next_action,
                           isDisplayingCartSummary = true) { validateDeliveryMethod() }
    }

    override fun onSupportNavigateUp(): Boolean {
        injector.releaseCheckoutComponent()
        return super.onSupportNavigateUp()
    }

    override fun onBackPressed() {
        injector.releaseCheckoutComponent()
        super.onBackPressed()
    }

    private fun validateDeliveryMethod() {
        val accessMode = viewModel.sortedDeliveryMethodList[layoutManager.activeTabIndex]
        val validationResult = viewModel.validate(accessMode)
        if (validationResult.value) {
            viewModel.pickDeliveryMethod(viewModel.deliveryMethods[accessMode]!!)
            goTo(CheckoutInstructionsActivity.createIntent(this@DeliveryMethodsActivity))
        } else {
            dialog = showAlertDialog {
                setTitle(R.string.delivery_fragment_validation_err_dialog_title)
                setIcon(R.drawable.img_warning)
                setMessage(validationResult.message)
                setPositiveButton(R.string.delivery_fragment_validation_err_dialog_ok) { dialog, _ -> dialog.dismiss() }
            }
        }
    }

    override fun onPause() {
        dialog?.dismiss()
        super.onPause()
    }
}