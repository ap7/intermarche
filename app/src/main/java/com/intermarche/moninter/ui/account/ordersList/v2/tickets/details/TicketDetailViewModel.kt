package com.intermarche.moninter.ui.account.ordersList.v2.tickets.details

import android.net.Uri
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.account.tickets.StoreTicket
import com.intermarche.moninter.domain.account.tickets.TicketsUseCase
import com.intermarche.moninter.domain.account.tickets.detail.ReceiptType
import com.intermarche.moninter.domain.account.tickets.detail.TicketDetail
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.ui.order.local.LocalStorageDelegate
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale
import kotlin.math.absoluteValue
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TicketsDetailViewModelFactory(
    val useCase: TicketsUseCase,
    val localStorageDelegate: LocalStorageDelegate,
    val tagManager: TagManager,
) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return TicketsDetailViewModel(useCase, localStorageDelegate, tagManager) as T
    }
}

//region Still in tech status, will disappear soon once the API sanitize the input
private const val REGEX_EXPIRE = "EXPIRE\\s+LE\\s+:\\s+([0-9]{2}\\/{1}[0-9]{2}\\/{1}[0-9]{4})"
private const val REGEX_AMOUNT = "MONTANT\\s+:\\s+(\\d+,\\d+)"
private const val REGEX_CLEAN = "(<.*?>)"
//endregion

class TicketsDetailViewModel(
    val useCase: TicketsUseCase,
    val localStorageDelegate: LocalStorageDelegate,
    val tagManager: TagManager,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _ticketDetail = MutableStateFlow(TicketDetailUiState())
    val ticketDetail: StateFlow<TicketDetailUiState> = _ticketDetail

    val titleScreen = MutableLiveData("")
    val downloadUri: MutableLiveData<Uri?> = MutableLiveData(null)
    private var lastInvoiceUri: Uri? = null

    private var listTickets: List<TicketDetail>? = null

    fun getDetailTicket(ticket: StoreTicket) {
        viewModelScope.launch(backgroundDispatcher) {
            titleScreen.postValue(
                ticket.endDate.format(
                    DateFormatter.formatter.withLocale(countryLocale)
                )
            )
            _ticketDetail.update {
                it.copy(
                    storeDetails = TicketDetailStoreUiState(
                        ticket.storeLabel,
                        ticket.storeCity,
                        ticket.storeAddress,
                        ticket.storePostCode
                    ),
                    amount = PriceFormatter.format(price = ticket.priceTicket.absoluteValue),
                    isReturn = ticket.priceTicket < 0
                )
            }
            val result = useCase.getTicketDetail(ticket.transactionId)
            if (result.isSuccess) {
                result.getOrNull()?.let { tickets ->
                    listTickets = tickets
                    formatTickets(tickets)
                }
            } else {
                result.exceptionOrNull()?.let { throwable ->
                    _ticketDetail.update {
                        it.copy(
                            details = State.Error(throwable)
                        )
                    }
                }
            }
        }
    }

    private fun formatTickets(tickets: List<TicketDetail>) {
        //region Will be removed in future US
        val creditRawText = tickets.firstOrNull { it.type == ReceiptType.CREDIT_PURCHASE }
            ?.content ?: ""
        val voucherRawText = tickets.firstOrNull { it.type == ReceiptType.VOUCHER }?.content ?: ""
        val creditExpiration = finExpirationDate(creditRawText)
        val creditAmount = findAmount(creditRawText).takeUnless { it.isBlank() }?.let {
            stringRes(R.string.account_ticket_download_entry_credit_amount, listOf(it))
        } ?: stringRes(R.string.account_ticket_download_entry_credit)
        val voucherExpiration = finExpirationDate(voucherRawText)
        val voucherAmount = findAmount(voucherRawText).takeUnless { it.isBlank() }?.let {
            stringRes(R.string.account_ticket_download_entry_voucher_amount, listOf(it))
        } ?: stringRes(R.string.account_ticket_download_entry_voucher)
        //endregion

        val linksUiState = TicketDetailLinksUiState(
            cardReceipt = tickets.any {
                it.type == ReceiptType.CREDIT_CARD_RECEIPT ||
                    it.type == ReceiptType.AMERICAN_EXPRESS_RECEIPT
            },
            creditReceipt = tickets.any {
                it.type == ReceiptType.CREDIT_PURCHASE
            },
            voucherReceipt = tickets.any {
                it.type == ReceiptType.VOUCHER
            },
            creditExpiration = creditExpiration,
            voucherExpiration = voucherExpiration,
            creditAmount = creditAmount,
            voucherAmount = voucherAmount
        )

        //region Will be removed in future US
        val contentTicket = tickets.firstOrNull { it.type == ReceiptType.RECEIPT_TRANSACTION }
            ?.content
        val cleanedString =
            if (FeatureFlippingConfig.isTicketContentDisplayEnabled()) contentTicket?.replace(
                Regex(REGEX_CLEAN), ""
            ) else null
        //endregion

        _ticketDetail.update {
            it.copy(
                linkDetails = linksUiState,
                extraDownload = tickets.any {
                    it.type != ReceiptType.RECEIPT_TRANSACTION
                },
                details = State.Success(tickets),
                content = cleanedString
            )
        }
    }

    //region Will be removed in future US
    private fun finExpirationDate(content: String): String {
        val regex = Regex(REGEX_EXPIRE)
        val matchResult = regex.find(content)
        return matchResult?.groupValues?.get(1) ?: ""
    }

    private fun findAmount(content: String): String {
        val regex = Regex(REGEX_AMOUNT)
        val matchResult = regex.find(content)
        return matchResult?.groupValues?.get(1) ?: ""
    }
    //endregion

    private fun getReceiptByType(vararg type: ReceiptType) =
        listTickets?.firstOrNull { it.type in type }

    fun getUrlForTicket(vararg types: ReceiptType) {
        viewModelScope.launch(backgroundDispatcher) {
            getReceiptByType(*types)?.let { ticketDetail ->
                tagManager.tagReceiptDownload(ticketDetail.type.name)
                useCase.getReceiptUrl(ticketDetail).onSuccess {
                    lastInvoiceUri?.let { uri ->
                        localStorageDelegate.deleteFile(uri)
                    }
                    val uri = localStorageDelegate.saveInvoiceFile(
                        "receipt_${ticketDetail.receiptId}.pdf", it
                    )
                    lastInvoiceUri = uri
                    downloadUri.postValue(uri)
                }
            }
        }
    }

    @OptIn(DelicateCoroutinesApi::class)
    override fun onCleared() {
        super.onCleared()
        GlobalScope.launch(backgroundDispatcher) {
            lastInvoiceUri?.let {
                localStorageDelegate.deleteFile(it)
            }
        }
    }
}

data class TicketDetailStoreUiState(
    val storeLabel: String,
    val storeCity: String,
    val storeAddress: String,
    val storeZipcode: String,
)

data class TicketDetailLinksUiState(
    val cardReceipt: Boolean = false,
    val creditReceipt: Boolean = false,
    val voucherReceipt: Boolean = false,
    val creditExpiration: String = "",
    val voucherExpiration: String = "",
    val creditAmount: LabelHolder = stringRes(R.string.account_ticket_download_entry_credit),
    val voucherAmount: LabelHolder = stringRes(R.string.account_ticket_download_entry_voucher)
)

data class TicketDetailUiState(
    val storeDetails: TicketDetailStoreUiState? = null,
    val amount: String? = null,
    val linkDetails: TicketDetailLinksUiState = TicketDetailLinksUiState(),
    val extraDownload: Boolean = false,
    val details: State<List<TicketDetail>> = loading(),
    val isReturn: Boolean = false,
    val content: String? = ""
)
