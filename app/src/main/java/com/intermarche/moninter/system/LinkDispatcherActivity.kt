package com.intermarche.moninter.system

import android.os.Bundle
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.product.details.GetProductDetailsInteractor
import com.intermarche.moninter.domain.store.prospectus.ProspectusRepository
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.MandatoryUpdateDialog
import com.intermarche.moninter.utils.injector
import timber.log.Timber
import javax.inject.Inject

class LinkDispatcherActivity : BaseActivity(), MandatoryUpdateDialog.Delegate {

    @Inject lateinit var userStoresManager: UserStoresManager
    @Inject lateinit var shopRepository: ShopRepository
    @Inject lateinit var prospectusRepository: ProspectusRepository
    @Inject lateinit var userSession: UserSession
    @Inject lateinit var getProductDetailsInteractor: GetProductDetailsInteractor

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        checkApplicationStatus(appAvailableAction = ::mapIntent)
    }

    private fun mapIntent() {
        val uriMapper = UriToIntentMapper(this,
                                          userStoresManager,
                                          shopRepository,
                                          prospectusRepository,
                                          userSession,
                                          getProductDetailsInteractor)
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
