package com.intermarche.moninter.ui.product.universes.view

import android.app.Activity
import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ProductUniversesActivityBinding
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableShoppingCartToolbarActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.galleries.GalleriesActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.product.universes.ProductUniversesViewModel
import com.intermarche.moninter.ui.product.universes.ProductUniversesViewModelFactory
import com.intermarche.moninter.ui.shared.views.onUniversesClicked
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.ui.store.handleStoreStatus
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorActivityResultContract
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorLauncherParams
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

    val viewModel: ProductUniversesViewModel by viewModels {
        productUniversesViewModelFactory
    }
    override val bindings by bind<ProductUniversesActivityBinding>(R.id.root_unvierses)
    private val storeLocatorActivityResultLauncher =
        registerForActivityResult(StoreLocatorActivityResultContract()) { result ->
            result?.let {
                tagManager.sendUserChoseAStore()
                viewModel.observeCategories(true)
            }
        }

    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        lifecycle.addObserver(viewModel)
        bindings.composeView.setContent {
            MonInterTheme {
                UniversesScreen(
                    productUniversesViewModel = viewModel,
                    onUniversesItemClicked = {
                        if (it == null) {
                            goTo(GalleriesActivity.createIntent(this))
                        } else {
                            onUniversesClicked(it)
                        }
                    },
                    onReload = { viewModel.observeCategories(true) },
                    onChangeStore = {
                        storeLocatorActivityResultLauncher.launch(
                            StoreLocatorLauncherParams(
                                StoreType.DRIVE
                            )
                        )
                    }
                )
            }
        }

        viewModel.onFailedToRefresh.observe(
            this,
            Observer {
                displaySnackbar(messageRes = R.string.refresh_data_failed)
            }
        )

        viewModel.handleStoreStatus.observe(
            this,
            Observer { event ->
                event?.getValue()?.let {
                    handleStoreStatus(it.storeStatus)
                }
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
