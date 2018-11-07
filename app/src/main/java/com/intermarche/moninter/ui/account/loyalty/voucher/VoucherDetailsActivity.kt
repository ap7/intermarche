package com.intermarche.moninter.ui.account.loyalty.voucher


import android.app.Activity
import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.widget.Toolbar
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.databinding.VoucherDetailsActivityBinding
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVoucher
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.utils.applyDefaultTransitions
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.into
import kotlinx.android.synthetic.main.voucher_available_item.view.*
import javax.inject.Inject

class VoucherDetailsActivity : BaseActivity(R.layout.voucher_details_activity) {
    @Inject lateinit var voucherDetailsViewModelFactory: VoucherDetailsViewModelFactory
    @Inject lateinit var tagManager: TagManager

    private lateinit var voucherViewModel: VoucherDetailsViewModel

    private val binding by bind<VoucherDetailsActivityBinding>(R.id.voucher_details_activity)

    companion object {

        private const val EXTRA_VOUCHER = "EXTRA_VOUCHER"

        fun createIntent(context: Context, voucher: DownloadableVoucher): Intent =
                context.intentFor<VoucherDetailsActivity>()
                        .putExtra(EXTRA_VOUCHER, voucher)

        fun makeTransitionAnimations(activity: Activity, view: View, toolbar: Toolbar): ActivityOptions {
            return activity.run {
                val transitions = listOf(
                        view.voucher_item_image into getString(R.string.shared_elt_loyalty_voucher_img),
                        view.voucher_item_label into getString(R.string.shared_elt_loyalty_voucher_label),
                        view.voucher_price into getString(R.string.shared_elt_loyalty_voucher_price),
                        toolbar into getString(R.string.shared_elt_toolbar)
                ).toTypedArray()
                ActivityOptions.makeSceneTransitionAnimation(this, *transitions)
            }
        }

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.window.applyDefaultTransitions()
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val voucher = intent.getParcelableExtra<DownloadableVoucher>(EXTRA_VOUCHER)
        voucherViewModel = getViewModel { voucherDetailsViewModelFactory.supply(voucher = voucher) }

        binding.model = voucherViewModel
    }

    override fun onResume() {
        super.onResume()
        tagManager.sendVoucherDetailsShown()
    }

    override fun onSupportNavigateUp(): Boolean {
        finishAfterTransition()
        return true
    }

}
