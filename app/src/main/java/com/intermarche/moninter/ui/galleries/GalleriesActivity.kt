package com.intermarche.moninter.ui.galleries

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager.GALLERIES_FROM_CALLED.RAYON
import com.intermarche.moninter.databinding.GalleriesActivityBinding
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.NavigableActivity.Type.SHELVES
import com.intermarche.moninter.ui.NavigableShoppingCartToolbarActivity
import com.intermarche.moninter.ui.galleries.GalleriesViewModel.GalleriesViewModelFactory
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class GalleriesActivity : NavigableShoppingCartToolbarActivity(
    layoutId = R.layout.galleries_activity,
    type = NavigableActivity.Type.STORE,
    isRootActivity = false
) {

    @Inject
    lateinit var viewModelFactory: GalleriesViewModelFactory
    lateinit var viewModel: GalleriesViewModel
    override val bindings by bind<GalleriesActivityBinding>(R.id.galleries_activity)

    companion object {
        const val EXTRAS_IS_FROM_UNIVERSES = "extra_is_from_universes"
        fun createIntent(context: Context, isFromUniverses: Boolean = false): Intent =
            context.intentFor<GalleriesActivity>().apply {
                putExtra(EXTRAS_IS_FROM_UNIVERSES, isFromUniverses)
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)
        viewModel = getViewModel { viewModelFactory.supply() }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        intent?.extras?.let {
            val isFromUniverses = it.getBoolean(EXTRAS_IS_FROM_UNIVERSES, false)
            if (isFromUniverses) {
                updateType(SHELVES)
                initBottomBar()
            }
        }
        bindings.model = viewModel
    }

    override fun onResume() {
        super.onResume()
        viewModel.listener = listener
    }

    override fun onPause() {
        viewModel.listener = null
        super.onPause()
    }

    val listener = object : GalleriesViewModel.Listener {
        override fun onLoadFinished(shops: List<HomeShop>) {
            tagManager.sendGalleriesECom(this@GalleriesActivity, shops, RAYON)
        }

        override fun openNewShop(shop: HomeShop) {
            tagManager.sendGallerieClickECom(this@GalleriesActivity, shop, RAYON)
            goTo(
                ShopActivity.createIntent(
                    this@GalleriesActivity,
                    shop.shopId,
                    shop.images.headerImageUrl
                )
            )
        }

        override fun onSearch() {
            goTo(SearchActivity.createIntent(this@GalleriesActivity))
        }
    }

    override fun onSupportNavigateUp() = handleBack().let { true }
}
