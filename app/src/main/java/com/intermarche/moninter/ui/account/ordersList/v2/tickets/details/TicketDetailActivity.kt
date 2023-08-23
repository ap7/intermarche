package com.intermarche.moninter.ui.account.ordersList.v2.tickets.details

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.tickets.StoreTicket
import com.intermarche.moninter.domain.account.tickets.detail.TicketDetail
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.ordersList.v2.OrdersHistoryActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.utils.displayPdfFileOrShowError
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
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
            val uiState = viewModel.ticketDetail.collectAsStateWithLifecycle()
            MonInterTheme {
                TicketDetailScreen(
                    uiState.value,
                    ordersAction,
                )
            }
        }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        getTicket()
        viewModel.titleScreen.observe(this) {
            if (it.first > 0) {
                setTitleInToolbar("${getString(it.first)} ${it.second}")
            }
        }
        viewModel.downloadUri.observe(this) { it?.let { displayPdfFileOrShowError(it) } }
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
            TicketDetailActions.Retry -> getTicket()
            is TicketDetailActions.DownloadTicket -> {
                viewModel.getUrlForTicket(it.ticket)
            }
        }
    }
}

sealed class TicketDetailActions {
    class DownloadTicket(val ticket: TicketDetail) : TicketDetailActions()
    object Retry : TicketDetailActions()
}
