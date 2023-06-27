package com.intermarche.moninter.ui.order.itm

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ProgressBar
import androidx.compose.ui.platform.ComposeView
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager.ADD_TO_CART_FROM.HISTORIC
import com.intermarche.moninter.analytics.data.OrderHistoryAnalyticsKeys.MoreMenuAction
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.organisms.EmptyState
import com.intermarche.moninter.ui.order.OrderDetailActivityResultContract.Companion.EXTRA_ORDER_CANCELED_RESULT
import com.intermarche.moninter.ui.order.OrderDetailActivityResultContract.Companion.EXTRA_SYNC_CART_RESULT
import com.intermarche.moninter.ui.order.OrderType
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.SnackbarType
import com.intermarche.moninter.utils.addEventToCalendar
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.displayPdfFileOrShowError
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.isLandscape
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import javax.inject.Inject
import kotlinx.coroutines.launch
import timber.log.Timber

class OrderDetailActivity : BaseActivity(R.layout.order_detail_activity) {

    companion object {
        private const val EXTRA_ORDER_ID = "EXTRA_ORDER_ID"
        fun createIntent(source: Context, orderId: String) =
            source.intentFor<OrderDetailActivity>().apply {
                putExtra(EXTRA_ORDER_ID, orderId)
            }
    }

    @Inject
    lateinit var viewModel: OrderDetailViewModel

    private val disposables = CompositeDisposable()
    private var isEcomAvailable: Boolean = false

    private val viewManager by unsafeLazy {
        OrderViewManager(
            rootView.findViewById(R.id.order_details_list),
            isEcomAvailable,
            this::showCancellationDialog,
            this::showOrderDialog
        )
    }

    private var orderId: String? = null
    private val loader: ProgressBar by lazy { findViewById(R.id.order_detail_loader) }
    private val emptyState: ComposeView by lazy { findViewById(R.id.order_detail_empty_state) }
    private val loadingInvoiceView: View by lazy {
        findViewById(R.id.order_detail_invoice_loading_view)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        orderId = intent.getStringExtra(EXTRA_ORDER_ID) ?: return finish()
        supportActionBar?.apply {
            setDisplayShowTitleEnabled(true)
            setDisplayHomeAsUpEnabled(true)
            title = getString(
                R.string.order_details_activity_title,
                orderId
            )
        }
        toolbar?.setNavigationOnClickListener { finish() }
        manageOrderDetail()
        if (viewModel.shouldShowFullScreenBarcodeOnCreate(isLandscape)) showFullScreen()
    }

    private fun manageOrderDetail() {
        emptyState.setContent {
            MonInterTheme {
                EmptyState(
                    titleRes = R.string.error_unexpected,
                    primaryActionLabelRes = R.string.retry,
                    primaryAction = {
                        orderId?.let {
                            viewModel.fetchOrderDetails(it)
                        }
                    }
                )
            }
        }
        viewModel.state.observe(this) {
            invalidateOptionsMenu()
            when (it) {
                is State.Loading -> {
                    emptyState.go()
                    loader.show()
                }

                is State.Success -> {
                    emptyState.go()
                    loader.go()
                    viewManager.setData(
                        it.data,
                        remoteOrderStatusConfigUseCase.remoteOrderStatusConfig
                    )
                }

                is State.Error -> {
                    loader.go()
                    emptyState.show()
                }
            }
        }
        disposables += viewModel.isEcommerceAvailable()
            .subscribe({
                isEcomAvailable = it
                orderId?.let {
                    viewModel.fetchOrderDetails(it)
                } ?: finish()
            }, {
                Timber.e(it)
                CrashlyticsExceptionReporter.reportNotFatalException(
                    it,
                    "${this::class.java.simpleName}.isEcommerceAvailable()"
                )
            })

        initDownloadView()
    }

    private fun initDownloadView() {
        lifecycleScope.launchWhenResumed {
            launch {
                viewModel.loadingInvoiceState.collect {
                    loadingInvoiceView.isVisible = it
                }
            }
            launch {
                viewModel.event.collect {
                    when (it) {
                        OrderDetailEventType.DownloadInvoiceError -> displaySnackbar(
                            messageRes = R.string.error_ws,
                            actionLabelRes = R.string.ok,
                            duration = Snackbar.LENGTH_LONG,
                            snackbarType = SnackbarType.ERROR
                        ) { it.dismiss() }

                        is OrderDetailEventType.ShareInvoiceFile ->
                            displayPdfFileOrShowError(it.uri)
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        tagManager.sendAccountOrderDetailViewTag()
    }

    override fun onPause() {
        dialog?.dismiss()
        disposables.clear()
        super.onPause()
    }

    // ================================================
    // Private methods
    // ================================================

    private fun cancelOrder(orderNumber: String) {
        disposables += viewModel.cancelOrder(orderNumber)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .doOnSubscribe { viewManager.startLoading() }
            .doFinally { viewManager.endLoading() }
            .subscribe({
                tagManager.tagEvent(
                    appellant = getString(R.string.interaction_cancel_order),
                    eventLabel = orderNumber
                )
                setResult(
                    Activity.RESULT_OK,
                    Intent().putExtra(EXTRA_ORDER_CANCELED_RESULT, OrderType.ITM())
                )
                finish()
            }, { showCancellationFailedSnackBar() })
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.itm_order_detail_menu, menu)
        val reminderMenuItem = menu.findItem(R.id.itm_order_detail_menu_calendar)
        val invoiceMenuItem = menu.findItem(R.id.itm_order_detail_menu_download_invoices)
        (viewModel.state.value as? State.Success)?.data?.let { orderPlaced ->
            reminderMenuItem.isVisible = orderPlaced.canHaveReminder
            invoiceMenuItem.isVisible = orderPlaced.canDisplayInvoice
        }
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        R.id.itm_order_detail_menu_calendar -> {
            viewManager.orderPlaced?.let {
                tagManager.tagOrderHistoryMoreMenuActionClicked(MoreMenuAction.AddToCalendar)
                addReminder(it)
            }
            true
        }

        R.id.itm_order_detail_menu_download_invoices -> {
            viewManager.orderPlaced?.invoiceUrl?.let {
                tagManager.tagOrderHistoryMoreMenuActionClicked(MoreMenuAction.DownloadInvoice)
                viewModel.downloadInvoice(it, orderId)
            }
            true
        }

        else -> super.onOptionsItemSelected(item)
    }

    private fun addReminder(order: OrderPlaced) {
        addEventToCalendar(
            title = getString(R.string.itm_order_reminder_event_title),
            startDate = order.pickupTimeSlot?.start,
            endDate = order.pickupTimeSlot?.end,
            location = null /* Still missing in WS*/
        )
    }

    private fun showCancellationDialog(orderNumber: String) {
        dialog = showAlertDialog {
            setTitle(R.string.order_details_cancellation_dialog_title)
            setMessage(R.string.order_details_cancellation_dialog_msg)
            setNegativeButton(R.string.ok) { dialog, _ ->
                dialog.dismiss()
                cancelOrder(orderNumber)
            }
            setPositiveButton(R.string.no) { dialog, _ -> dialog.dismiss() }
        }
    }

    private fun showCancellationFailedSnackBar() {
        displaySnackbar(
            messageRes = R.string.order_details_cancellation_failed,
            duration = Snackbar.LENGTH_LONG
        )
    }

    private fun showFullScreen() = orderId?.let {
        goTo(OrderBarcodeActivity.createIntent(this, it))
    }

    private fun showOrderDialog(order: OrderPlaced) {
        tagManager.tagInteractionOnRelaunchOrderButton()
        val availableProductsNumber = viewModel.getAvailableProductsNumber(order)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())

        val availableProductsTotalPrice = viewModel.getAvailableProductsTotalPrice(order)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())

        disposables += Observable.zip(
            availableProductsNumber,
            availableProductsTotalPrice
        ) { availableProductNumber: Int, productsTotalPrice: Double ->
            Pair(availableProductNumber, productsTotalPrice)
        }.subscribe({ (availableProductNumber: Int, productsTotalPrice: Double) ->
            if (availableProductNumber == 0) {
                showUnavailableProductsDialog()
            } else {
                showRelaunchOrderDialog(
                    order,
                    availableProductNumber,
                    productsTotalPrice
                )
            }
        }, {
            Timber.e(it)
            CrashlyticsExceptionReporter.reportNotFatalException(
                it,
                "${this::class.java.simpleName}.Observable.zip()"
            )
        })
    }

    private fun showUnavailableProductsDialog() {
        dialog = showAlertDialog {
            setTitle(R.string.order_relaunch_poduct_not_available_title)
            setMessage(getString(R.string.order_relaunch_poduct_not_available_message))
            setPositiveButton(R.string.ok) { dialog, _ ->
                dialog.dismiss()
            }
        }
    }

    private fun showRelaunchOrderDialog(
        order: OrderPlaced,
        availableProductNumber: Int,
        productsTotalPrice: Double
    ) {
        val allProductsNumber = order.itemCount
        dialog = showAlertDialog {
            setTitle(R.string.order_relaunch_order)
            setMessage(
                getString(
                    R.string.order_relaunch_product_alert_message,
                    availableProductNumber.toString(),
                    allProductsNumber.toString(),
                    productsTotalPrice.toString()
                ).toHtmlSpanned()
            )
            setPositiveButton(R.string.order_relaunch_poduct_add_all) { dialog, _ ->
                dialog.dismiss()
                addProductsToCart(order)
            }
            setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
        }
    }

    @Suppress("TooGenericExceptionCaught", "SwallowedException")
    private fun addProductsToCart(order: OrderPlaced) {
        try {
            val addedItems = viewModel.reorder(order)
            addedItems.forEach { (product, quantity) ->
                tagManager.tagAddToCart(
                    product = product,
                    newQuantity = quantity,
                    oldQuantity = 0,
                    from = HISTORIC
                )
            }
        } catch (e: Exception) {
            displaySnackbar(R.string.error_operation_failed)
        }

        // Inform previous activity to display snackBar for cart redirection
        setResult(
            Activity.RESULT_OK,
            Intent().apply {
                putExtra(EXTRA_SYNC_CART_RESULT, true)
            }
        )
        finish()
    }

// ================================================
// BaseActivity
// ================================================

    override fun shouldLockOrientation(): Boolean {
        return false
    }
}
