package com.intermarche.moninter.ui.account.ordersList.v2.tickets.details

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.ComposeView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.tickets.StoreTicket
import com.intermarche.moninter.domain.account.tickets.detail.ReceiptType
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.ordersList.v2.OrdersHistoryActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.toast
import javax.inject.Inject

class TicketDetailActivity : BaseActivity(R.layout.generic_activity_nocart_compose) {

    companion object {
        const val TICKET_DETAIL_KEY = "ticket_key"

        fun createIntent(source: Context, ticket: StoreTicket) =
            source.intentFor<TicketDetailActivity>().apply {
                putExtra(TICKET_DETAIL_KEY, ticket)
            }
    }

    @Inject
    lateinit var viewModelFactory: TicketsDetailViewModelFactory
    private val viewModel by viewModels<TicketsDetailViewModel> { viewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            val uiState = viewModel.ticketDetail.collectAsState()
            MonInterTheme {
                TicketDetailScreen(
                    uiState.value,
                    ordersAction
                )
            }
        }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        getTicket()
        viewModel.titleScreen.observe(this) {
            setTitleInToolbar("${getString(R.string.account_ticket_download_title)} $it")
        }
        viewModel.downloadUrl.observe(this) {
            // toast while waiting for part 3 and third API call
            if (it.isNotEmpty()) toast(it)
        }
        tagManager.tagEvent(getString(R.string.interaction_tickets_download))
    }

    private fun getTicket() {
        (intent.getParcelableExtra(TICKET_DETAIL_KEY) as? StoreTicket)?.let {
            viewModel.getDetailTicket(it)
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            if (isTaskRoot) {
                goTo(OrdersHistoryActivity.createIntent(this))
                finish()
            } else {
                super.onBackPressed()
            }
        }
        return true
    }

    private val ordersAction: (action: TicketDetailActions) -> Unit = {
        when (it) {
            TicketDetailActions.DownloadCardReceipt -> {
                viewModel.getUrlForTicket(
                    ReceiptType.CREDIT_CARD_RECEIPT,
                    ReceiptType.AMERICAN_EXPRESS_RECEIPT
                )
            }
            TicketDetailActions.DownloadCredit -> {
                viewModel.getUrlForTicket(ReceiptType.CREDIT_PURCHASE)
            }
            TicketDetailActions.DownloadReceipt -> {
                viewModel.getUrlForTicket(ReceiptType.RECEIPT_TRANSACTION)
            }
            TicketDetailActions.DownloadVoucher -> {
                viewModel.getUrlForTicket(ReceiptType.VOUCHER)
            }
            TicketDetailActions.Retry -> getTicket()
        }
    }
}

sealed class TicketDetailActions {
    object DownloadReceipt : TicketDetailActions()
    object DownloadCredit : TicketDetailActions()
    object DownloadCardReceipt : TicketDetailActions()
    object DownloadVoucher : TicketDetailActions()
    object Retry : TicketDetailActions()
}
