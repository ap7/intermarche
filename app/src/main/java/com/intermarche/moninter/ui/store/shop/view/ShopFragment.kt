package com.intermarche.moninter.ui.store.shop.view

import android.os.Bundle
import android.os.Parcelable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.BundleCompat
import androidx.core.view.isVisible
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ProductShopFragmentBinding
import com.intermarche.moninter.domain.ServiceNotFoundException
import com.intermarche.moninter.domain.retailmedia.AdTrackingMetaData
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.domain.store.shop.hasValidCategory
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.BaseShoppingCartToolbarFragment
import com.intermarche.moninter.ui.NoEcommerceViewHolder
import com.intermarche.moninter.ui.asError
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.prospectus.view.FlutterProspectusActivity
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.views.product.filter.FABFiltersComponent
import com.intermarche.moninter.ui.shared.views.product.filter.showFilterFragment
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.ui.store.shop.ShopViewModel
import com.intermarche.moninter.ui.store.shop.ShopViewModelFactory
import com.intermarche.moninter.ui.store.shop.defaultList.ShopProductDefaultListFragment
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorActivityResultContract
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorLauncherParams
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.isNullOrEmpty
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.parcelize.Parcelize
import proguard.annotation.Keep
import timber.log.Timber
import javax.inject.Inject
import kotlin.properties.Delegates

class ShopFragment :
    BaseShoppingCartToolbarFragment() {

    companion object {
        private const val ARG_SHOP_FRAGMENT_KEY = "x-shop_fragment_key"
        fun newInstance(
            shopId: String,
            shopImage: String?,
            adTrackingMetaData: AdTrackingMetaData?,
            showBackAsUp: Boolean,
            expandToolbar: Boolean,
        ): ShopFragment {
            return ShopFragment().run {
                arguments = Bundle().apply {
                    putParcelable(
                        ARG_SHOP_FRAGMENT_KEY,
                        ProductShopFragmentArguments(
                            shopId = shopId,
                            shopImage = shopImage,
                            adTrackingMetaData = adTrackingMetaData,
                            showBackAsUp = showBackAsUp,
                            toolbarExpended = expandToolbar,
                        ),
                    )
                }
                this
            }
        }
    }

    private var shopId: String = ""
    private var shopImage: String? = null
    private var productShopFragmentArguments: ProductShopFragmentArguments by Delegates.notNull()
    private var adTrackingMetaData: AdTrackingMetaData? = null
    private var showBackAsUp: Boolean = false
    override var isToolbarExpanded: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        val productShopFragmentArguments = arguments?.let {
            BundleCompat.getParcelable(
                it,
                ARG_SHOP_FRAGMENT_KEY,
                ProductShopFragmentArguments::class.java,
            )
        }
        if (productShopFragmentArguments == null) {
            activity?.finish()
        } else {
            this.productShopFragmentArguments = productShopFragmentArguments
            shopId = productShopFragmentArguments.shopId
            shopImage = productShopFragmentArguments.shopImage
            adTrackingMetaData = productShopFragmentArguments.adTrackingMetaData
            isToolbarExpanded = productShopFragmentArguments.toolbarExpended
            showBackAsUp = productShopFragmentArguments.showBackAsUp
        }
    }

    @Inject
    lateinit var viewModelFactory: ShopViewModelFactory
    val viewModel by activityViewModels<ShopViewModel> { viewModelFactory }
    private var isEcomAvailable: Boolean = true

    lateinit var bindings: ProductShopFragmentBinding
    private val disposables = CompositeDisposable()

    private val viewManager by unsafeLazy {
        ShopViewManager(
            bindings.root,
            supportFragmentManager = childFragmentManager,
            tagManager,
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        bindings = DataBindingUtil.inflate<ProductShopFragmentBinding>(
            inflater,
            R.layout.product_shop_fragment,
            container,
            false,
        )
        return bindings.root
    }

    private val noEcommerceViewHolder by lazy {
        NoEcommerceViewHolder {
            activity?.let {
                goTo(
                    StoreLocatorActivityResultContract().createIntent(
                        it,
                        StoreLocatorLauncherParams(StoreType.DRIVE),
                    ),
                )
            }
        }
    }

    @Suppress("LongMethod")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        updateToolbar(showBackAsUp)
        bindings.model = viewModel
        bindings.noEcommerceViewHolder = noEcommerceViewHolder
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.expandToolbar.collectLatest {
                    bindings.familiesAppBar.setExpanded(it, true)
                }
            }
        }
        bindings.fabFilter.setContent {
            FABFiltersComponent(state = viewModel.filtersFabState) {
                viewManager.currentFragment?.viewModel?.let {
                    activity?.apply {
                        showFilterFragment(
                            filterUseCase = it,
                            fragmentManager = childFragmentManager,
                            mode = it.modeFilter,
                        )
                    }
                }
            }
        }
        viewModel.currentCategoryProductsCount.observe(viewLifecycleOwner) { (categotyId, productsCount) ->
            viewManager.setTabTitle(categotyId, productsCount)
        }
        viewModel.bannerImageRedirectionUrlObserver.observe(
            viewLifecycleOwner,
            Observer {
                activity?.apply {
                    openCustomTab(it)
                }
            },
        )
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.redirectToProspectus.collectLatest {
                    tagManager.tagOpenProspectusFromShop(it.prospectusTitle)
                    activity?.apply {
                        goTo(
                            FlutterProspectusActivity.createIntent(
                                this,
                                title = it.prospectusTitle,
                                id = it.prospectusId,
                            ),
                        )
                    }
                }
            }
        }
    }

    private fun updateToolbar(displayUpAsBack: Boolean) {
        (activity as? BaseActivity)?.let {
            it.updateToolbar(bindings.toolbar)
            it.displayUpAsBack(displayUpAsBack)
        }
    }

    override fun onResume() {
        super.onResume()
        disposables += viewModel.isEcommerceAvailable()
            .subscribe({
                isEcomAvailable = it
                if (!isEcomAvailable) {
                    bindings.noEcommerceViewHolder?.visible?.set(true)
                } else {
                    bindings.noEcommerceViewHolder?.visible?.set(false)
                    observeShop()
                }
            }, {
                Timber.e(it)
                CrashlyticsExceptionReporter.reportNotFatalException(
                    it,
                    "${this::class.java.simpleName}.isEcommerceAvailable()",
                )
            })
    }

    private fun observeShop() {
        disposables += viewModel.observeShop(shopId, shopImage)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({ state ->
                when {
                    state.success -> bindShop(state.asSuccess().data)

                    state.error -> {
                        onErrorGetShop(state.asError().throwable)
                    }

                    else -> {
                        if (!isEcomAvailable) {
                            bindings.noEcommerceViewHolder?.visible?.set(true)
                        } else {
                            bindings.emptyStateViewModel = null
                            bindings.isGlobalLoading = true
                        }
                    }
                }
            }, {
                Timber.Forest.e(it)
                CrashlyticsExceptionReporter.reportNotFatalException(
                    it,
                    "${this::class.java.simpleName}.observeShop()",
                )
            })
    }

    private fun onErrorGetShop(throwable: Throwable) {
        if (!isEcomAvailable) {
            bindings.noEcommerceViewHolder?.visible?.set(true)
        } else {
            val emptyStateViewModel =
                if (throwable is ServiceNotFoundException) {
                    EmptyStateViewModel(
                        imageRes = R.drawable.img_no_product,
                        titleRes = R.string.shop_no_product,
                    )
                } else {
                    EmptyStateViewModel(
                        titleRes = throwable.toCommonErrorStringRes(),
                        actions = listOf(
                            ActionViewModel(
                                actionRes = R.string.retry,
                                onClick = { viewModel.retry() },
                            ),
                        ),
                    )
                }
            bindings.emptyStateViewModel = emptyStateViewModel
        }
        bindings.isGlobalLoading = false
    }

    private fun bindShop(shop: Shop) {
        activity?.title = shop.title
        tagContext.updatePageShopName(shop.title)
        bindings.isGlobalLoading = false
        if (shop.hasValidCategory()) {
            if (!bindings.familiesContainer.isVisible) {
                bindings.familiesContainer.show(true)
            }
            viewManager.setShop(shop)
            bindings.emptyStateViewModel = null
        } else {
            if (shop.defaultCategoryProducts.isNullOrEmpty()) {
                bindings.emptyStateViewModel = EmptyStateViewModel(
                    imageRes = R.drawable.img_no_product,
                    titleRes = R.string.shop_no_product,
                )
            } else {
                if (!bindings.defaultList.isVisible) {
                    bindings.familiesContainer.hide()
                    bindings.defaultList.show(true)
                    childFragmentManager.beginTransaction()
                        .replace(
                            R.id.default_list,
                            ShopProductDefaultListFragment(),
                        )
                        .commit()
                }
            }
        }
        viewModel.getBannerImage(
            shopId = shopId,
            imageUrl = shop.images.headerImageUrl
                ?: shopImage,
        )
    }

    override fun onPause() {
        disposables.clear()
        super.onPause()
    }
}

@Parcelize
@Keep
data class ProductShopFragmentArguments(
    val shopId: String,
    val shopImage: String?,
    val adTrackingMetaData: AdTrackingMetaData?,
    val showBackAsUp: Boolean,
    val toolbarExpended: Boolean,
) : Parcelable
