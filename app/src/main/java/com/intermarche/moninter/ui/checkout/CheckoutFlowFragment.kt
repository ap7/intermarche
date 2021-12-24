package com.intermarche.moninter.ui.checkout

import android.content.Context
import com.intermarche.moninter.di.DaggerComponentInjector
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.startActivity
import timber.log.Timber

abstract class CheckoutFlowFragment : BaseFragment() {

    override fun onAttach(context: Context) {
        super.onAttach(context)
        try {
            inject()
        } catch (e: DaggerComponentInjector.UninitializedComponent) {
            Timber.e(e, "Checkout component must be initialized first")
            activity?.let {
                it.goTo(ShoppingCartActivity.createIntent(it))
                it.finish()
            } ?: context.startActivity<ShoppingCartActivity>()
            return
        }
    }

    abstract fun inject()
}
