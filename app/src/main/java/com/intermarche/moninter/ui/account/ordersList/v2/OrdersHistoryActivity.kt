package com.intermarche.moninter.ui.account.ordersList.v2

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.SCREEN_TICKETS_LIST
import com.intermarche.moninter.domain.account.tickets.StoreTicket
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.isFrFlavor
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyLinkingActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyTosActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.management.OrdersRedirectionType
import com.intermarche.moninter.ui.account.ordersList.v2.itm.OrdersHistoryViewModel
import com.intermarche.moninter.ui.account.ordersList.v2.itm.OrdersHistoryViewModelFactory
import com.intermarche.moninter.ui.account.ordersList.v2.mkp.MkpHistoryViewModel
import com.intermarche.moninter.ui.account.ordersList.v2.mkp.MkpHistoryViewModelFactory
import com.intermarche.moninter.ui.account.ordersList.v2.tickets.TicketsHistoryViewModel
import com.intermarche.moninter.ui.account.ordersList.v2.tickets.TicketsHistoryViewModelFactory
import com.intermarche.moninter.ui.account.ordersList.v2.tickets.details.TicketDetailActivity
import com.intermarche.moninter.ui.account.sav.AccountContactFormThemesActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.order.ActionFromOrderDetailResult
import com.intermarche.moninter.ui.order.OrderDetailActivityResultContract
import com.intermarche.moninter.ui.order.OrderType
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.store.shop.view.PromoShopActivity
import com.intermarche.moninter.utils.SnackbarType
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.valueOf
import javax.inject.Inject

class OrdersHistoryActivity :
    BaseActivity(R.layout.generic_activity_nocart_compose) {

    companion object {
        const val REDIRECTION_PAGE = "redirection_type"

        fun createIntent(
            source: Context,
            redirection: OrdersRedirectionType = OrdersRedirectionType.NONE,
        ) =
            source.intentFor<OrdersHistoryActivity>().apply {
                putExtra(REDIRECTION_PAGE, redirection.name)
            }
    }

    @Inject
    lateinit var urlEnvConfig: UrlEnvConfig

    @Inject
    lateinit var viewModelItmFactory: OrdersHistoryViewModelFactory
    private val viewModelItm by viewModels<OrdersHistoryViewModel> { viewModelItmFactory }

    @Inject
    lateinit var viewModelMkpFactory: MkpHistoryViewModelFactory
    private val viewModelMkp by viewModels<MkpHistoryViewModel> { viewModelMkpFactory }

    @Inject
    lateinit var viewModelTicketsFactory: TicketsHistoryViewModelFactory
    private val viewModelTickets by viewModels<TicketsHistoryViewModel> { viewModelTicketsFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        if (isFrFlavor()) {
            findViewById<ComposeView>(R.id.generic_compose_view).setContent {
                MonInterTheme {
                    OrdersHistoryComposeScreen(
                        viewModelItm,
                        viewModelMkp,
                        viewModelTickets,
                        ordersAction,
                    )
                }
            }
            viewModelItm.getItmOrders()
            viewModelMkp.getMkpOrders()
            viewModelTickets.getTickets()
            viewModelItm.updateStartingPage(
                valueOf(intent.getStringExtra(REDIRECTION_PAGE), OrdersRedirectionType.NONE),
            )
        } else {
            findViewById<ComposeView>(R.id.generic_compose_view).setContent {
                MonInterTheme {
                    ItmOrdersHistoryOnlyScreen(
                        viewModelItm,
                        ordersAction,
                    )
                }
            }
            viewModelItm.getItmOrders()
        }

        viewModelTickets.trackingScreen.observe(this) {
            if (it != -1) {
                tagContext.updateTicketsStatus(it.toString())
                tagManager.tagScreenView(SCREEN_TICKETS_LIST)
            }
        }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            if (isTaskRoot) {
                goTo(AccountActivity.createIntent(this))
                finish()
            } else {
                super.onBackPressed()
            }
        }
        return true
    }

    private val orderDetailActivityResultLauncher =
        registerForActivityResult(OrderDetailActivityResultContract()) { result ->
            result?.let {
                when (it) {
                    is ActionFromOrderDetailResult.OrderCanceled ->
                        when (it.orderType) {
                            is OrderType.ITM -> viewModelItm.getItmOrders()
                            is OrderType.MKP -> {
                                showAlertDialog {
                                    setTitle(
                                        getString(R.string.order_mkp_cancellation_success_title),
                                    )
                                    setMessage(
                                        getString(R.string.order_mkp_cancellation_success_message),
                                    )
                                    setPositiveButton(R.string.ok) { _, _ ->
                                    }
                                }
                            }
                        }

                    ActionFromOrderDetailResult.SynchroniseCart -> showSyncCartInformationMessage()
                }
            }
        }

    private fun showSyncCartInformationMessage() {
        displaySnackbar(
            messageRes = R.string.order_relaunch_poduct_successfully_added,
            duration = Snackbar.LENGTH_LONG,
            snackbarType = SnackbarType.ERROR,
        ).apply {
            setAction(getString(R.string.order_details_see_cart)) {
                dismiss()
                goTo(ShoppingCartActivity.createIntent(this@OrdersHistoryActivity))
            }
            show()
        }
    }

    private val ordersAction: (action: OrdersHistoryActions) -> Unit = {
        when (it) {
            is OrdersHistoryActions.OrderClicked -> {
                orderDetailActivityResultLauncher.launch(OrderType.ITM(it.order.orderNumber))
            }

            OrdersHistoryActions.RetryItmOrders -> {
                viewModelItm.getItmOrders()
            }

            OrdersHistoryActions.RetryMkpOrders,
            OrdersHistoryActions.SeeMoreMkpOrders,
            -> {
                viewModelMkp.getMkpOrders()
            }

            is OrdersHistoryActions.OrderTemporalityChanged -> {
                viewModelItm.temporalityChanged(it.newPos)
            }

            OrdersHistoryActions.SeePromos -> {
                tagManager.tagGoToPromosFromEmptyOrderHistory()
                goTo(
                    PromoShopActivity.createIntent(this),
                )
            }

            is OrdersHistoryActions.MkpClicked -> {
                orderDetailActivityResultLauncher.launch(OrderType.MKP(it.id))
            }

            is OrdersHistoryActions.TicketClicked -> {
                tagManager.tagEvent(getString(R.string.interaction_tickets_detail))
                goTo(TicketDetailActivity.createIntent(this, it.ticket))
            }

            OrdersHistoryActions.RetryTicketsOrders -> {
                viewModelTickets.getTickets()
            }

            OrdersHistoryActions.CardAdvantages -> {
                openCustomTab(urlEnvConfig.loyaltyAdvantagesUrl)
            }

            OrdersHistoryActions.CardCreate -> {
                goTo(LoyaltyTosActivity.createIntent(this))
            }

            OrdersHistoryActions.CardLink -> {
                goTo(LoyaltyLinkingActivity.createIntent(this))
            }

            OrdersHistoryActions.SeeMoreTicketsOrders -> {
                viewModelTickets.requestTickets(override = false)
            }

            OrdersHistoryActions.SupportLink -> {
                goTo(AccountContactFormThemesActivity.createIntent(this))
            }
        }
    }
}

sealed class OrdersHistoryActions {
    class OrderClicked(val order: OrderPlaced) : OrdersHistoryActions()
    class MkpClicked(val id: String) : OrdersHistoryActions()
    class OrderTemporalityChanged(val newPos: Int) : OrdersHistoryActions()
    object RetryItmOrders : OrdersHistoryActions()
    object RetryMkpOrders : OrdersHistoryActions()
    object RetryTicketsOrders : OrdersHistoryActions()
    object SeePromos : OrdersHistoryActions()
    object SeeMoreMkpOrders : OrdersHistoryActions()
    object SeeMoreTicketsOrders : OrdersHistoryActions()
    class TicketClicked(val ticket: StoreTicket) : OrdersHistoryActions()
    object CardCreate : OrdersHistoryActions()
    object CardLink : OrdersHistoryActions()
    object CardAdvantages : OrdersHistoryActions()
    object SupportLink : OrdersHistoryActions()
}
