package com.intermarche.moninter.system

import android.os.Bundle
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.details.GetProductDetailsInteractor
import com.intermarche.moninter.domain.store.prospectus.ProspectusRepository
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ui.MandatoryUpdateDialog
import com.intermarche.moninter.ui.splash.view.SplashFidHelperActivity
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.injector
import kotlinx.android.synthetic.main.splash_screen_layout.*
import timber.log.Timber
import javax.inject.Inject

class LinkDispatcherActivity : SplashFidHelperActivity(R.layout.splash_screen_layout), MandatoryUpdateDialog.Delegate {
    override val onFidClosed: () -> Unit
        get() = {
            if (!isCheckVersionServiceEmitting) {
                onAppVersionChecked()
            }
        }


    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.AppTheme)
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        viewModel.deepLink = intent.data
        viewModel.shortcut = intent.action
        splash_app_version_text.wording = resources.getString(R.string.app_version, BuildConfig.HEADER_VERSION)
        prepareApplicationData(appAvailableAction = ::onAppVersionChecked)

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
