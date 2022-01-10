package com.intermarche.moninter.ui.order

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager.ADD_TO_CART_FROM.HISTORIC
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.addEventToCalendar
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.isLandscape
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.functions.BiFunction
import io.reactivex.rxkotlin.plusAssign
import javax.inject.Inject
import timber.log.Timber

class OrderDetailActivity : BaseActivity(R.layout.order_detail_activity) {

    companion object {
        const val EXTRA_SYNC_CART_RESULT = "EXTRA_SYNC_CART_RESULT"
        private const val EXTRA_ORDER = "EXTRA_ORDER"
        fun createIntent(source: Activity, order: OrderPlaced) =
            source.intentFor<OrderDetailActivity>().apply {
                putExtra(EXTRA_ORDER, order)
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
            this::addReminder,
            this::displayInvoice,
            this::showOrderDialog
        )
    }

    private lateinit var order: OrderPlaced

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        order = intent.getParcelableExtra(EXTRA_ORDER) ?: return finish()
        supportActionBar?.apply {
            setDisplayShowTitleEnabled(true)
            setDisplayHomeAsUpEnabled(true)
            title =
                getString(R.string.order_details_activity_title, order.toCreationDateTimeLabel(at = resources.getString(R.string.at)))
        }
        toolbar?.setNavigationOnClickListener { finish() }

        disposables += viewModel.isEcommerceAvailable()
            .subscribe({
                isEcomAvailable = it
                viewManager.setData(order, remoteOrderStatusConfigUseCase.remoteOrderStatusConfig)
            }, {
                Timber.e(it)
                CrashlyticsExceptionReporter.reportNotFatalException(
                    it,
                    "${this::class.java.simpleName}.isEcommerceAvailable()"
                )
            })

        if (viewModel.shouldShowFullScreenBarcodeOnCreate(isLandscape)) showFullScreen()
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
                    this,
                    appellant = getString(R.string.interaction_cancel_order),
                    eventLabel = orderNumber
                )
                setResult(Activity.RESULT_OK)
                finish()
            }, { showCancellationFailedSnackBar() })
    }

    private fun addReminder(order: OrderPlaced) {

        addEventToCalendar(
            title = getString(R.string.order_reminder_event_title),
            startDate = order.pickupTimeSlot.start,
            endDate = order.pickupTimeSlot.end,
            location = null /* Still missing in WS*/
        )
    }

    private fun showCancellationDialog(orderNumber: String) {
        dialog = showAlertDialog {
            setTitle(R.string.order_details_cancellation_dialog_title)
            setMessage(R.string.order_details_cancellation_dialog_msg)
            setPositiveButton(R.string.ok) { dialog, _ ->
                dialog.dismiss()
                cancelOrder(orderNumber)
            }
            setNegativeButton(R.string.no) { dialog, _ -> dialog.dismiss() }
        }
    }

    private fun showCancellationFailedSnackBar() {
        displaySnackbar(
            messageResId = R.string.order_details_cancellation_failed,
            duration = Snackbar.LENGTH_LONG
        )
    }

    private fun displayInvoice(invoiceUrl: String) {
        val browserIntent = Intent(Intent.ACTION_VIEW)
        browserIntent.setDataAndType(Uri.parse(invoiceUrl), "application/pdf")
        startActivity(browserIntent)
    }

    private fun showFullScreen() = goTo(OrderBarcodeActivity.createIntent(this, order.orderNumber))

    private fun showOrderDialog() {

        val availableProductsNumber = viewModel.getAvailableProductsNumber(order)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())

        val availableProductsTotalPrice = viewModel.getAvailableProductsTotalPrice(order)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())

        disposables += Observable.zip(
            availableProductsNumber,
            availableProductsTotalPrice,
            BiFunction { availableProductNumber: Int, productsTotalPrice: Double ->
                if (availableProductNumber == 0) {
                    showUnavailableProductsDialog()
                } else {
                    showRelaunchOrderDialog(availableProductNumber, productsTotalPrice)
                }
            }
        ).subscribe({}, {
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

    private fun showRelaunchOrderDialog(availableProductNumber: Int, productsTotalPrice: Double) {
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
                addProductsToCart()
            }
            setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
        }
    }

    private fun addProductsToCart() {
        // Insert quantity events into database
        order.items.map {
            it.product?.let { prod ->
                viewModel.updateItemQuantity(prod, it.quantityIncrementCount, withSync = false)
                tagManager.sendAddToCartECom(
                    product = prod,
                    newQuantity = it.quantityIncrementCount,
                    oldQuantity = 0,
                    context = this,
                    form = HISTORIC
                )
            }
        }
        synchronizeCart()
    }

    private fun synchronizeCart() {
        // Inform previous activity to display snackBar for cart redirection
        setResult(
            Activity.RESULT_OK,
            Intent().apply {
                putExtra(EXTRA_SYNC_CART_RESULT, true)
            }
        )
        // Sync Cart
        viewModel.syncCart()
        finish()
    }

    // ================================================
    // BaseActivity
    // ================================================

    override fun shouldLockOrientation(): Boolean {
        return false
    }
}
