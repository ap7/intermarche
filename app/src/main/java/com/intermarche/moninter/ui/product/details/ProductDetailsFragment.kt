package com.intermarche.moninter.ui.product.details

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Rect
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.transition.TransitionManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.NestedScrollView
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSmoothScroller
import androidx.viewpager.widget.ViewPager
import com.getkeepsafe.taptargetview.TapTargetView
import com.getkeepsafe.taptargetview.TapTargetView.Listener
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayout.OnTabSelectedListener
import com.google.android.material.tabs.TabLayout.Tab
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager.ADD_TO_CART_FROM.SHOPPING_LIST
import com.intermarche.moninter.databinding.ProductDetailsFragmentBinding
import com.intermarche.moninter.domain.onboarding.Highlights
import com.intermarche.moninter.domain.onboarding.Highlights.USABILLA_EVENT_UNAVAILABLE_SCROLL
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.USABILLA_EVENT_SCROLL_UNAVAILABLE
import com.intermarche.moninter.system.USABILLA_FORM_CLICK_UNAVAILABLE
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.account.management.smartconso.recap.SmartConsoPrefencesRecapActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.product.ScoreInnitExplanationDialogFragment
import com.intermarche.moninter.ui.product.additives.ProductAdditivesExplanationActivity
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity.NavigationTabs
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity.NavigationTabs.ALTERNATE
import com.intermarche.moninter.ui.search.scanResult.ScanProductDetailsFragment
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.databinding.isPartiallyVisible
import com.intermarche.moninter.ui.widget.HighlightFeatureListener
import com.intermarche.moninter.ui.widget.HighlightFeatureView
import com.intermarche.moninter.utils.getTopCoordinateOfChild
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.*
import kotlinx.android.synthetic.main.product_details_fragment.*
import kotlinx.android.synthetic.main.product_details_unavailable.*

import timber.log.Timber

open class ProductDetailsFragment : BaseFragment() {
    companion object {
        private const val DELAY_TIME_SCROLL: Long = 300

    }

    open val viewModel: ProductDetailsViewModel by activityViewModels<ProductDetailsViewModel>()

    private val highLightFeatureProduct by lazy<HighlightFeatureView> {
        binding.root.findViewById(R.id.highLightFeatureProduct)
    }
    private var isScrollToNutritionTableEnabled = false
    private var hasSeenUnavailable = false

    //Since the highlight display is tied to the scroll in the activity, we use a boolean as an intermediate value, to avoid hundreds of call to the sharedPrefs (hide detection & co)
    private var highLightFeatureProductCanBeDisplayed = false
    private var canInspectScrollForUsabilla = false

    //Used while showing highlights to block the tabbar display
    private var blockTabBarDisplay = false
    private var lastTabList: List<NavigationTabs> = emptyList()

    private var screenshotUsabilla: Bitmap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        canInspectScrollForUsabilla = highlightUtils.canShowHighlight(USABILLA_EVENT_UNAVAILABLE_SCROLL)
        super.onCreate(savedInstanceState)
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
                binding.scrollView.smoothScrollBy(0, binding.scrollView.getTopCoordinateOfChild(it.viewAnchor) - binding.scrollView.scrollY - binding.navBarSectionsProduct.height)
            }
        }
    }

    private fun updateScrollTabValue(scrollY: Int) {
        if (scrollY > 0 && viewModel.liveDataNavigationTabs.value?.isNotEmpty() == true && !blockTabBarDisplay) {
            binding.navBarSectionsProduct.show(true)
            if (highLightFeatureProductCanBeDisplayed) {
                if (viewModel.liveDataNavigationTabs.value?.contains(ALTERNATE) == true) {
                    highlightUtils.displayFeatureHighlightIfAvailable(highLightFeatureProduct, Highlights.HIGHLIGHT_FEATURE_DETAIL)
                }
            }
        } else {
            binding.navBarSectionsProduct.go(true)
            if (highLightFeatureProductCanBeDisplayed) {
                highLightFeatureProduct.go()
            }

        }
        var indexTab = -1
        viewModel.liveDataNavigationTabs.value?.forEachIndexed { index, navigationTabs ->
            if (scrollY > (binding.scrollView.getTopCoordinateOfChild(navigationTabs.viewAnchor) - (binding.scrollView.height / 4))) {
                indexTab = index
                if (highLightFeatureProductCanBeDisplayed) {
                    if (navigationTabs == ALTERNATE) {
                        highlightUtils.asSeenHighlight(Highlights.HIGHLIGHT_FEATURE_DETAIL)
                        highLightFeatureProduct.go()
                    }
                }
            }
        }
        if (indexTab != -1 && binding.navBarSectionsProduct.selectedTabPosition != indexTab) {
            binding.navBarSectionsProduct.removeOnTabSelectedListener(listenerTabsNavigation)
            binding.navBarSectionsProduct.getTabAt(indexTab)?.select()
            binding.navBarSectionsProduct.addOnTabSelectedListener(listenerTabsNavigation)
        }
    }


    private fun scrollToView(view: View?, smoothScroll: Boolean) {
        activity?.let {
            view?.post {
                val rect = Rect(0, 0, view.width, view.height)
                if (!it.isFinishing) {
                    view.requestRectangleOnScreen(rect, !smoothScroll)
                }
            }
        }

    }

    lateinit var binding: ProductDetailsFragmentBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate<ProductDetailsFragmentBinding>(inflater, R.layout.product_details_fragment, container, false)
        binding.model = viewModel
        if (this is ScanProductDetailsFragment) {
            viewModel.initViewModel()
        }
        viewModel.onSimilarOfferUpdated.observe(viewLifecycleOwner, Observer {
            binding.scrollView.smoothScrollTo(0, 0)
            activity?.let { context ->
                it?.let {
                    tagManager.tagEvent(context = context, appellant = getString(R.string.interaction_seller_other_offre_product), eventLabel = it)
                }
            }
        })
        viewModel.onLabelClicked.observe(viewLifecycleOwner, Observer {
            onLabelClicked(it.first, it.second)
        })
        viewModel.innitTopClickedObservable.observe(viewLifecycleOwner, Observer {
            scrollToView(binding.root.findViewById(R.id.score_container), true)
        })
        viewModel.onExpendLabels.observe(viewLifecycleOwner, Observer { expanded ->
            if (expanded) {
                Handler().postDelayed({
                    scrollToView(binding.root.findViewById(R.id.product_qualification_details), false)
                }, DELAY_TIME_SCROLL)
            }
        })

        binding.nutritionTabs.addOnTabSelectedListener(object : OnTabSelectedListener {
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
                        activity?.let {
                            if (!it.isFinishing) scrollToView(binding.nutritionTable, true)
                        }


                    }, DELAY_TIME_SCROLL)

                } else {
                    isScrollToNutritionTableEnabled = true
                }


            }

        })
        viewModel.scrollToAlternativesObservable.observe(viewLifecycleOwner, Observer {
            Handler().postDelayed({
                scrollToView(binding.productAlternativesContainer, true)

            }, DELAY_TIME_SCROLL)
        })
        binding.nutritionTabs.getTabAt(1)?.apply {
            this.customView = layoutInflater.inflate(R.layout.innit_tab_layout, container, false)
            this.select()
        }

        binding.root.findViewById<ViewPager>(R.id.product_image_pager).adapter = ProductDetailsFragmentPagerAdapter(viewModel.imageUrls, childFragmentManager, FeatureFlippingConfig.isZoomProductImageEnabled(), gray = if (FeatureFlippingConfig.isScanExtendedEnabled()) viewModel.productInfoUnavailableType != null else false)


        viewModel.liveDataNavigationTabs.observe(viewLifecycleOwner, Observer {
            createTabsFromSections(it)
        })
        viewModel.goToPreferencesNutritionInnitListingObservable.observe(viewLifecycleOwner, Observer {
            activity?.let {
                goTo(Intent(it, PreferencesNutritionInnitListingActivity::class.java))
            }
        })

        viewModel.onAddToCart.observe(viewLifecycleOwner, Observer { addToCartParams ->
            addToShoppingCart(addToCartParams.product, tagManager = tagManager, isInDetails = true, productNutrition = addToCartParams.productNutrition, action = { quantity ->
                viewModel.updateItemQuantity(addToCartParams.product, quantity, offerId = addToCartParams.offerId)
            }, isLimitationExceeded = viewModel.isProductAdditionLimitExceededForProducts(listOf(addToCartParams.product)))
            tagManager.sendAddToCartFromProductDetails(addToCartParams.product)
        })
        viewModel.onSearchProduct.observe(viewLifecycleOwner, Observer {
            activity?.let {
                goTo(ShoppingCartActivity.createIntent(it))
            }
        })
        viewModel.onGotoShoppingCart.observe(viewLifecycleOwner, Observer {
            activity?.let {
                goTo(ShoppingCartActivity.createIntent(it))
            }
        })
        viewModel.onOpenQuantityPicker.observe(viewLifecycleOwner, Observer { quantityUpdateParams ->
            activity?.let { context ->
                quantityUpdateParams?.let { paramas ->
                    QuantityPickerDialog.show(context, paramas.product, viewModel.shoppingCart.lotListProducts?.firstOrNull { paramas.product.idProduit == it.productId }?.quantity
                            ?: paramas.quantityIncrementCount, offerId = paramas.offerId)
                }
            }
        })

        viewModel.onDetailSellerClick.observe(viewLifecycleOwner, Observer { url ->
            activity?.let {
                try {
                    if (url != null) {
                        it.openCustomTab(url)
                    }
                } catch (e: Exception) {
                    Timber.e(e.toString())
                    CrashlyticsExceptionReporter.reportNotFatalException(e, "ProductDetailsActivity onDetailSellerClick")
                }
            }
        })

        viewModel.onEcoTaxClick.observe(viewLifecycleOwner, Observer {
            activity?.let {
                it.showAlertDialog {
                    setTitle(it.resources.getString(R.string.product_details_eco_participaiton_title))
                    setMessage(it.resources.getString(R.string.product_details_eco_participaiton_message))
                    setPositiveButton(R.string.close_dialog) { dialog, _ -> dialog.dismiss() }
                }
            }
        })

        viewModel.onProductUnavailableClicked.observe(viewLifecycleOwner, Observer { technicalName ->
            if (FeatureFlippingConfig.isScanExtendedUnavailableCtaEnabled() && viewModel.productUnavailable) {
                (activity as? BaseActivity)?.let {
                    openFormInFragment(USABILLA_FORM_CLICK_UNAVAILABLE, R.id.container_usabilla_fp, screenshotUsabilla)
                    tagManager.tagEvent(it, appellant = getString(technicalName), eventLabel = viewModel.getProductCategory(), eventPageName = ProductDetailsActivity.ITM_PRODUCT_DETAILS_SCREEN_NAME)
                    highlightUtils.asSeenHighlight(USABILLA_EVENT_UNAVAILABLE_SCROLL)
                    canInspectScrollForUsabilla = false
                }
            }
        })

        viewModel.onShowStatePopup.observe(viewLifecycleOwner, Observer {
            activity?.let {
                val alertDialogBuilder = AlertDialog.Builder(it)
                val dialogView = this.layoutInflater.inflate(R.layout.state_marketplace_dialog, null, false)
                alertDialogBuilder.setView(dialogView)
                alertDialogBuilder.setNegativeButton(getString(R.string.close_dialog)) { dialog, which ->
                    dialog.dismiss()
                }
                alertDialogBuilder.setCancelable(true)
                alertDialogBuilder.show()
            }

        })

        viewModel.onLotProductCompositionClick.observe(viewLifecycleOwner, Observer { productLocal ->
            activity?.let { context ->
                productLocal?.let {
                    goTo(ProductDetailsActivity.createIntent(context, product = productLocal, from = null))
                }
            }
        })

        viewModel.onAddToShoppingListClick.observe(viewLifecycleOwner, Observer { params ->
            activity?.let { context ->
                params?.let {
                    tagManager.sendAddToCartECom(it.product, context, 1, 0, form = SHOPPING_LIST, isInDetails = true, productNutrition = it.productNutrition)
                    tagManager.sendAddToSHoppingListInteractionEvent(context, it.product.idProduit)
                    ChooseBetweenShoppingListsDialogFragment.newInstance(product = it.product, fragmentManager = context.supportFragmentManager)
                }
            }
        })
        viewModel.onShowDetails.observe(viewLifecycleOwner, Observer { productLocal ->
            activity?.let { context ->
                productLocal?.let {
                    goTo(ProductDetailsActivity.createIntent(context, productLocal, null))
                }
            }
        })

        viewModel.scoreInnitExplanationClickedObservable.observe(viewLifecycleOwner, Observer {
            activity?.let {context->
                tagManager.tagEvent(context, appellant = getString(R.string.interaction_affichage_popin), eventLabel = getString(R.string.event_label_innit))
                ScoreInnitExplanationDialogFragment.newInstance(customScore = it).apply {
                    this.show(context.supportFragmentManager, "InnitExplanationDialogFragment")
                }
            }
        })
        viewModel.goToSmartConsoPreferencesObservable.observe(viewLifecycleOwner, Observer { eventLabel ->
            (activity as? BaseActivity)?.let {
                tagManager.tagEvent(it, appellant = getString(R.string.interaction_more_info_innit), eventLabel = getString(eventLabel), eventPageName = ProductDetailsActivity.ITM_PRODUCT_DETAILS_SCREEN_NAME)
                if (viewModel.isUserSignedIn()) {
                    it.redirect(Uri.parse("${BuildConfig.APP_SCHEME}://${BuildConfig.APP_HOST}/landing/smartconso"))
                } else {
                    it.requestAuthentication(SmartConsoPrefencesRecapActivity.createIntent(it))
                }
            }

        })

        viewModel.goToAdditivesExplanationObservable.observe(viewLifecycleOwner, Observer {
            activity?.let { context ->
                goTo(ProductAdditivesExplanationActivity.createIntent(context, it))

            }
        })
        viewModel.scoreInnitNutritionExplanationClickedObservable.observe(viewLifecycleOwner, Observer {
            activity?.let { context ->
                ScoreInnitExplanationDialogFragment.newInstance(nutritionMode = true).apply {
                    this.show(context.supportFragmentManager, "InnitNutritionExplanationDialogFragment")
                }
            }

        })
        viewModel.additiveClickedObservable.observe(viewLifecycleOwner, Observer {
            (binding.root as? ViewGroup)?.let {
                TransitionManager.beginDelayedTransition(it)
            }
        })
        viewModel.detailsLoadedObservable.observe(viewLifecycleOwner, Observer {
           if (viewModel.productUnavailable) {
               (activity as? BaseActivity)?.apply {
                   screenshotUsabilla = getScreenshotBitmapFromView(view)
               }
           }
        })
        initHighlights()


        return binding.root
    }


    private fun highlightSequence() {
        if (binding.root.findViewById<View>(R.id.score_container_top).visibility == View.VISIBLE && highlightUtils.canShowHighlight(Highlights.HIGHLIGHT_PRODUCT_DETAILS)) {
            highLightInnitScore()
        } else if (binding.root.findViewById<View>(R.id.text_additives_know_more).visibility == View.VISIBLE && highlightUtils.canShowHighlight(Highlights.HIGHLIGHT_PRODUCT_ADDITIVES)) {
            highLightAdditives()
        } else resetScreenStateAfterHighlightsDisplay()
    }

    private fun highLightInnitScore() {
        (activity as? AppCompatActivity)?.let { context ->
            scrollToViewDelayedAndTrigger(binding.detailsProductHeader) {
                viewModel.scoreInnitViewModel.get()?.value?.isAvoidableScore()?.let {
                    val viewHighlighted = if (it) binding.root.findViewById<View>(R.id.image_avoid_score) else binding.root.findViewById<View>(R.id.divider_score_container)
                    highlightUtils.showHighlight(context, Highlights.HIGHLIGHT_PRODUCT_DETAILS, viewHighlighted, R.string.score_highlight_product_title, R.string.score_highlight_product_desc, listener = object : Listener() {
                        override fun onTargetDismissed(view: TapTargetView?, userInitiated: Boolean) {
                            super.onTargetDismissed(view, userInitiated)
                            highlightSequence()
                        }
                    })
                }
            }
        }

    }

    /**
     * Trigger each highlight in the correct order
     * Each highlight dismiss can call this function to trigger the next one
     */


    private fun highLightAdditives() {
        (activity as? AppCompatActivity)?.let { context ->
            scrollToViewDelayedAndTrigger(binding.root.findViewById<View>(R.id.text_additives_know_more)) {
                highlightUtils.showHighlight(context, Highlights.HIGHLIGHT_PRODUCT_ADDITIVES, binding.root.findViewById<View>(R.id.text_additives_know_more), R.string.score_highlight_product_additives_title, R.string.score_highlight_product_additives_desc, listener = object : Listener() {
                    override fun onTargetDismissed(view: TapTargetView?, userInitiated: Boolean) {
                        super.onTargetDismissed(view, userInitiated)
                        resetScreenStateAfterHighlightsDisplay()
                    }
                })
            }
        }
    }

    private fun resetScreenStateAfterHighlightsDisplay() {
        binding.scrollView.smoothScrollTo(0, 0)
        highLightFeatureProductCanBeDisplayed = highlightUtils.canShowHighlight(Highlights.HIGHLIGHT_FEATURE_DETAIL)
        blockTabBarDisplay = false
    }

    private fun scrollToViewDelayedAndTrigger(view: View, funct: () -> Unit = { }) {
        Handler().postDelayed({
            binding.scrollView.smoothScrollBy(0, binding.scrollView.getTopCoordinateOfChild(view) - binding.scrollView.scrollY - binding.navBarSectionsProduct.height - (binding.scrollView.height / 2))
            Handler().postDelayed({ funct.invoke() }, DELAY_TIME_SCROLL)
        }, DELAY_TIME_SCROLL)
    }
    //endregion

    //region Tabs
    private fun createTabsFromSections(list: List<NavigationTabs>) {
        // We construct the title and the anchor view for each enum needed
        if (list == lastTabList) return
        binding.root.let {
            binding.navBarSectionsProduct.removeAllTabs()
            list.forEach { navigationTabs ->
                navigationTabs.fetchValues(it)
            }

            if (list.isNotEmpty()) {
                list.forEachIndexed { index, sectionInfos ->
                    binding.navBarSectionsProduct.addTab(binding.navBarSectionsProduct.newTab())
                    binding.navBarSectionsProduct.getTabAt(index)?.text = sectionInfos.titleTab
                }

                binding.navBarSectionsProduct.addOnTabSelectedListener(listenerTabsNavigation)
                binding.scrollView.setOnScrollChangeListener { _: NestedScrollView?, _: Int, scrollY: Int, _: Int, _: Int ->
                    detectUnavailableProductHelp()
                    updateScrollTabValue(scrollY)
                }
                lastTabList = list
            }
        }

    }

    private fun onLabelClicked(position: Int, oldPosition: Int) {
        activity?.let {
            val layoutManager = binding.root.findViewById<View>(R.id.pictos).layoutParams
            val smoothScroller = object : LinearSmoothScroller(it) {
                override fun getHorizontalSnapPreference(): Int {
                    return if (position > oldPosition) SNAP_TO_START else SNAP_TO_END
                }
            }
            (layoutManager as? LinearLayoutManager)?.let {
                smoothScroller.targetPosition = position
                it.startSmoothScroll(smoothScroller)
            }
            Handler().postDelayed({
                scrollToView(binding.root.findViewById<View>(R.id.description_label_innit), true)
            }, DELAY_TIME_SCROLL)
        }

    }

    //region Highlights methods and utils
    private fun initHighlights() {
        viewModel.liveDataCanDisplayHighlights.observe(viewLifecycleOwner, Observer {
            // Temporary block tabbar highlight to avoid displaying it while scrolling
            highLightFeatureProductCanBeDisplayed = false
            blockTabBarDisplay = true
            Handler().postDelayed({ highlightSequence() }, DELAY_TIME_SCROLL)
        })
        if (FeatureFlippingConfig.isHighlightFeatureScorePersoEnabled()) {
            highLightFeatureProductCanBeDisplayed = highlightUtils.canShowHighlight(Highlights.HIGHLIGHT_FEATURE_DETAIL)
            if (highLightFeatureProductCanBeDisplayed) {
                highLightFeatureProduct.updateListener(object : HighlightFeatureListener {
                    override fun onHighlightClicked() {
                        highlightUtils.asSeenHighlight(Highlights.HIGHLIGHT_FEATURE_DETAIL)
                    }
                })
            }
        }
    }

    private fun detectUnavailableProductHelp() {
        if (canInspectScrollForUsabilla && viewModel.productUnavailable && FeatureFlippingConfig.isScanExtendedUnavailableCtaEnabled()) {
            if (unavailable_actions.isPartiallyVisible()) {
                hasSeenUnavailable = true
            }
            if (hasSeenUnavailable && !unavailable_actions.isPartiallyVisible()) {
                canInspectScrollForUsabilla = false
                highlightUtils.asSeenHighlight(USABILLA_EVENT_UNAVAILABLE_SCROLL)
                (activity as? BaseActivity)?.let { activity ->
                    activity.displaySnackbar(R.string.scan_scroll_snack_message, R.string.scan_scroll_snack_cta, Snackbar.LENGTH_INDEFINITE,
                            SnackbarType.NORMAL, coordinator) {
                        openFormInFragment(USABILLA_EVENT_SCROLL_UNAVAILABLE, R.id.container_usabilla_fp, screenshotUsabilla)
                    }
                }
            }
        }
    }


}
