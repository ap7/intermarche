package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.support.v4.app.Fragment
import android.util.Log
import com.intermarche.moninter.di.DaggerComponentInjector
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.startActivity

abstract class CheckoutFlowFragment : Fragment() {

    override fun onAttach(context: Context) {
        super.onAttach(context)
        try {
            inject()
        } catch (e: DaggerComponentInjector.UninitializedComponent) {
            Log.e(this::class.java.canonicalName, e.msg, e)
            activity?.goTo(ShoppingCartActivity.createIntent(activity))
                    ?: context.startActivity<ShoppingCartActivity>()
            activity?.finish()
            return
        }
    }

    abstract fun inject()
}