package com.intermarche.moninter.ui.product.details

import android.app.Activity
import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.os.Handler
import android.transition.TransitionManager
import android.view.MenuItem
import android.view.View
import android.view.View.*
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.Toolbar
import androidx.core.widget.NestedScrollView
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSmoothScroller
import androidx.viewpager.widget.ViewPager
import com.criteo.storetailsdk.view.managing.StoPageType.StoProductPage
import com.criteo.storetailsdk.view.models.StoFormat
import com.getkeepsafe.taptargetview.TapTargetView
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayout.OnTabSelectedListener
import com.google.android.material.tabs.TabLayout.Tab
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager.ADD_TO_CART_FROM.SHOPPING_LIST
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.details.SCORE_INNIT_TYPE.STANDARD
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.BaseShoppingCartToolbarActivity
import com.intermarche.moninter.ui.account.management.smartconso.recap.SmartConsoPrefencesRecapActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment.ChooseBetweenShoppingListsDialogFragmentCallback
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.ProductRegularListener
import com.intermarche.moninter.ui.favourite.ListItemViewModel
import com.intermarche.moninter.ui.favourite.displayConfirmationSnackBar
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.product.ScoreInnitExplanationDialogFragment
import com.intermarche.moninter.ui.product.additives.ProductAdditivesExplanationActivity
import com.intermarche.moninter.ui.product.details.OpenedFrom.*
import com.intermarche.moninter.ui.product.details.ProductDetailsViewModel.Listener
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.applyDefaultTransitions
import com.intermarche.moninter.ui.widget.HighlightFeatureListener
import com.intermarche.moninter.ui.widget.HighlightFeatureView
import com.intermarche.moninter.utils.*
import kotlinx.android.synthetic.main.product_details_activity.*
import kotlinx.android.synthetic.main.product_details_header.*
import kotlinx.android.synthetic.main.product_qualifaction_details_container_layout.*
import kotlinx.android.synthetic.main.product_score_innit_section.*
import timber.log.Timber
import javax.inject.Inject


class ProductDetailsActivity : BaseShoppingCartToolbarActivity(layoutId = R.layout.product_details_activity), Listener, QuantityPickerDialog.OnDialogInteractionListener, ChooseBetweenShoppingListsDialogFragmentCallback, ProductRegularListener {


    companion object {


        private const val ITM_PRODUCT_DETAILS_SCREEN_NAME = "fiche_produit"
        private const val MKP_PRODUCT_DETAILS_SCREEN_NAME = "fiche_produit_mkp"
        private const val INNIT_PRODUCT_DETAILS_SCREEN_NAME = "fiche_produit_innit"
        private const val INNIT_PRODUCT_DETAILS_CUSTOM_SCORE_SCREEN_NAME = "fiche_produit_innit_personnalise"

        private const val AUTH_REQUEST_CODE = 1

        private const val EXTRA_PRODUCT = "EXTRA_PRODUCT"
        private const val EXTRA_PRODUCTDETAILS = "EXTRA_PRODUCTDETAILS"
        private const val OPENED_FROM = "OPENED_FROM"
        private const val EXTRA_UNIVERSE_NAME = "universe_name"
        private const val EXTRA_SHELF_NAME = "shelf_name"
        private const val EXTRA_FAMILY_NAME = "family_name"
        private const val DELAY_TIME_SCROLL: Long = 300

        fun createIntent(context: Context, product: Product, from: OpenedFrom?, universeName: String? = null, shelfName: String? = null, familyName: String? = null): Intent =
                context.intentFor<ProductDetailsActivity>()
                        .apply {
                            putExtra(EXTRA_PRODUCT, product)
                            putExtra(OPENED_FROM, from)
                            if (universeName != null) putExtra(EXTRA_UNIVERSE_NAME, universeName)
                            if (shelfName != null) putExtra(EXTRA_SHELF_NAME, shelfName)
                            if (familyName != null) putExtra(EXTRA_FAMILY_NAME, familyName)
                        }


        fun createIntent(context: Context, productDetails: ProductDetails): Intent =
                context.intentFor<ProductDetailsActivity>()
                        .putExtra(EXTRA_PRODUCTDETAILS, productDetails)
                        .putExtra(EXTRA_PRODUCT, productDetails.product)
                        .putExtra(OPENED_FROM, FROM_SCAN_DEEPLINK)


        fun makeTransitionAnimations(activity: Activity, view: ProductCellLayout, toolbar: Toolbar): ActivityOptions {
            return activity.run {

                val transitions = listOf(
                        view.descriptionTextView into getString(R.string.shared_elt_description),
                        view.imageView into getString(R.string.shared_elt_product_image),
                        view.priceTextView into getString(R.string.shared_elt_price),
                        view.originPriceTextView into getString(R.string.shared_elt_origin_price),
                        view.volumePriceTextView into getString(R.string.shared_elt_volume_price),
                        view.quantityTextView into getString(R.string.shared_elt_picker_button),
                        view.shoppingCartView into getString(R.string.shared_elt_cart_button),
                        view.volumeTextView into getString(R.string.shared_elt_volume),
                        view.pictogramView into getString(R.string.shared_elt_important_picto),
                        view.conditioningTextView into getString(R.string.shared_elt_conditioning),
                        toolbar into getString(R.string.shared_elt_toolbar)
                ).filter { it.first.visibility == VISIBLE }
                        .toTypedArray()

                ActivityOptions.makeSceneTransitionAnimation(this, *transitions)
            }
        }
    }

    @Inject lateinit var productDetailsViewModelFactory: ProductDetailsViewModelFactory
    override val bindings by bind<com.intermarche.moninter.databinding.ProductDetailsActivityBinding>(R.id.product_details_activity)
    private lateinit var viewModel: ProductDetailsViewModel
    private var dialog: AlertDialog? = null
    lateinit var product: Product
    private var productDetails: ProductDetails? = null
    private val pagerView by bindView<ViewPager>(R.id.product_image_pager)
    private val highLightFeatureProduct by bindView<HighlightFeatureView>(R.id.highLightFeatureProduct)
    private val nutritionFactTab by bindView<TabLayout>(R.id.nutrition_tabs)
    private val nutritionTable by bindView<LinearLayout>(R.id.nutrition_table)
    private val tabLayout by bindView<TabLayout>(R.id.nav_bar_sections_product)
    private val scrollView by bindView<NestedScrollView>(R.id.scroll_view)
    private var universeName: String? = null
    private var shelfName: String? = null
    private var familyName: String? = null
    private var sendTag = false
    private var isScrollToNutritionTableEnabled = false

    //Since the highlight display is tied to the scroll in the activity, we use a boolean as an intermediate value, to avoid hundreds of call to the sharedPrefs (hide detection & co)
    private var highLightFeatureProductCanBeDisplayed = false
    //Used while showing highlights to block the tabbar display
    private var blockTabBarDisplay = false

    override fun onCreate(savedInstanceState: Bundle?) {
        this.window.applyDefaultTransitions()
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        if (intent.hasExtra(EXTRA_PRODUCTDETAILS)) {
            productDetails = intent.getParcelableExtra(EXTRA_PRODUCTDETAILS)

        }
        if (intent.hasExtra(EXTRA_UNIVERSE_NAME)) {
            universeName = intent.getStringExtra(EXTRA_UNIVERSE_NAME)
        }
        if (intent.hasExtra(EXTRA_SHELF_NAME)) {
            shelfName = intent.getStringExtra(EXTRA_SHELF_NAME)
        }
        if (intent.hasExtra(EXTRA_FAMILY_NAME)) {
            familyName = intent.getStringExtra(EXTRA_FAMILY_NAME)
        }
        product = intent.getParcelableExtra(EXTRA_PRODUCT)
        contentSquareScreenName = product.getScoreInnit()?.let {
            if (product.getScoreInnitType() == STANDARD) INNIT_PRODUCT_DETAILS_SCREEN_NAME else INNIT_PRODUCT_DETAILS_CUSTOM_SCORE_SCREEN_NAME
        }
                ?: if (product.isMarketPlace) MKP_PRODUCT_DETAILS_SCREEN_NAME else ITM_PRODUCT_DETAILS_SCREEN_NAME
        tagContext.updatePageBrand(product.brand)
        val openedFrom: OpenedFrom? = intent.getSerializableExtra(OPENED_FROM) as OpenedFrom?

        viewModel = getViewModel { productDetailsViewModelFactory.supply(product, productDetails, tagManager, tagContext, this) }
        val transition = window.sharedElementEnterTransition
        if (openedFrom?.hasTransition != true) {
            viewModel.initViewModel()
        } else {
            transition.addListener(viewModel)
        }
        bindings.model = viewModel
        when (openedFrom) {
            FROM_SEARCH -> tagManager.sendProductDetailsFromSearch()
            FROM_PRODUCT_FAMILY -> {
                viewModel.storeId.subscribe({
                    tagManager.sendProductDetailsFromProductsListOfStore(it)
                }, {
                    Timber.e(it.toString())
                })
            }
            FROM_PROMOTION -> tagManager.sendProductDetailsFromProductsListInPromotion()
        }

        initHighlights()

        nutritionFactTab.addOnTabSelectedListener(object : OnTabSelectedListener {
            override fun onTabReselected(p0: Tab?) {

            }

            override fun onTabUnselected(p0: Tab?) {
            }

            override fun onTabSelected(tab: Tab?) {
                tab?.position?.let {
                    viewModel.showInnitNutritionInfo(it == 1)
                }

                if (isScrollToNutritionTableEnabled) {
                    Handler().postDelayed({
                        if (!isFinishing) scrollToView(nutritionTable, true)

                    }, DELAY_TIME_SCROLL)

                } else {
                    isScrollToNutritionTableEnabled = true
                }


            }

        })
        nutritionFactTab.getTabAt(1)?.apply {
            this.customView = layoutInflater.inflate(R.layout.innit_tab_layout, rootView, false)
            this.select()
        }
        viewModel.scoreInnitExplanationClickedObservable.observe(this, Observer {
            ScoreInnitExplanationDialogFragment.newInstance(customScore = it).apply {
                this.show(supportFragmentManager, "InnitExplanationDialogFragment")
            }
        })
        viewModel.goToSmartConsoPreferencesObservable.observe(this, Observer { eventLabel ->
            tagManager.tagEvent(this, appellant = getString(R.string.interaction_score_innit_perso_score), eventLabel = getString(eventLabel), eventPageName = ITM_PRODUCT_DETAILS_SCREEN_NAME)
            if (viewModel.isUserSignedIn()) {
                goTo(SmartConsoPrefencesRecapActivity.createIntent(this))
            } else {
                 requestAuthentication(SmartConsoPrefencesRecapActivity.createIntent(this))
            }
        })
        viewModel.scrollToAlternativesObservable.observe(this, Observer {
            Handler().postDelayed({
                if (!isFinishing) scrollToView(product_alternatives_container, true)

            }, DELAY_TIME_SCROLL)
        })
        viewModel.goToAdditivesExplanationObservable.observe(this, Observer {
            goTo(ProductAdditivesExplanationActivity.createIntent(this, it))
        })
        viewModel.scoreInnitNutritionExplanationClickedObservable.observe(this, Observer {
            ScoreInnitExplanationDialogFragment.newInstance(nutritionMode = true).apply {
                this.show(supportFragmentManager, "InnitNutritionExplanationDialogFragment")
            }
        })
        viewModel.additiveClickedObservable.observe(this, Observer {
            if (it) {
                TransitionManager.beginDelayedTransition(rootView)
            }
        })

        viewModel.detailsLoadedObservable.observe(this, Observer {
            sendTag = true
            if (it != null) {
                productDetails = it
            }
            tagManager.sendProductDetailECom(this, product, viewModel.currentQuantity.get().toString().toIntOrNull()
                    ?: 0, productNutrition = productDetails?.nutrition)
        })

        viewModel.innitTopClickedObservable.observe(this, Observer {
            scrollToView(score_container, true)
        })


        viewModel.goToPreferencesNutritionInnitListingObservable.observe(this, Observer {
            goTo(Intent(this, PreferencesNutritionInnitListingActivity::class.java))
        })

        viewModel.liveDataNavigationTabs.observe(this, Observer {
            createTabsFromSections(it)
        })


        pagerView.adapter = ProductDetailsFragmentPagerAdapter(viewModel.imageUrls, supportFragmentManager, FeatureFlippingConfig.isZoomProductImageEnabled(),gray=if(FeatureFlippingConfig.isScanExtendedEnabled())viewModel.productInfoUnavailableType!=null else false)
    }

    private fun scrollToView(view: View?, smoothScroll: Boolean) {
        view?.post {
            val rect = Rect(0, 0, view.width, view.height)
            if (!isFinishing) {
                view.requestRectangleOnScreen(rect, !smoothScroll)
            }
        }
    }

    override fun handleBack(intent: Intent) {
        supportFinishAfterTransition()
        super.handleBack(intent)
    }

    override fun onResume() {
        super.onResume()
        tagManager.trackScreenCriteo(StoProductPage, product = product, univers = universeName, shelf = universeName, family = familyName)
        viewModel.listener = this
        if (sendTag) {
            tagManager.sendProductDetailECom(this, product, viewModel.currentQuantity.get().toString().toIntOrNull()
                    ?: 0, productNutrition = productDetails?.nutrition)
        }

    }

    override fun onPause() {
        super.onPause()
        viewModel.listener = null
        dialog?.dismiss()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == AUTH_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            goTo(SmartConsoPrefencesRecapActivity.createIntent(this))
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finishAfterTransition()
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            handleBack(HomeActivity.createIntent(this))
        }
        return true
    }

    /* ****************************************
     * ViewModel listeners
     * ****************************************/
    override fun onAddToCart(offerId: String?) {
        addToShoppingCart(product, tagManager = tagManager, isInDetails = true, productNutrition = productDetails?.nutrition, action = { quantity ->
            viewModel.updateItemQuantity(productDetails?.product?:product, quantity, offerId = offerId)
        }, isLimitationExceeded = viewModel.isProductAdditionLimitExceededForProducts(listOf(product)))
        tagManager.sendAddToCartFromProductDetails(product)
    }

    override fun onGotoShoppingCart() {
        goTo(ShoppingCartActivity.createIntent(this))
    }

    override fun onSearchProduct() {
        goTo(SearchActivity.createIntent(this, query = if (::product.isInitialized) product.label else ""))
    }

    override fun onOpenQuantityPicker(product: Product, quantityIncrementCount: Int, offerId: String?) {
        QuantityPickerDialog.show(this, product, viewModel.shoppingCart.lotListProducts?.firstOrNull { product.idProduit == it.productId }?.quantity
                ?: quantityIncrementCount, offerId = offerId)
    }

    override fun onEcoTaxClick() {
        dialog = showAlertDialog {
            setTitle(this@ProductDetailsActivity.resources.getString(R.string.product_details_eco_participaiton_title))
            setMessage(this@ProductDetailsActivity.resources.getString(R.string.product_details_eco_participaiton_message))
            setPositiveButton(R.string.close_dialog) { dialog, _ -> dialog.dismiss() }
        }
    }

    override fun onShowStatePopup() {

        val alertDialogBuilder = AlertDialog.Builder(this)
        val inflater = this.layoutInflater
        val dialogView = inflater.inflate(R.layout.state_marketplace_dialog, null, false)
        alertDialogBuilder.setView(dialogView)
        alertDialogBuilder.setNegativeButton(getString(R.string.close_dialog)) { dialog, which ->
            dialog.dismiss()
        }
        alertDialogBuilder.setCancelable(true)
        alertDialogBuilder.show()
    }

    override fun onSimilarOfferUpdated(currentOfferId: String?) {
        scrollView?.smoothScrollTo(0, 0)
        currentOfferId?.let {
            tagManager.tagEvent(context = this, appellant = getString(R.string.interaction_seller_other_offre_product), eventLabel = it)
        }
    }

    override fun onDetailSellerClick(url: String?) {
        try {
            if (url != null) {
                openCustomTab(url)
            }
        } catch (e: Exception) {
            Timber.e(e.toString())
            CrashlyticsExceptionReporter.reportNotFatalException(e, "ProductDetailsActivity onDetailSellerClick")
        }

    }

    /* ****************************************
     * Quantity picker callbacks
     * ****************************************/
    override fun onQuantityItemPicked(product: Product, newQuantity: Int, oldQuantity: Int, offerId: String?) {
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity, offerId = viewModel.currentOfferId)
        tagManager.sendAddToCartECom(product, this, newQuantity, oldQuantity, isInDetails = true, productNutrition = productDetails?.nutrition)
        tagManager.sendAdjustAddToCartEvent(oldQuantity, newQuantity, product.isMarketPlace)
    }

    override fun onAddToShoppingListClick(product: Product) {
        tagManager.sendAddToCartECom(product, this, 1, 0, form = SHOPPING_LIST, isInDetails = true, productNutrition = productDetails?.nutrition)
        tagManager.sendAddToSHoppingListInteractionEvent(this, product.idProduit)
        ChooseBetweenShoppingListsDialogFragment.newInstance(product = product, fragmentManager = supportFragmentManager)
    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this@ProductDetailsActivity, shoppingListItem)
    }

    override fun onLotProductCompositionClick(product: Product) {
        goTo(createIntent(this, product = product, from = null))
    }

    override fun onExpendLabels(expanded: Boolean) {
        if (expanded) {
            Handler().postDelayed({
                scrollToView(product_qualification_details, false)
            }, DELAY_TIME_SCROLL)
        }
    }

    override fun onLabelClicked(position: Int, oldPosition: Int) {
        val layoutManager = pictos.layoutManager
        val smoothScroller = object : LinearSmoothScroller(this) {
            override fun getHorizontalSnapPreference(): Int {
                return if (position > oldPosition) SNAP_TO_START else SNAP_TO_END
            }
        }
        (layoutManager as? LinearLayoutManager)?.let {
            smoothScroller.targetPosition = position
            it.startSmoothScroll(smoothScroller)
        }
        Handler().postDelayed({
            scrollToView(description_label_innit, true)
        }, DELAY_TIME_SCROLL)

    }

    override fun onAddToFavouriteListClick(product: Product) {
        tagManager.sendAddToSHoppingListInteractionEvent(this, product.idProduit)
        ChooseBetweenShoppingListsDialogFragment.newInstance(product = product, fragmentManager = supportFragmentManager)
    }

    override fun onShoppingCartClick(model: CellProductModel, stoFormat: StoFormat?) {
        addToShoppingCart(model.product, tagManager = tagManager, action = { quantity ->
            viewModel.updateItemQuantity(model.product, quantity)
            tagManager.sendProductAddBasketCriteo(model.product, stoFormat)
        }, isLimitationExceeded = viewModel.isProductAdditionLimitExceededForProducts(listOf(model.product)))?.show()
    }

    override fun onShoppingCartQuantityClick(model: CellProductModel) {
        QuantityPickerDialog.show(this, model.product, viewModel.shoppingCart[model.product.getIdProduct()]?.quantityIncrementCount, offerId = null)
    }

    override fun onShowDetails(product: Product, productCellLayout: ProductCellLayout, stoFormat: StoFormat?) {
        goTo(createIntent(this, product, null))
    }

    //region Highlights methods and utils
    private fun initHighlights() {
        viewModel.liveDataCanDisplayHighlights.observe(this, Observer {
            // Temporary block tabbar highlight to avoid displaying it while scrolling
            highLightFeatureProductCanBeDisplayed = false
            blockTabBarDisplay = true
            Handler().postDelayed({ highlightSequence() }, DELAY_TIME_SCROLL)
        })
        if (FeatureFlippingConfig.isHighlightFeatureScorePersoEnabled()) {
            highLightFeatureProductCanBeDisplayed = highlightUtils.canShowHighlight(HIGHLIGHT_FEATURE_DETAIL)
            if (highLightFeatureProductCanBeDisplayed) {
                highLightFeatureProduct.updateListener(object : HighlightFeatureListener {
                    override fun onHighlightClicked() {
                        highlightUtils.asSeenHighlight(HIGHLIGHT_FEATURE_DETAIL)
                    }
                })
            }
        }
    }

    /**
     * Trigger each highlight in the correct order
     * Each highlight dismiss can call this function to trigger the next one
     */
    private fun highlightSequence() {
        if (score_container_top.visibility == VISIBLE && highlightUtils.canShowHighlight(HIGHLIGHT_PRODUCT_DETAILS)) {
            highLightInnitScore()
        } else if (text_additives_know_more.visibility == VISIBLE && highlightUtils.canShowHighlight(HIGHLIGHT_PRODUCT_ADDITIVES)) {
            highLightAdditives()
        } else resetScreenStateAfterHighlightsDisplay()
    }

    private fun highLightInnitScore() {
        scrollToViewDelayedAndTrigger(details_product_header) {
            viewModel.scoreInnitViewModel.get()?.value?.isAvoidableScore()?.let {
                val viewHighlighted = if (it) image_avoid_score else divider_score_container
                highlightUtils.showHighlight(this, HIGHLIGHT_PRODUCT_DETAILS, viewHighlighted, R.string.score_highlight_product_title, R.string.score_highlight_product_desc, listener = object : TapTargetView.Listener() {
                    override fun onTargetDismissed(view: TapTargetView?, userInitiated: Boolean) {
                        super.onTargetDismissed(view, userInitiated)
                        highlightSequence()
                    }
                })
            }
        }
    }

    private fun highLightAdditives() {
        scrollToViewDelayedAndTrigger(text_additives_know_more) {
            highlightUtils.showHighlight(this, HIGHLIGHT_PRODUCT_ADDITIVES, text_additives_know_more, R.string.score_highlight_product_additives_title, R.string.score_highlight_product_additives_desc, listener = object : TapTargetView.Listener() {
                override fun onTargetDismissed(view: TapTargetView?, userInitiated: Boolean) {
                    super.onTargetDismissed(view, userInitiated)
                    resetScreenStateAfterHighlightsDisplay()
                }
            })
        }
    }

    private fun resetScreenStateAfterHighlightsDisplay() {
        scrollView.smoothScrollTo(0, 0)
        highLightFeatureProductCanBeDisplayed = highlightUtils.canShowHighlight(HIGHLIGHT_FEATURE_DETAIL)
        blockTabBarDisplay = false
    }

    private fun scrollToViewDelayedAndTrigger(view: View, funct: () -> Unit = {  }) {
        Handler().postDelayed({
            scrollView.smoothScrollBy(0, scrollView.getTopCoordinateOfChild(view) - scrollView.scrollY - tabLayout.height - (scrollView.height / 2))
            Handler().postDelayed({ funct.invoke() }, DELAY_TIME_SCROLL)
        }, DELAY_TIME_SCROLL)
    }
    //endregion

    //region Tabs
    private fun createTabsFromSections(list: List<NavigationTabs>) {
        // We construct the title and the anchor view for each enum needed
        list.forEach {
            it.fetchValues(this)
        }

        if (list.isNotEmpty()) {
            list.forEachIndexed { index, sectionInfos ->
                tabLayout.addTab(tabLayout.newTab())
                tabLayout.getTabAt(index)?.text = sectionInfos.titleTab
            }

            tabLayout.addOnTabSelectedListener(listenerTabsNavigation)
            scrollView.setOnScrollChangeListener { _: NestedScrollView?, _: Int, scrollY: Int, _: Int, _: Int ->
                updateScrollTabValue(scrollY)
            }
        }
    }

    private val listenerTabsNavigation = object : OnTabSelectedListener {
        override fun onTabSelected(tab: Tab?) {
            scrollToTab(tab)
        }

        override fun onTabUnselected(tab: Tab?) {
        }

        override fun onTabReselected(tab: Tab?) {
            scrollToTab(tab)
        }

    }

    private fun scrollToTab(unsafeTab: Tab?) {
        unsafeTab?.let { tab ->
            val selectedTab = viewModel.getTabFromIndex(tab.position)
            selectedTab?.let {
                scrollView.smoothScrollBy(0, scrollView.getTopCoordinateOfChild(it.viewAnchor) - scrollView.scrollY - tabLayout.height)
            }
        }
    }

    private fun updateScrollTabValue(scrollY: Int) {
        if (scrollY  > 0 && viewModel.liveDataNavigationTabs.value?.isNotEmpty() == true && !blockTabBarDisplay) {
            tabLayout.show(true)
            if (highLightFeatureProductCanBeDisplayed) {
                if (viewModel.liveDataNavigationTabs.value?.contains(NavigationTabs.ALTERNATE) == true) {
                    highlightUtils.displayFeatureHighlightIfAvailable(highLightFeatureProduct, HIGHLIGHT_FEATURE_DETAIL)
                }
            }
        } else {
            tabLayout.go(true)
            if (highLightFeatureProductCanBeDisplayed) {
                highLightFeatureProduct.go()
            }
        }
        var indexTab = -1
        viewModel.liveDataNavigationTabs.value?.forEachIndexed { index, navigationTabs ->
            if (scrollY > (scrollView.getTopCoordinateOfChild(navigationTabs.viewAnchor) - (scrollView.height / 4))) {
                indexTab = index
                if (highLightFeatureProductCanBeDisplayed) {
                    if (navigationTabs == NavigationTabs.ALTERNATE) {
                        highlightUtils.asSeenHighlight(HIGHLIGHT_FEATURE_DETAIL)
                        highLightFeatureProduct.go()
                    }
                }
            }
        }
        if (indexTab != -1 && tabLayout.selectedTabPosition != indexTab) {
            tabLayout.removeOnTabSelectedListener(listenerTabsNavigation)
            tabLayout.getTabAt(indexTab)?.select()
            tabLayout.addOnTabSelectedListener(listenerTabsNavigation)
        }
    }

    /** Enum used to construct the TabItems
     * Since not ALL the sections must be added to the TabLayout, and some of their names are smaller,
     * we manually add a short name and the reference ID of the view it is linked to
     * @see ProductDetailsViewModel.getDisplayConditionForTab() for the display boolean condition
     * Add an Enum entry here if you want another tab
     */
    enum class NavigationTabs(private val titleId: Int, private val viewId: Int,
                              var titleTab: String = "", var viewAnchor: View? = null,
                              var shouldBeDisplayed: Boolean = false) {
        INFOS(R.string.product_details_section_infos, R.id.section_infos),
        NUTRITION(R.string.product_details_section_nutrition, R.id.section_nutritions),
        ALTERNATE(R.string.product_details_section_alternate, R.id.section_alternatives),
        LABELS(R.string.product_details_section_labels, R.id.section_qualifs);

        fun fetchValues(activity: Activity) {
            titleTab = activity.getString(titleId)
            viewAnchor = activity.findViewById(viewId)
        }
    }
    //endregion

}

enum class OpenedFrom(val hasTransition: Boolean) {
    FROM_SEARCH(true),
    FROM_PRODUCT_FAMILY(true),
    FROM_SHOP(true),
    FROM_PROMOTION(true),
    FROM_FAVOURITE(true),
    FROM_SCAN_DEEPLINK(false),
    FROM_CART(false),
    FROM_FLAGSHIP(false)
}
