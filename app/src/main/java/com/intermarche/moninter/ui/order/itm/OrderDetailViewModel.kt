package com.intermarche.moninter.ui.order.itm

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.order.ItmOrdersUseCase
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.computePrice
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.round
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.State
import io.reactivex.Completable
import io.reactivex.Observable
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class OrderDetailViewModel(
    private val itmOrdersUseCase: ItmOrdersUseCase,
    private val userStoresManager: UserStoresManager,
    val quantityUpdateUseCase: QuantityUpdateUseCase,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _state = MutableLiveData<State<OrderPlaced>>()
    var state = _state

    private var fullScreenWasShown = false

    fun cancelOrder(orderNumber: String): Completable = itmOrdersUseCase.cancelOrder(orderNumber)

    fun fetchOrderDetails(orderId: String) {
        viewModelScope.launch(backgroundDispatcher) {
            _state.postValue(State.Loading())
            itmOrdersUseCase.getOrderDetail(orderId)
                .onSuccess { orderDetail ->
                    _state.postValue(State.Success(orderDetail))
                }.onFailure {
                    _state.postValue(State.Error(it))
                }
        }
    }

    fun shouldShowFullScreenBarcodeOnCreate(isLandscape: Boolean): Boolean = when {
        !isLandscape -> false
        fullScreenWasShown -> false
        else -> true
    }.also { fullScreenWasShown = it }

    fun getAvailableProductsNumber(order: OrderPlaced): Observable<Int> {
        val availableItemsCount = order.items.filter {
            it.product?.let { product ->
                product.isAvailable && (product.isAvailableInStore ?: false)
            } ?: false
        }.count()

        return Observable.create {
            it.onNext(availableItemsCount)
        }
    }

    fun getAvailableProductsTotalPrice(order: OrderPlaced): Observable<Double> {
        val totalAvailableProductsPrice = order.items.filter {
            it.product?.let { product ->
                product.isAvailable && (product.isAvailableInStore ?: false)
            } ?: false
        }.map {
            it.product!!.computePrice(it.quantityIncrementCount)
        }.sum()

        return Observable.create {
            it.onNext(totalAvailableProductsPrice.round())
        }
    }

    /**
     * True if Store proposes Ecommerce services else False for "carrelage"
     */
    fun isEcommerceAvailable(): Observable<Boolean> {
        return userStoresManager.observeStoreStatus()
            .map {
                if (it is StorePresent) {
                    it.store.eCommerceIsAvailable()
                } else false
            }
            .observeOn(ItmSchedulers.mainThread())
            .subscribeOn(ItmSchedulers.io())
    }

    fun reorder(order: OrderPlaced): List<Pair<Product, Int>> {
        // Insert quantity events into database
        val ordersToAdd = order.items.mapNotNull { item ->
            item.product?.let {
                it to item.quantityIncrementCount
            }
        }

        viewModelScope.launch(Dispatchers.IO) {
            quantityUpdateUseCase.addAllToCart(ordersToAdd)
        }
        return ordersToAdd
    }
}
