package com.intermarche.moninter.ui.checkout.alcoholwarning

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.CheckoutWarningActivityBinding
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.checkout.ShoppingCartSummary
import com.intermarche.moninter.ui.checkout.toUiShoppingCartSummary
import com.intermarche.moninter.ui.shared.views.FooterCartView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor

class CheckoutAlcoholWarningActivity: BaseActivity(R.layout.checkout_warning_activity) {

    companion object {
        private const val NEXT_STEP_PARAM = "NEXT_STEP_PARAM"
        private const val REQUEST_CODE_PARAM = "REQUEST_CODE_PARAM"
        private const val CART_SUMMARY_PARAM = "CART_SUMMARY_PARAM"

        fun createIntent(source: Context, nextStep: Intent, requestCode: Int,
        cartSummary: ShoppingCartSummary): Intent {
            val intent = source.intentFor<CheckoutAlcoholWarningActivity>()
            intent.putExtra(NEXT_STEP_PARAM, nextStep)
            intent.putExtra(REQUEST_CODE_PARAM, requestCode)
            intent.putExtra(CART_SUMMARY_PARAM, cartSummary)
            return intent
        }
    }

    private val bindings by bind<CheckoutWarningActivityBinding>(R.id.root_view)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        displayUpAsBack(true)
        toolbar?.setNavigationOnClickListener { onBackPressed() }

        val footerView = FooterCartView(bindings.shoppingCartFooter as ViewGroup,
                actionNameResource = R.string.checkout_warning_footer_next_action,
                isDisplayingCartSummary = true,
                actionCart = ::goToNextStep)
        intent.getParcelableExtra<ShoppingCartSummary?>(CART_SUMMARY_PARAM)?.let {
            val viewModel = it.toUiShoppingCartSummary(AndroidResources(this))
            footerView.update(viewModel.itemCountLabel, viewModel.priceLabel)
        }
    }

    private fun goToNextStep() {
        val nextStep: Intent? = intent.getParcelableExtra(NEXT_STEP_PARAM)
        val requestCode: Int = intent.getIntExtra(REQUEST_CODE_PARAM, -1)

        if (nextStep == null ||requestCode == -1) {
            finish()
            return
        }

        goTo(nextStep, requestCode = requestCode)
        finish() // Remove this activity from the back stack.
    }
}
