package com.intermarche.moninter.ui.checkout.orderrecap

import android.content.Context
import android.content.res.Resources
import android.view.View
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.library.baseAdapters.BR
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.advertisement.LuckyCartGameAd
import com.intermarche.moninter.domain.advertisement.LuckyCartUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.checkout.CheckoutAddressesUseCase
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.checkout.InvalidateCacheAfterOrderUseCase
import com.intermarche.moninter.domain.checkout.OrderData
import com.intermarche.moninter.domain.checkout.OrderRecapUseCase
import com.intermarche.moninter.domain.checkout.OrderResponse
import com.intermarche.moninter.domain.checkout.OrderResponse.OrderStatus.SENT_BO
import com.intermarche.moninter.domain.checkout.OrderResponse.OrderStatus.SENT_BO_FAILED
import com.intermarche.moninter.domain.checkout.OrderResponse.OrderStatus.SENT_BO_TIMEOUT
import com.intermarche.moninter.domain.checkout.PaymentMethodUseCase
import com.intermarche.moninter.domain.checkout.RecapUseCase
import com.intermarche.moninter.domain.checkout.TotalCommandUseCase
import com.intermarche.moninter.domain.checkout.UseItmReductionsUseCase
import com.intermarche.moninter.domain.checkout.isDriveMode
import com.intermarche.moninter.domain.checkout.isShippingMode
import com.intermarche.moninter.domain.recommendation.RecommendationUseCase
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationActionType
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationImageType
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.consent.ConsentManager
import com.intermarche.moninter.tools.consent.Vendors
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.cart.mapBenefits
import com.intermarche.moninter.ui.checkout.orderrecap.CartOrdersStatus.FAIL
import com.intermarche.moninter.ui.checkout.orderrecap.CartOrdersStatus.PARTIAL
import com.intermarche.moninter.ui.checkout.orderrecap.CartOrdersStatus.SUCCESS
import com.intermarche.moninter.ui.checkout.orderrecap.CartOrdersStatus.TIMEOUT
import com.intermarche.moninter.ui.checkout.toLabel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.widget.ItemSeparatorViewModel
import com.intermarche.moninter.utils.android.toHtmlSpanned
import io.reactivex.Maybe
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import java.util.concurrent.TimeUnit.MILLISECONDS
import timber.log.Timber

@Suppress("LongParameterList", "TooManyFunctions")
class OrderRecapViewModel(
    private val invalidateCacheAfterOrderUseCase: InvalidateCacheAfterOrderUseCase,
    private val luckyCartUseCase: LuckyCartUseCase,
    val orderRecapUseCase: OrderRecapUseCase,
    val shoppingCart: ShoppingCart,
    val userStoresManager: UserStoresManager,
    val orderTotalCommandUseCase: TotalCommandUseCase,
    val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    val paymentMethodUseCase: PaymentMethodUseCase,
    val itmReductionsUseCase: UseItmReductionsUseCase,
    private val recapUseCase: RecapUseCase,
    val checkoutAddressesUseCase: CheckoutAddressesUseCase,
    userProfile: UserProfile,
    recommendationUseCase: RecommendationUseCase,
    private val tagManager: TagManager,
    private val consentManager: ConsentManager
) : ViewModel(), DefaultLifecycleObserver {

    private val disposables = CompositeDisposable()
    val orderRecapViewHoldersList = ObservableArrayList<AutobindedViewModel>()
    var addressesViewHolder: OrderRecapAddressesViewHolder? = null
    var ordersBySeller = emptyList<Pair<CartSeller, OrderResponse.Order>>()
    var orderRecap: OrderData? = orderRecapUseCase.orderRecap
    var orderRecapBenefitsViewHolder: OderRecapBenefitsInfoViewHolder? = null
    var luckyCartBannerViewHolder: LuckyCartBannerViewHolder? = null
    val luckyCartUrl = MutableLiveData<String>()
    val isLoading = ObservableBoolean(false)
    val pageVisibility = ObservableBoolean(false)
    val orderStatus = MutableLiveData<CartOrdersStatus>()
    val hasEarnedStickers: Boolean = orderRecapUseCase.hasEarnedStickers

    init {
        orderRecapBenefitsViewHolder = OderRecapBenefitsInfoViewHolder(
            uiCartBenefits = orderRecap?.valuations?.let { valorization ->
                mapBenefits(
                    valorization.totalLoyaltyCardBenefit,
                    valorization.totalDiscount,
                    valorization.collectors,
                    userProfile
                )
            },
            isGrayBackground = true
        )
        addressesViewHolder = OrderRecapAddressesViewHolder(
            firstName = recapUseCase.account?.firstName,
            lastName = recapUseCase.account?.lastName,
            billingAddress = orderRecap?.billingAddress,
            shippingAddress = if (orderRecap?.isShippingMode() == true) orderRecap?.shippingAddress else null,
            pickUpAddress = if (orderRecap?.isDriveMode() == true) checkoutAddressesUseCase.getStore() else null
        )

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
                    banner?.let {
                        luckyCartBannerViewHolder =
                            LuckyCartBannerViewHolder(banner = it, onClick = { url ->
                                luckyCartUrl.postValue(url)
                            })
                    } ?: kotlin.run {
                        luckyCartBannerViewHolder = null
                    }
                }, {
                    Timber.e(it)
                })
        )

        recommendationUseCase.resetShouldShowCartRecommendation()
    }

    private fun prepareViews() {
        ordersBySeller = generateOrdersBySeller()
        val globalOrderStatus = getGlobalOrderStatus()
        orderStatus.postValue(globalOrderStatus)

        orderRecapViewHoldersList.clear()

        // order status
        orderRecapViewHoldersList.add(OrderRecapStatusViewHolder(globalOrderStatus, orderRecap))
        orderRecapViewHoldersList.add(ItemSeparatorViewModel())

        // lucky Cart
        luckyCartBannerViewHolder?.let {
            orderRecapViewHoldersList.add(it)
        }

        // sellers order recap
        ordersBySeller.map { (seller, order) ->
            val cartSeller = CartSeller(seller.id, seller.name)
            orderRecapViewHoldersList.add(
                SellerOrderRecapViewHolder(
                    order = order,
                    cartSeller = cartSeller,
                    pickedDeliveryMethod = chooseDeliveryUseCase.getSelectedMethod(),
                    pickedTimeSlot = chooseDeliveryUseCase.getSelectedSlot(),
                    pickedServiceProvider = chooseDeliveryUseCase.getDeliveryServiceProviderMetadatas(),
                    tagManager = tagManager
                )
            )
            orderRecapViewHoldersList.add(ItemSeparatorViewModel())
        }

        // address info
        addressesViewHolder?.let {
            orderRecapViewHoldersList.add(it)
        }

        // comment info
        recapUseCase.deliveryInstructions?.let {
            if (it.isNotBlank() && recapUseCase.isDeliveryInstructionsOn) {
                orderRecapViewHoldersList.add(OrderRecapDeliveryCommentViewHolder(message = it))
            }
        }

        // contact info
        orderRecap?.smsInfos?.phoneNumber?.let {
            if (it.isNotBlank() && orderRecap?.smsInfos?.optin == true) {
                orderRecapViewHoldersList.add(OrderRecapContactNumberViewHolder(phoneNumber = it))
            }
        }
        orderRecapViewHoldersList.add(ItemSeparatorViewModel())

        // benefit
        orderRecapViewHoldersList.add(orderRecapBenefitsViewHolder)

        // Disclaimers ITM
        orderRecapViewHoldersList.add(ItemSeparatorViewModel())
        orderRecapViewHoldersList.add(OderRecapBottomInfoViewHolder())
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

    override fun onCreate(owner: LifecycleOwner) {
        super.onCreate(owner)
        deleteCacheAfterOrder()
    }

    private fun deleteCacheAfterOrder() {
        disposables.add(
            invalidateCacheAfterOrderUseCase.invalidateCacheAfterOrder()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(
                    {
                        Timber.e("Entry removed")
                    },
                    {
                        CrashlyticsExceptionReporter.reportNotFatalException(
                            it,
                            "${OrderRecapViewModel::class.java.simpleName}inValidateCacheAfterOrder"
                        )
                        Timber.e(it.toString())
                    }
                )
        )
    }

    private fun getLuckyCartGame(): Maybe<LuckyCartGameAd> {
        return Single.fromCallable {
            FeatureFlippingConfig.isLuckyCartGameEnabled()
        }.subscribeOn(ItmSchedulers.io())
            .flatMapMaybe {
                if (it) {
                    luckyCartUseCase.getGameBanner(
                        consent =
                        consentManager.checkVendor(Vendors.Lucky_cart)
                    )
                        .toMaybe()
                        .delaySubscription(500, MILLISECONDS).subscribeOn(ItmSchedulers.io())
                } else {
                    Maybe.empty()
                }
            }
    }

    fun getItmShippingFees(): Double = orderRecap?.itmOrder?.deliveryCost ?: 0.0

    fun getItmPreparationFee(): Double {
        return orderRecap?.itmOrder?.let {
            if (it.deliveryType != Store.AccessMode.SHIPPING) it.deliveryCost else 0.0
        } ?: 0.0
    }

    fun getItmDeliveryFee(): Double {
        return orderRecap?.itmOrder?.let {
            if (it.deliveryType == Store.AccessMode.SHIPPING) it.deliveryCost else 0.0
        } ?: 0.0
    }

    fun getDeliveryExtraCost(): Double = orderRecap?.itmOrder?.let {
        (it.volumeExtraCost ?: 0.0) + (it.housingExtraCost ?: 0.0)
    } ?: 0.0

    override fun onCleared() {
        super.onCleared()
        disposables.clear()
    }
}

@Suppress("LongParameterList")
class OrderRecapViewModelFactory(
    val invalidateCacheAfterOrderUseCase: InvalidateCacheAfterOrderUseCase,
    val luckyCartUseCase: LuckyCartUseCase,
    val orderRecapUseCase: OrderRecapUseCase,
    val shoppingCart: ShoppingCart,
    val userStoresManager: UserStoresManager,
    val orderTotalCommandUseCase: TotalCommandUseCase,
    val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    val paymentMethodUseCase: PaymentMethodUseCase,
    val itmReductionsUseCase: UseItmReductionsUseCase,
    val recapUseCase: RecapUseCase,
    val checkoutAddressesUseCase: CheckoutAddressesUseCase,
    val userProfile: UserProfile,
    val recommendationUseCase: RecommendationUseCase,
    val tagManager: TagManager,
    val consentManager: ConsentManager
) : Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return OrderRecapViewModel(
            invalidateCacheAfterOrderUseCase,
            luckyCartUseCase,
            orderRecapUseCase,
            shoppingCart,
            userStoresManager,
            orderTotalCommandUseCase,
            chooseDeliveryUseCase,
            paymentMethodUseCase,
            itmReductionsUseCase,
            recapUseCase,
            checkoutAddressesUseCase,
            userProfile,
            recommendationUseCase,
            tagManager = tagManager,
            consentManager = consentManager
        ) as T
    }
}

class OrderRecapStatusViewHolder(
    private val cartOrdersStatus: CartOrdersStatus,
    private val orderRecap: OrderData?,
    override val layout: Int = R.layout.order_recap_status_bloc_layout,
    override val variable: Int = BR.model
) : AutobindedViewModel {

    fun getTitle(context: Context): String {
        return when (cartOrdersStatus) {
            SUCCESS -> context.resources.getString(string.order_recap_status_title_all_success)
            PARTIAL -> context.resources.getString(string.order_recap_status_title_partial_fail)
            FAIL -> context.resources.getString(string.order_recap_status_title_all_ko)
            TIMEOUT -> context.resources.getString(string.order_recap_status_title_time_out)
        }
    }

    val isMessageDriveDematVisible: Boolean = FeatureFlippingConfig.isMessageDriveDematEnabled() &&
        orderRecap?.itmOrder?.deliveryType == Store.AccessMode.DRIVE

    fun getDescription(context: Context): String {
        return when (cartOrdersStatus) {
            SUCCESS -> getSuccessDescription(context.resources)
            PARTIAL -> context.resources.getString(string.order_recap_status_desc_partial_fail)
            FAIL -> context.resources.getString(string.order_recap_status_desc_all_ko)
            TIMEOUT -> context.resources.getString(string.order_recap_status_desc_time_out)
        }
    }

    private fun getSuccessDescription(res: Resources): String {
        orderRecap?.apply {
            return when {
                hasMkpCart -> res.getString(
                    when {
                        itmOrder == null ->
                            R.string.order_recap_status_desc_success_mkp
                        itmOrder?.deliveryType == Store.AccessMode.SHIPPING ->
                            R.string.order_recap_status_desc_success_lad_mkp
                        else ->
                            R.string.order_recap_status_desc_success_drive_mkp
                    }
                )
                isPaymentOnline -> res.getString(
                    when (itmOrder?.deliveryType) {
                        Store.AccessMode.SHIPPING ->
                            R.string.order_recap_status_desc_success_lad_online
                        else ->
                            R.string.order_recap_status_desc_success_drive_online
                    }
                )
                else -> when (itmOrder?.deliveryType) {
                    Store.AccessMode.SHIPPING ->
                        res.getString(
                            R.string.order_recap_status_desc_success_lad_delivery,
                            paymentOption.methods.joinToString(
                                res.getString(
                                    R.string.order_recap_status_desc_success_lad_delivery_separator
                                )
                            ) { it.toLabel() }
                        )
                    else -> res.getString(
                        R.string.order_recap_status_desc_success_drive_terminal,
                        paymentOption.methods.joinToString(", ") { it.toLabel() }
                    )
                }
            }
        }

        return ""
    }

    val foregroundVisibility = ObservableBoolean(true)
    val seeMoreButtonVisibility = ObservableBoolean(true)
}

class OderRecapBottomInfoViewHolder(
    override val layout: Int = R.layout.order_recap_bottom_info_layout,
    override val variable: Int = BR.model
) : AutobindedViewModel

class LuckyCartBannerViewHolder(
    private val banner: LuckyCartGameAd,
    private val onClick: ((String) -> Unit)
) : AutobindedViewModel {
    override val layout: Int = R.layout.lucky_cart_banner_layout
    override val variable: Int = BR.model

    val imageUrl = banner.url

    fun onClickBanner(@Suppress("UNUSED_PARAMETER") view: View) {
        onClick(banner.target)
    }
}

data class CheckoutShopAnimationsViewModel(
    val animationViewModels: List<CheckoutShopAnimationViewModel>
)

data class CheckoutShopAnimationViewModel(
    val title: String,
    val text: String,
    val footer: String?,
    val actionName: String,
    val imageUrl: String?,
    val action: () -> Unit,
    override val layout: Int = R.layout.order_recap_shop_animation_item,
    override val variable: Int = com.intermarche.moninter.BR.model
) : AutobindedViewModel {

    val formattedText = text.toHtmlSpanned()
}

private fun List<ShopAnimation>.toShopAnimationsViewModel(onAnimationClick: (url: String) -> Unit) =
    CheckoutShopAnimationsViewModel(this.map { it.toShopAnimationViewModel(onAnimationClick) })

private fun ShopAnimation.toShopAnimationViewModel(onAnimationClick: (url: String) -> Unit): CheckoutShopAnimationViewModel {
    val action = actions.firstOrNull() { it.type == ShopAnimationActionType.URL }
    return CheckoutShopAnimationViewModel(
        title = title,
        text = text,
        footer = footerText,
        actionName = action?.text
            ?: "",
        imageUrl = images.firstOrNull { it.type == ShopAnimationImageType.FOREGROUND }?.url,
        action = {
            if (action != null) {
                onAnimationClick(action.value)
            }
        }
    )
}

enum class CartOrdersStatus {
    SUCCESS, TIMEOUT, PARTIAL, FAIL
}
