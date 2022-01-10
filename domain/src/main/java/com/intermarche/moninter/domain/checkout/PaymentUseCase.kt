package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Completable
import io.reactivex.Single

class PaymentUseCase(
    private val userStoresManager: UserStoresManager,
    private val checkoutInfosRepository: CheckoutInfosRepository,
    private val orderRepository: OrderRepository,
    private val orderErrorMapper: ErrorMapper,
    private val shoppingCartRepository: ShoppingCartRepository,
    private val onlinePreferences: OnlinePreferences
) {

    // Paiement en ligne
    fun placeOrderOnline(): Single<OnlineOrderResponse> {
        return getElementToInfoRequest().flatMap {
            orderRepository.placeOrder(it.second, checkoutInfosRepository.checkoutData, it.first)
                .flatMap { response ->
                    if (response.isValidOnline()) {
                        Single.just(OnlineOrderResponse(response.paymentType!!, response.url!!))
                    } else {
                        Single.error(Exception("Parsing error: response does not match online payment expectations"))
                    }
                }
        }.onErrorResumeNext {
            Single.error(orderErrorMapper.getErrorFromException(it))
        }
    }

    // Paiement à la réception
    fun placeOrderOffline(isFallback: Boolean = false): Single<OrderData> {
        return getElementToInfoRequest().flatMap {
            orderRepository.placeOrder(
                it.second,
                checkoutInfosRepository.checkoutData,
                it.first,
                isFallback
            ).flatMap { response ->
                if (response.isValidOffline()) {
                    val orderRecap = OrderData(
                        response.amount,
                        response.billingAddress,
                        response.id,
                        response.orders,
                        response.shippingAddress,
                        response.smsInfos,
                        response.valuations,
                        response.paymentType
                    )
                    checkoutInfosRepository.setOrderRecap(orderRecap)
                    Single.just(orderRecap)
                } else {
                    Single.error(Exception("Parsing error: response does not match offline payment expectations"))
                }
            }
        }.onErrorResumeNext {
            Single.error(orderErrorMapper.getErrorFromException(it))
        }.flatMap {
            deleteLocalSellerCarts()
                .toSingleDefault(it)
        }
    }

    private fun getCustomerInfo(customerId: String, storeId: String): CustomerInfo {
        val firstName = onlinePreferences.getAccount()?.firstName
        val lastName = onlinePreferences.getAccount()?.lastName
        val email = onlinePreferences.getAccount()?.email
        val civility = onlinePreferences.getAccount()?.gender?.value?.toString()
        return CustomerInfo(customerId, storeId, firstName, lastName, email, civility)
    }

    private fun getElementToInfoRequest(): Single<Pair<CartSnapshot, CustomerInfo>> {
        val customerId = onlinePreferences.getAuthProfile()?.accountId
        return if (customerId.isNullOrBlank()) {
            Single.error(Throwable("no account found"))
        } else {
            shoppingCartRepository.getElementsForSync(true)
                .flatMap { element ->
                    userStoresManager.getStoreOrError().flatMap { store ->
                        if (element.snapshot == null) {
                            Single.error<Pair<CartSnapshot, CustomerInfo>>(Exception("Snapshot not found"))
                        } else {
                            Single.just(element.snapshot to getCustomerInfo(customerId, store.id))
                        }
                    }
                }
        }
    }

    private fun deleteLocalSellerCarts(): Completable {
        val sellerIds =
            checkoutInfosRepository.checkoutData.orderRecap?.getSuccessfulOrdersSellerIds()
        return shoppingCartRepository.clearSellersCarts(sellerIds ?: emptyList())
    }
}
