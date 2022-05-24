package com.intermarche.moninter.ui.product.universes.view

import android.app.Activity
import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ProductUniversesActivityBinding
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableShoppingCartToolbarActivity
import com.intermarche.moninter.ui.galleries.GalleriesActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.product.universes.ProductUniversesViewModel
import com.intermarche.moninter.ui.product.universes.ProductUniversesViewModelFactory
import com.intermarche.moninter.ui.shared.views.onUniversesClicked
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.ui.store.handleStoreStatus
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorActivityResultContract
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class ProductUniversesActivity :
    NavigableShoppingCartToolbarActivity(R.layout.product_universes_activity, Type.SHELVES, true) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<ProductUniversesActivity>()
    }

    @Inject
    lateinit var productUniversesViewModelFactory: ProductUniversesViewModelFactory

    val viewModel: ProductUniversesViewModel by viewModels<ProductUniversesViewModel> {
        productUniversesViewModelFactory
    }
    override val bindings by bind<ProductUniversesActivityBinding>(R.id.root_unvierses)

    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        bindings.model = viewModel
        viewModel.observeCategories()
        viewModel.onGalleryClick.observe(
            this,
            Observer {
                goTo(GalleriesActivity.createIntent(this))
            }
        )
        viewModel.onFaildToRefresh.observe(
            this,
            Observer {
                displaySnackbar(message = R.string.refresh_data_failed)
            }
        )
        viewModel.onProductCategoryClick.observe(
            this,
            Observer { event ->
                event?.getValue()?.let {
                    onUniversesClicked(it)
                }
            }
        )
        viewModel.handelStoreStatus.observe(
            this,
            Observer { event ->
                event?.getValue()?.let {
                    handleStoreStatus(it.storeStatus)
                }
            }
        )
        viewModel.changeStore.observe(
            this,
            Observer {
                goTo(
                    StoreLocatorActivityResultContract().createIntent(this, StoreType.DRIVE)
                )
            }
        )
    }

    override fun onResume() {
        super.onResume()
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
