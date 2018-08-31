package com.intermarche.moninter.ui.account.loyalty.voucher


import android.content.Context
import android.content.Intent
import android.databinding.DataBindingUtil
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.VoucherDetailsActivityBinding
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVoucher
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import kotlinx.android.synthetic.main.voucher_details_activity.*
import javax.inject.Inject

class VoucherDetailsActivity : BaseActivity(R.layout.voucher_details_activity) {
    @Inject lateinit var voucherDetailsViewModelFactory: VoucherDetailsViewModelFactory
    private lateinit var voucherViewModel: VoucherDetailsViewModel


    companion object {

        private const val EXTRA_VOUCHER = "EXTRA_VOUCHER"

        fun createIntent(context: Context, voucher: DownloadableVoucher): Intent =
                context.intentFor<VoucherDetailsActivity>()
                        .putExtra(EXTRA_VOUCHER, voucher)

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val voucher = intent.getParcelableExtra<DownloadableVoucher>(EXTRA_VOUCHER)
        voucherViewModel = getViewModel { voucherDetailsViewModelFactory.supply(voucher = voucher) }
        val binding = DataBindingUtil.bind<VoucherDetailsActivityBinding>(voucher_details_activity)
        binding.model = voucherViewModel

    }


}
