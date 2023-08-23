package com.intermarche.moninter.ui.product.shelves.view

import android.app.Activity
import android.net.Uri
import android.os.Bundle
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ProductShelvesActivityBinding
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.tools.analytics.LocalImpressionState
import com.intermarche.moninter.tools.analytics.LocalTagManager
import com.intermarche.moninter.tools.analytics.rememberDefaultImpressionState
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseShoppingCartToolbarActivity
import com.intermarche.moninter.ui.State.Loading
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextSubtitle
import com.intermarche.moninter.ui.product.families.view.ProductFamiliesActivity
import com.intermarche.moninter.ui.product.shelves.ProductShelvesViewModel
import com.intermarche.moninter.ui.product.shelves.ProductShelvesViewModelFactory
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class ProductShelvesActivity :
    BaseShoppingCartToolbarActivity(R.layout.product_shelves_activity) {

    companion object {
        private const val ARG_CATEGORY = "x-category"

        fun createIntent(source: Activity, category: ProductCategory) =
            source.intentFor<ProductShelvesActivity>().apply {
                putExtra(ARG_CATEGORY, category)
            }
    }

    @Inject
    lateinit var vmFactory: ProductShelvesViewModelFactory
    private lateinit var viewModel: ProductShelvesViewModel
    private lateinit var parentCategory: ProductCategory
    val bindings by bind<ProductShelvesActivityBinding>(R.id.root_shelves)

    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        parentCategory = intent.extras?.getParcelable(ARG_CATEGORY)!!
        tagContext.updatePageCategory(parentCategory)
        tagManager.tagEvent(
            appellant = getString(R.string.interaction_show_rayon),
            eventLabel = parentCategory.name,
        )
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = parentCategory.name
        viewModel = getViewModel { vmFactory.supply(parentCategory) }
        bindings.shelveContent.setContent {
            MonInterTheme {
                CompositionLocalProvider(
                    LocalImpressionState provides rememberDefaultImpressionState(),
                    LocalTagManager provides tagManager,
                ) {
                    val state = viewModel.state.collectAsStateWithLifecycle()
                    with(state.value) {
                        AnimatedVisibility(visible = this is Loading) {
                            ItmLoaderLarge()
                        }
                        this.data?.run {
                            if (this.categories.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    TextSubtitle(
                                        labelRes = R.string.universes_empty,
                                    )
                                }
                            } else {
                                ShelvesContentCompose(
                                    uiData = this,
                                    onClick = ::handleCategoryClicked,
                                    onNavigationTileClick = ::handleNavigationTileClicked,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        tagManager.sendUniverseVisited(parentCategory.name)
    }

    override fun onBackPressed() {
        if (isTaskRoot) {
            goTo(ProductUniversesActivity.createIntent(this))
            finish()
        } else {
            super.onBackPressed()
        }
    }

    override fun onSupportNavigateUp() = onBackPressed().let { true }

    private fun handleNavigationTileClicked(uri: Uri) {
        redirect(uri)
    }

    private fun handleCategoryClicked(category: ProductCategory) {
        tagContext.updatePageSubCategory(category.name)
        tagManager.tagEvent(
            appellant = getString(R.string.interaction_show_rayon_details),
            eventLabel = category.name,
        )
        goTo(ProductFamiliesActivity.createIntent(this, category, parentCategory))
    }
}
