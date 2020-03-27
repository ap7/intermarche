package com.intermarche.moninter.ui.notification

import android.net.Uri
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ActivityNotificationCenterBinding
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.details.GetProductDetailsInteractor
import com.intermarche.moninter.domain.store.prospectus.ProspectusRepository
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.system.MobileNotificationsManager
import com.intermarche.moninter.system.UriToIntentMapper
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import javax.inject.Inject

class NotificationCenterActivity : BaseActivity(R.layout.activity_notification_center) {

    @Inject lateinit var userStoresManager: UserStoresManager
    @Inject lateinit var shopRepository: ShopRepository
    @Inject lateinit var prospectusRepository: ProspectusRepository
    @Inject lateinit var userSession: UserSession
    @Inject lateinit var getProductDetailsInteractor: GetProductDetailsInteractor
    @Inject lateinit var productCategoryRepository: ProductCategoryRepository
    @Inject lateinit var favouriteListsRepository: FavouriteListsRepository
    @Inject lateinit var syncer: ShoppingCartSyncer
    @Inject lateinit var notificationsManager: MobileNotificationsManager
    @Inject lateinit var userProfile: UserProfile

    @Inject
    lateinit var viewModelFactory: NotificationCenterViewModelFactory
    lateinit var viewModel: NotificationCenterViewModel
    val disposable = CompositeDisposable()

    private val bindings by bind<ActivityNotificationCenterBinding>(R.id.notificationCenterActivity)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)


        viewModel = getViewModel {
            viewModelFactory.supply()
        }

        bindings.model = viewModel


        disposable += viewModel.redirectObservable.subscribe {
            redirect(it)
        }
    }

    private fun redirect(uri: Uri){
        val uriMapper = UriToIntentMapper(this,
                userStoresManager,
                shopRepository,
                prospectusRepository,
                userSession,
                getProductDetailsInteractor,
                syncer,
                productCategoryRepository,
                favouriteListsRepository,
                userProfile,
                notificationsManager,
                tagManager)
        try {
            uriMapper.dispatchData(uri)
        } catch (e: IllegalArgumentException) {
            Timber.e(e, "Invalid deep links")
        }
    }

    override fun onSupportNavigateUp() = onBackPressed().let { true }

    override fun onDestroy() {
        disposable.clear()
        super.onDestroy()
    }
}
