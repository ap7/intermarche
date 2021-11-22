package com.intermarche.moninter.ui.home.v2

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.net.Uri
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Observer
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.batch.android.Batch
import com.bumptech.glide.Glide
import com.criteo.storetailsdk.extras.StoFormatsListener
import com.criteo.storetailsdk.view.managing.StoPageType.StoHomePage
import com.criteo.storetailsdk.view.models.StoFormat
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager.GALLERIES_FROM_CALLED.HOME
import com.intermarche.moninter.data.advertisement.Banner
import com.intermarche.moninter.data.tag.BatchTagSender
import com.intermarche.moninter.data.tag.BatchTagSender.Companion.BATCH_ECOM_ATTRIBUTE_NAME
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.domain.store.user.getStoreMessageHome
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.ShortcutFactory
import com.intermarche.moninter.system.event.EmptyEventObserver
import com.intermarche.moninter.system.event.EventObserver
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.NavigableShoppingCartToolbarActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyDownloadableVouchersViewModel.Listener
import com.intermarche.moninter.ui.account.loyalty.voucher.DownloadableVouchersActivity
import com.intermarche.moninter.ui.account.ordersList.AccountOrdersListWithMarketPlaceActivity
import com.intermarche.moninter.ui.criteo.StoFormatViewModelFactory
import com.intermarche.moninter.ui.galleries.GalleriesActivity
import com.intermarche.moninter.ui.home.HomeViewModel
import com.intermarche.moninter.ui.home.UiLastOrder
import com.intermarche.moninter.ui.home.view.HomeGalleryViewModel
import com.intermarche.moninter.ui.home.view.HomeStoreLayout
import com.intermarche.moninter.ui.home.view.LastOrderSection
import com.intermarche.moninter.ui.home.view.RedoOrderCompose
import com.intermarche.moninter.ui.home.view.StoreMessageCompose
import com.intermarche.moninter.ui.order.OrderDetailActivity
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_FLAGSHIP
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.shelves.view.ProductShelvesActivity
import com.intermarche.moninter.ui.prospectus.view.FlutterProspectusActivity
import com.intermarche.moninter.ui.prospectus.view.ProspectusActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType.DRIVE
import com.intermarche.moninter.ui.store.delivery.TimeSlotsActivity
import com.intermarche.moninter.ui.store.details.StoreDetailActivity
import com.intermarche.moninter.ui.store.handleStoreStatus
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.*
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.android.synthetic.main.home_activity.*
import timber.log.Timber
import java.util.*
import javax.inject.Inject

class HomeActivity : NavigableShoppingCartToolbarActivity(
        R.layout.home_activity,
        Type.STORE,
        true,
        remoteConfigFetchEnabled = true
), Listener, HomeGalleryViewModel.Listener, StoFormatsListener, QuantityPickerDialog.OnDialogInteractionListener {

    override fun onQuantityItemPicked(
            product: Product,
            newQuantity: Int,
            oldQuantity: Int,
            offerId: String?,
    ) {
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity)
    }

    override fun onStoFormatsReceived(formats: MutableList<StoFormat>?, identifier: String?) {
        formats?.forEach {
            Timber.e(it.toString())

        }
    }

    override fun onStoFailure(message: String?, identifier: String?) {
        Timber.e(message.toString())
    }


    companion object {
        private const val Home_SCREEN_NAME_TAG_NOT_ECOM = "home_magasin_non_ecommerce"
        private const val Home_SCREEN_NAME_TAG_ECOM = "home_magasin_ecommerce"
        private const val REQUEST_CODE_LOCATOR = 3
        private const val SHOW_POP_UP_LOGOUT_EXTRA = "show_pop_up_extra"
        const val SHOW_CHECK_ORDER_STATUS_POPUP = "SHOW_CHECK_ORDER_STATUS_POPUP"
        var redirectionNeeded: String? = null
        fun createIntent(source: Context, showLogoutPopup: Boolean = false) = source.intentFor<HomeActivity>().apply {
            if (showLogoutPopup) {
                putExtra(SHOW_POP_UP_LOGOUT_EXTRA, showLogoutPopup)
            }
        }

        fun createIntentNewTask(source: Context): Intent = source.intentFor<HomeActivity>().apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
    }

    private val swipeRefresh by bindView<SwipeRefreshLayout>(R.id.swipe_refresh_home)

    private val homeStoreLayout by bindView<HomeStoreLayout>(R.id.home_store_layout)


    private var storeMessageContainer: View? = null

    private var pdvId: String? = null
    var initialIndexHomeCustomisation = 1
    var hasPdvMessage = false


    val disposables = CompositeDisposable()
    private val storeDisposable = CompositeDisposable()
    private val luckyCartDisposable = CompositeDisposable()
    private val lifeTimeDisposables = CompositeDisposable()

    @Inject
    lateinit var viewModel: HomeViewModel

    @Inject
    lateinit var syncAccountInteractor: SyncAccountInteractor

    @Inject
    lateinit var homeCustomisationViewModelFactory: HomeCustomisationViewModelFactory
    @Inject lateinit var stoFormatViewModelFactory: StoFormatViewModelFactory
    private lateinit var homeCustomisationViewModel: HomeCustomisationViewModel
    override val bindings by bind<com.intermarche.moninter.databinding.HomeActivityBinding>(R.id.cl_root_content)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        redirectionNeeded?.let {
            redirect(Uri.parse(it))
            redirectionNeeded = null
        }
        injector.appComponent().inject(this)
        ShortcutFactory().createShortcuts(this)
        setSupportActionBar(findViewById(R.id.home_toolbar))
        supportActionBar?.setDisplayShowTitleEnabled(false)
        swipeRefresh.setOnRefreshListener(::onRefreshAll)

        lifecycle.addObserver(viewModel)
        bindings.model = viewModel
        lifecycle.addObserver(viewModel.flagshipViewModel)
        lifecycle.addObserver(viewModel.homeGalleries)
        bindings.lifecycleOwner = this
        viewModel.goToUrl.observe(this, androidx.lifecycle.Observer { pair ->
            pair?.let {
                it.second?.let {
                    trackRemoteRowClick(it)
                }
                redirect(it.first)
            }

        })
        viewModel.homeGalleries.onHomeGalleryLoaded.observe(this, {
            it?.homeGallery?.shops?.let { list ->
                tagManager.sendGalleriesECom(this@HomeActivity, homeShop = list, from = HOME)
            }
        })
        viewModel.goToProspectus.observe(this, Observer {
            val uiHomeProspectus = it.first
            val position = it.second
            if (FeatureFlippingConfig.isProspectusItmEnabled()) goTo(
                    FlutterProspectusActivity.createIntent(
                            this,
                            uiHomeProspectus.name,
                            uiHomeProspectus.catalogId,
                            uiHomeProspectus.homeProspectus
                    )
            ) else goTo(
                    ProspectusActivity.createIntent(
                            this,
                            uiHomeProspectus.name,
                            uiHomeProspectus.catalogId,
                            uiHomeProspectus.homeProspectus
                    )
            )
            tagManager.sendShowProspectus(uiHomeProspectus.homeProspectus, position)
        })

        viewModel.goToADOption.observe(this, Observer {
            val optionValue = it.first
            val stoFormatOptionType = it.second
            openRedirectCriteo(optionValue, stoFormatOptionType)
        })

        viewModel.onAddToShoppingCart.observe(this, {
            val model = it.first
            val stoFormat = it.second
            val isInCart = it.third
            if (!isInCart) {
                addToShoppingCart(
                        model.product,
                        tagManager = tagManager,
                        action = { quantity ->
                            viewModel.updateItemQuantity(model.product, quantity)
                            tagManager.sendProductAddBasketCriteo(
                                    model.product,
                                    stoFormat,
                                    quantity
                            )
                        },
                        isLimitationExceeded = viewModel.isProductAdditionLimitExceededForProducts(
                                listOf(
                                        model.product
                                )
                        )
                )?.show()
            } else {
                QuantityPickerDialog.show(
                        this@HomeActivity,
                        model.product,
                        viewModel.shoppingCart[model.product.getIdProduct()]?.quantityIncrementCount,
                        offerId = null,
                        stoFormat = stoFormat
                )
            }

        })
        viewModel.onShowProductDetails.observe(this, Observer {
            val productItemViewModel = it.first
            val stoFormat = it.second
            tagManager.sendOpenProductCriteo(productItemViewModel.cellModel.product, stoFormat)
            goTo(ProductDetailsActivity.createIntent(
                    this@HomeActivity,
                    productItemViewModel.cellModel.product,
                    FROM_FLAGSHIP,
                    stoFormat = stoFormat
            ))
        })


        viewModel.goToShop.observe(this,{
            startActivity(ShopActivity.createIntent(this, it))
        })


        viewModel.alertUserToConnect.observe(this, androidx.lifecycle.Observer {
            if (it == true) {
                displaySnackbar(string.alert_to_connect_add_to_cart)
            }
        })

        viewModel.homeUniversesViewModel.actionGoToPromoGallery.observe(this, EmptyEventObserver {
            goTo(GalleriesActivity.createIntent(this@HomeActivity, isFromUniverses = false))
        })

        viewModel.homeUniversesViewModel.actionGoToUniverse.observe(this, EventObserver {
            tagContext.updatePageCategory(it)
            goTo(ProductShelvesActivity.createIntent(this@HomeActivity, it))
        })

        btnConfigureHome.setOnClickListener {
            goTo(Intent(this, HomeCustomisationActivity::class.java))
        }
        bindings.searchContainer.setOnClickListener {
            goTo(SearchActivity.createIntent(this@HomeActivity))
        }
        toolbarSearchContainer.setOnClickListener {
            if (toolbarSearchContainer.visibility == View.VISIBLE) {
                goTo(SearchActivity.createIntent(this@HomeActivity))
            }
        }
        bindings.homeScanToolbar.setOnClickListener { scanIcon ->
            scanIcon?.visibility.let {
                if (it == View.VISIBLE) {
                    goToScanActivity()
                }
            }

        }

        handleScanProduct()
        homeCustomisationViewModel = getViewModel { homeCustomisationViewModelFactory.supply() }
        viewModel.homeGalleries.listener = this

        viewModel.loyaltyHomeViewModel.onLoyaltyClicked.observe(this, androidx.lifecycle.Observer {
            goTo(LoyaltyActivity.createIntent(this@HomeActivity))
        })

        lifeTimeDisposables += viewModel.observeSearchType()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .distinctUntilChanged()
                .subscribe({
                               bindings.stuffContainer.searchType = it
                               if (FeatureFlippingConfig.isScanExtendedEnabled()) {
                                   viewModel.searchAvailable.set(it.isTextAvailable || it.isScanAvailable)
                                   viewModel.scanOnly.set(!it.isTextAvailable && it.isScanAvailable)
                                   viewModel.searchTextMode.set(it.isTextAvailable && it.isScanAvailable)

                               } else {
                                   viewModel.scanOnly.set(false)
                                   viewModel.searchTextMode.set(it.isTextAvailable)
                                   viewModel.searchAvailable.set(it.isTextAvailable)

                               }
                           },
                           { error -> Timber.w(error) })
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handleScanProduct()
        intent?.let {
            if (it.getBooleanExtra(SHOW_POP_UP_LOGOUT_EXTRA, false)) {
                showLogoutPopup()
                intent.removeExtra(SHOW_POP_UP_LOGOUT_EXTRA)
            } else if (it.action == SHOW_CHECK_ORDER_STATUS_POPUP) {
                showCheckOrderPopup()
            }
        }
    }

    private fun manageInAppBatch() {
        tagManager.setBatchDoNotDisturbMode(false)
        val message = Batch.Messaging.popPendingMessage()
        message?.let {
            Batch.Messaging.show(this, it)
        }
    }

    private fun showCheckOrderPopup() {
        showAlertDialog {
            setTitle(R.string.home_check_order_popup_title)
            setMessage(R.string.home_check_order_popup_message)
            setPositiveButton(R.string.ok) { dialogInterface, _ ->
                dialogInterface.dismiss()
            }
        }
    }

    private fun showLogoutPopup() {
        showAlertDialog {
            setTitle(R.string.home_logout_popup_title)
            setMessage(R.string.home_logout_popup_message)
            setPositiveButton(R.string.home_logout_popup_positve_action) { dialogInterface, _ ->
                dialogInterface.dismiss()
                checkLocalCartAndSignIn()
            }
            setNegativeButton(R.string.home_logout_popup_negative_action) { dialogInterface, _ ->
                dialogInterface.dismiss()
            }
        }
    }

    private fun handleScanProduct() {
        bindings.icnSearchWithScan.setOnClickListener {
            goToScanActivity()
        }
        bindings.scanOnlyContainer.setOnClickListener {
            goToScanActivity(false)
        }

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            REQUEST_CODE_LOCATOR -> if (resultCode == Activity.RESULT_OK) {
                tagManager.sendUserChoseAStore()
                viewModel.onStoreChanged()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        manageInAppBatch()
        loadHeaderRemoteImage()
        tagManager.trackScreenCriteo(StoHomePage)
        storeDisposable += viewModel.observeStore()
                .distinctUntilChanged()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               bindStore(it)
                           }, {
                               if (it is StoreStatusException) {
                                   handleStoreStatus(it.storeStatus)
                               }
                               Timber.e(it)
                           })

        disposables += viewModel.requestAccountSync()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               val welcomeMsg = viewModel.getWelcomeMsg(
                                       viewModel.userFirstName,
                                       this.applicationContext,
                                       Calendar.getInstance()
                               )
                               bindings.txtUserName.wording = welcomeMsg
                           },
                           { Timber.e(it, "Account sync failed") })




        disposables += viewModel.loyaltyLastOrderZip.subscribe({
                                                                   it.second?.infos?.stickersBalances?.let { stickersBalances ->
                                                                       tagManager.sendStickersBalances(stickersBalances)
                                                                   }
                                                                   val uiLastOrder = it.first
                                                                   if (uiLastOrder.isPresent) {
                                                                       disposables += viewModel.remoteParamsUseCase.getRemoteRedoOrderDaysNumber()
                                                                               .subscribeOn(ItmSchedulers.io())
                                                                               .observeOn(ItmSchedulers.mainThread())
                                                                               .subscribe({ daysNumber ->
                                                                                              showLastOrderCompose(uiLastOrder.get(), daysNumber)
                                                                                          }, {
                                                                                              showLastOrderCompose(uiLastOrder.get(), 7)
                                                                                          })

                                                                   } else {
                                                                       bindings.homeLastOrderCompose.go()
                                                                   }
                                                               }, {
                                                                   Timber.e(it.toString())
                                                                   CrashlyticsExceptionReporter.reportNotFatalException(
                                                                           it,
                                                                           "${HomeActivity::class.java.simpleName}OnResume"
                                                                   )
                                                               })


        val welcomeMsg = viewModel.getWelcomeMsg(
                viewModel.userFirstName,
                this.applicationContext,
                Calendar.getInstance()
        )
        bindings.txtUserName.wording = welcomeMsg
    }


    private fun showLastOrderCompose(uiLastOrder: UiLastOrder, numberOfDays: Long) {
        bindings.homeLastOrderCompose.setContent {
            if (FeatureFlippingConfig.isRepasserCommandeEnabled() && viewModel.doShowRedoOrderSection(uiLastOrder.order, numberOfDays)) {
                RedoOrderCompose(isNewFeatureSectionVisible = viewModel.isRedoOrderNewFeatureVisible()) {
                    goTo(AccountOrdersListWithMarketPlaceActivity.createIntent(this))
                }
            } else {
                LastOrderSection(orderInfo = uiLastOrder, onOrderClick = { orderPlaced ->
                    goTo(OrderDetailActivity.createIntent(this, orderPlaced))
                })
            }
        }
        bindings.homeLastOrderCompose.show()
    }

    override fun syncWithRemoteConfig(error: Throwable?) {
        super.syncWithRemoteConfig(error)
        if (error == null) {
            viewModel.onRemoteConfigSynced()
            lifeTimeDisposables += viewModel.observeIncidentPelClosed()
                    .subscribe({
                                   showBusinessExceptionDialog(getString(R.string.incidents_pel_title_closed), getString(R.string.incidents_pel_end), cta = getString(R.string.close_dialog))
                               }, {

                               })
            lifeTimeDisposables += viewModel.observeRemoteActions()
                    .observeOn(ItmSchedulers.mainThread())
                    .subscribe({
                                   val remoteAction = it.first
                                   val storeName = it.second
                                   val isUserLogin = it.third
                                   showAlertDialog {
                                       setTitle(
                                               getString(
                                                       R.string.title_change_pdv_force, storeName.uppercase(
                                                       Locale.getDefault()
                                               )
                                               )
                                       )
                                       setMessage(getString(R.string.message_change_pdv_force))
                                       setCancelable(false)
                                       setPositiveButton(getString(R.string.cta_change_pdv_force)) { dialogInterface, _ ->
                                           if (isUserLogin) {
                                               if (remoteAction.restData && remoteAction.logout) {
                                                   logoutSessionEnded(true)
                                                   finish()
                                               } else {
                                                   logoutSessionEnded(false)
                                               }
                                           }
                                       }
                                   }

                               }, {

                               })
        }
    }

    private fun loadHeaderRemoteImage() {
        disposables += viewModel.loadHomeHeaderImage()
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               Glide.with(this@HomeActivity)
                                       .load(it)
                                       .centerCrop()
                                       .error(R.drawable.ic_home_background_image)
                                       .into(placeholderParallax)

                           }, {
                               Timber.e(it)
                               placeholderParallax.setImageResource(R.drawable.ic_home_background_image)
                           })
    }



    private fun trackRemoteRowClick(eventName: String) {
        tagManager.tagEvent(
                this,
                appellant = eventName,
                eventLabel = getString(R.string.interaction_score_innit_perso_score_home)
        )
    }


    private fun bindStore(storeStatus: StoreStatus) {
        handleStoreStatus(storeStatus)
        bindStoreMessage(storeStatus.getStoreMessageHome())
        when (storeStatus) {
            is StorePresent -> {
                pdvId = storeStatus.store.id
                homeStoreLayout.bindStore(storeStatus.store,
                                          onChangeStoreClickListener = {
                                              goTo(
                                                      StoreLocatorActivity.createIntent(
                                                              this
                                                      ), REQUEST_CODE_LOCATOR
                                              )
                                          },
                                          onStoreDetailsClickListener = {
                                              tagManager.tagEvent(
                                                      context = this,
                                                      eventLabel = "${tagContext.screensVariables[TagContext.STORE_ID_ITM_KEY]}::${
                                                          tagContext.screensVariables.get(
                                                                  TagContext.STORE_CITY_KEY
                                                          )
                                                      }",
                                                      appellant = getString(R.string.interaction_home_show_shop_details)
                                              )
                                              goTo(
                                                      StoreDetailActivity.createIntent(
                                                              this,
                                                              storeStatus.store,
                                                              DRIVE
                                                      )
                                              )
                                          },
                                          onTimeSlotsClickListener = {
                                              goTo(TimeSlotsActivity.createIntent(this))
                                          })

                val isStoreEcom = storeStatus.store.eCommerceIsAvailable()
                if (isStoreEcom) {
                    contentSquareScreenName = Home_SCREEN_NAME_TAG_ECOM
                    manageNextTimeSlot()
                } else {
                    contentSquareScreenName = Home_SCREEN_NAME_TAG_NOT_ECOM
                    homeStoreLayout.hideNextTimeSlot()
                }
                BatchTagSender.saveAttribute(BATCH_ECOM_ATTRIBUTE_NAME, isStoreEcom)
                tagManager.tagScreenView(this, screenName, contentSquareScreenName)
                loadBanner(storeStatus)

            }
            else -> {
            }
        }
    }

    private fun bindStoreMessage(message: String?) {
        if (storeMessageContainer != null) root_scroll.removeView(storeMessageContainer)
        message?.let {
            storeMessageContainer = inflate(R.layout.home_store_container)
            (storeMessageContainer as ComposeView).setContent {
                StoreMessageCompose(it)
            }
            hasPdvMessage = true
            root_scroll.addView(storeMessageContainer, 1)
        } ?: kotlin.run {
            hasPdvMessage = false
        }

    }


    private fun loadBanner(storeStatus: StorePresent? = null) {

        luckyCartDisposable.clear()

        luckyCartDisposable += viewModel.loadLuckyCartBanner(storeStatus?.store?.id)
                .subscribe({
                               displayBanner(it)
                           }, {
                               removeBanner(it)
                           })
    }

    private fun displayBanner(banner: Banner) {
        removeBanner()
        addLuckyCartClick(banner)
        luckyCartBanner.addView(banner.getView(rootView, false))
        luckyCartBanner.show()
    }

    private fun removeBanner(error: Throwable? = null) {
        luckyCartBanner.removeAllViews()
        error?.let {
            luckyCartBanner.go()
        }

    }


    private fun manageNextTimeSlot() {
        disposables += viewModel.observeStoreNextTimeSlot()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(
                        { nextTimeSlot ->
                            if (nextTimeSlot.isNotEmpty()) {
                                tagContext.updateNextSlot(nextTimeSlot = nextTimeSlot.first())
                                homeStoreLayout.updateNextDriveTimeSlot(nextTimeSlot.firstOrNull { it.accessMode != SHIPPING })
                                homeStoreLayout.updateNextLadTimeSlot(nextTimeSlot.firstOrNull { it.accessMode == SHIPPING })
                            } else {
                                homeStoreLayout.displayTimeSlotErrorValues()
                                tagContext.updateNextSlot(null)
                            }
                        },
                        {
                            tagContext.updateNextSlot(null)
                            Timber.e(it)
                            homeStoreLayout.displayTimeSlotErrorValues()
                        }
                )
    }

    override fun onPause() {
        super.onPause()
        disposables.clear()
        storeDisposable.clear()
        luckyCartDisposable.clear()
    }

    override fun onDestroy() {
        lifeTimeDisposables.clear()
        disposables.clear()
        luckyCartDisposable.clear()
        viewModel.homeGalleries.listener = null
        super.onDestroy()
    }



    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        // if the viewId is not null, "click" event outside of this view will call onTouchOutside
        viewModel.gasPricesViewModel.touchOutsideViewId?.let { viewId ->

            // Prevent global actions, that could be triggered through the view.
            bindings.swipeRefreshHome.isEnabled = false

            val viewRect = Rect()
            findViewById<View>(viewId)?.getGlobalVisibleRect(viewRect)
            if (!viewRect.contains(ev.rawX.toInt(), ev.rawY.toInt())) {
                if (ev.action == MotionEvent.ACTION_UP) {
                    // User finalise a touch action, outside of the view -->
                    viewModel.gasPricesViewModel.onTouchOutside(ev)
                }
                return true
            }
        } ?: run {
            // Restore global actions.
            if (!bindings.swipeRefreshHome.isEnabled) {
                bindings.swipeRefreshHome.isEnabled = true
            }
        }
        return super.dispatchTouchEvent(ev)
    }

    /* *********************************************
     * ViewModel listener
     * *********************************************/
    override fun onShowMore(isMaximumReached: Boolean, isPressOnZone: Boolean) {
        goTo(
                DownloadableVouchersActivity.createIntent(
                        context = this,
                        showLoadedVouchers = isMaximumReached
                )
        )
    }


    override fun onGallerySelected(galleryTitle: String) {
        goTo(GalleriesActivity.createIntent(this@HomeActivity))
    }

    override fun onShopSelected(homeShop: HomeShop) {
        tagManager.sendGallerieClickECom(this, homeShop, HOME)
        goTo(
                ShopActivity.createIntent(
                        this@HomeActivity,
                        homeShop.shopId,
                        homeShop.images.headerImageUrl
                )
        )
    }




//================================================
// Private methods
//================================================





    private fun onRefreshAll() {
        viewModel.apply {
            retryProspectusesLoad()
            retryNextSlots()
            retryLoyalty()
            retryPendingOrders()
            retryShopAnimationsLoad()
            retryGalleries()
            loadBanner()
            storeDisposable += forceRefreshStore()
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .subscribe({
                                   bindStore(StorePresent(it))
                               }, {
                                   Timber.e(it)
                               })
        }
        loadHeaderRemoteImage()
        swipeRefresh.isRefreshing = false
    }
}


