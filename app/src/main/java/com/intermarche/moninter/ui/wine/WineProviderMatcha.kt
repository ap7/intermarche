package com.intermarche.moninter.ui.wine

import android.content.Context
import androidx.annotation.Keep
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.coroutineScope
import com.intermarche.moninter.analytics.OrderPurchaseTag
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.wine.matcha.configuration.MatchaRemoteConfigRepository
import com.intermarche.moninter.ui.wine.matcha.data.MatchaShelfItem
import com.intermarche.moninter.utils.runSuspendCatching
import com.matcha.advisor.BeverageWorld
import com.matcha.advisor.BeverageWorld.BEER
import com.matcha.advisor.BeverageWorld.SPIRIT
import com.matcha.advisor.BeverageWorld.WINE
import com.matcha.advisor.ClientKartData
import com.matcha.advisor.Environment
import com.matcha.advisor.KartProduct
import com.matcha.advisor.Language
import com.matcha.advisor.MatchaAdvisor
import com.matcha.advisor.MatchaConfiguration
import com.matcha.advisor.PurchaseObject
import io.reactivex.disposables.CompositeDisposable
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await
import kotlinx.coroutines.withContext

@Suppress("LongParameterList")
class WineProviderMatcha(
    val context: Context,
    val userStoresManager: UserStoresManager,
    val configRepository: MatchaRemoteConfigRepository,
    val productSearchRepository: ProductSearchRepository,
    val quantityUpdateUseCase: QuantityUpdateUseCase,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val uiDispatcher: CoroutineDispatcher = Dispatchers.Main,
    private val scope: CoroutineScope = ProcessLifecycleOwner.get().lifecycle.coroutineScope
) : WinePartnerProvider,
    DefaultLifecycleObserver {
    companion object {
        @SuppressWarnings("MaxLineLength")
        const val MATCHA_CLIENT_ID =
            "0a6b7e165c9b2e46fe0459c2be5baebe0146f0bba8181aa24fad2b3a22ccc89f24172dc2f0c261554d73ff9ffc0774c7c72ee65923af70a02c2df374a2851f9fde4473"
    }

    private val compositeDisposable = CompositeDisposable()
    private var storeId: String = ""
    private var isInitialized = false
    private val isWineProviderEnabled by lazy { FeatureFlippingConfig.isMatchaWineEnabled() }
    private val environment: Environment by lazy {
//        when (BuildConfig.BUILD_TYPE) {
//            "rc" -> Environment.PREPROD
//            "debug" -> Environment.DEV
//            else -> Environment.PROD
//        }
        Environment.PROD
    }

    init {
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    override fun onStart(owner: LifecycleOwner) {
        super.onStart(owner)
        if (!isInitialized && isWineProviderEnabled) {
            compositeDisposable.add(
                userStoresManager.observeStoreStatusSafe()
                    .distinctUntilChanged()
                    .filter {
                        it.isPresent && it.get().store.eCommerceIsAvailable()
                    }.map {
                        it.get().store.id
                    }.observeOn(ItmSchedulers.io())
                    .subscribeOn(ItmSchedulers.io())
                    .subscribe({
                        storeId = it
                        setUpSDK(it)
                        isInitialized = true
                    }, {
                        CrashlyticsExceptionReporter.reportNotFatalException(
                            MatchaSetUpError(cause = it)
                        )
                    })
            )
        }
    }

    private fun setUpSDK(storeId: String, beverageWorld: BeverageWorld = WINE) {
        if (storeId.isNotBlank()) {
            val configuration = MatchaConfiguration.build {
                setClientId(MATCHA_CLIENT_ID)
                setAutoCloseWebView(false)
                setShopId(storeId)
                setEnvironment(environment)
                setLanguage(Language.FR)
                setBeverageWorld(beverageWorld)
                setOnPurchase { purchaseObject: PurchaseObject ->
                    val addProductsRequest =
                        purchaseObject.purchasedProducts.mapNotNull {
                            val productEan = it.product.id
                            val quantity = it.count
                            if (productEan.isNullOrBlank() || quantity < 1) {
                                null
                            } else {
                                AddProductRequest(
                                    productId = productEan,
                                    quantity = quantity
                                )
                            }
                        }
                    addProductsRequest.takeUnless { it.isEmpty() }?.let { eanList ->
                        handleAddProductsRequest(eanList)
                    }
                }
            }
            MatchaAdvisor.setup(configuration)
        }
    }

    private fun handleAddProductsRequest(productToAddList: List<AddProductRequest>) {
        scope.launch(backgroundDispatcher) {
            runSuspendCatching {
                runSuspendCatching {
                    productSearchRepository.getProductsByEans(
                        storeId = storeId,
                        eanList = productToAddList.map { it.productId }
                    ).await()
                }.getOrNull()?.let { products ->
                    val addProducts = products.filter { it.isAvailable }.mapNotNull { product ->
                        val quantity =
                            productToAddList.find { it.productId == product.idProduit }?.quantity
                        quantity?.takeIf { it > 0 }?.let {
                            product to quantity
                        }
                    }
                    if (addProducts.isNotEmpty()) {
                        quantityUpdateUseCase.addAllToCart(addProducts)
                    }
                }
            }.onFailure {
                CrashlyticsExceptionReporter.reportNotFatalException(
                    MatchaAddToCartError(cause = it)
                )
            }
        }
    }

    override val backNavigationResultFlow: SharedFlow<Boolean>
        get() = if (isWineProviderEnabled) {
            MatchaAdvisor.backNavigationResultFlow
        } else {
            MutableSharedFlow<Boolean>().also {
                scope.launch {
                    it.emit(true)
                }
            }
        }

    override fun fetchWineProposal(
        idCategory: String?,
        idFamille: String?,
        idShop: String?
    ): WineShelfItem? = runCatching {
        if (isWineProviderEnabled) {
            val matchaConfigItem = configRepository.matchaSelfConfiguration.selfList.find {
                val id = it.shelfId
                id == idCategory || id == idFamille || id == idShop
            }
            matchaConfigItem.toDomain()
        } else {
            null
        }
    }.onFailure {
        CrashlyticsExceptionReporter.reportNotFatalException(
            MatchaUnhandledError(
                message = this@WineProviderMatcha::fetchWineProposal.name,
                cause = it
            )
        )
    }.getOrNull()

    override fun trackWineProposalImpression() {
        runCatching {
            MatchaAdvisor.advisorLauncherDisplayed(context)
        }.onFailure {
            CrashlyticsExceptionReporter.reportNotFatalException(
                MatchaUnhandledError(
                    message = this@WineProviderMatcha::trackWineProposalImpression.name,
                    cause = it
                )
            )
        }
    }

    override fun trackPurchaseEnds(orderPurchaseTag: OrderPurchaseTag) {
        if (isWineProviderEnabled) {
            scope.launch(backgroundDispatcher) {
                runSuspendCatching {
                    orderPurchaseTag.toClientKartData().takeIf { it.kartProducts.isNotEmpty() }
                        ?.let { data ->
                            withContext(uiDispatcher) {
                                MatchaAdvisor.trackShoppingCart(context, data)
                            }
                        }
                }.onFailure {
                    CrashlyticsExceptionReporter.reportNotFatalException(
                        MatchaTrackShoppingCartError(cause = it)
                    )
                }
            }
        }
    }

    override fun updateCurrentItem(configWorld: WineShelfItem, container: ComposeView) {
        runCatching {
            if (isWineProviderEnabled) {
                val matchaConfigItem = configRepository.matchaSelfConfiguration.selfList.find {
                    configWorld.shelfId == it.shelfId
                }
                if (matchaConfigItem != null && storeId.isNotBlank()) {
                    setUpSDK(storeId, matchaConfigItem.type)
                    MatchaAdvisor.openAdvisor(containerView = container)
                }
            }
        }.onFailure {
            CrashlyticsExceptionReporter.reportNotFatalException(
                MatchaUnhandledError(
                    message = this@WineProviderMatcha::updateCurrentItem.name,
                    cause = it
                )
            )
        }
    }

    override fun navigateBack() {
        runCatching {
            if (isWineProviderEnabled) {
                MatchaAdvisor.navigateBack()
            }
        }.onFailure {
            CrashlyticsExceptionReporter.reportNotFatalException(
                MatchaUnhandledError(
                    message = this@WineProviderMatcha::navigateBack.name,
                    cause = it
                )
            )
        }
    }

    override fun onStop(owner: LifecycleOwner) {
        super.onStop(owner)
        compositeDisposable.clear()
    }
}

private fun MatchaShelfItem?.toDomain(): WineShelfItem? = this?.let {
    WineShelfItem(shelfId = it.shelfId, it.type.toDomain())
}

private fun BeverageWorld.toDomain(): BeverageConfigWorld = when (this) {
    BEER -> BeverageConfigWorld.BEER
    SPIRIT -> BeverageConfigWorld.SPIRIT
    WINE -> BeverageConfigWorld.WINE
}

private data class AddProductRequest(val quantity: Int, val productId: String)

private fun OrderPurchaseTag.toClientKartData(): ClientKartData {
    val products = this.shoppingCartItems.mapNotNull {
        runCatching {
            KartProduct(
                id = it.product.idProduit,
                price = it.price.toFloat(),
                count = it.quantityIncrementCount,
                name = it.product.label,
                category = it.product.category.orEmpty()
            )
        }.getOrNull()
    }
    return ClientKartData(orderId = this.orderId.orEmpty(), kartProducts = products, kartId = "")
}

@Keep
private class MatchaTrackShoppingCartError(message: String? = null, cause: Throwable? = null) :
    Throwable(message = message, cause = cause)

@Keep
private class MatchaSetUpError(message: String? = null, cause: Throwable? = null) :
    Throwable(message = message, cause = cause)

@Keep
private class MatchaAddToCartError(message: String? = null, cause: Throwable? = null) :
    Throwable(message = message, cause = cause)

@Keep
private class MatchaUnhandledError(message: String? = null, cause: Throwable? = null) :
    Throwable(message = message, cause = cause)
