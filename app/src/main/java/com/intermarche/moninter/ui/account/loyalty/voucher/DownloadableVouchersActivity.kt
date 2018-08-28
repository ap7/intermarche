package com.intermarche.moninter.ui.account.loyalty.voucher

import android.content.Context
import android.content.Intent
import android.databinding.DataBindingUtil
import android.os.Bundle
import android.support.design.widget.TabLayout.OnTabSelectedListener
import android.support.design.widget.TabLayout.Tab
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.VouchersActivityBinding
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.toast
import com.intermarche.moninter.utils.unsafeLazy
import kotlinx.android.synthetic.main.vouchers_activity.*
import javax.inject.Inject

class DownloadableVouchersActivity : BaseActivity(R.layout.vouchers_activity) {

    companion object {

        fun createIntent(context: Context): Intent = context.intentFor<DownloadableVouchersActivity>()

        private const val TAG_AVAILABLE_VOUCHERS = "TAG_AVAILABLE_VOUCHERS"
        private const val TAG_LOADED_VOUCHERS = "TAG_LOADED_VOUCHERS"
    }

    @Inject lateinit var userVouchersViewModelFactory : UserVouchersViewModelFactory

    /* *********************************************
     * Lifecycle
     * *********************************************/

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        if (savedInstanceState == null) {
            gotoAvailable()
        }

        manageTabsChange()

        val viewModel = getViewModel { userVouchersViewModelFactory.supply() }
        val binding = DataBindingUtil.bind<VouchersActivityBinding>(vouchers_activity)
        binding.model = viewModel
    }

    private val availableVouchersFragment by unsafeLazy {
        supportFragmentManager.findFragmentByTag(TAG_AVAILABLE_VOUCHERS) ?: AvailableVouchersFragment.newInstance()
    }

    private val loadedVouchersFragment by unsafeLazy {
        supportFragmentManager.findFragmentByTag(TAG_LOADED_VOUCHERS) ?: LoadedVouchersFragment.newInstance()
    }

    /* *********************************************
     * Internal
     * *********************************************/

    private fun manageTabsChange() {
        voucher_tabs.addOnTabSelectedListener(object : OnTabSelectedListener {
            override fun onTabReselected(tab: Tab?) {
            }

            override fun onTabUnselected(tab: Tab?) {
            }

            override fun onTabSelected(tab: Tab) {
                when (tab.position) {
                    0 -> gotoAvailable()
                    1 -> gotoLoaded()
                    else -> throw IllegalStateException("Unknown tab $tab")
                }
            }
        })
    }

    private fun gotoAvailable() {
        supportFragmentManager
                .beginTransaction()
                .replace(R.id.fragment_placeholder, availableVouchersFragment, TAG_AVAILABLE_VOUCHERS)
                .commit()
    }


    private fun gotoLoaded() {
        supportFragmentManager
                .beginTransaction()
                .replace(R.id.fragment_placeholder, loadedVouchersFragment, TAG_LOADED_VOUCHERS)
                .commit()
    }

    override fun onBackPressed() {
        super.onBackPressed()
        // TODO request viewModel to know if back is possible
        toast("TODO implement back properly")
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

}