package com.intermarche.moninter.ui.checkout

import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.di.DaggerInjectionException
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.cart.ShoppingCartActivity
import com.intermarche.moninter.ui.shared.views.FooterCartView
import com.intermarche.moninter.utils.goTo

abstract class CheckoutFlowActivity(layoutId: Int) : BaseActivity(layoutId) {

    abstract var viewModel: CheckoutViewModel

    protected var footerView: FooterCartView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            if (viewModel.shouldResetCheckoutFlow) {
                goTo(ShoppingCartActivity.createIntent(this))
                finish()
            }
        } catch (e: UninitializedPropertyAccessException) {
            throw DaggerInjectionException("You must make injection before calling super.onCreate()").initCause(e)
        }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onResume() {
        super.onResume()
        if (footerView?.isDisplayingCartSummary == true)
            viewModel.cartFooter().apply {
                footerView!!.update(priceLabel, itemCountLabel)
            }
    }

    protected fun initCheckoutFooter(actionNameResource: Int,
                                     isDisplayingCartSummary: Boolean,
                                     footerAction: () -> Unit) {
        footerView = FooterCartView(findViewById(R.id.shopping_cart_footer),
                                    actionNameResource = actionNameResource,
                                    isDisplayingCartSummary = isDisplayingCartSummary)
        { footerAction() }
    }
}