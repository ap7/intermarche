package com.intermarche.moninter.ui.account.management.discount

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.discount.BenefitCode
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.utils.bindTitleToFragment
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject
import kotlinx.android.synthetic.main.account_discount_activity.*

class AccountDiscountsActivity :
    NavigableActivity(
        layoutId = R.layout.account_discount_activity,
        type = NavigableActivity.Type.ACCOUNT,
        isRootActivity = false
    ),
    AccountDiscountsViewModel.Listener {

    @Inject
    lateinit var viewModelFactory: AccountDiscountsViewModelFactory
    lateinit var viewModel: AccountDiscountsViewModel

    companion object {
        fun createIntent(context: Context): Intent = context.intentFor<AccountDiscountsActivity>()
    }

    /* *********************************************
     * Lifecycle
     * *********************************************/
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        viewModel = getViewModel { viewModelFactory.supply() }

        if (savedInstanceState == null) {
            showMainFragment()
        }

        bindTitleToFragment(R.id.fragment_placeholder)
    }

    override fun onResume() {
        super.onResume()
        viewModel.listener = this
    }

    override fun onPause() {
        super.onPause()
        viewModel.listener = null
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    /* *********************************************
     * Fragments management
     * *********************************************/

    private fun showMainFragment() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_placeholder, AccountDiscountsMainFragment.newInstance())
            .commit()
    }

    override fun onShowCoupons() {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                R.anim.slide_in_left,
                R.anim.slide_out_left,
                R.anim.slide_in_right,
                R.anim.slide_out_right
            )
            .replace(R.id.fragment_placeholder, AccountCouponsFragment.newInstance())
            .addToBackStack(null)
            .commit()
    }

    override fun onShowDiscountCodes() {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                R.anim.slide_in_left,
                R.anim.slide_out_left,
                R.anim.slide_in_right,
                R.anim.slide_out_right
            )
            .replace(R.id.fragment_placeholder, AccountDiscountCodesFragment.newInstance())
            .addToBackStack(null)
            .commit()
    }

    override fun onShowDiscountCodeDetails(code: BenefitCode) {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                R.anim.slide_in_left,
                R.anim.slide_out_left,
                R.anim.slide_in_right,
                R.anim.slide_out_right
            )
            .replace(
                R.id.fragment_placeholder,
                AccountDiscountCodeDetailsFragment.newInstance(code)
            )
            .addToBackStack(null)
            .commit()
    }

    override fun onGlobalError(throwable: Throwable) {
        displaySnackbar(
            message = throwable.toCommonErrorString(resources, true),
            duration = Snackbar.LENGTH_LONG,
            view = coordinator
        )
    }
}
