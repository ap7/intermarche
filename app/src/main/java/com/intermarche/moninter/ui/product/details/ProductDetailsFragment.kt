package com.intermarche.moninter.ui.product.details

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Rect
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.transition.TransitionManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.core.widget.NestedScrollView
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Observer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSmoothScroller
import androidx.viewpager.widget.ViewPager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayout.OnTabSelectedListener
import com.google.android.material.tabs.TabLayout.Tab
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager.ADD_TO_CART_FROM.SHOPPING_LIST
import com.intermarche.moninter.databinding.ProductDetailsFragmentBinding
import com.intermarche.moninter.domain.landing.MobileLandingUseCase
import com.intermarche.moninter.system.SMART_CONSO_RECAP_PATH
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.account.loyalty.LoyaltyTosActivity
import com.intermarche.moninter.ui.addToShoppingCartList
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.mkp.sellerinfo.MkpSellerInfoActivity
import com.intermarche.moninter.ui.mkp.selleroffer.MkpSellerOfferActivity
import com.intermarche.moninter.ui.mobileLanding.MobileLandingActivity
import com.intermarche.moninter.ui.offers.CustomOfferExplanationDetailScreen
import com.intermarche.moninter.ui.product.EcoscoreExplanationDialogFragment
import com.intermarche.moninter.ui.product.ScoreInnitExplanationDialogFragment
import com.intermarche.moninter.ui.product.additives.ProductAdditivesExplanationActivity
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity.NavigationTabs
import com.intermarche.moninter.ui.recommendation.RecommendationActivity
import com.intermarche.moninter.ui.recommendation.RecommendationScreenTag
import com.intermarche.moninter.ui.search.scanResult.ScanProductDetailsFragment
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.utils.convertDpToPixel
import com.intermarche.moninter.utils.getTopCoordinateOfChild
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.show
import kotlinx.coroutines.launch

open class ProductDetailsFragment : BaseFragment() {
    companion object {
        private const val DELAY_TIME_SCROLL: Long = 300
        private const val LOCAL_PRODUCTS_SHOP_ID = "10066"
    }

    open val viewModel: ProductDetailsViewModel by activityViewModels<ProductDetailsViewModel>()

    private var isScrollToNutritionTableEnabled = false

    // Used while showing highlights to block the tabbar display
    private var blockTabBarDisplay = false
    private var lastTabList: List<NavigationTabs> = emptyList()

    private var screenshotUsabilla: Bitmap? = null

    override fun setupScreenName(): String {
        return (activity as? BaseActivity)?.let {
            tagManager.resolveScreenName(it.screenName)
        } ?: super.setupScreenName()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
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
                scrollToTopOfView(binding.root.findViewById(it.viewId))
            }
        }
    }

    fun scrollToTopOfView(view: View?) {
        if (view == null) return
        val offset =
            if (binding.navBarSectionsProduct.height != 0) {
                binding.navBarSectionsProduct.height
            } else {
                context?.convertDpToPixel(48) ?: 0
            }
        binding.scrollView.smoothScrollBy(
            0,
            binding.scrollView.getTopCoordinateOfChild(view) - binding.scrollView.scrollY - offset
        )
    }

    private fun updateScrollTabValue(scrollY: Int) {
        if (scrollY > 0 &&
            viewModel.liveDataNavigationTabs.value?.isNotEmpty() == true &&
            !blockTabBarDisplay
        ) {
            binding.navBarSectionsProduct.show(true)
        } else {
            binding.navBarSectionsProduct.go(true)
        }
        var indexTab = -1
        viewModel.liveDataNavigationTabs.value?.forEachIndexed { index, navigationTabs ->
            binding.root.findViewById<View>(navigationTabs.viewId)?.let {
                if (scrollY > getCorrectChildPosition(it)) {
                    indexTab = index
                }
            }
        }
        if (indexTab != -1 && binding.navBarSectionsProduct.selectedTabPosition != indexTab) {
            binding.navBarSectionsProduct.removeOnTabSelectedListener(listenerTabsNavigation)
            binding.navBarSectionsProduct.getTabAt(indexTab)?.select()
            binding.navBarSectionsProduct.addOnTabSelectedListener(listenerTabsNavigation)
        }
    }

    private fun getCorrectChildPosition(view: View): Int {
        return (binding.scrollView.getTopCoordinateOfChild(view) - (binding.scrollView.height / 4))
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

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate<ProductDetailsFragmentBinding>(
            inflater,
            R.layout.product_details_fragment,
            container,
            false
        )
        binding.lifecycleOwner = viewLifecycleOwner
        binding.model = viewModel
        if (this is ScanProductDetailsFragment) {
            viewModel.initViewModel()
        }
        viewModel.onSimilarOfferUpdated.observe(
            viewLifecycleOwner,
            Observer {
                binding.scrollView.smoothScrollTo(0, 0)
                activity?.let { _ ->
                    it?.let {
                        tagManager.tagEvent(
                            appellant = getString(R.string.interaction_seller_other_offre_product),
                            eventLabel = it
                        )
                    }
                }
            }
        )
        viewModel.onLabelClicked.observe(
            viewLifecycleOwner,
            Observer {
                onLabelClicked(it.first, it.second)
            }
        )
        viewModel.innitTopClickedObservable.observe(
            viewLifecycleOwner,
            Observer {
                scrollToTopOfView(binding.root.findViewById(R.id.score_container))
            }
        )
        viewModel.ecoScoreTopClickedObservable.observe(
            viewLifecycleOwner,
            Observer {
                scrollToTopOfView(binding.root.findViewById(R.id.container_ecoscore))
            }
        )
        viewModel.onExpendLabels.observe(
            viewLifecycleOwner,
            Observer { expanded ->
                if (expanded) {
                    Handler(Looper.getMainLooper()).postDelayed({
                        scrollToView(
                            binding.root.findViewById(R.id.product_qualification_details),
                            false
                        )
                    }, DELAY_TIME_SCROLL)
                }
            }
        )

        viewModel.onSeeAllLocalProductClicked.observe(
            viewLifecycleOwner
        ) { productId ->
            tagManager.sendSeeAllLocalProductClick(productId)
            activity?.let {
                goTo(ShopActivity.createIntent(it, shopId = LOCAL_PRODUCTS_SHOP_ID))
            }
        }

        viewModel.onRedirectToLocalProducerMobileLanding.observe(viewLifecycleOwner) {
            activity?.let {
                tagManager.tagclickLocalProducerLandingPage()
                goTo(
                    MobileLandingActivity.createIntent(
                        it,
                        key = MobileLandingUseCase.LOCAL_PRODUCER_MOBILE_LANDING_KEY
                    )
                )
            }
        }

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
                    Handler(Looper.getMainLooper()).postDelayed({
                        activity?.let {
                            if (!it.isFinishing) scrollToView(binding.nutritionTable, true)
                        }
                    }, DELAY_TIME_SCROLL)
                } else {
                    isScrollToNutritionTableEnabled = true
                }
            }
        })
        viewModel.scrollToAlternativesObservable.observe(
            viewLifecycleOwner,
            Observer {
                Handler(Looper.getMainLooper()).postDelayed({
                    scrollToView(binding.productAlternativesContainer, true)
                }, DELAY_TIME_SCROLL)
            }
        )
        binding.customOfferDesc.setContent {
            CustomOfferExplanationDetailScreen(
                viewModel.customOfferData
            ) {
                goTo(LoyaltyTosActivity.createIntent(requireActivity(), true))
            }
        }
        binding.nutritionTabs.getTabAt(1)?.apply {
            this.customView = layoutInflater.inflate(R.layout.innit_tab_layout, container, false)
            this.select()
        }
        binding.root.findViewById<ViewPager>(R.id.product_image_pager)?.let {
            it.adapter = ProductDetailsFragmentPagerAdapter(
                viewModel.imageUrls,
                childFragmentManager,
                gray = viewModel.productInfoUnavailableType != null && viewModel.isMarketPlace
            )
            binding.root.findViewById<TabLayout>(R.id.product_image_pager_indicator)
                .setupWithViewPager(it)
        }

        viewModel.liveDataNavigationTabs.observe(
            viewLifecycleOwner,
            Observer {
                createTabsFromSections(it)
            }
        )
        viewModel.goToPreferencesNutritionInnitListingObservable.observe(
            viewLifecycleOwner,
            Observer {
                activity?.let {
                    goTo(Intent(it, PreferencesNutritionInnitListingActivity::class.java))
                }
            }
        )

        viewModel.onAddToCart.observe(
            viewLifecycleOwner,
            Observer { addToCartParams ->
                addToShoppingCart(
                    addToCartParams.product,
                    tagManager = tagManager,
                    isInDetails = true,
                    productNutrition = addToCartParams.productNutrition,
                    action = { quantity ->
                        viewModel.updateItemQuantity(
                            addToCartParams.product,
                            quantity,
                            offerId = addToCartParams.offerId
                        )
                    },
                    isLimitationExceeded = viewModel.isProductAdditionLimitExceededForProducts(
                        addToCartParams.product
                    )
                )
                tagManager.sendAddToCartFromProductDetails(addToCartParams.product)
            }
        )
        viewModel.onSearchProduct.observe(
            viewLifecycleOwner,
            Observer {
                activity?.let {
                    goTo(ShoppingCartActivity.createIntent(it))
                }
            }
        )
        viewModel.onGotoShoppingCart.observe(
            viewLifecycleOwner,
            Observer {
                activity?.let {
                    goTo(ShoppingCartActivity.createIntent(it))
                }
            }
        )
        viewModel.onOpenQuantityPicker.observe(
            viewLifecycleOwner,
            Observer { quantityUpdateParams ->
                activity?.let { context ->
                    quantityUpdateParams?.let { paramas ->
                        QuantityPickerDialog.show(
                            context,
                            paramas.product,
                            viewModel.shoppingCart.lotListProducts?.firstOrNull {
                                paramas.product.idProduit == it.productId
                            }?.quantity
                                ?: paramas.quantityIncrementCount,
                            offerId = paramas.offerId
                        )
                    }
                }
            }
        )

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.onSellerOfferClick.collect { seller ->
                    activity?.let {
                        goTo(MkpSellerOfferActivity.createIntent(it, seller))
                        tagManager.tagInteractionSellerOfferClick(
                            sellerName = seller.name.toString(),
                            screenTechnicalName = screenName
                        )
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.onRecommendationClick.collect { product ->
                    activity?.let {
                        goTo(
                            RecommendationActivity.createIntent(
                                it,
                                product,
                                screenName = RecommendationScreenTag.PRODUCT_DETAIL
                            )
                        )
                    }
                }
            }
        }

        viewModel.onDetailSellerClick.observe(
            viewLifecycleOwner
        ) { seller ->
            if (seller != null) {
                activity?.let {
                    goTo(
                        MkpSellerInfoActivity.createIntent(
                            it,
                            seller = seller
                        )
                    )
                    tagManager.tagEvent(
                        getString(R.string.interaction_seller_mkp),
                        seller.name.toString(),
                        eventPageName = screenName
                    )
                }
            }
        }
        viewModel.onTaxClick.observe(
            viewLifecycleOwner
        ) { taxType ->
            if (taxType != null) {
                activity?.let {
                    it.showAlertDialog {
                        setTitle(taxType.title)
                        setMessage(taxType.message)
                        val actionText = taxType.actionText
                        if (actionText != null) {
                            setPositiveButton(actionText) { _, _ ->
                                taxType.action?.invoke(it)
                            }
                        }
                        setNegativeButton(R.string.close_dialog) { dialog, _ ->
                            dialog.dismiss()
                        }
                    }
                }
            }
        }

        viewModel.onShowStatePopup.observe(
            viewLifecycleOwner,
            Observer {
                activity?.let {
                    val alertDialogBuilder = MaterialAlertDialogBuilder(it)
                    val dialogView =
                        this.layoutInflater.inflate(R.layout.state_marketplace_dialog, null, false)
                    alertDialogBuilder.setView(dialogView)
                    alertDialogBuilder.setNegativeButton(
                        getString(
                            R.string.close_dialog
                        )
                    ) { dialog, which ->
                        dialog.dismiss()
                    }
                    alertDialogBuilder.setCancelable(true)
                    alertDialogBuilder.show()
                }
            }
        )

        viewModel.onLotProductCompositionClick.observe(
            viewLifecycleOwner,
            Observer { productLocal ->
                activity?.let { context ->
                    productLocal?.let {
                        goTo(
                            ProductDetailsActivity.createIntent(
                                context,
                                product = productLocal,
                                from = null
                            )
                        )
                    }
                }
            }
        )

        viewModel.onAddToShoppingListClick.observe(
            viewLifecycleOwner,
            Observer { params ->
                (activity as? BaseActivity)?.let { context ->
                    params?.let {
                        tagManager.tagAddToCart(
                            it.product,
                            1,
                            0,
                            from = SHOPPING_LIST,
                            isInDetails = true,
                            productNutrition = it.productNutrition
                        )
                        context.addToShoppingCartList(it.product)
                    }
                }
            }
        )
        viewModel.onShowDetails.observe(
            viewLifecycleOwner,
            Observer { productLocal ->
                activity?.let { context ->
                    productLocal?.let {
                        goTo(ProductDetailsActivity.createIntent(context, productLocal, null))
                    }
                }
            }
        )

        viewModel.scoreInnitExplanationClickedObservable.observe(
            viewLifecycleOwner,
            Observer {
                activity?.let { context ->
                    tagManager.tagEvent(
                        appellant = getString(R.string.interaction_affichage_popin),
                        eventLabel = getString(R.string.event_label_innit)
                    )
                    ScoreInnitExplanationDialogFragment.newInstance(customScore = it).apply {
                        this.show(context.supportFragmentManager, "InnitExplanationDialogFragment")
                    }
                }
            }
        )
        viewModel.ecoScoreExplanationClickedObservable.observe(
            viewLifecycleOwner,
            Observer {
                activity?.let { context ->
                    EcoscoreExplanationDialogFragment.newInstance().apply {
                        this.show(context.supportFragmentManager, "EcoExplanationDialogFragment")
                    }
                }
            }
        )
        viewModel.goMobileLandingInnit.observe(
            viewLifecycleOwner,
            Observer { eventLabel ->
                (activity as? BaseActivity)?.redirect(
                    Uri.parse(
                        "${BuildConfig.APP_SCHEME}://" +
                            "${BuildConfig.APP_HOST}/landing/smartconso"
                    )
                )
            }
        )
        viewModel.goToSmartConsoPreferencesObservable.observe(
            viewLifecycleOwner,
            Observer { eventLabel ->
                (activity as? BaseActivity)?.redirect(
                    Uri.parse(
                        "${BuildConfig.APP_SCHEME}://" +
                            "${BuildConfig.APP_HOST}$SMART_CONSO_RECAP_PATH"
                    )
                )
            }
        )

        viewModel.goToAdditivesExplanationObservable.observe(
            viewLifecycleOwner,
            Observer {
                activity?.let { context ->
                    goTo(ProductAdditivesExplanationActivity.createIntent(context, it))
                }
            }
        )
        viewModel.scoreInnitNutritionExplanationClickedObservable.observe(
            viewLifecycleOwner,
            Observer {
                activity?.let { context ->
                    ScoreInnitExplanationDialogFragment.newInstance(nutritionMode = true).apply {
                        this.show(
                            context.supportFragmentManager,
                            "InnitNutritionExplanationDialogFragment"
                        )
                    }
                }
            }
        )
        viewModel.additiveClickedObservable.observe(
            viewLifecycleOwner,
            Observer {
                (binding.root as? ViewGroup)?.let {
                    TransitionManager.beginDelayedTransition(it)
                }
            }
        )
        viewModel.detailsLoadedObservable.observe(
            viewLifecycleOwner,
            Observer {
                if (viewModel.productUnavailable) {
                    (activity as? BaseActivity)?.apply {
                        screenshotUsabilla = getScreenshotBitmapFromView(view)
                    }
                }
            }
        )

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.root.findViewById<ComposeView>(R.id.mdd_shop_redirection)
            .setContent {
                MonInterTheme {
                    val state = viewModel.shopSpotLightState.collectAsStateWithLifecycle()
                    state.value.let { shops ->
                        if (shops.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                shops.forEach { (label, shopId) ->
                                    ShopSpotLightButton(
                                        name = label,
                                        shopId = shopId,
                                        onShopClick = {
                                            tagManager.tagMDDProduct(label, it)
                                            goTo(ShopActivity.createIntent(requireContext(), it))
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

        binding.root.findViewById<ComposeView>(R.id.state_product)
            .setContent {
                MonInterTheme {
                    val state = viewModel.stateProduct.collectAsStateWithLifecycle()
                    state.value?.let { stateProduct ->
                        StateProductCompose(
                            stateProduct = stateProduct.state,
                            stateExplanation = stateProduct.stateExplanation
                        )
                    }
                }
            }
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
            Handler(Looper.getMainLooper()).postDelayed({
                scrollToView(binding.root.findViewById<View>(R.id.description_label_innit), true)
            }, DELAY_TIME_SCROLL)
        }
    }
}
