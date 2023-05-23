package com.intermarche.moninter.ui.checkout.orderrecap

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.analytics.OrderPurchaseTag
import com.intermarche.moninter.analytics.OrderTag
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.databinding.OrderRecapActivityBinding
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type.ONLINE
import com.intermarche.moninter.domain.store.delivery.formatDeliveryDatePackages
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.checkout.CheckoutFlowActivity
import com.intermarche.moninter.ui.checkout.orderrecap.CartOrdersStatus.FAIL
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject

class OrderRecapActivity :
    CheckoutFlowActivity(R.layout.order_recap_activity, false, sendEcomCheckoutProgress = false) {
    @Inject
    lateinit var orderRecapViewModelFactory: OrderRecapViewModelFactory
    private val recapViewModel by viewModels<OrderRecapViewModel> {
        orderRecapViewModelFactory
    }

    override var id: Int? = null
    override var screenNamesList: List<String>? = listOf(javaClass.simpleName)

    companion object {
        fun createIntent(source: Context) = source.intentFor<OrderRecapActivity>()
    }

    val disposable = CompositeDisposable()

    /* ******************* */
    /*      Lifecycle      */
    /* ******************* */

    val binding by bind<OrderRecapActivityBinding>(R.id.order_recap_activity)

    override fun injectAndInit(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
        supportActionBar?.setDisplayShowTitleEnabled(true)
        tagManager.openOrderSummary()
        (tagContext.userProperties[TagContext.USER_ECUSTOMER_STAT_KEY] as? Int)?.let {
            if (it != 1) tagManager.sendAdjustFirstOrderEvent()
        }
        binding.model = recapViewModel
        this.lifecycle.addObserver(recapViewModel)
        recapViewModel.luckyCartUrl.observe(
            this,
            Observer { url ->
                openCustomTab(url)
            }
        )
        recapViewModel.orderStatus.observe(
            this,
            Observer {
                val titleRes = when (it) {
                    FAIL -> string.order_recap_page_title_fail
                    else -> string.order_recap_page_title_success
                }
                setTitle(titleRes)
            }
        )

        findViewById<ComposeView>(R.id.benefits_container)?.setContent {
            MonInterTheme {
                OrderRecapBenefitsView(benefits = recapViewModel.benefitsUiState)
            }
        }

        tagOrderRecap()
    }

    override fun onSupportNavigateUp(): Boolean {
        gotToHomeActivity()
        return true
    }

    override fun onBackPressed() = gotToHomeActivity()

    private fun goToShoppingCart() {
        goTo(
            ShoppingCartActivity.createIntent(this).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
        )
    }

    override fun onDestroy() {
        if (isTagContextInitialized()) {
            tagContext.updateUserDeliveryPartnerProperties(null)
            tagContext.updateStoreDeliveryPartners()
            tagContext.updateStoreSelectedSlotDeliveryPartners()
        }
        disposable.clear()
        super.onDestroy()
    }

    private fun gotToHomeActivity() {
        injector.releaseCheckoutComponent()
        tagManager.closeOrderSummary()
        goTo(HomeActivity.createIntent(this).apply { addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP) })
    }

    /* TAG */
    private fun tagOrderRecap() {
        tagItmOrder()
        tagMkpOrders()
        tagOrder()
    }

    private fun tagOrder() {
        tagManager.sendOrderConfirmation(
            orderId = recapViewModel.orderRecapUseCase.orderRecap?.id
                ?: "",
            totalPrice = recapViewModel.orderRecapUseCase.orderRecap?.amount ?: 0.0,
            orderType = recapViewModel.orderRecapUseCase.getOrderType(),
            itmOrderValue = recapViewModel.orderRecapUseCase.itmOrderTotalAmount,
            itmOrderId = recapViewModel.orderRecapUseCase.getItmOrderId() ?: "",
            items = recapViewModel.orderRecapUseCase.getItmSellerItems()
        )
    }

    private fun tagItmOrder() {
        val itmOrderId = recapViewModel.orderRecapUseCase.getItmOrderId() ?: ""
        val itmOrderRecapV2 =
            recapViewModel.orderRecap?.orders?.firstOrNull { it.seller.id == ITM_SELLER_ID }
        if (itmOrderRecapV2 == null) {
            return
        }
        val totalOrderItm = itmOrderRecapV2?.amount
        recapViewModel.chooseDeliveryUseCase.getSelectedSlot()?.let { timeSlot ->
            recapViewModel.chooseDeliveryUseCase.getChosenAccessMode()?.let { accessMode ->
                tagManager.logOrderRecap(
                    timeSlot = timeSlot,
                    method = accessMode,
                    orderId = itmOrderId,
                    totalPrice = totalOrderItm ?: 0.0,
                    cartTotalQuantity = recapViewModel.orderTotalCommandUseCase.getProductCount(
                        ITM_SELLER_ID
                    ),
                    cashbackWasUsed = recapViewModel.itmReductionsUseCase.cashbackAmount != 0.0,
                    benefitCodeWasUsed = recapViewModel.itmReductionsUseCase.discountAmount != 0.0,
                    couponWasUsed = recapViewModel.itmReductionsUseCase.vouchersAmount != 0.0,
                    paymentMethod = recapViewModel.paymentMethodUseCase.getSelectedPaymentOption(),
                    productIds = recapViewModel.orderRecapUseCase.getItmSellerItems().map { item ->
                        item.product.ean13.orEmpty()
                    }
                )
            }
        }

        tagManager.sendOrderRecapECom(
            OrderTag(
                orderId = itmOrderId,
                orderTotal = totalOrderItm,
                orderShipping = recapViewModel.getItmShippingFees(),
                orderCoupon = PriceFormatter.format(
                    countryLocale,
                    currency,
                    recapViewModel.itmReductionsUseCase.vouchersAmount
                ),
                shoppingCartItems = recapViewModel.orderRecapUseCase.getItmSellerItems()
            )
        )

        tagManager.sendOrderPurchaseTag(
            OrderPurchaseTag(
                orderId = itmOrderId,
                orderTotalValue = totalOrderItm,
                orderPreparationFee = recapViewModel.getItmPreparationFee(),
                orderDeliveryValue = recapViewModel.getItmDeliveryFee(),
                orderDeliveryExtraCost = recapViewModel.getDeliveryExtraCost(),
                orderDiscountCodeValue = recapViewModel.itmReductionsUseCase.discountAmount,
                orderCouponValue = recapViewModel.itmReductionsUseCase.vouchersAmount,
                orderRefundValue = recapViewModel.itmReductionsUseCase.cashbackAmount,
                orderPaymentOption = if (recapViewModel.paymentMethodUseCase.getSelectedPaymentOption()?.type == ONLINE) "CB" else "borne",
                orderSlotTime = recapViewModel.chooseDeliveryUseCase.getSelectedSlot()?.start?.let {
                    DateFormatter.formatSlotTag(it)
                },
                orderServiceType = recapViewModel.chooseDeliveryUseCase.getSelectedMethod()?.accessMode?.value,
                orderProductQuantity = recapViewModel.orderRecapUseCase.getItmSellerItems().size,
                orderItemQuantity = recapViewModel.orderRecapUseCase.getItmSellerItems()
                    .sumOf { it.quantityIncrementCount },
                pickedDeliveryPartner = recapViewModel.chooseDeliveryUseCase.getDeliveryServiceProviderMetadatas()?.label,
                shoppingCartItems = recapViewModel.orderRecapUseCase.getItmSellerItems(),
                hasEarnedStickers = recapViewModel.hasEarnedStickers
            )
        )
    }

    private fun tagMkpOrders() {
        val orderRecap = recapViewModel.orderRecap
        val mkpOrders = orderRecap?.orders?.filter { it.seller.id != ITM_SELLER_ID }
        if (mkpOrders.isNullOrEmpty()) {
            return
        }

        mkpOrders.map { order ->
            tagManager.sendOrderPurchaseTag(
                OrderPurchaseTag(
                    orderId = order.id,
                    orderTotalValue = order.amount,
                    orderPreparationFee = 0.0,
                    orderDeliveryValue = order.mkpShippingType?.price ?: 0.0,
                    orderDeliveryExtraCost = 0.0,
                    orderDiscountCodeValue = 0.0,
                    orderCouponValue = 0.0,
                    orderRefundValue = 0.0,
                    orderPaymentOption = if (recapViewModel.paymentMethodUseCase.getSelectedPaymentOption()?.type == ONLINE) "CB" else "borne",
                    orderSlotTime = order.mkpShippingType?.totalDeliveryTime?.let {
                        formatDeliveryDatePackages(
                            it,
                            true,
                            days = resources.getString(R.string.days)
                        )
                    },
                    orderServiceType = order.mkpShippingType?.name,
                    orderProductQuantity = order.itemsCount,
                    orderItemQuantity = recapViewModel.orderRecapUseCase.getMkpSellerItems(order.seller.id)
                        .sumOf { it.quantityIncrementCount },
                    pickedDeliveryPartner = "",
                    shoppingCartItems = recapViewModel.orderRecapUseCase.getMkpSellerItems(order.seller.id),
                    hasEarnedStickers = recapViewModel.hasEarnedStickers
                ),
                true
            )
        }
    }
}
