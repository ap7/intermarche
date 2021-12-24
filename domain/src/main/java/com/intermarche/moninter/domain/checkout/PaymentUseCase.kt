package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.checkout.OrderPlacement.SmsInfos
import com.intermarche.moninter.domain.checkout.newcheckout.CustomerInfo
import com.intermarche.moninter.domain.checkout.newcheckout.OnlineOrderResponse
import com.intermarche.moninter.domain.checkout.newcheckout.OrderContractOffline
import com.intermarche.moninter.domain.checkout.newcheckout.OrderContractOnline
import com.intermarche.moninter.domain.checkout.newcheckout.OrderData
import com.intermarche.moninter.domain.checkout.newcheckout.OrderRepository
import com.intermarche.moninter.domain.checkout.newcheckout.getSuccessfulOrdersSellerIds
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProvider
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Completable
import io.reactivex.Single

class PaymentUseCase(
    private val userStoresManager: UserStoresManager,
    private val checkoutInfosRepository: CheckoutInfosRepository,
    private val orderRepository: OrderRepository,
    private val orderErrorMapper: ErrorMapper,
    private val shoppingCartRepository: ShoppingCartRepository,
    private val onlinePreferences: OnlinePreferences,
    private val checkoutLegacyRepo: CheckoutLegacyRepo
) {

    // Paiement en ligne
    fun placeOrderOnline(serviceProvider: ServiceProvider? = null): Single<out OrderContractOnline> {
        return if (FeatureFlippingConfig.isMkpV2Enabled()) {
            orderOnline()
        } else {
            orderOnlineLegacy(serviceProvider)
        }
    }

    // Paiement à la réception
    fun placeOrderOffline(
        serviceProvider: ServiceProvider? = null,
        isFallback: Boolean = false
    ): Single<out OrderContractOffline> {
        return if (FeatureFlippingConfig.isMkpV2Enabled()) {
            orderOffline(isFallback)
        } else {
            orderOfflineLegacy(serviceProvider)
        }.flatMap {
            deleteLocalSellerCarts()
                .toSingleDefault(it)
        }
    }

    private fun orderOnline(): Single<OnlineOrderResponse> {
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

    private fun orderOffline(isFallback: Boolean): Single<OrderData> {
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
        }
    }

    private fun orderOnlineLegacy(serviceProvider: ServiceProvider? = null): Single<OrderPaymentRedirection> {
        return getOrderResponseLegacy(serviceProvider).flatMap {
            Single.just(
                it.toOrderPaymentRedirection(
                    shoppingCartRepository.cartId,
                    shoppingCartRepository.getAll(ITM).toList()
                )
            )
        }.onErrorResumeNext {
            Single.error(orderErrorMapper.getErrorFromException(it))
        }
    }

    private fun orderOfflineLegacy(serviceProvider: ServiceProvider? = null): Single<OrderRecap> {
        return getOrderResponseLegacy(serviceProvider).flatMap {
            Single.just(
                it.toOrderRecap(
                    shoppingCartRepository.cartId,
                    shoppingCartRepository.getAll(ITM).toList()
                )
            )
        }.onErrorResumeNext {
            Single.error(orderErrorMapper.getErrorFromException(it))
        }
    }

    private fun getOrderResponseLegacy(serviceProvider: ServiceProvider?): Single<OrderResponseLegacy> {
        return getElementToInfoRequest().flatMap {
            checkoutLegacyRepo.placeOrder(
                checkoutInfosRepository.checkoutData.run {
                    getOrderPlacement(it.second.storeId, serviceProvider)
                },
                it.first, it.second
            )
                .map {
                    checkoutInfosRepository.setOrderRecap(null, it.orderNumber)
                    it
                }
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
        val sellerIds = if (FeatureFlippingConfig.isMkpV2Enabled()) {
            checkoutInfosRepository.checkoutData.orderRecap?.getSuccessfulOrdersSellerIds()
        } else {
            listOf(ITM_SELLER_ID)
        }
        return shoppingCartRepository.clearSellersCarts(sellerIds ?: emptyList())
    }

    private fun CheckoutData.getOrderPlacement(
        storeId: String,
        serviceProvider: ServiceProvider?
    ): OrderPlacement {
        return OrderPlacement(
            storeId = storeId,
            slotId = chosenSlotId ?: 0,
            smsInfos = SmsInfos(isDeliveryConfirmationOn, phoneNumber),
            deliveryMethod = getMethod()?.deliveryType ?: "",
            paymentType = paymentType!!,
            usingLoyalty = usedLoyalty,
            discountCode = usedDiscount?.code,
            paymentCard = paymentCard,
            idJackpotAccepted = onlinePreferences.getAnimationAcceptedId(),
            useCoupons = useVouchers ?: false,
            serviceProvider = serviceProvider,
            needBag = needBag
        )
    }

    internal fun OrderResponseLegacy.toOrderRecap(
        cartId: String?,
        cartItemsSnap: List<Item>
    ): OrderRecap {
        return OrderRecap(orderId = orderNumber!!, cartId = cartId, cartItemsSnap = cartItemsSnap)
    }

    internal fun OrderResponseLegacy.toOrderPaymentRedirection(
        cartId: String?,
        cartItemsSnap: List<Item>
    ) = OrderPaymentRedirection(url = orderUrl!!, cartItemsSnap = cartItemsSnap, cartId = cartId)
}
