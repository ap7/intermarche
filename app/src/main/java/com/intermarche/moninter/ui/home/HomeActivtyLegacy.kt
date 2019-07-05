package com.intermarche.moninter.ui.home

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.R.id
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.databinding.HomeActivityBinding
import com.intermarche.moninter.databinding.HomeActivityLegacyBinding
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.NOT_CONNECTED
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.OK
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyDownloadableVouchersViewModel.Listener
import com.intermarche.moninter.ui.account.loyalty.voucher.DownloadableVouchersActivity
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.galleries.GalleriesActivity
import com.intermarche.moninter.ui.home.view.HomeGalleryViewModel
import com.intermarche.moninter.ui.home.view.HomeGalleryViewModelLegacy
import com.intermarche.moninter.ui.home.view.HomeShopAnimationsListener
import com.intermarche.moninter.ui.home.view.HomeStoreLayout
import com.intermarche.moninter.ui.home.view.LoyaltyViewManager
import com.intermarche.moninter.ui.home.view.PendingOrderViewManager
import com.intermarche.moninter.ui.home.view.ProspectusesViewManager
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.order.OrderDetailActivity
import com.intermarche.moninter.ui.prospectus.view.ProspectusActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.store.StoreDetailActivity
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType.DRIVE
import com.intermarche.moninter.ui.store.delivery.TimeSlotsActivity
import com.intermarche.moninter.ui.store.handleStoreStatus
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.functions.BiFunction
import kotlinx.android.synthetic.main.home_pending_order.*
import timber.log.Timber
import javax.inject.Inject


class HomeActivityLegacy : NavigableActivity(R.layout.home_activity_legacy, Type.STORE, true), Listener, HomeShopAnimationsListener, HomeGalleryViewModel.Listener {


    companion object {
        private const val REQUEST_CODE_LOCATOR = 3

        fun createIntent(source: Context) = source.intentFor<HomeActivityLegacy>()
    }

    @Inject
    override lateinit var tagManager: TagManager

    private val shoppingCartView by bindView<ToolbarShoppingCartSummary>(R.id.toolbar_shopping_cart_summary)
    private val swipeRefresh by bindView<SwipeRefreshLayout>(R.id.swipe_refresh_home)

    private val homeStoreLayout by bindView<HomeStoreLayout>(R.id.home_store_layout)
    private val prospectusesViewManager by lazy {
        ProspectusesViewManager(findViewById<View>(R.id.home_prospectuses),
                                ::showProspectus,
                                { viewModel.retryProspectusesLoad() })
    }

    private val pendingOrderViewManager by lazy {
        PendingOrderViewManager(findViewById<View>(id.home_pending_order),
                                { goTo(OrderDetailActivity.createIntent(this, it)) })
    }

    private val loyaltyViewManager by lazy {
        LoyaltyViewManager(findViewById(id.home_loyalty),
                           findViewById(id.home_no_loyalty),
                           { goTo(LoyaltyActivity.createIntent(this@HomeActivityLegacy)) })
    }

    private val disposables = CompositeDisposable()

    @Inject lateinit var viewModel: HomeViewModel
    @Inject lateinit var exceptionReporter: ExceptionReporter
    @Inject lateinit var syncAccountInteractor: SyncAccountInteractor

    private val binding by bind<HomeActivityLegacyBinding>(R.id.home_activity)


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        setSupportActionBar(findViewById(R.id.home_toolbar))
        supportActionBar?.setDisplayShowTitleEnabled(false)
        swipeRefresh.setOnRefreshListener(::onRefreshAll)
        home_pending_order_title.text = getString(R.string.home_hello_title)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            REQUEST_CODE_LOCATOR -> if (resultCode == Activity.RESULT_OK) tagManager.sendUserChoseAStore()
        }
    }

    override fun onStart() {
        super.onStart()
        tagManager.sendShowHome()
    }

    override fun onResume() {
        super.onResume()

        disposables += viewModel.requestAccountSync()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({},
                           { Timber.e(it, "Account sync failed") })

        disposables += viewModel.observeShoppingCart()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ shoppingCartInfos -> shoppingCartView.update(shoppingCartInfos) },
                           { error -> Timber.w(error) })

        disposables += viewModel.observeSearchAvailability()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               binding.searchAvailable = it
                               binding.setOnSearch { goTo(SearchActivity.createIntent(this@HomeActivityLegacy)) }
                           },
                           { error -> Timber.w(error) })

        disposables += viewModel.observeStore()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ storeStatus ->
                               when (storeStatus) {
                                   is StorePresent -> {
                                       homeStoreLayout.bindStore(storeStatus.store,
                                                                 onChangeStoreClickListener = { goTo(StoreLocatorActivity.createIntent(this), REQUEST_CODE_LOCATOR) },
                                                                 onStoreDetailsClickListener = { goTo(StoreDetailActivity.createIntent(this, storeStatus.store, DRIVE)) },
                                                                 onTimeSlotsClickListener = { goTo(TimeSlotsActivity.createIntent(this)) })
                                       if (storeStatus.store.eCommerceIsAvailable()) {
                                           manageNextTimeSlot()
                                       } else {
                                           homeStoreLayout.hideNextTimeSlot()
                                       }
                                   }
                                   else -> handleStoreStatus(storeStatus)
                               }
                           }, {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeStore()")
                           })

        disposables += viewModel.observeProspectuses()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ state ->
                               when {
                                   state.success -> prospectusesViewManager.bindProspectuses(state.asSuccess().data)
                                   state.loading -> prospectusesViewManager.onLoading()
                                   state.error -> prospectusesViewManager.onError()
                               }
                           },
                           { error ->
                               prospectusesViewManager.onError()
                               exceptionReporter.reportException(error)
                           })


        val pendingOrdersMaybe = viewModel.observePendingOrders()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .onErrorReturn {
                    Timber.e(it)
                    empty()
                }

        val loyaltyMaybe = viewModel.observeLoyalty()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .onErrorReturn {
                    Timber.e(it)
                    LoyaltyState(null, NOT_CONNECTED)
                }

        disposables += Observable.zip(pendingOrdersMaybe,
                                      loyaltyMaybe,
                                      BiFunction { uiPendingOrder: Optional<UiPendingOrder>, loyaltyState: LoyaltyState? ->
                                          if (uiPendingOrder.isPresent) pendingOrderViewManager.bindOrder(uiPendingOrder.get()) else pendingOrderViewManager.hide()
                                          loyaltyViewManager.bindLoyalty(viewModel.userFirstName, !uiPendingOrder.isPresent, loyaltyState)
                                          // FIXME refacto the whole activity+VM to use proper MVVM and avoid this vvv
                                          if (loyaltyState?.status == OK) {
                                              binding.vouchersViewModel = viewModel.vouchers.apply {
                                                  listener = this@HomeActivityLegacy
                                              }
                                          } else {
                                              binding.vouchersViewModel = null
                                          }
                                      }
        ).subscribe({}, {
            Timber.e(it)
            CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.zipCode.get()")
        })

        // Gallery (previously shop)
        val homeGalleries = viewModel.homeGalleries
        if (homeGalleries is HomeGalleryViewModelLegacy) {
            binding.homeGalleriesViewModel = homeGalleries.apply {
                listener = this@HomeActivityLegacy
                this@HomeActivityLegacy.lifecycle.addObserver(this)
            }

        }

        viewModel.hideGalleries(false)


        disposables += viewModel.observeHomeShopAnimations()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ animations ->
                               if (animations.isEmpty()) {
                                   binding.shopAnimationsViewModel = null
                               } else {
                                   binding.shopAnimationsViewModel = viewModel.shopAnimations(animations, this@HomeActivityLegacy)

                               }
                           }, {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeHomeShopAnimations()")
                           })
    }

    private fun manageNextTimeSlot() {
        disposables += viewModel.observeStoreNextTimeSlot()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(
                        { (nextTimeSlot) ->
                            if (nextTimeSlot != null) {
                                homeStoreLayout.updateNextTimeSlot(nextTimeSlot)
                            } else {
                                homeStoreLayout.displayTimeSlotErrorValues()
                            }
                        },
                        {
                            Timber.e(it)
                            homeStoreLayout.displayTimeSlotErrorValues()
                        }
                )
    }

    override fun onPause() {
        super.onPause()
        disposables.clear()
    }

    /* *********************************************
     * ViewModel listener
     * *********************************************/
    override fun onShowMore(isMaximumReached: Boolean, isPressOnZone: Boolean) {
        goTo(DownloadableVouchersActivity.createIntent(
                context = this,
                showLoadedVouchers = isMaximumReached
        ))
    }

    override fun onGotoUrl(url: String) {
        openCustomTab(url)
    }

    override fun onGallerySelected(galleryTitle: String) {
        goTo(GalleriesActivity.createIntent(this@HomeActivityLegacy))
    }

    override fun onShopSelected(homeShop: HomeShop) {
        goTo(ShopActivity.createIntent(this@HomeActivityLegacy, homeShop.shopId, homeShop.images.headerImageUrl))
    }

    override fun onGotoShop(shopId: String) {
        startActivity(ShopActivity.createIntent(this, shopId, null))
    }

    //================================================
    // Private methods
    //================================================


    private fun showProspectus(uiHomeProspectus: UiHomeProspectus, position: Int) {
        goTo(ProspectusActivity.createIntent(this, uiHomeProspectus.name, uiHomeProspectus.catalogId, uiHomeProspectus.homeProspectus))
        tagManager.sendShowProspectus(uiHomeProspectus.homeProspectus, position)
    }


    private fun onRefreshAll() {
        viewModel.apply {
            retryProspectusesLoad()
            retryNextSlots()
            retryLoyalty()
            retryPendingOrders()
            retryShopAnimationsLoad()
            retryGalleries()
        }
        swipeRefresh.isRefreshing = false
    }


}