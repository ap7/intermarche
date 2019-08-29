package com.intermarche.moninter.ui.home.v2

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.R.id
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.home.HomeCustomisation
import com.intermarche.moninter.domain.home.KeyHomeItems.COMMANDES
import com.intermarche.moninter.domain.home.KeyHomeItems.GALLERIES
import com.intermarche.moninter.domain.home.KeyHomeItems.LOYALTY
import com.intermarche.moninter.domain.home.KeyHomeItems.PROSPECTUS
import com.intermarche.moninter.domain.home.KeyHomeItems.RAYONS
import com.intermarche.moninter.domain.home.KeyHomeItems.SHOPANIMATION
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.HIDE
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.NOT_CONNECTED
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.shop.Gallery
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.HOME_V2
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.SEARCH_WITH_SCAN
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping.isCustomisationHomeEnabled
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyDownloadableVouchersViewModel.Listener
import com.intermarche.moninter.ui.account.loyalty.voucher.DownloadableVouchersActivity
import com.intermarche.moninter.ui.account.management.ItmConnectActivity
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.galleries.GalleriesActivity
import com.intermarche.moninter.ui.home.HomeActivityLegacy
import com.intermarche.moninter.ui.home.HomeViewModel
import com.intermarche.moninter.ui.home.UiHomeProspectus
import com.intermarche.moninter.ui.home.UiPendingOrder
import com.intermarche.moninter.ui.home.view.HomeGalleryViewModel
import com.intermarche.moninter.ui.home.view.HomeGalleryViewModelV2
import com.intermarche.moninter.ui.home.view.HomeShopAnimationsListener
import com.intermarche.moninter.ui.home.view.HomeStoreLayout
import com.intermarche.moninter.ui.home.view.LoyaltyViewManager
import com.intermarche.moninter.ui.home.view.PendingOrderViewManager
import com.intermarche.moninter.ui.home.view.ProspectusesViewManager
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.order.OrderDetailActivity
import com.intermarche.moninter.ui.product.shelves.view.ProductShelvesActivity
import com.intermarche.moninter.ui.product.universes.ProductUniversesViewModel
import com.intermarche.moninter.ui.product.universes.ProductUniversesViewModel.HomeCategoryClickListener
import com.intermarche.moninter.ui.product.universes.ProductUniversesViewModel.VisibilityInHomeListener
import com.intermarche.moninter.ui.prospectus.view.ProspectusActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.search.view.SearchActivity.Companion.ARG_START_SCAN
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.store.StoreDetailActivity
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType.DRIVE
import com.intermarche.moninter.ui.store.delivery.TimeSlotsActivity
import com.intermarche.moninter.ui.store.handleStoreStatus
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.utils.*
import com.intermarche.moninter.utils.getViewModel
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.functions.BiFunction
import kotlinx.android.synthetic.main.home_activity.*
import kotlinx.android.synthetic.main.home_pending_order.*
import timber.log.Timber
import java.util.Calendar
import javax.inject.Inject


class HomeActivity : NavigableActivity(R.layout.home_activity, Type.STORE, true), Listener, HomeShopAnimationsListener, HomeGalleryViewModel.Listener {


    companion object {
        private const val REQUEST_CODE_LOCATOR = 3
        private const val SHOW_POP_UP_LOGOUT_EXTRA = "show_pop_up_extra"
        fun createIntent(source: Context, showLogoutPopup: Boolean = false) = if (LocalFeatureFlipping.isFeatureActivated(HOME_V2)) source.intentFor<HomeActivity>().apply {
            if (showLogoutPopup) {
                putExtra(SHOW_POP_UP_LOGOUT_EXTRA, showLogoutPopup)
            }
        } else source.intentFor<HomeActivityLegacy>()

    }

    @Inject
    override lateinit var tagManager: TagManager
    private var homeGalleries: HomeGalleryViewModelV2? = null

    private val shoppingCartView by bindView<ToolbarShoppingCartSummary>(R.id.toolbar_shopping_cart_summary)
    private val swipeRefresh by bindView<SwipeRefreshLayout>(R.id.swipe_refresh_home)

    private val homeStoreLayout by bindView<HomeStoreLayout>(R.id.home_store_layout)
    private val prospectusesViewManager by lazy {
        ProspectusesViewManager(findViewById<View>(id.home_prospectuses),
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
                           { goTo(LoyaltyActivity.createIntent(this@HomeActivity)) })
    }

    private val disposables = CompositeDisposable()
    @Inject lateinit var viewModel: HomeViewModel
    @Inject lateinit var productUniversesViewModel: ProductUniversesViewModel
    @Inject lateinit var exceptionReporter: ExceptionReporter
    @Inject lateinit var syncAccountInteractor: SyncAccountInteractor
    @Inject lateinit var homeCustomisationViewModelFactory: HomeCustomisationViewModelFactory
    private lateinit var homeCustomisationViewModel: HomeCustomisationViewModel
    private val binding by bind<com.intermarche.moninter.databinding.HomeActivityBinding>(R.id.cl_root_content)
    private var isProspectusEnabled = true
    private var isRayonsEnabled = true
    private var isGalleryEnabled = true
    private var is50AnsEnabled = true
    private var isPendingOrderEnabled = true
    private var isLoyaltyEnabled = true
    var isSearchAvailabe = false


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        setSupportActionBar(findViewById(R.id.home_toolbar))
        supportActionBar?.setDisplayShowTitleEnabled(false)
        swipeRefresh.setOnRefreshListener(::onRefreshAll)
        binding.productUniversesViewModel = productUniversesViewModel
        productUniversesViewModel.listener = object : HomeCategoryClickListener {
            override fun onPromoGalleryClicked(gallery: Gallery) {
                goTo(GalleriesActivity.createIntent(this@HomeActivity, isFromUniverses = false))
            }

            override fun onCategoryClicked(productCategory: ProductCategory) {
                goTo(ProductShelvesActivity.createIntent(this@HomeActivity, productCategory))
            }

        }
        productUniversesViewModel.visibilityInHomeListener = object : VisibilityInHomeListener {
            override fun show() {
                products_categories.show(true)
            }

            override fun hide() {
                products_categories.go(true)
            }

        }
        if (isCustomisationHomeEnabled()) {
            btnConfigureHome.setOnClickListener {
                goTo(Intent(this, HomeCustomisationActivity::class.java))
            }
        } else {
            btnConfigureHome.go()
        }

        search_container.setOnClickListener {
            goTo(SearchActivity.createIntent(this@HomeActivity))
        }
        toolbarSearchContainer.setOnClickListener {
            if (toolbarSearchContainer.visibility == View.VISIBLE) {
                goTo(SearchActivity.createIntent(this@HomeActivity))
            }
        }

        handelFeatureFlippingScan()
        homeCustomisationViewModel = getViewModel { homeCustomisationViewModelFactory.supply() }
        home_pending_order_title.text = getString(R.string.my_order_home_title)

    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handelFeatureFlippingScan()
        intent?.let {
            if (it.getBooleanExtra(SHOW_POP_UP_LOGOUT_EXTRA, false)) {
                showLogoutPopup()
                intent.removeExtra(SHOW_POP_UP_LOGOUT_EXTRA)
            }
        }

    }

    private fun showLogoutPopup() {
        showAlertDialog {
            setTitle(R.string.home_logout_popup_title)
            setMessage(R.string.home_logout_popup_message)
            setPositiveButton(R.string.home_logout_popup_positve_action) { dialogInterface, _ ->
                dialogInterface.dismiss()
                launchSignInFragment()
            }
            setNegativeButton(R.string.home_logout_popup_negative_action){ dialogInterface, _ ->
                dialogInterface.dismiss()
            }
        }
    }

    private fun handelFeatureFlippingScan() {
        if (LocalFeatureFlipping.isFeatureActivated(SEARCH_WITH_SCAN)) {
            icnSearchWithScan.show()
            icnSearchWithScan.setOnClickListener {
                goTo(Intent(this, SearchActivity::class.java).apply {
                    putExtra(ARG_START_SCAN, true)
                })
            }
        } else {
            icnSearchWithScan.hide()
        }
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
                .subscribe({
                               val welcomeMsg = viewModel.getWelcomeMsg(viewModel.userFirstName, this.applicationContext, Calendar.getInstance())
                               binding.txtUserName.text = welcomeMsg
                           },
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
                               stuff_container?.isSearchAvailable = it
                               binding.searchAvailable = it
                               isSearchAvailabe = it
                               search_container.apply {
                                   if (!it) {
                                       hide()
                                   } else {
                                       show()
                                   }
                               }
                           },
                           { error -> Timber.w(error) })

        disposables += viewModel.observeStore()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { storeStatus ->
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
                }
        if (isCustomisationHomeEnabled()) {
            homeCustomisationViewModel.getHomeCustomisationPreferences()
            var index = 1
            HomeCustomisation.items.forEach {
                when (it.keyLocal) {
                    PROSPECTUS -> {
                        isProspectusEnabled = it.isEnabled
                        rearrangeItemView(R.id.home_prospectuses, index)

                    }
                    RAYONS -> {
                        isRayonsEnabled = it.isEnabled
                        rearrangeItemView(R.id.products_categories, index)
                    }
                    GALLERIES -> {
                        isGalleryEnabled = it.isEnabled
                        rearrangeItemView(R.id.home_galleries, index)
                    }
                    SHOPANIMATION -> {
                        is50AnsEnabled = it.isEnabled
                        rearrangeItemView(R.id.shop_animations, index)

                    }
                    COMMANDES -> {
                        isPendingOrderEnabled = it.isEnabled
                        rearrangeItemView(R.id.home_pending_order, index)

                    }
                    LOYALTY -> {
                        isLoyaltyEnabled = it.isEnabled
                        rearrangeItemView(R.id.home_loyalty_container, index)

                    }

                }
                index += 1
            }
        }
        if (isProspectusEnabled) {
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
            prospectusesViewManager.hideProspectuses(false)
        } else {
            prospectusesViewManager.hideProspectuses(true)
        }

        if (isRayonsEnabled) {
            if (binding.productUniversesViewModel == null) {
                binding.productUniversesViewModel = productUniversesViewModel
            }
            productUniversesViewModel.setHomeUniverse()
        } else {
            binding.productUniversesViewModel = null
        }

        if (isGalleryEnabled) {
            viewModel.hideGalleries(false)
            if (homeGalleries == null) {
                homeGalleries = viewModel.homeGalleries as HomeGalleryViewModelV2
                if (homeGalleries is HomeGalleryViewModelV2) {
                    binding.homeGalleriesViewModel = homeGalleries?.apply {
                        listener = this@HomeActivity
                    }
                }
            }
            viewModel.retryGalleries()

        } else {
            viewModel.hideGalleries(true)
            homeGalleries = null
        }

        if (is50AnsEnabled) {
            disposables += viewModel.observeHomeShopAnimations()
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .subscribe({ animations ->
                                   if (animations.isEmpty()) {
                                       binding.shopAnimationsViewModel = null
                                       shop_animations.go(true)
                                   } else {
                                       binding.shopAnimationsViewModel = viewModel.shopAnimations(animations, this@HomeActivity)
                                       shop_animations.show(true)

                                   }
                               }, {
                                   shop_animations.go(true)

                               })

        } else {
            shop_animations.go(true)
        }
        val pendingOrdersMaybe = if (isPendingOrderEnabled)
            viewModel.observePendingOrders()
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .onErrorReturn {
                        Timber.e(it)
                        empty()
                    }
        else
            Observable.just(empty())

        val loyaltyMaybe = if (isLoyaltyEnabled)
            viewModel.observeLoyalty()
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .onErrorReturn {
                        Timber.e(it)
                        LoyaltyState(null, NOT_CONNECTED)
                    }
        else
            Observable.just(LoyaltyState(null, HIDE))

        disposables += Observable.zip(pendingOrdersMaybe,
                                      loyaltyMaybe,
                                      BiFunction { uiPendingOrder: Optional<UiPendingOrder>, loyaltyState: LoyaltyState? ->
                                          return@BiFunction Pair(uiPendingOrder, loyaltyState)
                                      }
        ).subscribe({
                        val uiPendingOrder = it.first
                        val loyaltyState = it.second
                        if (uiPendingOrder.isPresent) pendingOrderViewManager.bindOrder(uiPendingOrder.get()) else pendingOrderViewManager.hide()
                        loyaltyViewManager.bindLoyalty(viewModel.userFirstName, !uiPendingOrder.isPresent, loyaltyState)
                    }, {
                        Timber.e(it.toString())
                        CrashlyticsExceptionReporter.reportNotFatalException(it, "${HomeActivity::class.java.simpleName}OnResume")
                    })

        var welcomeMsg = viewModel.getWelcomeMsg(viewModel.userFirstName, this.applicationContext, Calendar.getInstance())
        binding.txtUserName.text = welcomeMsg
    }

    private fun manageNextTimeSlot() {
        disposables += viewModel.observeStoreNextTimeSlot()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(
                        { nextTimeSlot ->
                            if (nextTimeSlot.isNotEmpty()) {
                                homeStoreLayout.updateNextTimeSlot(nextTimeSlot.first())
                            } else homeStoreLayout.displayTimeSlotErrorValues()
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

    private fun rearrangeItemView(id: Int, newPosition: Int) {
        val view = root_scroll?.findViewById<View>(id)
        val oldIndex = root_scroll?.indexOfChild(view)
        oldIndex?.let {
            if (it != -1) {
                root_scroll?.removeViewAt(it)
                root_scroll?.addView(view, newPosition)
            }
        }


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
        goTo(GalleriesActivity.createIntent(this@HomeActivity))
    }

    override fun onShopSelected(homeShop: HomeShop) {
        goTo(ShopActivity.createIntent(this@HomeActivity, homeShop.shopId, homeShop.images.headerImageUrl))
    }

    override fun onGotoShop(shopId: String) {
        startActivity(ShopActivity.createIntent(this, shopId))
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
            if (isProspectusEnabled) {
                retryProspectusesLoad()
            }
            retryNextSlots()
            if (isLoyaltyEnabled)
                retryLoyalty()
            if (isPendingOrderEnabled)
                retryPendingOrders()
            if (is50AnsEnabled) {
                retryShopAnimationsLoad()
            }
            if (isGalleryEnabled) {
                retryGalleries()
            }
        }
        swipeRefresh.isRefreshing = false
    }
}
