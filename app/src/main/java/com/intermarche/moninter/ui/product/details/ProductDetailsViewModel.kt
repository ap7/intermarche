package com.intermarche.moninter.ui.product.details

import android.app.Activity
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.text.Spannable
import android.text.Spanned
import android.view.View
import androidx.compose.ui.platform.ComposeView
import androidx.databinding.BindingAdapter
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.BR
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.decoratePrice
import com.intermarche.moninter.core.decoratePriceBeforeDiscount
import com.intermarche.moninter.core.decoratePriceBeforeDiscountForShopping
import com.intermarche.moninter.core.decoratePriceMkp
import com.intermarche.moninter.core.formatQuantity
import com.intermarche.moninter.core.getQuantityLabel
import com.intermarche.moninter.core.toPricePerUnitLabel
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.DynamicPositionsRepository
import com.intermarche.moninter.domain.NetworkBaseException
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.advantages.CustomOffer
import com.intermarche.moninter.domain.advantages.toBenefit
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.CartType.MKP
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.landing.MobileLandingUseCase
import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.domain.product.BundleDiscount
import com.intermarche.moninter.domain.product.Delivery
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.Pictogram
import com.intermarche.moninter.domain.product.Product.Pictogram.CategoryType.QUALITY_LOCAL_PRODUCER
import com.intermarche.moninter.domain.product.ProductMarketPlace
import com.intermarche.moninter.domain.product.QualityLabel
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.product.Seller
import com.intermarche.moninter.domain.product.SimilarOffer
import com.intermarche.moninter.domain.product.benefit
import com.intermarche.moninter.domain.product.benefitList
import com.intermarche.moninter.domain.product.details.BIO_KEY_JSON
import com.intermarche.moninter.domain.product.details.BaseScoreInnitObject
import com.intermarche.moninter.domain.product.details.FlashSaleType.PLUSIEURS_JOURS
import com.intermarche.moninter.domain.product.details.GetProductDetailsInteractor
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.details.ProductNutrition
import com.intermarche.moninter.domain.product.details.ProductScoreInnit
import com.intermarche.moninter.domain.product.details.ScoreInnitType.CUSTOM
import com.intermarche.moninter.domain.product.details.ScoreInnitType.STANDARD
import com.intermarche.moninter.domain.product.details.hasNoAlimentaryLegalMention
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.hasUnitDiscount
import com.intermarche.moninter.domain.product.isLocalProducerProduct
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.system.event.LiveEvent
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.ProductRegularListener
import com.intermarche.moninter.ui.offers.CustomOfferUIData
import com.intermarche.moninter.ui.offers.createUIDataFromOffer
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.product.FlashSaleViewModel
import com.intermarche.moninter.ui.product.ProductInfoUnavailableType.PRODUCT_NOT_SOLD_IN_PDV
import com.intermarche.moninter.ui.product.ProductInfoUnavailableType.PRODUCT_STOCK_ZERO
import com.intermarche.moninter.ui.product.ScoreInnitViewModel
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_PROSPECTUS
import com.intermarche.moninter.ui.product.details.stateproduct.StateProductUIData
import com.intermarche.moninter.ui.product.details.stateproduct.mapStateProductUIData
import com.intermarche.moninter.ui.product.productInfoUnavailableType
import com.intermarche.moninter.ui.product.productcell.CellProductCartRendering
import com.intermarche.moninter.ui.product.productcell.CellProductRenderChooser
import com.intermarche.moninter.ui.product.productcell.CellProductUiState
import com.intermarche.moninter.ui.product.productcell.FlashSaleBloc
import com.intermarche.moninter.ui.product.productcell.HighlightBenefit
import com.intermarche.moninter.ui.product.productcell.ProductCellHighlightedBloc
import com.intermarche.moninter.ui.product.productcell.ProductPriceModel
import com.intermarche.moninter.ui.product.productcell.toCellProductUiState
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.logic.observeEcommerceAvailable
import com.intermarche.moninter.ui.shared.viewmodel.ImportantPictoViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit
import com.intermarche.moninter.ui.shared.views.benefit.toUiBenefit
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.ProductListAdapter.Companion.bindFlashSale
import com.intermarche.moninter.ui.shared.views.product.chooseImportantPictoAsViewModel
import com.intermarche.moninter.ui.shared.views.product.formatFlashSaleRemainingTime
import com.intermarche.moninter.ui.shared.views.product.formatOrigin
import com.intermarche.moninter.ui.shared.views.product.getLabel
import com.intermarche.moninter.ui.shared.views.product.lotProductToCellModel
import com.intermarche.moninter.ui.shared.views.product.mapHighlightBenefit
import com.intermarche.moninter.ui.shared.views.product.toDescription
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.toComposeColor
import com.intermarche.moninter.ui.widget.ItemDeliveryModeViewModel
import com.intermarche.moninter.ui.widget.ItemSeparatorViewModel
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.android.toSpannable
import com.intermarche.moninter.utils.android.withStrikethrough
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.formatCDNImageUrl
import com.intermarche.moninter.utils.isNullOrEmpty
import com.intermarche.moninter.utils.runSuspendCatching
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await
import kotlinx.coroutines.withContext
import timber.log.Timber

@Suppress("LongParameterList")
class ProductDetailsViewModelFactory(
    private val storesManager: UserStoresManager,
    private val shoppingCart: ShoppingCart,
    private val userSession: UserSession,
    private val resources: AndroidResources,
    private val productDetailsInteractor: GetProductDetailsInteractor,
    private val scoreLevelsRepository: ScoreLevelsRepository,
    private val dynamicPositionsRepository: DynamicPositionsRepository,
    private val mobileLandingUseCase: MobileLandingUseCase,
    private val now: Now,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    @BackgroundDispatcher private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    fun supply(
        product: Product,
        productDetails: ProductDetails?,
        tagManager: TagManager,
        tagContext: TagContext,
        cartInitialQuantityLabel: String = "",
        openedFrom: OpenedFrom? = null,
        customOffer: CustomOffer? = null,
    ): ProductDetailsViewModel {
        return ProductDetailsViewModel(
            storesManager,
            shoppingCart,
            productDetailsInteractor,
            product = product,
            resources = resources,
            productDetails = productDetails,
            tagManager = tagManager,
            userSession = userSession,
            tagContext = tagContext,
            scoreLevelsRepository = scoreLevelsRepository,
            dynamicPositionsRepository = dynamicPositionsRepository,
            cartInitialQuantityLabel = cartInitialQuantityLabel,
            openedFrom = openedFrom,
            mobileLandingUseCase = mobileLandingUseCase,
            customOffer = customOffer,
            now = now,
            quantityUpdateUseCase = quantityUpdateUseCase,
            backgroundDispatcher = backgroundDispatcher,
        )
    }
}

@Suppress("LongParameterList", "LargeClass", "TooManyFunctions")
open class ProductDetailsViewModel(
    private val storesManager: UserStoresManager,
    val shoppingCart: ShoppingCart,
    private val productDetailsInteractor: GetProductDetailsInteractor,
    val product: Product,
    private val userSession: UserSession,
    private val tagManager: TagManager,
    private val resources: AndroidResources,
    private val productDetails: ProductDetails?,
    tagContext: TagContext,
    private val scoreLevelsRepository: ScoreLevelsRepository,
    private val dynamicPositionsRepository: DynamicPositionsRepository,
    cartInitialQuantityLabel: String = "",
    private val openedFrom: OpenedFrom?,
    private val mobileLandingUseCase: MobileLandingUseCase,
    private val customOffer: CustomOffer?,
    private val now: Now,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : QuantityUpdateViewModel(quantityUpdateUseCase, tagContext), DefaultLifecycleObserver {

    val productUnavailable = (
        (
            (
                (productDetails?.product)
                    ?: product
                ).productInfoUnavailableType == PRODUCT_NOT_SOLD_IN_PDV
            ) || (
            (
                (productDetails?.product)
                    ?: product
                ).productInfoUnavailableType == PRODUCT_STOCK_ZERO
            )
        )
    val productInfoUnavailableType =
        ((productDetails?.product) ?: product).productInfoUnavailableType
    val onLabelClicked: MutableLiveData<Pair<Int, Int>> = MutableLiveData()
    val onSeeAllLocalProductClicked: LiveEvent<String> = LiveEvent()
    val onRedirectToLocalProducerMobileLanding: LiveEvent<Unit> = LiveEvent()
    val onSimilarOfferUpdated: MutableLiveData<String> = MutableLiveData()
    val onExpendLabels: MutableLiveData<Boolean> = MutableLiveData()
    val onGotoShoppingCart: MutableLiveData<Unit> = MutableLiveData()
    val onSearchProduct: MutableLiveData<Unit> = MutableLiveData()
    val onShowStatePopup: MutableLiveData<Unit> = MutableLiveData()
    val onOpenQuantityPicker: MutableLiveData<QuantityUpdateParams> = MutableLiveData()
    val onDetailSellerClick: MutableLiveData<Seller> = MutableLiveData()
    private val _sellerOfferClick: MutableSharedFlow<Seller> =
        MutableSharedFlow()
    val onSellerOfferClick: SharedFlow<Seller> = _sellerOfferClick
    val onTaxClick: MutableLiveData<TaxType> = MutableLiveData()
    val onAddToCart: MutableLiveData<AddToCartParams> = MutableLiveData()
    val onAddToShoppingListClick: MutableLiveData<AddToShoppingList> = MutableLiveData()
    val onLotProductCompositionClick: MutableLiveData<Product> = MutableLiveData()
    val onShowDetails: MutableLiveData<Product> = MutableLiveData()
    val onRecommendationClick: MutableSharedFlow<Product> = MutableSharedFlow()
    val mentionProspectusVisibility = (product.addToCartRules?.addToCart == false)
    val customOfferData: MutableLiveData<Pair<CustomOfferUIData, String>> = MutableLiveData()

    private val _shopSpotLightState: MutableStateFlow<List<ShopSpotLightUIData>> =
        MutableStateFlow(emptyList())
    val shopSpotLightState: StateFlow<List<ShopSpotLightUIData>> = _shopSpotLightState

    val addToCartVisibility: Boolean = if (product.idProduit.isBlank() || customOffer != null) {
        false
    } else {
        product.addToCartRules?.addToCart ?: true
    }
    val priceVisibility: MutableStateFlow<Boolean> = MutableStateFlow(
        !(product.idProduit.isBlank() && product.addToCartRules?.addToCart == false),
    )

    val isNoAlimentaryLegalMentionVisible = ObservableBoolean(false)

    val imageUrlEnergyClass = ObservableField<String?>()
    val imageUrlRepairIndex = ObservableField<String?>()
    /* ****************************************
     * Exposed dynamic vals
     * ****************************************/

    val isInCart: MutableStateFlow<Boolean> =
        MutableStateFlow(cartInitialQuantityLabel.isNotBlank())
    val currentQuantity = MutableStateFlow<CharSequence?>(cartInitialQuantityLabel)
    val currentQuantityIncrement = MutableStateFlow(product.quantityIncrement)
    val storeId = productDetailsInteractor.getStoreId()
    val importantPictoViewModel: ImportantPictoViewModel? =
        product.chooseImportantPictoAsViewModel()

    private val _stateProduct: MutableStateFlow<StateProductUIData?> = MutableStateFlow(null)
    val stateProduct: StateFlow<StateProductUIData?> = _stateProduct

    private fun manageLotProductsDisplay(productDetails: ProductDetails) {
        val lotProductsList = if (productDetails.product.productsLotList.isNullOrEmpty()) {
            productDetails.productHeterogeneous
        } else {
            productDetails.product.productsLotList
        }
        if (lotProductsList.isNullOrEmpty()) {
            hasLotProduct.set(false)
            return
        }
        lotProductsList?.map {
            ProductItemViewModel(
                cellModel = lotProductToCellModel(
                    it,
                    locale = countryLocale,
                    resources = resources,
                ),
                resources = resources,
                listener = object : FavouriteProductsViewModel.BaseProductsListListener {
                    override fun onShowDetails(
                        productItemViewModel: ProductItemViewModel,
                    ) {
                        onLotProductCompositionClick.value = product
                    }
                },
                readOnly = true,
            )
        }?.map {
            it.isAddToListVisible = false
            lotProductsViewModelList.add(it)
        }
        hasLotProduct.set(lotProductsViewModelList.isNotEmpty())
    }

    companion object {
        const val NUMBER_OF_PICTOGRAM_TO_SHOW = 6
        const val ID_PICTO_JACKPOT = 29
        const val REPAIRABILITY_CDN_REPO = "repairability/"
        const val ENERGY_CDN_REPO = "energy/"
        const val CATEGORY_QUALITY_LOCAL_PRODUCER = "34"
    }
    /* ****************************************
     * Exposed vals : static
     * ****************************************/

    val imageUrl = product.imageUrl
    val imageUrls = product.imageUrls
    val brand = product.brand
    val description = product.label
    val conditioning = product.conditioning
    val isConditioningVisible = !conditioning.isNullOrBlank()
    val productFullDescription = product.description ?: ""
    val productFullDescriptionVisibility = productFullDescription.isNotBlank()

    val volume = product.toVolumeLabel()

    val qualityPictogramItemViewModel = ObservableArrayList<QualityPictogramItemViewModel>()
    val visibilityPictos = ObservableField<Boolean>(false)
    val price = ObservableField<Spannable>()
    val flashSaleViewModel = FlashSaleViewModel()
    val scoreInnitExplanationClickedObservable: MutableLiveData<Boolean> = MutableLiveData()
    val ecoScoreExplanationClickedObservable: MutableLiveData<Boolean> = MutableLiveData()
    val goMobileLandingInnit: MutableLiveData<Int> = MutableLiveData()
    val goToSmartConsoPreferencesObservable: MutableLiveData<Int> = MutableLiveData()
    val scrollToAlternativesObservable: MutableLiveData<Boolean> = MutableLiveData()
    val goToAdditivesExplanationObservable: MutableLiveData<ProductScoreInnit> = MutableLiveData()
    val scoreInnitNutritionExplanationClickedObservable: MutableLiveData<Boolean> =
        MutableLiveData()
    val additiveClickedObservable: MutableLiveData<Boolean> = MutableLiveData()
    val innitTopClickedObservable: MutableLiveData<Boolean> = MutableLiveData()
    val ecoScoreTopClickedObservable: MutableLiveData<Boolean> = MutableLiveData()
    val detailsLoadedObservable: MutableLiveData<ProductDetails?> = MutableLiveData()
    val goToPreferencesNutritionInnitListingObservable: MutableLiveData<Boolean> = MutableLiveData()
    val liveDataCanDisplayHighlights: MutableLiveData<Boolean> = MutableLiveData()
    val liveDataNavigationTabs: MutableLiveData<List<ProductDetailsActivity.NavigationTabs>> =
        MutableLiveData()

    val scoreInnitViewModel: ObservableField<Optional<ScoreInnitViewModel>> =
        ObservableField(Optional(null))

    val originPrice: ObservableField<Spannable?> = ObservableField(getOriginPriceSpannable())

    val pricePerUnit: ObservableField<String?> =
        ObservableField(product.toPricePerUnitLabel(countryLocale))

    val benefitsFlow = MutableStateFlow<List<Benefit>>(emptyList())
    val hasBenefit: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val hasCustomOffer: MutableStateFlow<Boolean> = MutableStateFlow<Boolean>(false)

    val highlightBenefit: MutableStateFlow<HighlightBenefit?> =
        MutableStateFlow(product.benefit?.mapHighlightBenefit(resources))
    val isProductCellRedesignEnabled = CellProductRenderChooser.isProductCellRedesignEnabled
    val benefitUi: ObservableArrayList<UiBenefit> = ObservableArrayList()
    val benefitConditions: ObservableArrayList<ProductBenefitDescriptionViewModel> =
        ObservableArrayList()
    val hasScoreInnitNutrition: ObservableBoolean = ObservableBoolean(false)
    var isAddToListVisible = ObservableBoolean(
        !product.isMarketPlace && userSession.isSignedIn() && product.idProduit.isNotBlank() && customOffer == null,
    )
    val productCellFlow: MutableStateFlow<CellProductUiState?> = MutableStateFlow(null)

    open fun updateQuantity(myProductInCart: Item?) {
        if (myProductInCart == null) {
            isInCart.update { false }
            currentQuantity.update { null }
            currentQuantityIncrement.update { 0 }
        } else {
            isInCart.update { true }
            currentQuantity.update { myProductInCart.getQuantityLabel() }
            currentQuantityIncrement.update { myProductInCart.quantityIncrementCount }
        }
    }

    fun showInnitNutritionInfo(show: Boolean) {
        nutritionFacts.get()?.showInnitMode(show)
    }

    /* ****************************************
     * private   vals and function
     * ***************************************/

    private var countDownTimerFlashSale: CountDownTimer? = null

    private fun getOriginPriceSpannable(): Spannable? {
        return if (isMarketPlace) {
            currentPrixBarreMarketPlace?.let {
                PriceFormatter.format(price = it, round = true).toSpannable().withStrikethrough()
            }
        } else {
            with(product) {
                if (hasUnitDiscount) {
                    decoratePriceBeforeDiscount(countryLocale, currency, 1)
                } else {
                    null
                }
            }
        }
    }

    val productOriginVisible: ObservableBoolean = ObservableBoolean(false)
    val productOrigin =
        product.productOrigin?.formatOrigin(resources.getString(R.string.product_details_origin_not_disclosed))
            .also {
                productOriginVisible.set(!it.isNullOrBlank())
            }

    private fun getBenefitUiList() =
        benefitsFlow.value.map { it.toUiBenefit(resources, countryLocale, currency) }

    private fun getBenefitConditionsList() =
        benefitsFlow.value.map { ProductBenefitDescriptionViewModel(it.toDescription(countryLocale)) }

    /* ****************************************
     * Exposed events (user interactions)
     * ****************************************/
    @Suppress("LongMethod", "CyclomaticComplexMethod")
    fun initViewModel() {
        generateProductUiState()
        bindBenefits(product.benefitList)
        price.set(product.decoratePrice(resources, countryLocale))
        updateMarketPlaceDelivery(product.marketPlace?.delivery)
        if (!isProductCellRedesignEnabled) {
            countDownTimerFlashSale = benefitsFlow.value.firstOrNull { it.flashSale != null }
                .getCountDownTimerFlashSale(
                    flashSaleViewModel,
                    product = product,
                    resources = resources,
                    onFinished = {
                        onFinishedFlashSaleCountDown()
                    },
                )
        }
        if (productInfoUnavailableType == null) {
            compositeDisposable += shoppingCart.observeItems(if (isMarketPlace) MKP else ITM)
                .observeOn(AndroidSchedulers.mainThread()).subscribe({ cart ->
                    handler.post {
                        shoppingCart.lotListProducts?.firstOrNull {
                            it.productId == product.idProduit
                        }?.let { lotProductItem ->
                            val quantity = lotProductItem.quantity
                            if (quantity == 0) {
                                currentQuantity.update { null }
                                isInCart.update { false }
                                currentQuantityIncrement.update { 0 }
                            } else {
                                currentQuantityIncrement.update { quantity }
                                currentQuantity.update { product.formatQuantity(quantity) }
                                isInCart.update { true }
                            }
                        } ?: kotlin.run {
                            val myProductInCart = cart.firstOrNull {
                                return@firstOrNull if (isMarketPlace) {
                                    it.product.idProduit == this.product.idProduit && it.offerId == this.currentOfferId
                                } else {
                                    it.product.idProduit == this.product.idProduit
                                }
                            }
                            updateQuantity(myProductInCart)
                        }
                    }
                }, {
                    Timber.e(it)
                    CrashlyticsExceptionReporter.reportNotFatalException(
                        it,
                        "${this::class.java.simpleName}.shoppingCart.observeItems()",
                    )
                })
        } else {
            updateQuantity(null)
        }

        val rules = productDetails?.product?.addToCartRules
        if ((rules != null && rules.addToCart) || productDetails == null) {
            loadDetails()
            updateScoreInit(product)
        } else {
            setDetails(productDetails)
        }
        updateShopSpotLightInfo(productDetails)
        productDetails?.product?.marketPlace?.let { updateStateProduct(it) }
    }

    private fun updateScoreInit(baseScoreInnit: BaseScoreInnitObject) {
        scoreInnitViewModel.set(
            Optional(
                value = baseScoreInnit.getScoreInnit()?.let {
                    ScoreInnitViewModel(
                        productScoreInnit = it,
                        scoreInnitType = baseScoreInnit.getScoreInnitType(),
                        explanationInnitClicked = {
                            scoreInnitExplanationClickedObservable.value =
                                baseScoreInnit.getScoreInnitType() == CUSTOM
                        },
                        explanationEcoscoreClicked = {
                            ecoScoreExplanationClickedObservable.value = true
                        },
                        goToSmartConsoPreferences = {
                            goToSmartConsoPreferencesObservable.value =
                                R.string.interaction_score_innit_perso_score_product_detail
                            needRefresh = true
                        },
                        onAdditiveClicked = { additiveClickedObservable.value = true },
                        scoreLevelsRepository = scoreLevelsRepository,
                        userSession = userSession,
                        goToPreferencesNutritionInnit = {
                            goToPreferencesNutritionInnitListingObservable.value = true
                        },
                        goToAdditivesExplanation = {
                            goToAdditivesExplanationObservable.value =
                                baseScoreInnit.getScoreInnit()
                        },
                        tagManager = tagManager,
                    )
                },
            ),
        )
    }

    private fun generateProductUiState() {
        val state = product.toCellProductUiState(
            cartRendering = CellProductCartRendering.SHELF,
            quantityLabel = currentQuantity.value.toString(),
            quantity = currentQuantityIncrement.value,
            strikeThroughPrice = if (product.hasUnitDiscount) {
                product.decoratePriceBeforeDiscount(
                    countryLocale,
                    currency,
                    1,
                ).toString()
            } else {
                null
            },
            price = product.decoratePrice(resources, countryLocale).toString(),
            isAddToCartEnabled = addToCartVisibility,
            showProspectusMention = mentionProspectusVisibility,
        )
        productCellFlow.update { state }

        viewModelScope.launch(backgroundDispatcher) {
            currentQuantity.mapNotNull { it?.toString() }
                .combine(currentQuantityIncrement) { label, quantity ->
                    Pair(label, quantity)
                }.onEach { (label, quantity) ->
                    productCellFlow.update {
                        it?.copy(quantityLabel = label, quantity = quantity)
                    }
                }.launchIn(viewModelScope)
        }
    }

    fun addToCart() {
        onAddToCart.value =
            AddToCartParams(product, currentOfferId, productNutrition = productDetails?.nutrition)
    }

    fun onSearch() {
        onSearchProduct.value = Unit
    }

    fun onRecommendation() {
        viewModelScope.launch {
            onRecommendationClick.emit(product)
        }
    }

    fun openQuantityPicker() {
        onOpenQuantityPicker.value = QuantityUpdateParams(
            product = product,
            quantityIncrementCount = product.marketPlace?.let {
                shoppingCart[
                    product.getIdProduct(currentOfferId), currentOfferId
                        ?: "",
                ]?.quantityIncrementCount ?: 0
            } ?: kotlin.run {
                shoppingCart[product.getIdProduct()]?.quantityIncrementCount ?: 0
            },
            offerId = currentOfferId,

        )
    }

    fun onAddToListCLickListener() {
        onAddToShoppingListClick.value =
            AddToShoppingList(product, productNutrition = productDetails?.nutrition)
    }

    fun onTaxClicked(taxType: TaxType) {
        onTaxClick.value = taxType
    }

    fun onInnitTopClicked() {
        innitTopClickedObservable.value = true
    }

    fun onEcoscoreTopClicked() {
        ecoScoreTopClickedObservable.value = true
    }

    /* ****************************************
     * Async fetched productInfo
     * ****************************************/
    val isLoading = ObservableBoolean(false)
    val handler = Handler(Looper.getMainLooper())
    val productInfo = ObservableField<ProductInfoViewModel>()
    val nutritionFacts = ObservableField<ProductNutritionFactsViewModel>()
    val productInfoSectionVisibility = ObservableBoolean(false)
    val productNutritionSectionVisibility = ObservableBoolean(false)
    val infoNutritionVisibility = ObservableBoolean(false)
    val productAlternativesSectionVisibility = ObservableBoolean(false)
    val productAlternativesContentVisibility = ObservableBoolean(false)
    val productNutriscore = ObservableField<ProductNutriscoreViewModel>()
    val productAlternatives = ObservableField<AlternativeViewModel>()
    val nutritionGroupLabel = ObservableField<String>()
    val productDetailsInfoVisibility = ObservableBoolean(false)
    val ecoTaxPrice = MutableStateFlow<Spanned?>(null)
    val privateCopyTax = MutableStateFlow<Spanned?>(null)

    // Picto Section
    val layoutWeightSum = ObservableField<Float>()
    val lotProductsViewModelList = ObservableArrayList<ProductItemViewModel>()
    val hasLotProduct = ObservableBoolean(false)
    val productQualificationViewModel = ObservableField<ProductQualificationDetailsViewModel>()
    var needRefresh: Boolean = false

    /* ****************************************
     * Lifecycle
     * ****************************************/

    private val compositeDisposable = CompositeDisposable()
    private val shortTimeDisposable = CompositeDisposable()

    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        shortTimeDisposable += observeEcommerceAvailable(storesManager).subscribe({ isEcommerce ->
            // We refresh the visibility of the shopping list icon with the new status of the PDV
            isAddToListVisible.set(
                isEcommerce && isAddToListVisible.get() && customOffer == null,
            )
        }, {
            Timber.e(it)
        })
        if (needRefresh) {
            loadDetails()
            needRefresh = false
        }
        // We need to refresh the tabs when the activity resumes,
        // otherwise we will have invalid views refs stored in the enum class
        prepareTabsForNavigation()
    }

    override fun onPause(owner: LifecycleOwner) {
        super.onPause(owner)
        shortTimeDisposable.clear()
    }

    private fun bindBenefits(listBenefits: List<Benefit>) {
        if (benefitsFlow.value == listBenefits) return
        benefitsFlow.value = listBenefits
        hasBenefit.update { listBenefits.isNotEmpty() }

        benefitConditions.clear()
        benefitConditions.addAll(getBenefitConditionsList())
        benefitUi.clear()
        benefitUi.addAll(getBenefitUiList())
    }

    private fun loadDetails() {
        // this happens when coming from prospectus
        if (product.idProduit.isBlank()) {
            return
        }
        // In case of custom offer
        if (customOffer != null) {
            priceVisibility.update { product.initialPrice != 0.0 }
            hasCustomOffer.update { true }
            val discount = product.discountAmount
            customOfferData.postValue(
                Pair(
                    customOffer.createUIDataFromOffer(now),
                    if (discount != null) {
                        PriceFormatter.format(countryLocale, price = discount)
                    } else {
                        ""
                    },
                ),
            )
        }
        compositeDisposable += productDetailsInteractor.get(product).subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread()).doOnSubscribe {
                handler.post {
                    isLoading.set(true)
                }
            }.subscribe({
                handler.post {
                    val productDetails = handleCustomOfferData(it)
                    setDetails(productDetails)
                    isLoading.set(false)
                    updateShopSpotLightInfo(productDetails)
                    productDetails.product.marketPlace?.let { productMkp -> updateStateProduct(productMkp) }
                }
            }, { error ->
                handler.post {
                    // If we have a custom offer and a 404 on the product,
                    // we switch to Catalog 0 endpoint to fetch details of the product
                    if (customOffer != null) {
                        loadProductFromCatalogZero(product.idProduit)
                    } else {
                        detailsLoadedObservable.postValue(null)
                        Timber.w(error)
                        isLoading.set(false)
                    }
                    // If we have PRODUCT_NOT_FOUND
                    updateShopSpotLightInfo(productDetails)
                }
            })
    }

    private fun updateShopSpotLightInfo(productDetails: ProductDetails?) {
        val listOfShop = mutableListOf<ShopSpotLightUIData>()
        // Sponsored Shop
        productDetails?.sponsoredShop?.let { sponsoredShop ->
            listOfShop.add(
                ShopSpotLightUIData(
                    label = sponsoredShop.label,
                    shopId = sponsoredShop.shopId,
                ),
            )
        }
        // MDD
        productDetails?.shopId?.let { shopId ->
            productDetails.product.brand?.let { brand ->
                listOfShop.add(ShopSpotLightUIData(label = brand, shopId = shopId))
            }
        }
        // Custom Banner
        (productDetails?.product?.customBanner ?: product.customBanner)?.let { headBandProduct ->
            headBandProduct.redirectionId?.takeIf { it.isNotBlank() }?.let { redirectionId ->
                listOfShop.add(
                    ShopSpotLightUIData(
                        label = headBandProduct.title,
                        shopId = redirectionId,
                    ),
                )
            }
        }
        _shopSpotLightState.update { listOfShop }
    }

    private fun updateStateProduct(product: ProductMarketPlace) {
        val stateProductUIData = product.state?.let { mapStateProductUIData(resources, it) }
        _stateProduct.update { stateProductUIData }
    }
    private fun loadProductFromCatalogZero(idProduct: String) {
        viewModelScope.launch(Dispatchers.IO) {
            runSuspendCatching {
                val detailProduct = productDetailsInteractor.getProductById(
                    idProduct,
                    fromScan = true,
                ).await()
                detailProduct.value?.let {
                    withContext(Dispatchers.Main) {
                        setDetails(handleCustomOfferData(it))
                        isLoading.set(false)
                        priceVisibility.update { false }
                    }
                }
            }.onFailure {
                if (it is NetworkBaseException) {
                    // In some cases, even cat 0 is not enough, so we just load the basic
                    // infos from the custom offer details to display the product
                    handler.post {
                        setDetails(
                            ProductDetails(
                                null,
                                null,
                                null,
                                null,
                                null,
                                null,
                                product,
                                null,
                                null,
                                null,
                                standardProductScoreInnit = null,
                            ),
                        )
                        Timber.e(it)
                        isLoading.set(false)
                        priceVisibility.update { false }
                    }
                }
            }
        }
    }

    /**
     * Since the custom offer data is not returned by the ProductDetails endpoint, we must keep it
     * in memory and overwrite the benefits and the discount amount in the new ProductDetails model
     * If no custom offer is found, we don't touch the WS response
     */
    private fun handleCustomOfferData(details: ProductDetails): ProductDetails {
        return customOffer?.let { customData ->
            hasCustomOffer.update { true }
            isAddToListVisible.set(false)
            customOfferData.value = Pair(
                customData.createUIDataFromOffer(now),
                PriceFormatter.format(
                    locale = countryLocale,
                    price = product.discountAmount ?: 0.0,
                ),
            )
            val overridenBenefits = arrayListOf(customData.discount.toBenefit())
            details.copy(product = details.product.copy(benefits = overridenBenefits))
        } ?: kotlin.run {
            details
        }
    }

    private fun setAlternativeProducts(productDetails: ProductDetails) {
        if (productDetails.getScoreInnit() != null && FeatureFlippingConfig.isGlobalSmartConsoEnabled()) {
            if (productDetails.getScoreInnitType() == STANDARD || productDetails.alternativesProducts.isNotEmpty()) {
                productAlternativesSectionVisibility.set(true)
                productAlternativesContentVisibility.set(true)
                productAlternatives.get()?.dispose()
                productAlternatives.set(
                    AlternativeViewModel(
                        productDetails.alternativesProducts,
                        shoppingCart,
                        resources,
                        dynamicPositionsRepository = dynamicPositionsRepository,
                        onIncentiveBlockSmartConsoClicked = {
                            sendAlternativeProductInteraction()
                            goMobileLandingInnit.value =
                                R.string.interaction_score_innit_perso_score_product_detail_suggestion
                        },
                        productListener = object : ProductRegularListener {
                            override fun onAddToFavouriteListClick(
                                product: Product,
                            ) {
                                sendAlternativeProductInteraction()
                                onAddToShoppingListClick.value = AddToShoppingList(product, null)
                            }

                            override fun onRecommendationClick(product: Product) {
                                // Nothing to do
                            }

                            override fun onShoppingCartClick(
                                model: CellProductModel,
                                auctionId: String?,
                            ) {
                                sendAlternativeProductInteraction()
                                onAddToCart.value =
                                    AddToCartParams(model.product, null, productNutrition = null)
                            }

                            override fun onShoppingCartQuantityClick(
                                model: CellProductModel,
                                auctionId: String?,
                            ) {
                                sendAlternativeProductInteraction()
                                onOpenQuantityPicker.value = QuantityUpdateParams(
                                    model.product,
                                    shoppingCart[model.product.getIdProduct()]?.quantityIncrementCount
                                        ?: 0,
                                    null,
                                )
                            }

                            override fun onShowDetails(
                                productItemViewModel: ProductItemViewModel,
                            ) {
                                sendAlternativeProductInteraction()
                                onShowDetails.value = productItemViewModel.cellModel.product
                            }
                        },
                        isUserConnected = isUserSignedIn(),
                        onSwipeItems = {
                            sendAlternativeProductInteraction()
                        },
                        showIncentiveBlock = productDetails.getScoreInnitType() == STANDARD,
                        tagManager = tagManager,
                    ),
                )
            }
        } else {
            productAlternativesSectionVisibility.set(false)
            productAlternativesContentVisibility.set(false)
            productAlternatives.set(null)
        }
    }

    fun isUserSignedIn(): Boolean {
        return userSession.isSignedIn()
    }

    fun sendAlternativeProductInteraction() {
        if (productAlternatives.get()?.showIncentiveBlock == true) {
            tagManager.sendAlternativeProductsInteraction()
        }
    }

    private fun onFinishedFlashSaleCountDown() = viewModelScope.launch {
        countDownTimerFlashSale = null
        withContext(backgroundDispatcher) {
            quantityUpdateUseCase.removeItemFromCart(product.itemId)
        }
        loadDetails()
    }

    private fun buildLocalProducerSectionInfo(): Boolean {
        val localProducerImageUrl = product.pictograms.firstOrNull {
            it.idCategory == QUALITY_LOCAL_PRODUCER.id
        }?.imageUrl
        if (!localProducerImageUrl.isNullOrEmpty()) {
            productQualificationViewModel.set(
                ProductLocalProducerLabelViewModel(
                    localProducerImageUrl,
                    onExpendView = {
                        onExpendLabels.value = it
                    },
                    onLabelClicked = { oldValue: Int, newValue: Int ->
                        onLabelClicked.value = Pair(newValue, oldValue)
                    },
                    onLocalProducerButtonIsClicked = {
                        onSeeAllLocalProductClicked.pushEvent(product.idProduit)
                    },
                    onRedirectToLocalProducerMobileLanding = {
                        onRedirectToLocalProducerMobileLanding.pushEvent(Unit)
                    },
                    tagProductId = product.idProduit,
                    mobileLandingUseCase = mobileLandingUseCase,
                ),
            )
            return true
        } else {
            return false
        }
    }

    private fun setDetails(productDetails: ProductDetails) {
        setAlternativeProducts(productDetails)
        imageUrlEnergyClass.set(
            formatCDNImageUrl(
                cdnRepo = ENERGY_CDN_REPO,
                path = productDetails.energyClass,
            ),
        )
        imageUrlRepairIndex.set(
            formatCDNImageUrl(
                cdnRepo = REPAIRABILITY_CDN_REPO,
                path = productDetails.repairIndex,
            ),
        )

        isNoAlimentaryLegalMentionVisible.set(productDetails.hasNoAlimentaryLegalMention())

        detailsLoadedObservable.postValue(productDetails)
        updateScoreInit(productDetails)
        productDetails.getScoreInnit()?.let { productScoreInnit ->
            val productInnitLabelsKeys = mutableListOf<Int>()
            if (productDetails.getScoreInnitType() == STANDARD && productScoreInnit.isBio) {
                productInnitLabelsKeys.add(BIO_KEY_JSON)
            }
            // In case if we have "one day" avoidables in scroe Standard also
            productInnitLabelsKeys.addAll(
                listOf(
                    productScoreInnit.avoidables ?: emptyList(),
                    productScoreInnit.productInnitQualifications ?: emptyList(),
                ).flatten().distinct().map { it.key },
            )

            if (productInnitLabelsKeys.isNotEmpty()) {
                productQualificationViewModel.set(
                    ProductInnitQualificationDetailsViewModel(
                        keys = productInnitLabelsKeys.toIntArray(),
                        scoreLevelsRepository = scoreLevelsRepository,
                        onExpendView = {
                            onExpendLabels.value = it
                        },
                        onLabelClicked = { oldValue: Int, newValue: Int ->
                            onLabelClicked.value = Pair(
                                newValue,
                                oldValue,
                            )
                        },
                        localProductImageUrl = product.pictograms.firstOrNull {
                            it.idCategory == QUALITY_LOCAL_PRODUCER.id
                        }?.imageUrl,
                        onLocalProducerButtonIsClicked = {
                            if (product.isLocalProducerProduct()) {
                                onSeeAllLocalProductClicked.pushEvent(product.idProduit)
                            }
                        },
                        tagProductId = product.idProduit,
                        mobileLandingUseCase = mobileLandingUseCase,
                        onRedirectToLocalProducerMobileLanding = {
                            onRedirectToLocalProducerMobileLanding.pushEvent(Unit)
                        },
                    ),
                )
            } else {
                buildLocalProducerSectionInfo()
            }

            hasScoreInnitNutrition.set(
                productDetails.nutrition?.sections?.flatMap { productNutritionSection ->
                    productNutritionSection.groups?.map { it } ?: emptyList()
                }?.flatten()?.any { it.InnitRating != null } ?: false,
            )
        } ?: kotlin.run {
            hasScoreInnitNutrition.set(false)
            scoreInnitViewModel.set(Optional(null))

            if (!buildLocalProducerSectionInfo()) {
                val noAlimentaryQualityLabel = mutableListOf<QualityLabel>()
                productDetails.energyClass?.let {
                    noAlimentaryQualityLabel.add(
                        QualityLabel(
                            1,
                            display = resources.getString(R.string.energy_class_title),
                            picto = formatCDNImageUrl(ENERGY_CDN_REPO, it) ?: "",
                            description = resources.getString(R.string.energy_class_description),
                            order = 1,
                        ),
                    )
                }
                productDetails.repairIndex?.let {
                    noAlimentaryQualityLabel.add(
                        QualityLabel(
                            2,
                            display = resources.getString(R.string.repair_index_title),
                            picto = formatCDNImageUrl(REPAIRABILITY_CDN_REPO, it) ?: "",
                            description = resources.getString(R.string.repair_index_description),
                            order = 2,
                        ),
                    )
                }
                if (noAlimentaryQualityLabel.isNotEmpty()) {
                    productQualificationViewModel.set(
                        ProductNoAlimentaryLabelViewModel(
                            noAlimentaryQualityLabel.toTypedArray(),
                            onExpendView = {
                                onExpendLabels.value = it
                            },
                        ) { oldValue: Int, newValue: Int ->
                            onLabelClicked.value = Pair(newValue, oldValue)
                        },
                    )
                }
            }
        }
        product.privateData = productDetails.product.privateData
        if (openedFrom != FROM_PROSPECTUS) {
            price.set(productDetails.product.decoratePrice(resources, countryLocale))
            bindBenefits(productDetails.product.benefitList)
        }

        productDetailsInfoVisibility.set(
            productInfoSectionVisibility.get() || productNutritionSectionVisibility.get() ||
                productDetails.nutriscore != null || !product.description.isNullOrBlank() ||
                productDetails.getScoreInnit() != null || productDetails.informations != null,
        )

        if (countDownTimerFlashSale == null && !isProductCellRedesignEnabled) {
            countDownTimerFlashSale =
                productDetails.product.benefits.firstOrNull { it.flashSale != null }
                    ?.getCountDownTimerFlashSale(
                        flashSaleViewModel,
                        resources = resources,
                        product = productDetails.product,
                        onFinished = {
                            countDownTimerFlashSale =
                                benefitsFlow.value.firstOrNull { it.flashSale != null }
                                    .getCountDownTimerFlashSale(
                                        flashSaleViewModel,
                                        product = product,
                                        resources = resources,
                                        onFinished = {
                                            onFinishedFlashSaleCountDown()
                                        },
                                    )
                        },
                    )
        }

        manageLotProductsDisplay(productDetails)
        hasSimilarOffer.set(
            productDetails.product.marketPlace?.offers?.any { !it.bestOffer }
                ?: false,
        )
        similarOfferCountTitle.set(
            productDetails.product.marketPlace?.offers?.filter {
                !it.bestOffer
            }?.size?.let {
                if (it == 1) {
                    return@let resources.getString(R.string.similar_offer_title_one)
                } else {
                    return@let resources.getString(R.string.similar_offer_title_plural, it)
                }
            } ?: "",
        )
        product.marketPlace = productDetails.product.marketPlace
        productDetails.product.marketPlace?.offers?.filter {
            product.itemId?.let { itemId ->
                itemId != it.itemId
            } ?: kotlin.run {
                !it.bestOffer
            }
        }?.let {
            similarOffers.addAll(it)
        }
        updateSimilarOfferViewModels()
        productNutritionSectionVisibility.set(productDetails.nutritionFacts != null)
        productInfoSectionVisibility.set(
            productDetails.informations?.sections?.isNullOrEmpty() == false ||
                !productDetails.origin.isNullOrEmpty(),
        )
        if (isMarketPlace) {
            productDetails.product.marketPlace?.offers?.firstOrNull() {
                it.bestOffer
            }?.ecoparticipationDeee
        } else {
            productDetails.ecoparticipationDeee
        }?.let { taxPrice ->
            ecoTaxPrice.update {
                decoratePrice(
                    taxPrice,
                    resources = resources,
                    locale = countryLocale,
                    product = null,
                )
            }
        }
        nutritionGroupLabel.set(productDetails.nutrition?.label)
        productNutriscore.set(
            ProductNutriscoreViewModel(
                productDetails.nutriscore,
                productDetails.nutrition,
            ),
        )
        productInfo.set(
            ProductInfoViewModel(
                productDetails.informations,
                productDetails.origin,
                productDetails.isPresentAlcoholProduct,
            ),
        )
        nutritionFacts.set(
            productDetails.nutrition?.let {
                ProductNutritionFactsViewModel(
                    it,
                    scoreLevelsRepository,
                    innit = hasScoreInnitNutrition.get(),
                ) {
                    scoreInnitNutritionExplanationClickedObservable.value = true
                }
            },
        )
        infoNutritionVisibility.set(
            productDetails.informations != null || productDetails.origin != null ||
                productDetails.nutrition != null,
        )
        showPictograms(productDetails.product.pictograms)
        prepareTabsForNavigation()
        liveDataCanDisplayHighlights.value = true
        updatePrivateCopyTax(productDetails.privateCopyTax)
        updateShopSpotLightInfo(productDetails)
    }

    // Once every component is loaded,
    // we construct our Navigation
    // Tabs based on the visibility of each ObservableBoolean
    private fun prepareTabsForNavigation() {
        ProductDetailsActivity.NavigationTabs.values().map { getTabDisplayCondition(it) }
            .filter { it.shouldBeDisplayed }.apply { liveDataNavigationTabs.value = this }
    }

    /**
     * Should we display the current tab ?
     * We check here with the viewmodel attributes to make sure the Tab will have content to show
     * @see ProductDetailsActivity.NavigationTabs for creating new entries
     */
    @Suppress("CyclomaticComplexMethod")
    private fun getTabDisplayCondition(
        tab: ProductDetailsActivity.NavigationTabs,
    ): ProductDetailsActivity.NavigationTabs {
        when (tab) {
            ProductDetailsActivity.NavigationTabs.INFOS ->
                tab.shouldBeDisplayed =
                    productInfoSectionVisibility.get()
            ProductDetailsActivity.NavigationTabs.NUTRITION ->
                tab.shouldBeDisplayed =
                    productNutritionSectionVisibility.get()
            ProductDetailsActivity.NavigationTabs.ALTERNATE ->
                tab.shouldBeDisplayed =
                    productAlternativesSectionVisibility.get()
            ProductDetailsActivity.NavigationTabs.LABELS ->
                tab.shouldBeDisplayed =
                    productQualificationViewModel.get() != null &&
                    scoreInnitViewModel.get()?.isPresent ?: false ||
                    product.isLocalProducerProduct()
            ProductDetailsActivity.NavigationTabs.INDEXES -> {
                val qualityLabelViewModels =
                    productQualificationViewModel.get()?.qualityLabelViewModels
                tab.shouldBeDisplayed = qualityLabelViewModels.isNullOrEmpty() == false &&
                    !(scoreInnitViewModel.get()?.isPresent ?: true) &&
                    !product.isLocalProducerProduct()
            }

            ProductDetailsActivity.NavigationTabs.SELLER ->
                tab.shouldBeDisplayed =
                    hasMarketPlaceSeller
            ProductDetailsActivity.NavigationTabs.OFFERS -> {
                tab.shouldBeDisplayed = hasSimilarOffer.get()
                tab.titleTab = similarOfferCountTitle.get()
            }
        }
        return tab
    }

    fun getTabFromIndex(index: Int) = liveDataNavigationTabs.value?.get(index)

    private fun showPictograms(productPictos: List<Pictogram>) {
        val pictoList = productPictos.take(NUMBER_OF_PICTOGRAM_TO_SHOW)
        val pictoElementViewWeight = calculateWeightForPictos(pictoList)
        qualityPictogramItemViewModel.clear()
        pictoList.filter {
            it.idCategory != ID_PICTO_JACKPOT
        }.map {
            qualityPictogramItemViewModel.add(
                QualityPictogramItemViewModel(
                    picto = it,
                    layoutWeight = pictoElementViewWeight,
                ),
            )
        }
        visibilityPictos.set(qualityPictogramItemViewModel.size > 0)
    }

    private fun calculateWeightForPictos(pictoList: List<Pictogram>): Float {
        val listSize = pictoList.size
        return if (listSize >= 4) {
            1F
        } else {
            layoutWeightSum.set(1.0F)
            0.25F
        }
    }

    private fun getStateSpanned(): Spanned {
        return stateLabel?.let {
            resources.getString(R.string.marketplace_state, it).toHtmlSpanned()
        } ?: "".toHtmlSpanned()
    }

    /* ****************************************
     * marketPlace
     * ****************************************/
    val isMarketPlace = product.isMarketPlace
    private var currentPrixBarreMarketPlace: Double? =
        product.marketPlace?.offers?.firstOrNull { it.bestOffer }?.prixBarre

    var stateLabel: String? = product.marketPlace?.state
    val state: ObservableField<Spanned?> = ObservableField(getStateSpanned())

    val hasMarketPlaceSeller = product.marketPlace?.let {
        it.seller != null
    } ?: false
    val sellerName = ObservableField<String>(product.marketPlace?.seller?.name ?: "")
    val sellerRate = ObservableField<Float>(product.marketPlace?.seller?.ratings?.rate ?: 0.0F)

    val sellerReviewCount = ObservableField<String>(
        resources.getString(
            R.string.count_reviews,
            product.marketPlace?.seller?.ratings?.reviewsCount ?: 0,
        ),
    )
    val deliveryModesMarketPlaceViewModel = ObservableArrayList<AutobindedViewModel>()
    val hasModesDelivery = ObservableField<Boolean>(
        product.marketPlace?.delivery?.let {
            !it.modes.isNullOrEmpty()
        } ?: false,
    )
    val hasSimilarOffer = ObservableBoolean(false)
    val similarOfferCountTitle = ObservableString("")

    val similarOfferViewModels = ObservableArrayList<SimilarOffersItemViewModel>()

    private fun updateMarketPlaceDelivery(delivery: Delivery?) {
        hasModesDelivery.set(
            delivery?.let {
                !it.modes.isNullOrEmpty()
            } ?: false,
        )
        deliveryModesMarketPlaceViewModel.clear()
        deliveryModesMarketPlaceViewModel.add(ItemSeparatorViewModel(colorRes = R.color.grey100))
        delivery?.modes?.let { modes ->
            if (modes.isNotEmpty()) {
                deliveryModesMarketPlaceViewModel.add(ItemDeliveryModeViewModel())
                modes.map {
                    deliveryModesMarketPlaceViewModel.add(
                        DeliveryModeItemViewModel(
                            it,
                            androidResources = resources,
                        ),
                    )
                }
            }
        }
    }

    var marketPlaceSeller: Seller? = product.marketPlace?.seller
    var marketPlaceDelivery: Delivery? = product.marketPlace?.delivery
    var marketPlaceProductPrice: Double = product.price
    var similarOffers = ArrayList<SimilarOffer?>()
    private val bestOfferId = product.marketPlace?.offerId
    var currentOfferId = bestOfferId

    fun onSellerOfferClick() {
        if (FeatureFlippingConfig.isSellerOfferEnabled()) {
            viewModelScope.launch { marketPlaceSeller?.let { _sellerOfferClick.emit(it) } }
        } else {
            onDetailSellerClick()
        }
    }

    fun onDetailSellerClick() {
        marketPlaceSeller?.let {
            onDetailSellerClick.value = it
        }
    }

    fun updatePrivateCopyTax(tax: Double?) {
        privateCopyTax.update {
            tax?.let {
                decoratePrice(
                    price = it,
                    locale = countryLocale,
                    resources = resources,
                    product = null,
                )
            }
        }
    }

    private fun onSimilarOfferClicked(similarOffer: SimilarOffer) {
        pricePerUnit.set(product.toPricePerUnitLabel(countryLocale, similarOffer))
        product.pricePerUnit = similarOffer.unitPrice
        val priceMkp = decoratePriceMkp(
            price = similarOffer.price,
            locale = countryLocale,
            resources = resources,
            hasDiscount = similarOffer.prixBarre != null,
        )
        price.set(priceMkp)
        val similarOfferToAdd =
            product.marketPlace?.offers?.firstOrNull { it.offerId == currentOfferId }
        ecoTaxPrice.update {
            similarOffer.ecoparticipationDeee?.let {
                decoratePrice(
                    price = it,
                    locale = countryLocale,
                    resources = resources,
                    product = null,
                )
            }
        }
        updatePrivateCopyTax(similarOffer.privateCopyTax)
        stateLabel = similarOffer.state
        currentPrixBarreMarketPlace = similarOffer.prixBarre
        originPrice.set(getOriginPriceSpannable())
        state.set(getStateSpanned())
        sellerName.set(similarOffer.seller?.name ?: "")
        sellerRate.set(similarOffer.seller?.ratings?.rate ?: 0.0F)
        sellerReviewCount.set(
            resources.getString(
                R.string.count_reviews,
                similarOffer.seller?.ratings?.reviewsCount ?: 0,
            ),
        )
        updateMarketPlaceDelivery(delivery = similarOffer.delivery)
        marketPlaceSeller = similarOffer.seller
        marketPlaceDelivery = similarOffer.delivery
        marketPlaceProductPrice = similarOffer.price
        val indexToRemove = similarOffers.indexOfFirst { t ->
            t?.seller?.name == similarOffer.seller?.name
        }
        if (indexToRemove != -1) {
            similarOffers.removeAt(indexToRemove)
        }
        similarOffers.add(similarOfferToAdd)
        currentOfferId = similarOffer.offerId
        currentOfferId?.let {
            updateQuantity(shoppingCart[product.getIdProduct(currentOfferId), it])
        }
        updateSimilarOfferViewModels()
        onSimilarOfferUpdated.value = currentOfferId

        updateSimilarProductPrice(similarOffer, priceMkp)
    }

    private fun updateSimilarProductPrice(similarOffer: SimilarOffer, priceMkp: Spannable) {
        val unitPrice = product.toPricePerUnitLabel(
            locale = countryLocale,
            similarOffer = similarOffer,
        )

        val strikeThroughPrice = similarOffer.prixBarre?.let {
            decoratePriceBeforeDiscountForShopping(
                countryLocale,
                currency,
                it,
            ).toString()
        }

        val productPrice = ProductPriceModel(
            hasBenefit = similarOffer.benefits != null,
            price = priceMkp.toString(),
            strikeThroughPrice = strikeThroughPrice,
            pricePerUnit = unitPrice,
            isPriceHighlighted = similarOffer.benefits?.firstOrNull { benefit ->
                (benefit is LoyaltyCardBenefit || benefit is BundleDiscount || benefit is ImmediateReduction)
            } != null,
        )

        productCellFlow.update {
            it?.copy(price = productPrice)
        }
        bindBenefits(similarOffer.benefits ?: emptyList())
        updatePrivateCopyTax(similarOffer.privateCopyTax)
    }

    private fun updateSimilarOfferViewModels() {
        similarOfferViewModels.clear()
        similarOffers.forEach { similarOffer ->
            if (similarOffer != null) {
                similarOfferViewModels.add(
                    SimilarOffersItemViewModel(
                        androidResources = resources,
                        similarOffer = similarOffer,
                        onSimilarOfferClicked = {
                            onSimilarOfferClicked(it)
                        },
                    ),
                )
            }
        }
    }

    fun onAlternativesToggleClicked() {
        productAlternativesContentVisibility.set(!productAlternativesContentVisibility.get())
        if (productAlternativesContentVisibility.get()) {
            scrollToAlternativesObservable.value = true
        }
    }

    override fun onCleared() {
        super.onCleared()
        countDownTimerFlashSale?.cancel()
        compositeDisposable.clear()
        productQualificationViewModel.get()?.compositeDisposable?.clear()
        productAlternatives.get()?.dispose()
    }
}

@BindingAdapter("bindCellPromoAtTheMoment")
fun bindCellPromoAtTheMoment(view: View, viewModel: ProductDetailsViewModel) {
    (view as? ComposeView)?.setContent {
        if (CellProductRenderChooser.isProductCellRedesignEnabled) {
            MonInterTheme {
                val banner = viewModel.product.customBanner
                if (banner != null) {
                    ProductCellHighlightedBloc(
                        label = banner.title,
                        backgroundColor = banner.backgroundColor.toComposeColor(ItmColors.warningColor),
                        textColor = banner.textColor.toComposeColor(ItmColors.white),
                    )
                } else {
                    val highlightBenefit = viewModel.highlightBenefit.collectAsStateWithLifecycle()
                    val benefit = viewModel.product.benefit
                    FlashSaleBloc(highlightBenefit = highlightBenefit.value, benefit = benefit)
                }
            }
        }
    }
}

class QualityPictogramItemViewModel(
    layoutWeight: Float,
    picto: Pictogram,
    override val layout: Int = R.layout.quality_picto_item,
    override val variable: Int = BR.model,
) : AutobindedViewModel {
    val imageUrl = picto.imageUrl
    val pictogramWeightValue = layoutWeight
}

class SimilarOffersItemViewModel(
    private val androidResources: AndroidResources,
    val similarOffer: SimilarOffer,
    override val layout: Int = R.layout.similar_offer_market_place_item_view,
    override val variable: Int = BR.model,
    val onSimilarOfferClicked: (similarOffer: SimilarOffer) -> Unit,
) : AutobindedViewModel {
    val nameSeller = similarOffer.seller?.name ?: ""
    val ratingSeller = similarOffer.seller?.ratings?.rate?.let {
        it
    } ?: 0.0F
    val reviewsCountSeller = similarOffer.seller?.ratings?.reviewsCount?.let {
        "($it avis)"
    } ?: ""
    val price = similarOffer.price?.let {
        decoratePrice(
            price = it,
            locale = countryLocale,
            resources = androidResources,
            product = null,
        )
    } ?: ""

    var deliveryMention = similarOffer.delivery?.getLabel() ?: ""

    fun onClick() {
        onSimilarOfferClicked.invoke(similarOffer)
    }
}

fun Benefit?.getCountDownTimerFlashSale(
    flashSaleViewModel: FlashSaleViewModel,
    onFinished: () -> Unit,
    resources: AndroidResources,
    product: Product,
): CountDownTimer? {
    return this?.flashSale?.let {
        val needDays = it.type == PLUSIEURS_JOURS
        val endDate = if (needDays) {
            expirationDate
        } else {
            it.endCalendar
        }
        bindFlashSale(hide = {
            flashSaleViewModel.isFlashSale.set(false)
            flashSaleViewModel.flashSaleStockText.set("")
        }, show = {
            flashSaleViewModel.isFlashSale.set(true)
            flashSaleViewModel.flashSaleStockText.set(
                resources.getString(
                    R.string.flash_sale_stock,
                    product.stock,
                ),
            )
        }, update = {
            endDate?.let { zonedEndDate ->
                flashSaleViewModel.flashSaleChronoText.set(
                    formatFlashSaleRemainingTime(zonedEndDate, needDays, resources),
                )
            }
        }, expirationDate = expirationDate, flashSale = it, onFinished = {
            flashSaleViewModel.isFlashSale.set(false)
            onFinished.invoke()
        })
    }
}

data class AddToShoppingList(val product: Product, val productNutrition: ProductNutrition?)
data class AddToCartParams(
    val product: Product,
    val offerId: String?,
    val productNutrition: ProductNutrition?,
)

data class QuantityUpdateParams(
    val product: Product,
    val quantityIncrementCount: Int,
    val offerId: String?,
)

enum class TaxType(
    val title: Int,
    val message: Int,
    val action: ((Activity) -> Unit)?,
    val actionText: Int?,
) {
    DEEE(
        R.string.product_details_eco_participaiton_title,
        message = R.string.product_details_eco_participaiton_message,
        action = null,
        actionText = null,
    ),
    PRIVATE_COPY(
        title = R.string.product_details_private_copy_tax_title,
        message = R.string.product_details_private_copy_tax_message,
        action = {
            it.openCustomTab(BuildConfig.PRIVATE_TAX_REDIRECTION)
        },
        actionText = R.string.private_copy_tax_redirection,
    ),
}

data class ShopSpotLightUIData(
    val label: String,
    val shopId: String,
)
