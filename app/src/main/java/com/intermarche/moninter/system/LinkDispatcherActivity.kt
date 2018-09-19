package com.intermarche.moninter.system

import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import com.intermarche.moninter.domain.store.prospectus.ProspectusRepository
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.injector
import timber.log.Timber
import javax.inject.Inject

class LinkDispatcherActivity : AppCompatActivity() {

    @Inject lateinit var userStoresManager: UserStoresManager
    @Inject lateinit var shopRepository: ShopRepository
    @Inject lateinit var prospectusRepository: ProspectusRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        val uriMapper = UriToIntentMapper(this, userStoresManager, shopRepository, prospectusRepository)
        try {
            uriMapper.dispatchIntent(intent)
        } catch (e: IllegalArgumentException) {
            Timber.e(e, "Invalid deep links")
        } finally {
            finish()
        }
    }
}
