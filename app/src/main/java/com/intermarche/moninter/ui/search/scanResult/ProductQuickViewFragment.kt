package com.intermarche.moninter.ui.search.scanResult

import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.MarginLayoutParams
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.core.view.get
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.Observer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_COLLAPSED
import com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_DRAGGING
import com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_EXPANDED
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.analytics.TagManager.ADD_TO_CART_FROM.SHOPPING_LIST
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.ShoppingCartToolbarViewModel
import com.intermarche.moninter.ui.ShoppingCartToolbarViewModelFactory
import com.intermarche.moninter.ui.addToShoppingCartList
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.handleSearchType
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_PROSPECTUS
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.productcell.CellProductRenderChooser
import com.intermarche.moninter.ui.recommendation.RecommendationActivity
import com.intermarche.moninter.ui.recommendation.RecommendationScreenTag
import com.intermarche.moninter.ui.search.SearchBarCodeScannerActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.utils.collapse
import com.intermarche.moninter.utils.expand
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.show
import javax.inject.Inject
import kotlin.properties.Delegates

class ProductQuickViewFragment : BottomSheetDialogFragment() {

    lateinit var binding: ViewDataBinding

    @Inject
    lateinit var productQuickViewViewModelFactory: ProductQuickViewViewModelFactory

    @Inject
    lateinit var tagManager: TagManager

    @Inject
    lateinit var tagContext: TagContext

    @Inject
    lateinit var shoppingCartToolbarViewModelFactory: ShoppingCartToolbarViewModelFactory
    var toolbarExpanded = false
    var previousState = STATE_COLLAPSED
    var scanScope by Delegates.notNull<Boolean>()

    companion object {
        const val PRODUCT_DETAILS_KEY = "product_details"
        const val FROM_SCAN_KEY = "from scan"
        fun newInstance(
            productDetails: ProductDetails,
            isFromScan: Boolean
        ): ProductQuickViewFragment {
            return ProductQuickViewFragment().apply {
                val bundle = Bundle()
                bundle.putParcelable(PRODUCT_DETAILS_KEY, productDetails)
                bundle.putBoolean(FROM_SCAN_KEY, isFromScan)
                this.arguments = bundle
            }
        }
    }

    lateinit var viewModel: ProductQuickViewViewModel
    lateinit var shoppingCartToolbarViewModel: ShoppingCartToolbarViewModel
    override fun getTheme(): Int = R.style.RoundedBottomSheetDialog
    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        scanScope = arguments?.getBoolean(FROM_SCAN_KEY, false) ?: false
        arguments?.getParcelable<ProductDetails>(PRODUCT_DETAILS_KEY)?.let { productDetails ->
            viewModel = getViewModel {
                productQuickViewViewModelFactory.supply(productDetails)
            }
            shoppingCartToolbarViewModel =
                shoppingCartToolbarViewModelFactory.create(ShoppingCartToolbarViewModel::class.java)
            shoppingCartToolbarViewModel.searchClicked.observe(
                this,
                Observer { searchType ->
                    if (scanScope) {
                        // When the user clicks on the search icon (while in the ScanResultFragment) we dismiss the BottomSheet to allow the scan back
                        dismiss()
                    } else {
                        activity?.handleSearchType(searchType)
                    }
                }
            )
            this.lifecycle.addObserver(shoppingCartToolbarViewModel)
            context?.let {
                tagManager.tagScreenView(this.javaClass.simpleName)
                tagManager.sendProductScanECom(
                    productDetails.product,
                    productNutrition = productDetails.nutrition
                )
            }
        } ?: kotlin.run {
            dismiss()
        }
        setHasOptionsMenu(true)
    }

    var initialProductCellHeight: Int? = null
    var behavior: BottomSheetBehavior<FrameLayout>? = null
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding =
            DataBindingUtil.inflate(
                inflater,
                if (CellProductRenderChooser.isProductCellRedesignEnabled) {
                    R.layout.product_quick_vew_new_layout
                } else R.layout.product_quick_view_layout,
                container,
                false
            )
        binding.setVariable(BR.model, viewModel)
        binding.root.findViewById<ComposeView>(R.id.toolbar_compose_content).setContent {
            drawToolbarContentCompose()
        }

        dialog?.setOnShowListener {
            (it as? BottomSheetDialog)?.behavior?.let { bottomSheetBehavior ->
                behavior = bottomSheetBehavior
                bottomSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
                previousState = STATE_COLLAPSED
                bottomSheetBehavior.peekHeight = 0
                val scanRoot = binding.root.findViewById<LinearLayout>(R.id.scan_result_root)
                scanRoot.viewTreeObserver.addOnGlobalLayoutListener {
                    val heightQuickView = scanRoot[0].bottom
                    bottomSheetBehavior.peekHeight = heightQuickView
                    if (heightQuickView > 0 && childFragmentManager.findFragmentByTag(
                            ScanProductDetailsFragment.TAG
                        ) == null
                    ) {
                        // We add the product detail fragment to the BottomSheet only once the quickview finished settling
                        // This avoids the graphical glitch where the peek view is defined shortly after the fragment transaction,
                        // and where the whole screen blinks (Bottomsheet is first full screen because of the product details fragment,
                        // then on a second time the cell quickview is used to define the peek height, thus blinking)
                        val productDetailsFragment =
                            ScanProductDetailsFragment.newInstance(viewModel.productDetails)
                        childFragmentManager.beginTransaction()
                            .replace(
                                R.id.product_details_fragment,
                                productDetailsFragment,
                                ScanProductDetailsFragment.TAG
                            )
                            .commit()
                        binding.root.findViewById<FrameLayout>(R.id.product_details_fragment).show()
                    }
                }

                bottomSheetBehavior.addBottomSheetCallback(object :
                        BottomSheetBehavior.BottomSheetCallback() {
                        override fun onSlide(bottomSheet: View, slideOffset: Float) {
                            viewModel.alphaProductDetails.set(slideOffset)
                            val quickView = bottomSheet.findViewById<View>(R.id.quick_view)
                            val productDetails = bottomSheet.findViewById<View>(R.id.product_details)
                            quickView?.let {
                                if (initialProductCellHeight == null) {
                                    initialProductCellHeight = quickView.height
                                }
                                productDetails?.let {
                                    val layoutParamsProductDetails =
                                        productDetails.layoutParams as? MarginLayoutParams
                                    layoutParamsProductDetails?.setMargins(
                                        0,
                                        (-initialProductCellHeight!! * correctSlideOffset(slideOffset)).toInt(),
                                        0,
                                        0
                                    )
                                    it.layoutParams = layoutParamsProductDetails
                                }
                            }
                        }

                        private fun correctSlideOffset(slideOffset: Float): Float {
                            return if (slideOffset > 1.0f) {
                                1.0f
                            } else {
                                if (slideOffset < 0.0) 0.0F else slideOffset
                            }
                        }

                        override fun onStateChanged(bottomSheet: View, newState: Int) {
                            // Here listen all of action bottomsheet
                            (activity as? SearchBarCodeScannerActivity)?.onBottomSheetStatusChanged(
                                newState
                            )
                            when (newState) {
                                STATE_EXPANDED -> {
                                    bottomSheet.findViewById<View>(R.id.app_bar_layout).expand {
                                        toolbarExpanded = true
                                    }
                                    previousState = newState
                                    (activity as? BaseActivity)?.let { baseActivity ->
                                        baseActivity.setSupportActionBar(
                                            bottomSheet.findViewById(R.id.toolbar_scan)
                                        )
                                        baseActivity.displayUpAsBack(true)
                                    }
                                }
                                STATE_DRAGGING -> {
                                    (activity as? SearchBarCodeScannerActivity)?.onBottomSheetStatusChanged(
                                        newState
                                    )
                                    if (previousState == STATE_EXPANDED) {
                                        bottomSheet.findViewById<View>(R.id.app_bar_layout)
                                            .collapse()
                                    }
                                    previousState = newState
                                }

                                STATE_COLLAPSED -> {
                                    previousState = newState
                                }
                            }
                        }
                    })
            }
            viewModel.checkFeedbackAvailability()
        }
        return binding.root
    }

    @Composable
    private fun drawToolbarContentCompose() {
        MonInterTheme {
            val searchState = shoppingCartToolbarViewModel.searchUiStateFlow.collectAsStateWithLifecycle()
            val cartUiState = shoppingCartToolbarViewModel.cartSummaryUiState.collectAsStateWithLifecycle()
            ProductQuickViewTopAppbarContent(
                modifier = Modifier.fillMaxSize(),
                title = viewModel.brand.orEmpty(),
                cartSummaryUiState = cartUiState.value,
                searchState = searchState.value,
                onScanBarCodeRequest = shoppingCartToolbarViewModel::onScanClicked,
                onSearchRequest = shoppingCartToolbarViewModel::onSearchClicked,
                onCartClickListener = {
                    goTo(
                        ShoppingCartActivity.createIntent(source = requireActivity())
                    )
                }
            )
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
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
        viewModel.onTrackingProductReady.observe(viewLifecycleOwner) { value ->
            activity?.let { _ ->
                tagManager.tagScreenView(value)
            }
        }
        viewModel.onShowDetails.observe(
            viewLifecycleOwner,
            Observer { productLocal ->
                activity?.let { context ->
                    productLocal?.let {
                        goTo(
                            ProductDetailsActivity.createIntent(
                                context,
                                productLocal,
                                from = if (productLocal.addToCartRules != null) FROM_PROSPECTUS else null
                            )
                        )
                    }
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
                            paramas.quantityIncrementCount,
                            offerId = paramas.offerId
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
        viewModel.shouldAskFeedbackLiveData.observe(viewLifecycleOwner, {
            if (it) showFeedbackDialog()
        })

        viewModel.onRecommendationClicked.observe(viewLifecycleOwner) { product ->
            activity?.let {
                startActivity(
                    RecommendationActivity.createIntent(
                        it,
                        product,
                        screenName = RecommendationScreenTag.SCAN
                    )
                )
            }
        }
    }

    private fun showFeedbackDialog() {
        tagManager.logScanSmartConso()
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        // Since the BottomSheet intercepts all the back pressed signals, we need to override the Dialog creation here
        return object : BottomSheetDialog(requireContext(), theme) {
            override fun onBackPressed() {
                if (behavior.state == STATE_EXPANDED) {
                    collapseBottomSheet()
                } else {
                    super.onBackPressed()
                }
            }
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        (activity as? SearchBarCodeScannerActivity)?.onBottomSheetStatusChanged(
            BottomSheetBehavior.STATE_HIDDEN
        )
        super.onCancel(dialog)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return if (previousState == STATE_EXPANDED && item.itemId == android.R.id.home) {
            dismiss()
            true
        } else super.onOptionsItemSelected(item)
    }

    fun collapseBottomSheet() {
        behavior?.state = STATE_COLLAPSED
    }
}
