package com.intermarche.moninter.ui.product.universes.view

import android.app.Activity
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.Observer
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.criteo.storetailsdk.view.managing.StoPageType.StoCategoryPage
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ProductUniversesActivityBinding
import com.intermarche.moninter.domain.store.NotECommerceStoreException
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.NavigableShoppingCartToolbarActivity
import com.intermarche.moninter.ui.galleries.GalleriesActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.product.shelves.view.ProductShelvesActivity
import com.intermarche.moninter.ui.product.universes.ProductUniversesViewModel
import com.intermarche.moninter.ui.product.universes.ProductUniversesViewModelFactory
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

class ProductUniversesActivity : NavigableShoppingCartToolbarActivity(R.layout.product_universes_activity, Type.SHELVES, true) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<ProductUniversesActivity>()
    }

    @Inject
    lateinit var productUniversesViewModelFactory: ProductUniversesViewModelFactory

    val viewModel: ProductUniversesViewModel by viewModels<ProductUniversesViewModel> { productUniversesViewModelFactory }
    override val bindings by bind<ProductUniversesActivityBinding>(R.id.root_unvierses)

    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        bindings.model=viewModel
        viewModel.onGalleryClick.observe(this, Observer {
            goTo(GalleriesActivity.createIntent(this, isFromUniverses = true))
        })
        viewModel.onFaildToRefresh.observe(this, Observer {
            displaySnackbar(messageResId = R.string.refresh_data_failed)
        })
        viewModel.onProductCategoryClick.observe(this, Observer { event ->
            event?.getValue()?.let {
                tagContext.updatePageCategory(it)
                tagManager.trackScreenCriteo(StoCategoryPage, univers = it.name)
                tagManager.tagEvent(this, appellant = getString(R.string.interaction_show_rayon), eventLabel = it.name)
                goTo(ProductShelvesActivity.createIntent(this, it))
            }

        })
        viewModel.handelStoreStatus.observe(this, Observer {event->
            event?.getValue()?.let {
                handleStoreStatus(it.storeStatus)
            }
        })
        viewModel.changeStore.observe(this, Observer {
            goTo(StoreLocatorActivity.createIntent(this))
        })
    }

    override fun onResume() {
        super.onResume()
        viewModel.observeCategories()
        tagManager.sendStartDisplayProductsByCategory()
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
