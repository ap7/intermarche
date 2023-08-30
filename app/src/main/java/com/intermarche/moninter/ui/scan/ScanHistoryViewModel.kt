package com.intermarche.moninter.ui.scan

import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.core.analytics.TagContext
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.scan.ScanHistoryUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import com.intermarche.moninter.utils.countryLocale
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import timber.log.Timber

class ScanHistoryViewModelFactory(
    private val scanHistoryUseCase: ScanHistoryUseCase,
    private val shoppingCart: ShoppingCart,
    private val resources: AndroidResources,
    private val userSession: UserSession,
    private val tagContext: TagContext,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ScanHistoryViewModel(
            scanHistoryUseCase,
            shoppingCart,
            resources,
            userSession,
            tagContext,
            quantityUpdateUseCase,
        ) as T
    }
}

class ScanHistoryViewModel(
    private val scanHistoryUseCase: ScanHistoryUseCase,
    private val shoppingCart: ShoppingCart,
    private val resources: AndroidResources,
    private val userSession: UserSession,
    tagContext: TagContext,
    quantityUpdateUseCase: QuantityUpdateUseCase,
) : QuantityUpdateViewModel(quantityUpdateUseCase, tagContext),
    LifecycleObserver {

    private val compositeDisposable = CompositeDisposable()

    val listCellProductsScanned = MutableStateFlow<List<CellProductModel>?>(null)
    val loading = MutableLiveData(true)
    var listProductDetails: ArrayList<Product> = arrayListOf()

    init {
        observeCartUpdates()
        getAllProductDetailsFromLastScanned()
    }

    private fun getAllProductDetailsFromLastScanned() {
        compositeDisposable += scanHistoryUseCase
            .getScannedProductsDetails().subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .doFinally {
                loading.value = false
            }
            .subscribe({ listProducts ->
                listProductDetails.clear()
                listProductDetails.addAll(listProducts)
                listCellProductsScanned.update { mapProductsToCellModel() }
            }, {
                Timber.d("Error while fetching scanned products")
                listProductDetails.clear()
                listCellProductsScanned.update {
                    arrayListOf()
                }
            })
    }

    fun isUserSignedIn() = userSession.isSignedIn()

    fun deleteEan(ean: String) {
        listProductDetails.removeAll { it.idProduit == ean }
        listCellProductsScanned.update { list ->
            list?.filter { it.product.idProduit != ean }
        }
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
        return listProductDetails.map { detail ->
            detail.toCellModel(
                shoppingCart[detail.getIdProduct()],
                countryLocale,
                resources,
            )
        }
    }
}
