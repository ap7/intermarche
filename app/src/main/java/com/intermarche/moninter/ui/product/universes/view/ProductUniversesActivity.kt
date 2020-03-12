package com.intermarche.moninter.ui.product.universes.view

import android.app.Activity
import android.os.Bundle
import android.view.View
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.criteo.storetailsdk.view.managing.StoPageType.StoCategoryPage
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.NotECommerceStoreException
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.galleries.GalleriesActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.product.shelves.view.ProductShelvesActivity
import com.intermarche.moninter.ui.product.universes.ProductUniversesViewModel
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.handleStoreStatus
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import com.intermarche.moninter.utils.show
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import javax.inject.Inject

class ProductUniversesActivity : NavigableActivity(R.layout.product_universes_activity, Type.SHELVES, true) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<ProductUniversesActivity>()
    }

    @Inject lateinit var viewModel: ProductUniversesViewModel
    private lateinit var viewManager: ProductUniversesViewManager
    private val shoppingCartView by bindView<ToolbarShoppingCartSummary>(R.id.toolbar_shopping_cart_summary)
    private val searchView by lazy {
        findViewById<View>(R.id.toolbar_search).apply {
            setOnClickListener { goTo(SearchActivity.createIntent(this@ProductUniversesActivity)) }
        }
    }

    private val swipeRefresh by bindView<SwipeRefreshLayout>(R.id.swipe_refresh_universes)


    private val disposables = CompositeDisposable()


    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        viewManager = ProductUniversesViewManager(view = rootView,
                                                  onCategoryClick = { uiCategory ->
                                                      tagContext.updatePageCategory(uiCategory.category)
                                                      tagManager.trackScreenCriteo(StoCategoryPage, univers = uiCategory.category.name)
                                                      tagManager.tagEvent(this, appellant = getString(R.string.interaction_show_rayon), eventLabel = uiCategory.category.name)
                                                      goTo(ProductShelvesActivity.createIntent(this, uiCategory.category))
                                                  },
                                                  onPromotionsClick = { uiShop ->
                                                      goTo(GalleriesActivity.createIntent(this, isFromUniverses = true))
                                                  },
                                                  onChangeStore = { goTo(StoreLocatorActivity.createIntent(this)) })

        swipeRefresh.setOnRefreshListener(::refreshData)
    }

    override fun onResume() {
        super.onResume()
        disposables += viewModel.observeCategories()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe { viewManager.setLoading(true) }
                .doFinally { viewManager.setLoading(false) }
                .subscribe(
                        { (categories, failedToRefresh) ->
                            if (failedToRefresh) displayFailedToRefresh()
                            viewManager.setData(categories)
                        },
                        { error ->
                            when (error) {
                                is NotECommerceStoreException -> viewManager.setNotECommerce()
                                is StoreStatusException -> {
                                    viewManager.setNotECommerce()
                                    handleStoreStatus(error.storeStatus)
                                }
                                else -> displaySnackbar(R.string.error_unexpected, Snackbar.LENGTH_LONG).also { Timber.e(error) }
                            }
                        }
                )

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

        tagManager.sendStartDisplayProductsByCategory()
    }


    private fun displayFailedToRefresh() {
        displaySnackbar(messageResId = R.string.refresh_data_failed)
    }

    override fun onPause() {
        disposables.clear()
        super.onPause()
    }

    private fun refreshData() {
        viewModel.reloadUniverses()
        swipeRefresh.isRefreshing = false
    }

    override fun onBackPressed() {
        if (isTaskRoot) {
            goTo(HomeActivity.createIntent(this))
            finish()
        } else {
            super.onBackPressed()
        }
    }

}
