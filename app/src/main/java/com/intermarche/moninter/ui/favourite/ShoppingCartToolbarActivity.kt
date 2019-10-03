package com.intermarche.moninter.ui.favourite

import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.show
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import javax.inject.Inject

abstract class ShoppingCartToolbarActivity(layoutId: Int,
                                           type: Type,
                                           isRootActivity: Boolean = false,
                                           useNavigableCoordinatorLayout: Boolean = true) : NavigableActivity(layoutId, type, isRootActivity, useNavigableCoordinatorLayout) {

    @Inject lateinit var viewModel: ShoppingCartToolbarViewModel

    private val shoppingCartView by bindView<ToolbarShoppingCartSummary>(R.id.toolbar_shopping_cart_summary)
    private val searchView by lazy {
        findViewById<View>(R.id.toolbar_search).apply {
            setOnClickListener { goTo(SearchActivity.createIntent(this@ShoppingCartToolbarActivity)) }
        }
    }

    private val disposables = CompositeDisposable()

    override fun onResume() {
        super.onResume()
        disposables += viewModel.observeShoppingCart()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ shoppingCartInfos -> shoppingCartView.update(shoppingCartInfos) },
                           { error -> Timber.w(error) })

        disposables += viewModel.observeSearchAvailability()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ isAvailable -> searchView.apply { if (isAvailable) show() else go() } },
                           { error -> Timber.w(error) })
    }
}