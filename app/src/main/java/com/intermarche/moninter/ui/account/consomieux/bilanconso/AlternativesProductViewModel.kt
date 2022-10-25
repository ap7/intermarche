package com.intermarche.moninter.ui.account.consomieux.bilanconso

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.bilanconso.AlternativesProductSource
import com.intermarche.moninter.domain.bilanconso.AlternativesProductUseCase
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
            tagContext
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
                val trackingValue = if (it.isEmpty()) {
                    TagManager.SCREEN_REPORTS_DETAILS_PRODUCTS_ALT_0
                } else TagManager.SCREEN_REPORTS_DETAILS_PRODUCTS_ALT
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

    fun updateCellModel(eanProduct: String) {
        if (mainProduct.value?.product?.idProduit == eanProduct) {
            mainProduct.value?.let {
                mainProduct.value = createCellModel(it.product)
            }
        } else {
            listCellProductsAlternatives.value?.toMutableList()?.let { list ->
                list.indexOfFirst {
                    it.product.idProduit == eanProduct
                }.takeIf {
                    it != -1
                }?.let { indexUpdated ->
                    list[indexUpdated] = createCellModel(list[indexUpdated].product)
                    listCellProductsAlternatives.value = list.toList()
                }
            }
        }
    }

    private fun createCellModel(product: Product): CellProductModel {
        return product.toCellModel(
            shoppingCart[product.getIdProduct()],
            countryLocale,
            resources
        )
    }

    fun isUserSignedIn() = userSession.isSignedIn()

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }
}
