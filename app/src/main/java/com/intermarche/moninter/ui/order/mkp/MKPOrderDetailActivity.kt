package com.intermarche.moninter.ui.order.mkp

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.core.os.bundleOf
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.databinding.OrderMkpDetailsItemBinding
import com.intermarche.moninter.domain.order.OrderPlacedV2Created
import com.intermarche.moninter.domain.product.Vendeur
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.order.mkp.TypeEventMKPOrderDetail.AskToCancelMkpOrder
import com.intermarche.moninter.ui.order.mkp.TypeEventMKPOrderDetail.AskToMakeTheSameOrderAgain
import com.intermarche.moninter.ui.order.mkp.TypeEventMKPOrderDetail.CancelMkpOrderFail
import com.intermarche.moninter.ui.order.mkp.TypeEventMKPOrderDetail.CancelMkpOrderSuccess
import com.intermarche.moninter.ui.order.mkp.contact.MkpSellerContactActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.databinding.observe
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import io.reactivex.CompletableObserver
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.rxkotlin.plusAssign
import javax.inject.Inject

class MKPOrderDetailActivity : BaseActivity(layoutId = R.layout.order_mkp_details_item) {
    companion object {
        const val EXTRA_SYNC_CART_RESULT = "EXTRA_SYNC_CART_RESULT"
        const val EXTRA_ORDER_CANCELED_RESULT = "EXTRA_ORDER_CANCELED_RESULT"
        const val EXTRA_KEY_MKP = "EXTRA_ORDER"
        fun createIntent(source: Context, order: OrderPlacedV2Created): Intent {
            return Intent(source, MKPOrderDetailActivity::class.java)
                .apply {
                    putExtra(EXTRA_KEY_MKP, order)
                }
        }
    }

    @Inject
    lateinit var mkpDetailOrderViewModelFactoryBuilder: MKPOrderDetailViewModelFactoryBuilder
    val viewModel by viewModels<MKPOrderDetailViewModel> {
        mkpDetailOrderViewModelFactoryBuilder.build(
            intent.getParcelableExtra(EXTRA_KEY_MKP)!!,
            this.tagContext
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
        setTitleInToolbar(getString(R.string.mk_order_details_activity_title, viewModel.order.id))
        binding.viewModel = viewModel
        binding.lifecycleOwner = this
        viewModel.onEvent.observe(this) {
            when (it) {
                AskToMakeTheSameOrderAgain -> showRelaunchOrderDialog()
                AskToCancelMkpOrder -> showCancelOrderConfirmationDialog()
                CancelMkpOrderFail -> displaySnackbar(
                    message = R.string.order_details_cancellation_failed,
                    duration = Snackbar.LENGTH_LONG
                )
                CancelMkpOrderSuccess -> addResultAndFinish(
                    bundleOf(EXTRA_ORDER_CANCELED_RESULT to true)
                )
                is TypeEventMKPOrderDetail.NavigateToSellerContact -> {
                    tagManager.tagContactSellerButtonClick()
                    goTo(
                        MkpSellerContactActivity.createIntent(
                            source = this,
                            orderId = it.orderId,
                            sellerId = it.sellerId
                        )
                    )
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        disposable += viewModel.urlTrackingForParcel.observe().subscribe({
            menuInflater.inflate(R.menu.mkp_order_detail_menu, menu)
            val trackingMenuItem = menu.findItem(R.id.mkp_order_detail_menu_tracking_package)
            trackingMenuItem.isVisible = it.isNotBlank()
        }, {})
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.mkp_order_detail_menu_tracking_package) {
            openCustomTab(viewModel.urlTrackingForParcel.get())
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onDestroy() {
        disposable.clear()
        super.onDestroy()
    }

    private fun showRelaunchOrderDialog() {
        dialog?.dismiss()
        dialog = showAlertDialog {
            setTitle(R.string.order_relaunch_order)
            setMessage(
                MonInterApplication.getStringI18N(R.string.order_relaunch_product_alert_message_mkp)
            )
            setPositiveButton(R.string.order_relaunch_poduct_add_all) { dialog, _ ->
                dialog.dismiss()
                addProductsToCart()
            }
            setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
        }
    }

    private fun showCancelOrderConfirmationDialog() {
        dialog = showAlertDialog {
            setTitle(R.string.order_mkp_details_cancellation_dialog_title)
            setMessage(R.string.order_mkp_details_cancellation_dialog_msg)
            setPositiveButton(R.string.no) { _, _ -> }
            setNegativeButton(R.string.yes) { _, _ ->
                viewModel.cancelMkpOrder()
            }
        }
    }

    private fun addProductsToCart() {
        viewModel.order.items.forEachIndexed { index, item ->
            item.toCartProduct(
                Vendeur(
                    viewModel.order.seller.id,
                    viewModel.order.seller.name,
                    null,
                    null
                )
            ).let { prod ->
                viewModel.updateItemQuantity(
                    prod,
                    item.quantity,
                    offerId = prod.itemId,
                    withSync = false,
                    observer = object : CompletableObserver {
                        override fun onSubscribe(d: Disposable) {
                        }

                        override fun onComplete() {
                            tagManager.sendAddToCartECom(
                                product = prod,
                                newQuantity = item.quantity,
                                oldQuantity = 0,
                                form = TagManager.ADD_TO_CART_FROM.HISTORIC
                            )
                            if (index == (viewModel.order.items.size - 1)) {
                                viewModel.syncCart()
                                addResultAndFinish(
                                    bundleOf(
                                        EXTRA_SYNC_CART_RESULT to true
                                    )
                                )
                            }
                        }

                        override fun onError(e: Throwable) {
                        }
                    }
                )
            }
        }
    }

    private fun addResultAndFinish(bundle: Bundle) {
        setResult(
            Activity.RESULT_OK,
            Intent().apply {
                putExtras(bundle)
            }
        )
        finish()
    }

    // ================================================
    // BaseActivity
    // ================================================

    override fun shouldLockOrientation(): Boolean {
        return true
    }
}
