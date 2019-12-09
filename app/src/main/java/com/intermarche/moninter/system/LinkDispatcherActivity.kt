package com.intermarche.moninter.system

import android.os.Bundle
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.details.GetProductDetailsInteractor
import com.intermarche.moninter.domain.store.prospectus.ProspectusRepository
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.MandatoryUpdateDialog
import com.intermarche.moninter.utils.injector
import kotlinx.android.synthetic.main.splash_screen_layout.*
import timber.log.Timber
import javax.inject.Inject

class LinkDispatcherActivity : BaseActivity(R.layout.splash_screen_layout), MandatoryUpdateDialog.Delegate {

    @Inject lateinit var userStoresManager: UserStoresManager
    @Inject lateinit var shopRepository: ShopRepository
    @Inject lateinit var prospectusRepository: ProspectusRepository
    @Inject lateinit var userSession: UserSession
    @Inject lateinit var getProductDetailsInteractor: GetProductDetailsInteractor
    @Inject lateinit var productCategoryRepository: ProductCategoryRepository
    @Inject lateinit var favouriteListsRepository: FavouriteListsRepository
    @Inject lateinit var syncer: ShoppingCartSyncer

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.AppTheme)
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        splash_app_version_text.text = resources.getString(R.string.app_version, BuildConfig.HEADER_VERSION)
        checkApplicationStatus(appAvailableAction = ::mapIntent)
    }

    private fun mapIntent() {
        val uriMapper = UriToIntentMapper(this,
                                          userStoresManager,
                                          shopRepository,
                                          prospectusRepository,
                                          userSession,
                                          getProductDetailsInteractor,
                                          syncer,
                                          productCategoryRepository,
                                          favouriteListsRepository)
        try {
            uriMapper.dispatchIntent(intent)
        } catch (e: IllegalArgumentException) {
            Timber.e(e, "Invalid deep links")
        } finally {
            finish()
        }
    }


    /* *************************** */
    /*  Mandatory Update Delegate  */
    /* *************************** */

    override fun onUpdate(url: String) {
        startActivity(createIntent(url))
    }

    override fun onCancel() {
        finish()
    }
}
