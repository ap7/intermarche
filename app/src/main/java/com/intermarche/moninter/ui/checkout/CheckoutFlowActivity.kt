package com.intermarche.moninter.ui.checkout

import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.di.DaggerInjectionException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.cart.ShoppingCartActivity
import com.intermarche.moninter.ui.shared.views.FooterCartView
import com.intermarche.moninter.utils.goTo
import io.reactivex.disposables.CompositeDisposable

abstract class CheckoutFlowActivity(layoutId: Int) : BaseActivity(layoutId) {

    abstract var viewModel: CheckoutViewModel

    private val disposables = CompositeDisposable()

    protected lateinit var footerView: FooterCartView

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
        disposables += viewModel.observeShoppingCart()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { (price, count) ->
                    footerView.update(price,
                                      resources.getQuantityString(R.plurals.shopping_cart_footer_item_count, count, count))
                }
    }

    override fun onPause() {
        disposables.clear()
        super.onPause()
    }
}