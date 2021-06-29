package com.intermarche.moninter.ui.checkout.recap

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.viewModels
import androidx.lifecycle.Observer
import androidx.transition.TransitionManager
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.analytics.OrderPurchaseTag
import com.intermarche.moninter.analytics.OrderTag
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.fullAddress
import com.intermarche.moninter.core.toImageRes
import com.intermarche.moninter.core.toLabel
import com.intermarche.moninter.data.advertisement.AdClickAction
import com.intermarche.moninter.data.advertisement.OnAdClickListener
import com.intermarche.moninter.databinding.OrderRecapActivityBinding
import com.intermarche.moninter.databinding.OrderRecapActivityLegacyBinding
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type.ONLINE
import com.intermarche.moninter.domain.store.delivery.PartnerType.INTERNE
import com.intermarche.moninter.domain.store.delivery.formatDeliveryDatePackages
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.checkout.CheckoutFlowActivity
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
import com.intermarche.moninter.ui.checkout.getItemsCountLabel
import com.intermarche.moninter.ui.checkout.recap.CartOrdersStatus.FAIL
import com.intermarche.moninter.ui.checkout.toLabel
import com.intermarche.moninter.ui.checkout.toUiPaymentOption
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.shared.views.loadUrl
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.addEventToCalendar
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.android.synthetic.main.order_recap_activity_legacy.*
import kotlinx.android.synthetic.main.order_recap_remaining_cart.*
import kotlinx.android.synthetic.main.payment_recap_infos_details.*
import timber.log.Timber
import java.util.Locale
import javax.inject.Inject

class OrderRecapActivity : CheckoutFlowActivity(if (FeatureFlippingConfig.isMkpV2Enabled()) R.layout.order_recap_activity else R.layout.order_recap_activity_legacy, false, sendEcomCheckoutProgress = false) {
    @Inject override lateinit var viewModel: CheckoutViewModel
    @Inject lateinit var exceptionReporter: ExceptionReporter

    @Inject lateinit var orderRecapViewModelFactory: OrderRecapViewModelFactory
    private val recapViewModel by viewModels<OrderRecapViewModel> {
        orderRecapViewModelFactory
    }

    override var id: Int? = null
    override var screenNamesList: List<String>? = listOf(javaClass.simpleName)

    companion object {
        fun createIntent(source: Context) = source.intentFor<OrderRecapActivity>()
    }


    private val orderNumberView by bindView<TextView>(R.id.order_recap_num)
    private val cartAmountView by bindView<TextView>(R.id.order_total)
    private val slotLabelView by bindView<TextView>(R.id.order_recap_slot)
    private val accessModeImageView by bindView<ImageView>(R.id.order_recap_slot_ic)
    private val accessModeView by bindView<TextView>(R.id.order_recap_access_mode)
    private val storeLabelView by bindView<TextView>(R.id.order_recap_store_label)
    private val storeAddressView by bindView<TextView>(R.id.order_recap_store_address)
    private val paymentMethodView by bindView<TextView>(R.id.order_recap_payment)
    private val addReminderButton by bindView<Button>(R.id.order_recap_add_reminder_button)
    private val remainingOrderSection by bindView<LinearLayout>(R.id.order_recap_remaining_cart)
    private val goToCartView by bindView<TextView>(R.id.remaining_cart_go_to_cart)
    private val deliveryPartnerMessage by bindView<TextView>(R.id.order_recap_access_mode_delivery_partner_message)
    private val deliveryPartnerLogo by bindView<ImageView>(R.id.order_recap_access_mode_delivery_partner_logo)

    private val luckyCartContainer by bindView<FrameLayout>(R.id.recap_lucky_cart_container)

    val disposable = CompositeDisposable()

    /* ******************* */
    /*      Lifecycle      */
    /* ******************* */

    private val legacyBinding by bind<OrderRecapActivityLegacyBinding>(R.id.order_recap_activity_legacy)
    val binding by bind<OrderRecapActivityBinding>(R.id.order_recap_activity)

    override fun injectAndInit(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
        supportActionBar?.setDisplayShowTitleEnabled(true)
        tagManager.openOrderSummary()
        (tagContext.userProperties[TagContext.USER_ECUSTOMER_STAT_KEY] as? Int)?.let {
            if (it != 1) tagManager.sendAdjustFirstOrderEvent()
        }
        if (FeatureFlippingConfig.isMkpV2Enabled()) {
            binding.model = recapViewModel
            this.lifecycle.addObserver(recapViewModel)
            recapViewModel.luckyCartUrl.observe(this, Observer { url ->
                openCustomTab(url)
            })
            recapViewModel.orderStatus.observe(this, Observer {
                val titleRes = when (it) {
                    FAIL -> string.order_recap_page_title_fail
                    else -> string.order_recap_page_title_success
                }
                setTitle(titleRes)
            })
        } else {
            setTitle(string.order_recap_title)
            legacyBinding.viewModel = recapViewModel
            this.lifecycle.addObserver(recapViewModel)
            order_recap_price_list.go()
            initLegacyViews()
            disposable += recapViewModel.getLuckyCartGame()
                    .subscribe({ banner ->
                                   banner.setOnAdClickListener(object : OnAdClickListener {
                                       override fun onAdClicked(clickAction: AdClickAction) {
                                           if (clickAction.type == AdClickAction.TYPE_GAME) {
                                               clickAction.src?.let { gameUrl ->
                                                   openCustomTab(gameUrl)
                                               }
                                           }
                                       }
                                   })
                                   luckyCartContainer.addView(banner.getView(rootView, false))
                               }, {
                                   luckyCartContainer.removeAllViews()
                                   luckyCartContainer.go()
                                   Timber.e(it)
                               })

            setupPartnerInfos()
        }
        tagOrderRecap()
    }

    private fun setupPartnerInfos() {
        recapViewModel.chooseDeliveryUseCase.getDeliveryServiceProviderMetadatas()?.let { data ->
            if (data.partnerType != null && data.partnerType != INTERNE) {
                showPartner(data.image)
            } else {
                hidePartner()
            }

        } ?: run {
            hidePartner()
        }
    }

    private fun showPartner(logoUrl: String?) {
        logoUrl?.let {
            deliveryPartnerLogo.loadUrl(it)
            deliveryPartnerLogo.show()
            deliveryPartnerMessage.show()
        } ?: hidePartner()
    }

    private fun hidePartner() {
        deliveryPartnerLogo.go()
        deliveryPartnerMessage.go()
    }

    override fun onSupportNavigateUp(): Boolean {
        gotToHomeActivity()
        return true
    }

    override fun onBackPressed() = gotToHomeActivity()

    private fun initLegacyViews() {
        disposable += recapViewModel.prepareLegacyRecap { url -> openCustomTab(url) }
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               val store = it.first
                               val shopAnimationsViewHolder = it.second
                               val androidResources = AndroidResources(this)

                               legacyBinding.paymentDetails = recapViewModel.paymentDetailsViewModel
                               legacyBinding.model = shopAnimationsViewHolder
                               legacyBinding.benefitModel = recapViewModel.orderRecapBenefitsViewHolder

                               storeLabelView.wording = store.fullStoreName
                               storeAddressView.wording = store.fullAddress
                               title_cart_total.wording = getItemsCountLabel(androidResources, recapViewModel.orderRecapUseCase.cartItems?.filter { !it.product.isMarketPlace }?.size ?: 0)
                               orderNumberView.wording = resources.getString(R.string.order_recap_number, recapViewModel.orderRecapUseCase.getItmOrderId())
                               cartAmountView.wording = androidResources.getString(string.order_recap_total_commande, PriceFormatter.format(Locale.getDefault(), currency, recapViewModel.orderTotalCommandUseCase.totalPayableValue))
                               recapViewModel.chooseDeliveryUseCase.getChosenAccessMode()?.let { chosenAccessMode ->
                                   accessModeView.wording = chosenAccessMode.toLabel(androidResources)
                                   accessModeImageView.setImageResource(chosenAccessMode.toImageRes())
                               }
                               paymentMethodView.wording = recapViewModel.paymentMethodUseCase.getSelectedPaymentOption()?.toUiPaymentOption(androidResources)?.label
                               recapViewModel.chooseDeliveryUseCase.getSelectedSlot()?.let { selectedSlot ->
                                   slotLabelView.wording = selectedSlot.toLabel()
                                   addReminderButton.setOnClickListener {
                                       addEventToCalendar(title = getString(R.string.order_reminder_event_title),
                                                          startDate = selectedSlot.start,
                                                          endDate = selectedSlot.end,
                                                          location = store.fullAddress)
                                   }
                               }
                               show_more.setOnClickListener {
                                   val currentVisibility = order_recap_price_list.visibility
                                   TransitionManager.beginDelayedTransition(rootView)
                                   if (currentVisibility == View.VISIBLE) {
                                       order_recap_price_list.go(true)
                                       arrow_picto.setImageResource(R.drawable.ic_keyboard_arrow_down)

                                   } else {
                                       order_recap_price_list.show(true)
                                       arrow_picto.setImageResource(R.drawable.ic_keyboard_arrow_up)

                                   }
                               }
                               if (FeatureFlippingConfig.isMarketplaceEnabled()) {
                                   manageRemainingOrderProducts()
                               }
                           }, {
                               Timber.e(it.toString())
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${OrderRecapActivity::class.java.simpleName}injectAndInit")
                           })
    }

    private fun manageRemainingOrderProducts() {
        disposable += recapViewModel.observeMkpItems()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ listOfItems ->
                               if (listOfItems.isNotEmpty()) {
                                   remainingOrderSection.show()
                                   val numberOfProducts = listOfItems.size
                                   val total = listOfItems.sumByDouble { item ->
                                       item.price
                                   }
                                   remaining_cart_total.wording = this.getString(R.string.order_recap_remaining_cart_details, numberOfProducts.toString(), PriceFormatter.format(Locale.getDefault(), currency = currency, price = total)).toHtmlSpanned()
                               } else {
                                   remainingOrderSection.apply {
                                       go()
                                   }
                               }
                               goToCartView.setOnClickListener {
                                   goToShoppingCart()
                               }
                           }, {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${OrderRecapActivity::class.java.simpleName} manageRemainingOrderProducts")
                           })
    }

    private fun goToShoppingCart() {
        goTo(ShoppingCartActivity.createIntent(this).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        )
    }


    override fun onDestroy() {
        if (FeatureFlippingConfig.isLadEnabled() && isTagContextInitialized()) {
            tagContext.updateUserDeliveryPartnerProperties(null)
            tagContext.updateStoreDeliveryPartners()
            tagContext.updateStoreSelectedSlotDeliveryPartners()
        }
        disposable.clear()
        super.onDestroy()
    }

    private fun gotToHomeActivity() {
        viewModel.tearDown()
        injector.releaseCheckoutComponent()
        tagManager.closeOrderSummary()
        goTo(HomeActivity.createIntent(this).apply { addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP) })
    }


    /* TAG */
    private fun tagOrderRecap() {
        tagItmOrder()
        tagMkpOrders()
    }

    private fun tagItmOrder() {
        val itmOrderId = recapViewModel.orderRecapUseCase.getItmOrderId() ?: ""
        val itmOrderRecapV2 = recapViewModel.orderRecap?.orders?.firstOrNull { it.seller.id == ITM_SELLER_ID }
        if (FeatureFlippingConfig.isMkpV2Enabled() && itmOrderRecapV2 == null) {
            return
        }
        val totalOrderItm = if (FeatureFlippingConfig.isMkpV2Enabled()) itmOrderRecapV2?.amount else recapViewModel.orderTotalCommandUseCase.totalPayableValue
        recapViewModel.chooseDeliveryUseCase.getSelectedSlot()?.let { timeSlot ->
            recapViewModel.chooseDeliveryUseCase.getChosenAccessMode()?.let { accessMode ->
                tagManager.logOrderRecap(timeSlot = timeSlot,
                                         method = accessMode,
                                         orderId = itmOrderId,
                                         totalPrice = totalOrderItm ?: 0.0,
                                         cartTotalQuantity = recapViewModel.orderTotalCommandUseCase.getProductCount(ITM_SELLER_ID),
                                         cashbackWasUsed = recapViewModel.itmReductionsUseCase.cashbackAmount != 0.0,
                                         benefitCodeWasUsed = recapViewModel.itmReductionsUseCase.discountAmount != 0.0,
                                         couponWasUsed = recapViewModel.itmReductionsUseCase.vouchersAmount != 0.0,
                                         paymentMethod = recapViewModel.paymentMethodUseCase.getSelectedPaymentOption())
            }
        }

        tagManager.sendOrderRecapECom(OrderTag(orderId = itmOrderId,
                                               orderTotal = totalOrderItm,
                                               orderShipping = recapViewModel.paymentDetailsViewModel?.getItmShippingFees()
                                                       ?: 0.0,
                                               orderCoupon = PriceFormatter.format(Locale.getDefault(), currency, recapViewModel.itmReductionsUseCase.vouchersAmount),
                                               shoppingCartItems = recapViewModel.orderRecapUseCase.getItmSellerItems()))

        tagManager.sendOrderPurchaseTag(OrderPurchaseTag(orderId = itmOrderId,
                                                         orderTotalValue = totalOrderItm,
                                                         orderPreparationFee = recapViewModel.paymentDetailsViewModel?.getItmPreparationFee(),
                                                         orderDeliveryValue = recapViewModel.paymentDetailsViewModel?.getItmDeliveryFee(),
                                                         orderDeliveryExtraCost = recapViewModel.paymentDetailsViewModel?.getDeliveryExtraCost()
                                                                 ?: 0.0,
                                                         orderDiscountCodeValue = recapViewModel.itmReductionsUseCase.discountAmount,
                                                         orderCouponValue = recapViewModel.itmReductionsUseCase.vouchersAmount,
                                                         orderRefundValue = recapViewModel.itmReductionsUseCase.cashbackAmount,
                                                         orderPaymentOption = if (recapViewModel.paymentMethodUseCase.getSelectedPaymentOption()?.type == ONLINE) "CB" else "borne",
                                                         orderSlotTime = recapViewModel.chooseDeliveryUseCase.getSelectedSlot()?.start?.let {
                                                             DateFormatter.formatSlotTag(it)
                                                         },
                                                         orderServiceType = recapViewModel.chooseDeliveryUseCase.getSelectedMethod()?.accessMode?.value,
                                                         orderProductQuantity = recapViewModel.orderRecapUseCase.getItmSellerItems().size,
                                                         orderItemQuantity = recapViewModel.orderRecapUseCase.getItmSellerItems().sumBy { it.quantityIncrementCount },
                                                         pickedDeliveryPartner = recapViewModel.chooseDeliveryUseCase.getDeliveryServiceProviderMetadatas()?.label,
                                                         shoppingCartItems = recapViewModel.orderRecapUseCase.getItmSellerItems(),
                                                         hasEarnedStickers = recapViewModel.hasEarnedStickers
        ))
    }

    private fun tagMkpOrders() {
        val orderRecap = recapViewModel.orderRecap
        val mkpOrders = orderRecap?.orders?.filter { it.seller.id != ITM_SELLER_ID }
        if (!FeatureFlippingConfig.isMkpV2Enabled() || mkpOrders.isNullOrEmpty()) {
            return
        }

        mkpOrders.map { order ->
            tagManager.sendOrderPurchaseTag(OrderPurchaseTag(orderId = order.id,
                                                             orderTotalValue = order.amount,
                                                             orderPreparationFee = 0.0,
                                                             orderDeliveryValue = order.selectedPackage?.pickedShippingType?.price
                                                                     ?: 0.0,
                                                             orderDeliveryExtraCost = 0.0,
                                                             orderDiscountCodeValue = 0.0,
                                                             orderCouponValue = 0.0,
                                                             orderRefundValue = 0.0,
                                                             orderPaymentOption = if (recapViewModel.paymentMethodUseCase.getSelectedPaymentOption()?.type == ONLINE) "CB" else "borne",
                                                             orderSlotTime = (order.selectedPackage?.totalDeliveryTime ?: order.selectedPackage?.leadTimeToShip)?.let {
                                                                 formatDeliveryDatePackages(it, true)
                                                             },
                                                             orderServiceType = order.selectedPackage?.pickedShippingType?.name,
                                                             orderProductQuantity = order.itemsNumber
                                                                     ?: 0,
                                                             orderItemQuantity = recapViewModel.orderRecapUseCase.getMkpSellerItems(order.seller.id).sumBy { it.quantityIncrementCount },
                                                             pickedDeliveryPartner = "",
                                                             shoppingCartItems = recapViewModel.orderRecapUseCase.getMkpSellerItems(order.seller.id),
                                                             hasEarnedStickers = recapViewModel.hasEarnedStickers
            ), true)
        }
    }
}
