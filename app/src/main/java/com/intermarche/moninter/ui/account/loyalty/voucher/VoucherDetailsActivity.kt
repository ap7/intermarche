package com.intermarche.moninter.ui.account.loyalty.voucher

import android.app.Activity
import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import androidx.appcompat.widget.Toolbar
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.VoucherAvailableItemBinding
import com.intermarche.moninter.databinding.VoucherDetailsActivityBinding
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVoucher
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.utils.applyDefaultTransitions
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.into
import javax.inject.Inject

class VoucherDetailsActivity : BaseActivity(R.layout.voucher_details_activity) {
    @Inject
    lateinit var voucherDetailsViewModelFactory: VoucherDetailsViewModelFactory

    private lateinit var voucherViewModel: VoucherDetailsViewModel

    private val binding by bind<VoucherDetailsActivityBinding>(R.id.voucher_details_activity)

    companion object {

        private const val EXTRA_VOUCHER = "EXTRA_VOUCHER"

        fun createIntent(context: Context, voucher: DownloadableVoucher): Intent =
            context.intentFor<VoucherDetailsActivity>()
                .putExtra(EXTRA_VOUCHER, voucher)

        fun makeTransitionAnimations(
            activity: Activity,
            toolbar: Toolbar
        ): ActivityOptions {
            return activity.run {
                val binding = VoucherAvailableItemBinding.inflate(LayoutInflater.from(activity))
                val transitions = listOf(
                    binding.voucherItemImage into getString(R.string.shared_elt_loyalty_voucher_img),
                    binding.voucherItemLabel into getString(R.string.shared_elt_loyalty_voucher_label),
                    binding.voucherPrice into getString(R.string.shared_elt_loyalty_voucher_price),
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

        intent.getParcelableExtra<DownloadableVoucher>(EXTRA_VOUCHER)?.let { voucher ->
            voucherViewModel =
                getViewModel { voucherDetailsViewModelFactory.supply(voucher = voucher) }

            binding.model = voucherViewModel
        } ?: run { finish() }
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
