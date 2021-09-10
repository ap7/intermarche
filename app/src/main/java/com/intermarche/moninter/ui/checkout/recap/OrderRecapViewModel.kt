package com.intermarche.moninter.ui.checkout.recap

import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.library.baseAdapters.BR
import androidx.lifecycle.Lifecycle.Event.ON_CREATE
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.data.advertisement.AdClickAction
import com.intermarche.moninter.data.advertisement.AdPartner.LUCKY_CART_GAME
import com.intermarche.moninter.data.advertisement.AdsFactory
import com.intermarche.moninter.data.advertisement.Banner
import com.intermarche.moninter.data.advertisement.OnAdClickListener
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.cart.CartType.MKP
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.cart.toPreOrderStatus
import com.intermarche.moninter.domain.checkout.CheckoutAddressesUseCase
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.checkout.InvalidateCacheAfterOrderUseCase
import com.intermarche.moninter.domain.checkout.OrderRecapUseCase
import com.intermarche.moninter.domain.checkout.PaymentMethodUseCase
import com.intermarche.moninter.domain.checkout.RecapUseCase
import com.intermarche.moninter.domain.checkout.TotalCommandUseCase
import com.intermarche.moninter.domain.checkout.UseItmReductionsUseCase
import com.intermarche.moninter.domain.checkout.newcheckout.OrderData
import com.intermarche.moninter.domain.checkout.newcheckout.OrderResponse
import com.intermarche.moninter.domain.checkout.newcheckout.OrderResponse.OrderStatus.SENT_BO
import com.intermarche.moninter.domain.checkout.newcheckout.OrderResponse.OrderStatus.SENT_BO_FAILED
import com.intermarche.moninter.domain.checkout.newcheckout.OrderResponse.OrderStatus.SENT_BO_TIMEOUT
import com.intermarche.moninter.domain.checkout.newcheckout.getItmOrder
import com.intermarche.moninter.domain.checkout.newcheckout.isDriveMode
import com.intermarche.moninter.domain.checkout.newcheckout.isShippingMode
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.shopAnimations.GetOrderRecapAnimationsInteractor
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationActionType.URL
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationImageType.FOREGROUND
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.cart.toUiCartBenefits
import com.intermarche.moninter.domain.checkout.ShoppingCartSummary
import com.intermarche.moninter.domain.recommendation.RecommendationUseCase
import com.intermarche.moninter.ui.checkout.payment.PaymentDetailsViewModel
import com.intermarche.moninter.ui.checkout.recap.CartOrdersStatus.FAIL
import com.intermarche.moninter.ui.checkout.recap.CartOrdersStatus.PARTIAL
import com.intermarche.moninter.ui.checkout.recap.CartOrdersStatus.SUCCESS
import com.intermarche.moninter.ui.checkout.recap.CartOrdersStatus.TIMEOUT
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.widget.ItemSeparatorViewModel
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.android.toHtmlSpanned
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.functions.BiFunction
import timber.log.Timber
import java.util.Locale
import java.util.concurrent.TimeUnit.MILLISECONDS

class OrderRecapViewModel(private val invalidateCacheAfterOrderUseCase: InvalidateCacheAfterOrderUseCase,
                          private val adsFactory: AdsFactory,
                          val orderRecapUseCase: OrderRecapUseCase,
                          val shoppingCartSummary: ShoppingCartSummary,
                          val shoppingCart: ShoppingCart,
                          private val orderRecapAnimationsInteractor: GetOrderRecapAnimationsInteractor,
                          val userStoresManager: UserStoresManager,
                          val orderTotalCommandUseCase: TotalCommandUseCase,
                          val chooseDeliveryUseCase: ChooseDeliveryUseCase,
                          val paymentMethodUseCase: PaymentMethodUseCase,
                          val itmReductionsUseCase: UseItmReductionsUseCase,
                          private val recapUseCase: RecapUseCase,
                          val checkoutAddressesUseCase: CheckoutAddressesUseCase,
                          userProfile: UserProfile,
                          recommendationUseCase: RecommendationUseCase) : ViewModel(), LifecycleObserver {

    private val disposables = CompositeDisposable()
    val orderRecapViewHoldersList = ObservableArrayList<AutobindedViewModel>()
    var addressesViewHolder: OrderRecapAddressesViewHolder? = null
    var ordersBySeller = emptyList<Pair<CartSeller, OrderResponse.Order>>()
    var orderRecap: OrderData? = orderRecapUseCase.orderRecap
    var paymentDetailsViewModel: PaymentDetailsViewModel? = null
    var orderRecapBenefitsViewHolder: OderRecapBenefitsInfoViewHolder? = null
    var luckyCartBannerViewHolder: LuckyCartBannerViewHolder? = null
    val luckyCartUrl = MutableLiveData<String>()
    val isLoading = ObservableBoolean(false)
    val pageVisibility = ObservableBoolean(false)
    val orderStatus = MutableLiveData<CartOrdersStatus>()
    val hasEarnedStickers: Boolean = orderRecapUseCase.hasEarnedStickers

    init {
        paymentDetailsViewModel = if (FeatureFlippingConfig.isMkpV2Enabled()) PaymentDetailsViewModel(
                cartPrice = orderRecap?.getItmOrder()?.amount ?: 0.0,
                fees = paymentMethodUseCase.itmFees,
                couponValue = orderRecap?.getItmOrder()?.voucherAmount ?: 0.0,
                discountValue = orderRecap?.getItmOrder()?.discountCodeAmount ?: 0.0,
                cashbackValue = orderRecap?.getItmOrder()?.usedLoyaltyAmount ?: 0.0)
        else PaymentDetailsViewModel(
                orderTotalCommandUseCase.getCartPrice(ITM_SELLER_ID),
                paymentMethodUseCase.itmFees,
                itmReductionsUseCase.cashbackAmount,
                itmReductionsUseCase.discountAmount,
                itmReductionsUseCase.vouchersAmount)

        orderRecapBenefitsViewHolder = OderRecapBenefitsInfoViewHolder(uiCartBenefits = if (FeatureFlippingConfig.isMkpV2Enabled()) orderRecap?.valuations?.toPreOrderStatus()?.toUiCartBenefits(Locale.getDefault(), currency, userProfile.hasLoyaltyCard()) else shoppingCartSummary.valorization?.toUiCartBenefits(Locale.getDefault(), currency, userProfile.hasLoyaltyCard()), isGrayBackground = true)
        addressesViewHolder = OrderRecapAddressesViewHolder(
                firstName = recapUseCase.account?.firstName,
                lastName = recapUseCase.account?.lastName,
                billingAddress = orderRecap?.billingAddress,
                shippingAddress = if (orderRecap?.isShippingMode() == true) orderRecap?.shippingAddress else null,
                pickUpAddress = if (orderRecap?.isDriveMode() == true) checkoutAddressesUseCase.getStore() else null)

        if (FeatureFlippingConfig.isMkpV2Enabled()) {
            disposables.add(
                    getLuckyCartGame()
                            .subscribeOn(ItmSchedulers.io())
                            .observeOn(ItmSchedulers.mainThread())
                            .doOnSubscribe { isLoading.set(true) }
                            .doFinally {
                                isLoading.set(false)
                                pageVisibility.set(true)
                                prepareViews()
                            }
                            .subscribe({ banner ->
                                           luckyCartBannerViewHolder = LuckyCartBannerViewHolder(banner = banner, onClick = { url ->
                                               luckyCartUrl.postValue(url)
                                           })
                                       }, {
                                           Timber.e(it)
                                       })
            )
        }
        recommendationUseCase.updateShouldShowCartRecommendation(true)
    }

    private fun prepareViews() {
        ordersBySeller = generateOrdersBySeller()
        val globalOrderStatus = getGlobalOrderStatus()
        orderStatus.postValue(globalOrderStatus)

        orderRecapViewHoldersList.clear()

        //order status
        orderRecapViewHoldersList.add(OrderRecapStatusViewHolder(globalOrderStatus))
        orderRecapViewHoldersList.add(ItemSeparatorViewModel())

        //lucky Cart
        luckyCartBannerViewHolder?.let {
            orderRecapViewHoldersList.add(it)
        }

        //sellers order recap
        ordersBySeller.map { (seller, order) ->
            val cartSeller = CartSeller(seller.id, seller.name)
            orderRecapViewHoldersList.add(SellerOrderRecapViewHolder(
                    cartSeller = cartSeller,
                    sellerPickedPackage = order.selectedPackage,
                    pickedDeliveryMethod = chooseDeliveryUseCase.getSelectedMethod(),
                    pickedTimeSlot = chooseDeliveryUseCase.getSelectedSlot(),
                    paymentDetailsViewModel = if (seller.id == ITM_SELLER_ID) paymentDetailsViewModel else null,
                    pickedServiceProvider = chooseDeliveryUseCase.getDeliveryServiceProviderMetadatas(),
                    transactionId = order.id ?: "",
                    productsNumber = order.itemsNumber ?: 0,
                    price = PriceFormatter.format(Locale.getDefault(), currency, order.amount
                            ?: 0.0, true),
                    orderStatus = order.status
            ))
            orderRecapViewHoldersList.add(ItemSeparatorViewModel())
        }

        //address info
        addressesViewHolder?.let {
            orderRecapViewHoldersList.add(it)
        }

        //comment info
        recapUseCase.deliveryInstructions?.let {
            if (it.isNotBlank() && recapUseCase.isDeliveryInstructionsOn) {
                orderRecapViewHoldersList.add(OrderRecapDeliveryCommentViewHolder(message = it))
            }
        }

        //contact info
        orderRecap?.smsInfos?.phoneNumber?.let {
            if (it.isNotBlank() && orderRecap?.smsInfos?.optin == true) {
                orderRecapViewHoldersList.add(OrderRecapContactNumberViewHolder(phoneNumber = it))
            }
        }
        orderRecapViewHoldersList.add(ItemSeparatorViewModel())

        //benefit
        orderRecapViewHoldersList.add(orderRecapBenefitsViewHolder)
    }

    private fun getGlobalOrderStatus(): CartOrdersStatus {
        return when {
            ordersBySeller.all { (_, order) ->
                order.status == SENT_BO
            } -> SUCCESS
            ordersBySeller.all { (_, order) ->
                order.status == SENT_BO_FAILED
            } -> FAIL
            ordersBySeller.all { (_, order) -> order.status == SENT_BO_TIMEOUT } -> TIMEOUT
            else -> PARTIAL
        }
    }

    private fun generateOrdersBySeller(): List<Pair<CartSeller, OrderResponse.Order>> {
        return orderRecap?.orders?.map {
            it.seller to it
        } ?: emptyList()
    }

    @OnLifecycleEvent(ON_CREATE)
    fun deleteCacheAfterOrder() {
        disposables.add(invalidateCacheAfterOrderUseCase.invalidateCacheAfterOrder()
                                .subscribeOn(ItmSchedulers.io())
                                .observeOn(ItmSchedulers.mainThread())
                                .subscribe({
                                               Timber.e("Entry removed")
                                           },
                                           {
                                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${OrderRecapViewModel::class.java.simpleName}inValidateCacheAfterOrder")
                                               Timber.e(it.toString())
                                           }))

    }

    fun getLuckyCartGame(): Single<Banner> {
        val itmOrderId = orderRecapUseCase.getItmOrderId()
        return itmOrderId?.let {
            adsFactory.loadBanner(LUCKY_CART_GAME, Bundle().apply {
                putString(AdsFactory.LUCKY_GAME_ORDER_ID, it)
            })
                    .delaySubscription(500, MILLISECONDS)
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
        } ?: Single.error(Throwable())
    }

    fun observeMkpItems(): Observable<Collection<Item>> {
        val items = shoppingCart.getItems(cartType = MKP)
        return Observable.just(items)
    }

    fun prepareLegacyRecap(onAnimationClick: (url: String) -> Unit): Single<Pair<Store, CheckoutShopAnimationsViewModel>> {
        return Single.zip(userStoresManager.getStoreOrError(), orderRecapAnimationsInteractor.execute(orderRecapUseCase.getItmOrderId()
                                                                                                              ?: ""), BiFunction<Store, List<ShopAnimation>, Pair<Store, CheckoutShopAnimationsViewModel>> { store, animations ->
            Pair(store, animations.toShopAnimationsViewModel(onAnimationClick))
        })
    }

    override fun onCleared() {
        super.onCleared()
        disposables.clear()
    }

}

class OrderRecapViewModelFactory(val invalidateCacheAfterOrderUseCase: InvalidateCacheAfterOrderUseCase,
                                 val adsFactory: AdsFactory,
                                 val orderRecapUseCase: OrderRecapUseCase,
                                 val shoppingCartSummary: ShoppingCartSummary,
                                 val shoppingCart: ShoppingCart,
                                 val orderRecapAnimationsInteractor: GetOrderRecapAnimationsInteractor,
                                 val userStoresManager: UserStoresManager,
                                 val orderTotalCommandUseCase: TotalCommandUseCase,
                                 val chooseDeliveryUseCase: ChooseDeliveryUseCase,
                                 val paymentMethodUseCase: PaymentMethodUseCase,
                                 val itmReductionsUseCase: UseItmReductionsUseCase,
                                 val recapUseCase: RecapUseCase,
                                 val checkoutAddressesUseCase: CheckoutAddressesUseCase,
                                 val userProfile: UserProfile,
                                 val recommendationUseCase: RecommendationUseCase) : Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return OrderRecapViewModel(invalidateCacheAfterOrderUseCase,
                                   adsFactory,
                                   orderRecapUseCase,
                                   shoppingCartSummary,
                                   shoppingCart,
                                   orderRecapAnimationsInteractor,
                                   userStoresManager,
                                   orderTotalCommandUseCase,
                                   chooseDeliveryUseCase,
                                   paymentMethodUseCase,
                                   itmReductionsUseCase,
                                   recapUseCase,
                                   checkoutAddressesUseCase,
                                   userProfile,
                                   recommendationUseCase) as T
    }
}

class OrderRecapStatusViewHolder(private val cartOrdersStatus: CartOrdersStatus, override val layout: Int = R.layout.order_recap_status_bloc_layout, override val variable: Int = BR.model) : AutobindedViewModel {

    fun getTitle(context: Context): String {
        return when (cartOrdersStatus) {
            SUCCESS -> context.resources.getString(string.order_recap_status_title_all_success)
            PARTIAL -> context.resources.getString(string.order_recap_status_title_partial_fail)
            FAIL -> context.resources.getString(string.order_recap_status_title_all_ko)
            TIMEOUT -> context.resources.getString(string.order_recap_status_title_time_out)
        }
    }

    fun getDescription(context: Context): String {
        return when (cartOrdersStatus) {
            SUCCESS -> context.resources.getString(string.order_recap_status_desc_all_success)
            PARTIAL -> context.resources.getString(string.order_recap_status_desc_partial_fail)
            FAIL -> context.resources.getString(string.order_recap_status_desc_all_ko)
            TIMEOUT -> context.resources.getString(string.order_recap_status_desc_time_out)
        }
    }

    val foregroundVisibility = ObservableBoolean(true)
    val seeMoreButtonVisibility = ObservableBoolean(true)
    val maxLines = ObservableField(4)

    fun onSeeAllClick() {
        foregroundVisibility.set(false)
        seeMoreButtonVisibility.set(false)
        maxLines.set(Int.MAX_VALUE)
    }
}

class OderRecapBottomInfoViewHolder(override val layout: Int = R.layout.order_recap_bottom_info_layout, override val variable: Int = BR.model) : AutobindedViewModel

class LuckyCartBannerViewHolder(val banner: Banner, val onClick: ((String) -> Unit), override val layout: Int = R.layout.lucky_cart_banner_layout, override val variable: Int = BR.model) : AutobindedViewModel {
    fun getView(viewGroup: ViewGroup): View {
        banner.setOnAdClickListener(object : OnAdClickListener {
            override fun onAdClicked(clickAction: AdClickAction) {
                if (clickAction.type == AdClickAction.TYPE_GAME) {
                    clickAction.src?.let { gameUrl ->
                        onClick.invoke(gameUrl)
                    }
                }
            }
        })
        return banner.getView(viewGroup, false)
    }
}

data class CheckoutShopAnimationsViewModel(val animationViewModels: List<CheckoutShopAnimationViewModel>)

data class CheckoutShopAnimationViewModel(val title: String,
                                          val text: String,
                                          val footer: String?,
                                          val actionName: String,
                                          val imageUrl: String?,
                                          val action: () -> Unit,
                                          override val layout: Int = R.layout.order_recap_shop_animation_item,
                                          override val variable: Int = com.intermarche.moninter.BR.model) : AutobindedViewModel {

    val formattedText = text.toHtmlSpanned()
}

private fun List<ShopAnimation>.toShopAnimationsViewModel(onAnimationClick: (url: String) -> Unit) = CheckoutShopAnimationsViewModel(this.map { it.toShopAnimationViewModel(onAnimationClick) })

private fun ShopAnimation.toShopAnimationViewModel(onAnimationClick: (url: String) -> Unit): CheckoutShopAnimationViewModel {

    val action = actions.firstOrNull() { it.type == URL }
    return CheckoutShopAnimationViewModel(title = title,
                                          text = text,
                                          footer = footerText,
                                          actionName = action?.text
                                                  ?: "",
                                          imageUrl = images.firstOrNull { it.type == FOREGROUND }?.url,
                                          action = {
                                              if (action != null) {
                                                  onAnimationClick(action.value)
                                              }
                                          })
}

enum class CartOrdersStatus {
    SUCCESS, TIMEOUT, PARTIAL, FAIL
}
