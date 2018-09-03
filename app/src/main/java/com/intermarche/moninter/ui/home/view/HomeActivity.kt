package com.intermarche.moninter.ui.home.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.support.v4.widget.SwipeRefreshLayout
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.R.color
import com.intermarche.moninter.R.dimen
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.NOT_CONNECTED
import com.intermarche.moninter.domain.store.prospectus.Prospectus
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendShowProspectus
import com.intermarche.moninter.tools.analytics.sendUserChoseAStore
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.home.HomeViewModel
import com.intermarche.moninter.ui.home.UiPendingOrder
import com.intermarche.moninter.ui.home.UiProspectus
import com.intermarche.moninter.ui.order.OrderDetailActivity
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
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import com.stfalcon.frescoimageviewer.ImageViewer
import com.stfalcon.frescoimageviewer.ImageViewer.Builder
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.functions.BiFunction
import timber.log.Timber
import javax.inject.Inject


class HomeActivity : NavigableActivity(R.layout.home_activity, Type.STORE, true) {

    companion object {
        private const val REQUEST_CODE_LOCATOR = 3

        fun createIntent(source: Activity) = source.intentFor<HomeActivity>()
    }

    @Inject
    override lateinit var tagManager: TagManager

    private val shoppingCartView by bindView<ToolbarShoppingCartSummary>(R.id.toolbar_shopping_cart_summary)
    private val swipeRefresh by bindView<SwipeRefreshLayout>(R.id.swipe_refresh_home)

    private val searchView by lazy {
        findViewById<View>(R.id.toolbar_search).apply {
            setOnClickListener { goTo(SearchActivity.createIntent(this@HomeActivity)) }
        }
    }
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
                         { shop -> goTo(ShopActivity.createIntent(this@HomeActivity, shop.shopId, shop.imageUrl!!)) },
                         { viewModel.retryShopsLoad() },
                         { displaySnackbar(messageResId = R.string.home_refresh_data_failed) }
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
                .subscribe({ isAvailable -> searchView.apply { if (isAvailable) show() else go() } },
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
    }

    override fun onPause() {
        super.onPause()
        disposables.clear()
    }

    //================================================
    // Private methods
    //================================================

    private fun showProspectus(uiProspectus: UiProspectus) {

        viewModel.observeProspectus(uiProspectus.catalogId)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ prospectus ->
                               val imageViewer = buildProspectusViewer(uiProspectus, prospectus)
                               imageViewer.show()
                           },
                           { t -> Timber.e(t) }
                )
        tagManager.sendShowProspectus(uiProspectus.name)
    }

    private fun buildProspectusViewer(uiProspectus: UiProspectus, prospectus: Prospectus): ImageViewer {
        val overlay = ProspectusOverlayView(this, uiProspectus.name)
        val imageViewer = Builder(this, prospectus.pages.map { it.pageImageUrl })
                .setStartPosition(0)
                .setBackgroundColor(getColorCompat(color.product_placeholder))
                .setContainerPadding(this, dimen.zero, dimen.value_112dp, dimen.zero, dimen.zero)
                .setOverlayView(overlay)
                .hideStatusBar(false)
                .setImageChangeListener { position -> overlay.updatePosition("${position + 1}/${prospectus.pages.size}") }
                .build()

        overlay.onCloseListener = object : OnCloseButtonListener {
            override fun onClick() {
                imageViewer.onDismiss()
            }
        }
        return imageViewer
    }

    private fun onRefreshAll() {
        viewModel.apply {
            retryProspectusesLoad()
            retryShopsLoad()
            retryNextSlots()
            retryLoyalty()
            retryPendingOrders()
        }
        swipeRefresh.isRefreshing = false
    }
}