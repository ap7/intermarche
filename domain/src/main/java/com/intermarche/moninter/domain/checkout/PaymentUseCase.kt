package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.user.UserStoresManager
import kotlinx.coroutines.rx2.await

class PaymentUseCase(
    private val userStoresManager: UserStoresManager,
    private val checkoutInfosRepository: CheckoutInfosRepository,
    private val orderRepository: OrderRepository,
    private val shoppingCartRepository: ShoppingCartRepository,
    private val onlinePreferences: OnlinePreferences
) {
    suspend fun placeOrderOffline(isExceptionalFallback: Boolean? = null): Result<Unit> {
        return getElementToInfoRequest()?.let { (cartSnapshot, customerInfo) ->
            orderRepository.offlineOrder(
                customerInfo,
                checkoutInfosRepository.checkoutData,
                cartSnapshot,
                isExceptionalFallback
            ).mapCatching { response ->
                setOrderRecap(response)
                deleteLocalSellerCarts()
            }.mapCatching { }
        } ?: Result.failure(Throwable("no account found"))
    }

    suspend fun placeOrderOnline(isRetry: Boolean = false): Result<String> {
        return getElementToInfoRequest()?.let { (cartSnapshot, customerInfo) ->
            orderRepository.onlineOrder(
                customerInfo,
                checkoutInfosRepository.checkoutData,
                cartSnapshot,
                isRetry
            )
        } ?: Result.failure(Throwable("no account found"))
    }

    suspend fun validateOrder(token: String, isRetry: Boolean = false): Result<Unit> {
        // If we already call validateOrder and received the validation, continue.
        if (checkoutInfosRepository.hasOrderRecap()) {
            return Result.success(Unit)
        }

        return onlinePreferences.getAuthProfile()?.accountId?.let { rcId ->
            orderRepository.validateOrder(token, rcId, isRetry)
                .mapCatching { response ->
                    setOrderRecap(response)
                    deleteLocalSellerCarts()
                }
        } ?: Result.failure(Throwable("no account found"))
    }

    private fun setOrderRecap(orderResponse: OrderResponse) {
        val orderData: OrderData
        orderResponse.apply {
            val paymentOption = checkoutInfosRepository.checkoutData.getMethod()?.let {
                deliveryMethod ->
                deliveryMethod.paymentsList.find { it.type == paymentType }
                    ?: deliveryMethod.exceptionalPayments?.find { it.type == paymentType }
            } ?: DeliveryMethod.PaymentOption(
                type = DeliveryMethod.PaymentOption.Type.ONLINE, methods = emptyList()
            )

            orderData = OrderData(
                amount = amount,
                billingAddress = billingAddress,
                id = id,
                orders = orders,
                shippingAddress = shippingAddress,
                smsInfos = smsInfos,
                valuations = valuations,
                paymentOption = paymentOption
            )
        }
        checkoutInfosRepository.setOrderRecap(orderData)
    }

    private fun getCustomerInfo(customerId: String, storeId: String): CustomerInfo {
        val firstName = onlinePreferences.getAccount()?.firstName
        val lastName = onlinePreferences.getAccount()?.lastName
        val email = onlinePreferences.getAccount()?.email
        val civility = onlinePreferences.getAccount()?.gender?.value?.toString()
        return CustomerInfo(customerId, storeId, firstName, lastName, email, civility)
    }

    private suspend fun getElementToInfoRequest(): Pair<CartSnapshot, CustomerInfo>? {
        val customerId = onlinePreferences.getAuthProfile()?.accountId

        val element = shoppingCartRepository.getElementsForSync(true).await()
        val store = userStoresManager.getStoreOrError().await()

        return if (element.snapshot == null || customerId == null) null
        else element.snapshot to getCustomerInfo(customerId, store.id)
    }

    /**
     * Finalise payment for PayBox scenario.
     */
    suspend fun orderWasPaid(orderResponse: OrderResponse) {
        setOrderRecap(orderResponse)
        deleteLocalSellerCarts()
    }

    val valuations get() = checkoutInfosRepository.checkoutData.deliveries.valuations

    fun getAccountId(): String? {
        return onlinePreferences.getAuthProfile()?.accountId
    }

    private suspend fun deleteLocalSellerCarts() {
        val sellerIds =
            checkoutInfosRepository.checkoutData.orderRecap?.getSuccessfulOrdersSellerIds()
        shoppingCartRepository.clearSellersCarts(sellerIds ?: emptyList()).await()
    }
}
