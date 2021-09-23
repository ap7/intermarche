package com.intermarche.moninter.ui.account.consomieux.bilanconso

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.bilanconso.AlternativesProductSource
import com.intermarche.moninter.domain.bilanconso.AlternativesProductUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.remoteParams.RemoteParamsUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import java.util.*

class AlternativesProductViewModelFactory(
        private val useCase: AlternativesProductUseCase,
        private val shoppingCart: ShoppingCart,
        private val resources: AndroidResources,
        private val userSession: UserSession,
        private val tagContext: TagContext,
        private val remoteParamsUseCase: RemoteParamsUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return AlternativesProductViewModel(useCase, shoppingCart, resources, userSession, tagContext, remoteParamsUseCase) as T
    }
}

class AlternativesProductViewModel(
        private val useCase: AlternativesProductUseCase,
        shoppingCart: ShoppingCart,
        private val resources: AndroidResources,
        userSession: UserSession,
        tagContext: TagContext,
        remoteParamsUseCase: RemoteParamsUseCase
) : QuantityUpdateViewModel(shoppingCart, userSession, tagContext, remoteParamsUseCase) {

    private val compositeDisposable = CompositeDisposable()

    lateinit var mainProduct: CellProductModel
    val listCellProductsAlternatives = mutableStateListOf<CellProductModel>()
    val loading = MutableLiveData(true)

    fun getAlternativesFromProduct(product: Product?, source: AlternativesProductSource?) {
        product?.let {
            mainProduct = createCellModel(it)
            getProperAlternativesSource(it, source)
        }
    }

    private fun getProperAlternativesSource(product: Product, source: AlternativesProductSource?) {
        val request = useCase.getAlternatives(source, product.idProduit)

        listCellProductsAlternatives.clear()
        request?.subscribeOn(ItmSchedulers.io())?.observeOn(ItmSchedulers.mainThread())
                ?.doFinally {
                    loading.value = false
                }
                ?.subscribe({
                    listCellProductsAlternatives.addAll(it.map { alternative ->
                        createCellModel(alternative)
                    })
                }, {
                    Timber.e("Error while fetching alternatives")
                })?.let {
                    compositeDisposable += it
                }
    }

    fun updateCellModel(eanProduct: String) {
        listCellProductsAlternatives.indexOfFirst {
            it.product.idProduit == eanProduct
        }.takeIf {
            it != -1
        }?.let { indexUpdated ->
            listCellProductsAlternatives[indexUpdated] = createCellModel(listCellProductsAlternatives[indexUpdated].product)
        }
    }

    private fun createCellModel(product: Product): CellProductModel {
        return product.toCellModel(
                shoppingCart[product.getIdProduct()],
                Locale.getDefault(),
                resources
        )
    }

    fun isUserSignedIn() = userSession.isSignedIn()

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

}


