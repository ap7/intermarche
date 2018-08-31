package com.intermarche.moninter.ui.account.loyalty.voucher

import android.content.Context
import android.content.Intent
import android.databinding.DataBindingUtil
import android.os.Bundle
import android.support.design.widget.TabLayout.OnTabSelectedListener
import android.support.design.widget.TabLayout.Tab
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.VouchersActivityBinding
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVoucher
import com.intermarche.moninter.domain.loyalty.voucher.PartialLoadException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.loyalty.voucher.UserVouchersViewModel.UserVouchersListener
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.applyDefaultTransitions
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.disposables.CompositeDisposable
import kotlinx.android.synthetic.main.vouchers_activity.*
import javax.inject.Inject

class DownloadableVouchersActivity : BaseActivity(R.layout.vouchers_activity) {

    companion object {

        fun createIntent(context: Context): Intent = context.intentFor<DownloadableVouchersActivity>()

        private const val TAG_AVAILABLE_VOUCHERS = "TAG_AVAILABLE_VOUCHERS"
        private const val TAG_LOADED_VOUCHERS = "TAG_LOADED_VOUCHERS"

        private const val TAB_AVAILABLE_POSITION = 0
        private const val TAB_LOADED_POSITION = 1
    }

    @Inject lateinit var userVouchersViewModelFactory: UserVouchersViewModelFactory
    private lateinit var viewModel: UserVouchersViewModel

    /* *********************************************
     * Lifecycle
     * *********************************************/
    private val compositeDisposable = CompositeDisposable()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        if (savedInstanceState == null) {
            showAvailableFragment()
        }

        manageTabsChange()

        viewModel = getViewModel { userVouchersViewModelFactory.supply() }
        val binding = DataBindingUtil.bind<VouchersActivityBinding>(vouchers_activity)
        binding.model = viewModel
    }

    private val availableVouchersFragment by unsafeLazy {
        supportFragmentManager.findFragmentByTag(TAG_AVAILABLE_VOUCHERS) ?: AvailableVouchersFragment.newInstance()
    }

    private val loadedVouchersFragment by unsafeLazy {
        supportFragmentManager.findFragmentByTag(TAG_LOADED_VOUCHERS) ?: LoadedVouchersFragment.newInstance()
    }

    override fun onStart() {
        super.onStart()
        compositeDisposable += viewModel.onLoadSuccess
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { gotoLoaded() }

        compositeDisposable += viewModel.onTooManyOffersSelected
                .observeOn(ItmSchedulers.mainThread())
                .subscribe {
                    showAlertDialog {
                        setCancelable(false)
                        setTitle(R.string.voucher_too_many_loaded_title)
                        setMessage(R.string.voucher_too_many_loaded_body)
                        setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
                    }
                }

        compositeDisposable += viewModel.onError
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { throwable ->
                    val message = when (throwable) {
                        is PartialLoadException -> R.string.voucher_partial_load
                        else -> throwable.toCommonErrorStringRes(true)
                    }
                    showAlertDialog {
                        setCancelable(false)
                        setTitle(R.string.voucher_load_failure)
                        setMessage(message)
                        setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
                    }
                }
        viewModel.listener = listener
    }

    override fun onStop() {
        super.onStop()
        compositeDisposable.clear()
        viewModel.listener = null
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
                    TAB_AVAILABLE_POSITION -> showAvailableFragment()
                    TAB_LOADED_POSITION -> showLoadedFragment()
                    else -> throw IllegalStateException("Unknown tab $tab")
                }
            }
        })
    }

    private fun showAvailableFragment() {
        val availableTab = voucher_tabs.getTabAt(TAB_AVAILABLE_POSITION)!!
        if (!availableTab.isSelected) {
            availableTab.select()
        }

        supportFragmentManager
                .beginTransaction()
                .replace(R.id.fragment_placeholder, availableVouchersFragment, TAG_AVAILABLE_VOUCHERS)
                .commit()
    }


    private fun gotoLoaded() {
        val loadedTab = voucher_tabs.getTabAt(TAB_LOADED_POSITION)!!
        if (!loadedTab.isSelected) {
            loadedTab.select()
        }
    }

    private fun showLoadedFragment() {
        supportFragmentManager
                .beginTransaction()
                .replace(R.id.fragment_placeholder, loadedVouchersFragment, TAG_LOADED_VOUCHERS)
                .commit()
    }

    override fun onBackPressed() {
        if (viewModel.hasPreloadedVouchers()) {
            showAlertDialog {
                setTitle(R.string.voucher_preloaded_warning)
                setMessage(R.string.voucher_preloaded_warning_info)
                setPositiveButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
                setNegativeButton(R.string.voucher_preloaded_warning_ignore) { dialog, _ -> dialog.cancel().also { finish() } }
            }
        } else {
            super.onBackPressed()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    /* ************************************
     * Details
     * ************************************/
    val listener = object : UserVouchersListener {

        override fun onShowDetails(voucher: DownloadableVoucher, voucherView: View) {
            val activityOptions = VoucherDetailsActivity.makeTransitionAnimations(this@DownloadableVouchersActivity, voucherView, toolbar!!)
            this@DownloadableVouchersActivity.window.applyDefaultTransitions()
            startActivity(VoucherDetailsActivity.createIntent(this@DownloadableVouchersActivity, voucher), activityOptions.toBundle())
        }
    }


}