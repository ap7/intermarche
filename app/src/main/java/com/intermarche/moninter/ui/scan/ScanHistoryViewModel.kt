package com.intermarche.moninter.ui.scan

import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.scan.ScanHistoryUseCase
import com.intermarche.moninter.domain.remoteParams.RemoteParamsUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import com.intermarche.moninter.utils.countryLocale
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

class ScanHistoryViewModelFactory(
    private val scanHistoryUseCase: ScanHistoryUseCase,
    private val shoppingCart: ShoppingCart,
    private val resources: AndroidResources,
    private val userSession: UserSession,
    private val tagContext: TagContext,
    private val remoteParamsUseCase: RemoteParamsUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ScanHistoryViewModel(
            scanHistoryUseCase,
            shoppingCart,
            resources,
            userSession,
            tagContext,
            remoteParamsUseCase
        ) as T
    }
}

class ScanHistoryViewModel(
    private val scanHistoryUseCase: ScanHistoryUseCase,
    shoppingCart: ShoppingCart,
    private val resources: AndroidResources,
    userSession: UserSession,
    tagContext: TagContext,
    remoteParamsUseCase: RemoteParamsUseCase
) : QuantityUpdateViewModel(shoppingCart, userSession, tagContext, remoteParamsUseCase),
    LifecycleObserver {

    private val compositeDisposable = CompositeDisposable()

    val listCellProductsScanned = MutableLiveData<List<CellProductModel>>()
    val loading = MutableLiveData(true)
    var listProductDetails: ArrayList<ProductDetails>? = null

    init {
        observeCartUpdates()
    }

    fun getAllProductDetailsFromLastScanned() {
        scanHistoryUseCase
            .getScannedProductsDetails()?.apply {
                compositeDisposable += this.subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .doFinally {
                        loading.value = false
                    }
                    .subscribe({ listProducts ->
                        listProductDetails = arrayListOf()
                        listProductDetails?.addAll(listProducts)
                        listCellProductsScanned.value = mapProductsToCellModel()
                    }, {
                        Timber.d("Error while fetching scanned products")
                        listCellProductsScanned.value = arrayListOf()
                    })
            }
    }

    fun isUserSignedIn() = userSession.isSignedIn()

    fun deleteEan(ean: String) {
        listProductDetails?.firstOrNull { it.product.idProduit == ean }?.let {
            listProductDetails?.remove(it)
        }
        listCellProductsScanned.value =
            listCellProductsScanned.value?.filter { it.product.idProduit != ean }?.toMutableList()
                ?: arrayListOf()
        scanHistoryUseCase.deleteEan(ean)
    }

    fun deleteAllEans() {
        scanHistoryUseCase.resetEans()
        getAllProductDetailsFromLastScanned()
    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

    private fun observeCartUpdates() {
        compositeDisposable += shoppingCart.observeChanges(CartType.ALL)
            .distinctUntilChanged()
            .map {
                mapProductsToCellModel()
            }.observeOn(ItmSchedulers.mainThread())
            .subscribe({
                listCellProductsScanned.value = it
            }, {
                Timber.e(it.toString())
            })
    }

    private fun mapProductsToCellModel(): List<CellProductModel> {
        return listProductDetails?.map { detail ->
            detail.product.toCellModel(
                shoppingCart[detail.product.getIdProduct()],
                countryLocale,
                resources
            )
        } ?: arrayListOf()
    }
}
