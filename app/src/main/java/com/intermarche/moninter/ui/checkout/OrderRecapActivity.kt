package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.transition.TransitionManager
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.trackers.google.CHECKOUT_STEP.RECAP
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.fullAddress
import com.intermarche.moninter.core.fullStoreName
import com.intermarche.moninter.data.advertisement.AdClickAction
import com.intermarche.moninter.data.advertisement.OnAdClickListener
import com.intermarche.moninter.databinding.OrderRecapActivityBinding
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.MARKET_PLACE
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.openCustomTab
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
import kotlinx.android.synthetic.main.order_recap_activity.*
import kotlinx.android.synthetic.main.order_recap_remaining_cart.*
import kotlinx.android.synthetic.main.payment_recap_infos_details.*
import timber.log.Timber
import java.util.Currency
import java.util.Locale
import javax.inject.Inject

class OrderRecapActivity : CheckoutFlowActivity(R.layout.order_recap_activity, false, sendEcomCheckoutProgress = false) {
    @Inject override lateinit var viewModel: CheckoutViewModel
    @Inject lateinit var exceptionReporter: ExceptionReporter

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

    private val luckyCartContainer by bindView<FrameLayout>(R.id.recap_lucky_cart_container)

    val disposable = CompositeDisposable()

    /* ******************* */
    /*      Lifecycle      */
    /* ******************* */

    val binding by bind<OrderRecapActivityBinding>(R.id.order_recap_activity)


    override fun injectAndInit(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
        viewModel.inValidateCacheAfterOrder()
        supportActionBar?.setDisplayShowTitleEnabled(true)
        order_recap_price_list.go()
        tagManager.openOrderSummary()
        disposable += viewModel.orderSummary({ url -> openCustomTab(url) })
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(::initViews) {
                    Timber.e(it.toString())
                    CrashlyticsExceptionReporter.reportNotFatalException(it, "${OrderRecapActivity::class.java.simpleName}injectAndInit")
                }

        disposable += viewModel.getLuckyCartGame().subscribe({ banner ->
                                                                 banner.setOnAdClickListener(object : OnAdClickListener {
                                                                     override fun onAdClicked(clickAction: AdClickAction) {
                                                                         if (clickAction.type == AdClickAction.TYPE_GAME) {
                                                                             clickAction.src?.let { gameUrl ->
                                                                                 openCustomTab(gameUrl)
                                                                             }
                                                                         }
                                                                     }
                                                                 })
                                                                 luckyCartContainer.addView(banner.getView(this))
                                                             }, {
                                                                 luckyCartContainer.removeAllViews()
                                                                 Timber.e(it)
                                                             })
    }

    override fun onSupportNavigateUp(): Boolean {
        gotToHomeActivity()
        return true
    }

    override fun onBackPressed() = gotToHomeActivity()

    private fun initViews(orderSummary: UiOrderSummary) {
        binding.paymentDetails = viewModel.paymentDetailsViewModel
        binding.model = orderSummary.shopAnimations
        title_cart_total.text = orderSummary.cartItemCountLabel
        orderNumberView.text = orderSummary.orderNumber
        cartAmountView.text = orderSummary.totalPayableLabel
        slotLabelView.text = orderSummary.slotLabel
        accessModeView.text = orderSummary.accessModeLabel
        accessModeImageView.setImageResource(orderSummary.accesModeImageRes)
        storeLabelView.text = orderSummary.store.fullStoreName
        storeAddressView.text = orderSummary.storeAddressLabel
        paymentMethodView.text = orderSummary.paymentOptionLabel
        addReminderButton.setOnClickListener {
            addEventToCalendar(title = getString(R.string.order_reminder_event_title),
                               startDate = viewModel.form.pickedSlot!!.startTime,
                               endDate = viewModel.form.pickedSlot!!.endTime,
                               location = orderSummary.store.fullAddress)
        }
        viewModel.orderTag?.let {
            tagManager.sendOrderRecapECom(it)
        }
        viewModel.orderPurchaseTag?.let {
            tagManager.sendOrderPurchaseTag(it)
        }
        viewModel.form.pickedSlot?.let { (method, timeSlot) ->
            tagManager.logOrderRecap(timeSlot = timeSlot,
                                     method = method,
                                     orderId = orderSummary.orderRecap.orderId,
                                     totalPrice = orderSummary.totalPayable,
                                     cartTotalQuantity = orderSummary.cartItemCount,
                                     cashbackWasUsed = viewModel.useCashback,
                                     benefitCodeWasUsed = viewModel.currentBenefitCode != null,
                                     couponWasUsed = viewModel.userCoupons.isNotEmpty(),
                                     paymentMethod = viewModel.form.paymentMethod?.value)

            tagManager.sendOrderConfirmation(orderId = orderSummary.orderRecap.orderId,
                                             totalPrice = orderSummary.totalPayable
            )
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
        setupBenefitsCart()
        if (LocalFeatureFlipping.isFeatureActivated(MARKET_PLACE)) {
            manageRemainingOrderProducts()
        }
    }

    private fun manageRemainingOrderProducts() {
        disposable += viewModel.observeMkpItems()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ listOfItems ->
                               if (listOfItems.isNotEmpty()) {
                                   remainingOrderSection.show()
                                   val numberOfProducts = listOfItems.size
                                   val total = listOfItems.sumByDouble { item ->
                                       item.price
                                   }
                                   remaining_cart_total.text = this.getString(R.string.order_recap_remaining_cart_details, numberOfProducts.toString(), PriceFormatter.format(Locale.getDefault(), currency = currency, price = total)).toHtmlSpanned()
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

    private fun setupBenefitsCart() {
        val uiCartBenefits = viewModel.shoppingCartSummary.uiCartBenefits
        uiCartBenefits?.let {
            if (it.userHasLoyaltyCard) {
                cart_benefit_loyalty_card.visibility = View.VISIBLE
                cart_benefit_loyalty_card_price.text = it.totalLoyaltyCardBenefit
                        ?: PriceFormatter.format(Locale.FRANCE, Currency.getInstance("EUR"), 0.0)
            } else {
                cart_benefit_loyalty_card.visibility = View.GONE
            }
            cart_benefit_discount_price.text = it.totalDiscount
                    ?: PriceFormatter.format(Locale.FRANCE, Currency.getInstance("EUR"), 0.0)
        } ?: benefit_container.go()

    }

    override fun onResume() {
        super.onResume()
    }

    private fun gotToHomeActivity() {
        viewModel.tearDown()
        injector.releaseCheckoutComponent()
        tagManager.closeOrderSummary()
        goTo(HomeActivity.createIntent(this).apply { addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP) })
    }
}
