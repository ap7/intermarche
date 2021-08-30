package com.intermarche.moninter.ui.marketplace

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.databinding.OrderMkpDetailsItemBinding
import com.intermarche.moninter.domain.order.OrderPlacedV2Created
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject


class MKPOrderDetailActivity : BaseActivity(layoutId = R.layout.order_mkp_details_item) {
    companion object {
        const val EXTRA_SYNC_CART_RESULT = "EXTRA_SYNC_CART_RESULT"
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
        mkpDetailOrderViewModelFactoryBuilder.build(intent.getParcelableExtra(EXTRA_KEY_MKP)!!, this.tagContext)
    }
    val binding by bind<OrderMkpDetailsItemBinding>(R.id.mkp_view_order_details)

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

        viewModel.onEvent.observe(this, {
            when (it) {
                is TypeEventMKPOrderDetail.AskToDisplayParcelForOrder -> openWebViewForParcel(it.url)
                is TypeEventMKPOrderDetail.AskToMakeTheSameOrderAgain -> showRelaunchOrderDialog()
            }
        })
    }

    fun openWebViewForParcel(url: String) {
        openCustomTab(url)
    }

    fun showRelaunchOrderDialog() {
        val availableProductNumber = viewModel.order.itemCount
        val productsTotalPrice = viewModel.order.amount
        dialog = showAlertDialog {
            setTitle(R.string.order_relaunch_order)
            setMessage(getString(R.string.order_relaunch_product_alert_message, availableProductNumber.toString(),
                    availableProductNumber.toString(), productsTotalPrice.toString()).toHtmlSpanned())
            setPositiveButton(R.string.order_relaunch_poduct_add_all) { dialog, _ ->
                dialog.dismiss()
                addProductsToCart()
            }
            setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
        }
    }

    private fun addProductsToCart() {
        viewModel.order.items.map {
            it.toCartProduct().let { prod ->
                viewModel.updateItemQuantity(prod, viewModel.order.itemCount, withSync = false)
                tagManager.sendAddToCartECom(product = prod, newQuantity = viewModel.order.itemCount, oldQuantity = 0, context = this, form = TagManager.ADD_TO_CART_FROM.HISTORIC)
            }
        }
        synchronizeCart()
    }


    private fun synchronizeCart() {
        //Inform previous activity to display snackBar for cart redirection
        setResult(Activity.RESULT_OK, Intent().apply {
            putExtra(EXTRA_SYNC_CART_RESULT, true)
        })
        //Sync Cart
        viewModel.syncCart()
        finish()
    }

    //================================================
    // BaseActivity
    //================================================

    override fun shouldLockOrientation(): Boolean {
        return true
    }
}
