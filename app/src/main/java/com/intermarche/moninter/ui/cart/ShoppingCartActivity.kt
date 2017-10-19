package com.intermarche.moninter.ui.cart

import android.app.Activity
import android.os.Bundle
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.core.cart.ShoppingCartViewModel
import com.intermarche.moninter.rx.ItmSchedulers
import com.intermarche.moninter.rx.plusAssign
import com.intermarche.moninter.ui.favourite.FavouriteActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject

class ShoppingCartActivity : BaseActivity(R.layout.shopping_cart_activity) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<ShoppingCartActivity>()
    }

    @Inject lateinit var viewModel: ShoppingCartViewModel

    private val view by lazy {
        rootView().let {
            ShoppingCartView(FilledCartView(it.findViewById(R.id.filled_view)),
                             EmptyCartView(it, { goTo(FavouriteActivity.createIntent(this)) }))
        }
    }

    private val disposables = CompositeDisposable()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        toolbar?.setNavigationOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        disposables += viewModel.observeShoppingCart()
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { (_, _, items) -> view.setData(items.map { UiCartItem() }) }
    }

    override fun onPause() {
        disposables.clear()
        super.onPause()
    }
}
