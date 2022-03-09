package com.intermarche.moninter.ui.account.loyalty.voucher

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import com.google.android.material.tabs.TabLayout.OnTabSelectedListener
import com.google.android.material.tabs.TabLayout.Tab
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.VouchersActivityBinding
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVoucher
import com.intermarche.moninter.domain.loyalty.voucher.PartialLoadException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.loyalty.voucher.UserVouchersViewModel.UserVouchersListener
import com.intermarche.moninter.ui.account.management.discount.AccountAdvantagesActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.applyDefaultTransitions
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import java.util.concurrent.TimeUnit.SECONDS
import javax.inject.Inject
import kotlinx.android.synthetic.main.vouchers_activity.*
import timber.log.Timber

class DownloadableVouchersActivity :
    BaseActivity(R.layout.vouchers_activity),
    UserVouchersListener {

    companion object {
        private const val EXTRA_SHOW_LOADED_VOUCHERS: String = "showLoadedVouchers"
        fun createIntent(context: Context, showLoadedVouchers: Boolean): Intent {
            val intent: Intent = context.intentFor<DownloadableVouchersActivity>()
            intent.putExtra(EXTRA_SHOW_LOADED_VOUCHERS, showLoadedVouchers)
            return intent
        }

        private const val TAG_AVAILABLE_VOUCHERS = "TAG_AVAILABLE_VOUCHERS"
        private const val TAG_LOADED_VOUCHERS = "TAG_LOADED_VOUCHERS"
        private const val TAG_VOUCHERS_FILTERS = "TAG_VOUCHERS_FILTERS"
        private const val TAG_VOUCHERS_FILTERS_LIST = "TAG_VOUCHERS_FILTERS_LIST"

        private const val TAB_AVAILABLE_POSITION = 0
        private const val TAB_LOADED_POSITION = 1
    }

    @Inject
    lateinit var userVouchersViewModelFactory: UserVouchersViewModelFactory
    private lateinit var viewModel: UserVouchersViewModel

    /* *********************************************
     * Lifecycle
     * *********************************************/
    private val compositeDisposable = CompositeDisposable()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        viewModel = getViewModel { userVouchersViewModelFactory.supply() }

        if (savedInstanceState == null) {
            showAvailableFragment()
            showFilterFragment()
        }

        manageTabsChange()

        val binding by bind<VouchersActivityBinding>(R.id.vouchers_activity)
        binding.model = viewModel
        if (intent.getBooleanExtra(EXTRA_SHOW_LOADED_VOUCHERS, false)) {
            gotoLoaded()
        }
    }

    private val availableVouchersFragment by unsafeLazy {
        supportFragmentManager.findFragmentByTag(TAG_AVAILABLE_VOUCHERS)
            ?: AvailableVouchersFragment.newInstance()
    }

    private val loadedVouchersFragment by unsafeLazy {
        supportFragmentManager.findFragmentByTag(TAG_LOADED_VOUCHERS)
            ?: LoadedVouchersFragment.newInstance()
    }
    private val filtersFragment by unsafeLazy {
        supportFragmentManager.findFragmentByTag(TAG_VOUCHERS_FILTERS)
            ?: VouchersFiltersFragment.newInstance()
    }
    private val filtersListFragment by unsafeLazy {
        supportFragmentManager.findFragmentByTag(TAG_VOUCHERS_FILTERS_LIST)
            ?: VouchersFiltersListFragment.newInstance()
    }

    override fun onStart() {
        super.onStart()
        viewModel.listener = this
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

        // Wait for 1sec to send tag, for view model to get vouchers from repository
        compositeDisposable += Observable.timer(1L, SECONDS)
            .subscribeOn(ItmSchedulers.computation())
            .subscribe({
                tagManager.sendAvailableVouchersShown(viewModel.loadedCountViewModel.full)
            }, {
                Timber.e(it)
                CrashlyticsExceptionReporter.reportNotFatalException(
                    it,
                    "${this::class.java.simpleName}.timer()"
                )
            })
    }

    /**
     * Filters shown on drawerLayout
     */

    private fun showFilterFragment() {
        if (supportFragmentManager.findFragmentByTag(TAG_VOUCHERS_FILTERS)?.isVisible == true) return
        supportFragmentManager
            .beginTransaction()
            .replace(R.id.fragment_filter, filtersFragment, TAG_VOUCHERS_FILTERS)
            .commit()
    }

    private fun showFilterListFragment() {
        if (supportFragmentManager.findFragmentByTag(TAG_VOUCHERS_FILTERS_LIST)?.isVisible == true) return
        supportFragmentManager
            .beginTransaction()
            .replace(R.id.fragment_filter, filtersListFragment, TAG_VOUCHERS_FILTERS_LIST)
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

        tagManager.sendLoadedVouchersShown(hasLoadedVouchers = viewModel.loadedCountViewModel.loadedCount > 0)
    }

    override fun onBackPressed() {
        if (viewModel.hasPreloadedVouchers()) {
            showAlertDialog {
                setTitle(R.string.voucher_preloaded_warning)
                setMessage(R.string.voucher_preloaded_warning_info)
                setPositiveButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
                setNegativeButton(R.string.voucher_preloaded_warning_ignore) { dialog, _ ->
                    dialog.cancel().also {
                        tagManager.sendHasNotConfirmedPreloadedVouchersAndQuit()
                        finish()
                    }
                }
            }
            tagManager.sendHasNotConfirmedPreLoadedVouchers()
        } else {
            super.onBackPressed()
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            if (isTaskRoot) {
                goTo(AccountAdvantagesActivity.createIntent(this))
                finish()
            } else {
                super.onBackPressed()
            }
        }
        return super.onOptionsItemSelected(item)
    }

    /* ************************************
     * Details
     * ************************************/

    override fun onShowDetails(voucher: DownloadableVoucher, voucherView: View) {
        val activityOptions = VoucherDetailsActivity.makeTransitionAnimations(
            this@DownloadableVouchersActivity,
            voucherView,
            toolbar!!
        )
        this@DownloadableVouchersActivity.window.applyDefaultTransitions()
        startActivity(
            VoucherDetailsActivity.createIntent(
                this@DownloadableVouchersActivity,
                voucher
            ),
            activityOptions.toBundle()
        )
    }

    override fun onLoadSuccess() {
        gotoLoaded()
    }

    override fun onLoadError(throwable: Throwable) {
        val message = when (throwable) {
            is PartialLoadException -> resources.getString(R.string.voucher_partial_load)
            else -> throwable.toCommonErrorString(resources, true)
        }
        showAlertDialog {
            setCancelable(false)
            setTitle(R.string.voucher_load_failure)
            setMessage(message)
            setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
        }
    }

    override fun onTooManyOffersSelected() {
        showAlertDialog {
            setCancelable(false)
            setTitle(R.string.voucher_too_many_loaded_title)
            setMessage(R.string.voucher_too_many_loaded_body)
            setPositiveButton(R.string.close_dialog) { dialog, _ -> dialog.dismiss() }
        }
        tagManager.sendTooManyVouchersAdded()
    }

    override fun onVoucherSelected() {
        tagManager.sendAddOneVoucher()
    }

    override fun onChangeFilterView(showMainFilterView: Boolean) {
        if (showMainFilterView || supportFragmentManager.findFragmentByTag(TAG_VOUCHERS_FILTERS_LIST)?.isVisible == true)
            showFilterFragment()
        else
            showFilterListFragment()
    }
}
