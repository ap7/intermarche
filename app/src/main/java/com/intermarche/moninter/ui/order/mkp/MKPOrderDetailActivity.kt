package com.intermarche.moninter.ui.order.mkp

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.os.bundleOf
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.core.analytics.OrderHistoryAnalyticsKeys.MoreMenuAction
import com.intermarche.moninter.databinding.OrderMkpDetailsItemBinding
import com.intermarche.moninter.domain.order.OrderAlreadyConfirmedException
import com.intermarche.moninter.domain.product.Seller
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.mkp.sellerinfo.MkpSellerInfoActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.order.OrderDetailActivityResultContract.Companion.EXTRA_ORDER_CANCELED_RESULT
import com.intermarche.moninter.ui.order.OrderDetailActivityResultContract.Companion.EXTRA_SYNC_CART_RESULT
import com.intermarche.moninter.ui.order.OrderType
import com.intermarche.moninter.ui.order.mkp.TypeEventMKPOrderDetail.AskToCancelMkpOrder
import com.intermarche.moninter.ui.order.mkp.TypeEventMKPOrderDetail.AskToMakeTheSameOrderAgain
import com.intermarche.moninter.ui.order.mkp.TypeEventMKPOrderDetail.CancelMkpOrderFail
import com.intermarche.moninter.ui.order.mkp.TypeEventMKPOrderDetail.CancelMkpOrderSuccess
import com.intermarche.moninter.ui.order.mkp.TypeEventMKPOrderDetail.ReorderSuccess
import com.intermarche.moninter.ui.order.mkp.contact.MkpSellerContactActivity
import com.intermarche.moninter.ui.order.mkp.rating.SellerRatingFormActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.SnackbarType
import com.intermarche.moninter.utils.displayPdfFileOrShowError
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject

class MKPOrderDetailActivity : BaseActivity(layoutId = R.layout.order_mkp_details_item) {
    companion object {
        const val EXTRA_KEY_MKP = "EXTRA_ORDER"
        fun createIntent(source: Context, orderId: String): Intent {
            return Intent(source, MKPOrderDetailActivity::class.java)
                .apply {
                    putExtra(EXTRA_KEY_MKP, orderId)
                }
        }
    }

    private val sellerRatingFormActivityLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            when (it.resultCode) {
                RESULT_OK -> viewModel.fetchOrderDetails()
                else -> Unit
            }
        }

    @Inject
    lateinit var mkpDetailOrderViewModelFactoryBuilder: MKPOrderDetailViewModelFactoryBuilder
    val viewModel by viewModels<MKPOrderDetailViewModel> {
        mkpDetailOrderViewModelFactoryBuilder.build(
            intent.getStringExtra(EXTRA_KEY_MKP)!!,
        )
    }
    val binding by bind<OrderMkpDetailsItemBinding>(R.id.mkp_view_order_details)
    val disposable = CompositeDisposable()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        initToolbar()
        supportActionBar?.apply {
            setDisplayShowTitleEnabled(true)
            setDisplayHomeAsUpEnabled(true)
        }

        toolbar?.setNavigationOnClickListener { finish() }
        setTitleInToolbar(getString(R.string.mk_order_details_activity_title, viewModel.orderId))
        binding.viewModel = viewModel
        binding.lifecycleOwner = this
        handleActions()
    }

    @Suppress("LongMethod")
    private fun handleActions() {
        viewModel.onEvent.observe(this) { event ->
            when (event) {
                TypeEventMKPOrderDetail.FetchDetailsEnded -> invalidateOptionsMenu()
                AskToMakeTheSameOrderAgain -> showRelaunchOrderDialog()
                AskToCancelMkpOrder -> showCancelOrderConfirmationDialog()
                CancelMkpOrderFail -> displaySnackbar(
                    messageRes = R.string.order_details_cancellation_failed,
                    duration = Snackbar.LENGTH_LONG,
                )

                CancelMkpOrderSuccess -> addResultAndFinish(
                    bundleOf(EXTRA_ORDER_CANCELED_RESULT to OrderType.MKP()),
                )

                is ReorderSuccess ->
                    addResultAndFinish(bundleOf(EXTRA_SYNC_CART_RESULT to true))

                is TypeEventMKPOrderDetail.NavigateToSellerContact -> {
                    tagManager.tagContactSellerButtonClick()
                    goTo(
                        MkpSellerContactActivity.createIntent(
                            source = this,
                            orderId = event.orderId,
                            sellerId = event.sellerId,
                        ),
                    )
                }

                TypeEventMKPOrderDetail.DownloadInvoiceError ->
                    displaySnackbar(
                        messageRes = R.string.error_ws,
                        actionLabelRes = R.string.ok,
                        duration = Snackbar.LENGTH_LONG,
                        snackbarType = SnackbarType.ERROR,
                    ) { it.dismiss() }

                is TypeEventMKPOrderDetail.ShareInvoiceFile -> {
                    displayPdfFileOrShowError(event.uri)
                }

                is TypeEventMKPOrderDetail.NavigateToSellerInfo -> {
                    goTo(MkpSellerInfoActivity.createIntent(this, event.seller))
                }

                is TypeEventMKPOrderDetail.ConfirmOrderReceptionError -> {
                    if (event.throwable is OrderAlreadyConfirmedException) {
                        showAlertDialog {
                            setTitle(R.string.order_details_mkp_confirm_order_error_title)
                            setMessage(R.string.order_details_mkp_confirm_order_error_message)
                            setPositiveButton(R.string.close_dialog) { dialog, _ ->
                                dialog.dismiss()
                            }
                        }
                    } else {
                        displaySnackbar(
                            messageRes = event.throwable.toCommonErrorStringRes(
                                specificMessageRes = R.string.error_tech_message,
                            ),
                            actionLabelRes = R.string.retry,
                            duration = Snackbar.LENGTH_LONG,
                            snackbarType = SnackbarType.ERROR,
                        ) {
                            viewModel.confirmOrderReception()
                        }
                    }
                }

                TypeEventMKPOrderDetail.OpenSellerRatingPopup -> {
                    tagManager.tagConfirmOrderPopup()
                    showAlertDialog {
                        setTitle(R.string.order_details_mkp_rate_seller_popup_title)
                        setMessage(R.string.order_details_mkp_rate_seller_popup_message)
                        setPositiveButton(R.string.mkp_detail_rate_vendor) { dialog, _ ->
                            dialog.dismiss()
                            tagSellerRatingFormRedirection()
                            sellerRatingFormActivityLauncher.launch(
                                SellerRatingFormActivity.createIntent(
                                    this@MKPOrderDetailActivity,
                                    viewModel.orderId,
                                ),
                            )
                        }
                        setNegativeButton(R.string.close_dialog) { dialog, _ ->
                            dialog.dismiss()
                        }
                    }
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.mkp_order_detail_menu, menu)
        val trackingMenuItem = menu.findItem(R.id.mkp_order_detail_menu_tracking_package)
        trackingMenuItem.isVisible = viewModel.urlTrackingForParcel.get().isNotBlank()
        val invoiceDownloadItem = menu.findItem(R.id.mkp_order_detail_menu_download_invoices)
        invoiceDownloadItem.isVisible = viewModel.order?.invoices?.isNotEmpty() ?: false
        val vendorPageItem = menu.findItem(R.id.mkp_order_detail_menu_vendor_page)
        vendorPageItem.isVisible = viewModel.order?.seller?.id?.isNotBlank() ?: false
        val rateVendorPageItem = menu.findItem(R.id.mkp_order_detail_menu_rate_vendor)
        rateVendorPageItem.isVisible = viewModel.canRateSeller.get()
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean =
        when (item.itemId) {
            R.id.mkp_order_detail_menu_tracking_package -> {
                tagManager.tagOrderHistoryMoreMenuActionClicked(MoreMenuAction.PackageTracking)
                openCustomTab(viewModel.urlTrackingForParcel.get())
                true
            }

            R.id.mkp_order_detail_menu_download_invoices -> {
                tagManager.tagOrderHistoryMoreMenuActionClicked(MoreMenuAction.DownloadInvoice)
                viewModel.downloadLastInvoice()
                true
            }

            R.id.mkp_order_detail_menu_vendor_page -> {
                tagManager.tagOrderHistoryMoreMenuActionClicked(MoreMenuAction.VendorPage)
                viewModel.order?.let {
                    goTo(
                        MkpSellerInfoActivity.createIntent(
                            this,
                            Seller(it.seller.id, it.seller.name),
                        ),
                    )
                }
                true
            }

            R.id.mkp_order_detail_menu_rate_vendor -> {
                tagSellerRatingFormRedirection()
                sellerRatingFormActivityLauncher.launch(
                    SellerRatingFormActivity.createIntent(this, viewModel.orderId),
                )
                true
            }

            else -> super.onOptionsItemSelected(item)
        }

    override fun onDestroy() {
        disposable.clear()
        super.onDestroy()
    }

    private fun showRelaunchOrderDialog() {
        tagManager.tagInteractionOnRelaunchOrderButton()
        dialog?.dismiss()
        dialog = showAlertDialog {
            setTitle(R.string.order_relaunch_order)
            setMessage(
                MonInterApplication.getStringI18N(R.string.order_relaunch_product_alert_message_mkp),
            )
            setPositiveButton(R.string.order_relaunch_poduct_add_all) { dialog, _ ->
                dialog.dismiss()
                viewModel.addProductsToCart()
            }
            setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
        }
    }

    private fun showCancelOrderConfirmationDialog() {
        dialog = showAlertDialog {
            setTitle(R.string.order_details_cancellation_dialog_title)
            setMessage(R.string.order_details_cancellation_dialog_msg)
            setPositiveButton(R.string.no) { _, _ -> }
            setNegativeButton(R.string.ok) { _, _ ->
                viewModel.cancelMkpOrder()
            }
        }
    }

    private fun addResultAndFinish(bundle: Bundle) {
        setResult(
            Activity.RESULT_OK,
            Intent().apply {
                putExtras(bundle)
            },
        )
        finish()
    }

    // ================================================
    // BaseActivity
    // ================================================

    override fun shouldLockOrientation(): Boolean {
        return true
    }

    // tracking
    private fun tagSellerRatingFormRedirection() {
        viewModel.order?.seller?.name?.let {
            tagManager.tagOpenSellerForm(it)
        }
    }
}
