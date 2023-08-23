package com.intermarche.moninter.ui.account.consomieux.bilanconso

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.analytics.SCREEN_REPORTS_DETAILS_PRODUCTS_ALT
import com.intermarche.moninter.analytics.SCREEN_REPORTS_DETAILS_PRODUCTS_ALT_0
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.bilanconso.AlternativesProductSource
import com.intermarche.moninter.domain.bilanconso.AlternativesProductUseCase
import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import com.intermarche.moninter.utils.countryLocale
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

class AlternativesProductViewModelFactory(
    private val useCase: AlternativesProductUseCase,
    private val shoppingCart: ShoppingCart,
    private val resources: AndroidResources,
    private val userSession: UserSession,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    private val tagContext: TagContext,
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AlternativesProductViewModel(
            useCase,
            shoppingCart,
            resources,
            userSession,
            quantityUpdateUseCase,
            tagContext,
        ) as T
    }
}

class AlternativesProductViewModel(
    private val useCase: AlternativesProductUseCase,
    private val shoppingCart: ShoppingCart,
    private val resources: AndroidResources,
    private val userSession: UserSession,
    quantityUpdateUseCase: QuantityUpdateUseCase,
    tagContext: TagContext,
) : QuantityUpdateViewModel(quantityUpdateUseCase, tagContext) {

    private val compositeDisposable = CompositeDisposable()

    val mainProduct = MutableLiveData<CellProductModel>()
    val listCellProductsAlternatives = MutableLiveData<List<CellProductModel>?>()
    val loading = MutableLiveData(true)
    val error = MutableLiveData<Throwable?>()

    val trackingScreen: MutableLiveData<String> = MutableLiveData()

    private var listProducts: List<Product> = emptyList()

    init {
        observeShoppingCartChange()
    }

    fun getAlternativesFromProduct(product: Product?, source: AlternativesProductSource?) {
        product?.let {
            mainProduct.value = createCellModel(it)
            getProperAlternativesSource(it, source)
        }
    }

    private fun getProperAlternativesSource(product: Product, source: AlternativesProductSource?) {
        val request = useCase.getAlternatives(source, product.idProduit)

        request?.subscribeOn(ItmSchedulers.io())?.observeOn(ItmSchedulers.mainThread())
            ?.doOnSubscribe {
                loading.value = true
            }
            ?.doFinally {
                loading.value = false
            }
            ?.subscribe({
                listProducts = it
                val trackingValue = if (it.isEmpty()) {
                    SCREEN_REPORTS_DETAILS_PRODUCTS_ALT_0
                } else {
                    SCREEN_REPORTS_DETAILS_PRODUCTS_ALT
                }
                trackingScreen.postValue(trackingValue)

                listCellProductsAlternatives.value = it.map { alternative ->
                    createCellModel(alternative)
                }
            }, {
                Timber.e("Error while fetching alternatives")
                listCellProductsAlternatives.value = null
                error.value = it
            })?.let {
                compositeDisposable += it
            }
    }

    private fun observeShoppingCartChange() {
        compositeDisposable.add(
            shoppingCart.observeChanges(CartType.ITM)
                .distinctUntilChanged()
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    mainProduct.value?.let {
                        mainProduct.postValue(createCellModel(it.product))
                    }
                    listCellProductsAlternatives.postValue(
                        listProducts.map { alternative ->
                            createCellModel(alternative)
                        },
                    )
                }, {
                }),
        )
    }

    private fun createCellModel(product: Product): CellProductModel {
        return product.toCellModel(
            shoppingCart[product.getIdProduct()],
            countryLocale,
            resources,
        )
    }

    fun isUserSignedIn() = userSession.isSignedIn()

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }
}
