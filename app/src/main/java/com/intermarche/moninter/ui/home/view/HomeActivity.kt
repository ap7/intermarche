package com.intermarche.moninter.ui.home.view

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.databinding.HomeActivityBinding
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.NOT_CONNECTED
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.OK
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyDownloadableVouchersViewModel.Listener
import com.intermarche.moninter.ui.account.loyalty.voucher.DownloadableVouchersActivity
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.home.HomeViewModel
import com.intermarche.moninter.ui.home.UiHomeProspectus
import com.intermarche.moninter.ui.home.UiPendingOrder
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
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.functions.BiFunction
import kotlinx.android.synthetic.main.toolbar_search.view.*
import timber.log.Timber
import javax.inject.Inject


class HomeActivity : NavigableActivity(R.layout.home_activity, Type.STORE, true), Listener, HomeShopAnimationsListener {


    companion object {
        private const val REQUEST_CODE_LOCATOR = 3

        fun createIntent(source: Context) = source.intentFor<HomeActivity>()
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
        PendingOrderViewManager(findViewById<View>(R.id.home_pending_order),
                                { goTo(OrderDetailActivity.createIntent(this, it)) })
    }

    private val shopsViewManager by lazy {
        ShopsViewManager(findViewById<View>(R.id.home_shops),
                         { shop -> goTo(ShopActivity.createIntent(this@HomeActivity, shop.shopId, shop.imageUrl)) },
                         { viewModel.retryShopsLoad() },
                         { displaySnackbar(messageResId = R.string.refresh_data_failed) }
        )
    }

    private val loyaltyViewManager by lazy {
        LoyaltyViewManager(findViewById(R.id.home_loyalty),
                           findViewById(R.id.home_no_loyalty),
                           { goTo(LoyaltyActivity.createIntent(this@HomeActivity)) })
    }

    private val disposables = CompositeDisposable()

    @Inject lateinit var viewModel: HomeViewModel
    @Inject lateinit var exceptionReporter: ExceptionReporter
    @Inject lateinit var syncAccountInteractor: SyncAccountInteractor

    private val binding by bind<HomeActivityBinding>(R.id.home_activity)


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        setSupportActionBar(findViewById(R.id.home_toolbar))
        supportActionBar?.setDisplayShowTitleEnabled(false)
        swipeRefresh.setOnRefreshListener(::onRefreshAll)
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
                               binding.setOnSearch { goTo(SearchActivity.createIntent(this@HomeActivity)) }
                           },
                           { error -> Timber.w(error) })

        disposables += viewModel.observeStore()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { storeStatus ->
                    when (storeStatus) {
                        is StorePresent -> homeStoreLayout.bindStore(storeStatus.store,
                                                                     onChangeStoreClickListener = { goTo(StoreLocatorActivity.createIntent(this), REQUEST_CODE_LOCATOR) },
                                                                     onStoreDetailsClickListener = { goTo(StoreDetailActivity.createIntent(this, storeStatus.store, DRIVE)) },
                                                                     onTimeSlotsClickListener = { goTo(TimeSlotsActivity.createIntent(this)) })
                        else -> handleStoreStatus(storeStatus)
                    }
                }

        disposables += viewModel.observeStoreNextTimeSlot()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(
                        { (nextTimeSlot) ->
                            if (nextTimeSlot != null) {
                                homeStoreLayout.updateNextTimeSlot(nextTimeSlot)
                            } else {
                                homeStoreLayout.hideNextTImeSlot()
                            }
                        },
                        {
                            Timber.e(it)
                            homeStoreLayout.hideNextTImeSlot()
                        }
                )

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
                                                  listener = this@HomeActivity
                                              }
                                          } else {
                                              binding.vouchersViewModel = null
                                          }
                                      }
        ).subscribe()

        disposables += viewModel.observeShops()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ state ->
                               when {
                                   state.success -> {
                                       shopsViewManager.bindShops(state.asSuccess().data)
                                   }
                                   state.loading -> {
                                       shopsViewManager.onLoading()
                                   }
                                   state.error -> {
                                       shopsViewManager.onError()
                                   }
                               }
                           },
                           { error ->
                               exceptionReporter.reportException(error)
                           })

        disposables += viewModel.observeHomeShopAnimations()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { animations ->
                    if (animations.isEmpty()) {
                        binding.shopAnimationsViewModel = null
                    } else {
                        binding.shopAnimationsViewModel = viewModel.shopAnimations(animations, this@HomeActivity)

                    }
                }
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
            retryShopsLoad()
            retryNextSlots()
            retryLoyalty()
            retryPendingOrders()
            retryShopAnimationsLoad()
        }
        swipeRefresh.isRefreshing = false
    }
}