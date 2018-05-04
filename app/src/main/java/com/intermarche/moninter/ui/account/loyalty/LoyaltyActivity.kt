package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.content.Intent
import android.databinding.DataBindingUtil
import android.os.Bundle
import android.support.v7.app.AlertDialog
import android.view.Menu
import android.view.MenuItem
import android.view.View
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.CommonsEmptyStateBinding
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyViewModel.LoyaltyInfoModel
import com.intermarche.moninter.ui.asError
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.mapState
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import io.reactivex.disposables.Disposable
import javax.inject.Inject

class LoyaltyActivity : NavigableActivity(R.layout.loyalty_activity, Type.LOYALTY, true) {

    //================================================
    // Companion object
    //================================================

    companion object {
        private const val DELETE_REQUEST_CODE = 1
        const val NEED_STORE_UPDATED_NOTIFICATION = "NEED_STORE_UPDATED_NOTIFICATION"
        fun createIntent(source: Activity, needStoreUpdatedNotification: Boolean = false) = source.intentFor<LoyaltyActivity>().apply {
            putExtra(NEED_STORE_UPDATED_NOTIFICATION, needStoreUpdatedNotification)
        }
    }

    //================================================
    // Fields
    //================================================

    @Inject override lateinit var tagManager: TagManager
    @Inject lateinit var viewModel: LoyaltyViewModel
    @Inject lateinit var userProfile: UserProfile

    private var disposable: Disposable? = null
    private val bonusLayout by bindView<LoyaltyBonusLayout>(R.id.loyalty_bonus)
    private val visitsLayout by bindView<LoyaltyVisitsLayout>(R.id.loyalty_visits)
    private val balanceLayout by bindView<LoyaltyBalanceLayout>(R.id.loyalty_balance)
    private val advantagesLayout by bindView<LoyaltyAdvantagesLayout>(R.id.loyalty_advantages)
    private val progressBar by bindView<View>(R.id.loyalty_loading_progress)
    private lateinit var emptyStateBindings: CommonsEmptyStateBinding

    private var alertDialog: AlertDialog? = null


    //================================================
    // Lifecycle
    //================================================

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == DELETE_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            goTo(LoyaltySetupActivity.createIntent(this))
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        // FIXME move all rules below into domain (useCase + business exceptions) -> map into single EmptyState
        if (userProfile.getAccount()?.isPro == true) {
            goTo(LoyaltyProDisclaimerActivity.createIntent(this))
            finish()
            return
        }
        if (!userProfile.hasLoyaltyCard()) {
            if (!userProfile.isLoyaltyPending()) {
                goTo(LoyaltySetupActivity.createIntent(this))
                finish()
            } else {
                goTo(LoyaltyPendingActivity.createIntent(this))
                finish()
            }
            return
        }
        // --- END OF FIX (big refactoring)

        advantagesLayout.setOnShowAdvantagesListener { openCustomTab(BuildConfig.LOYALTY_ADVANTAGES_URL) }

        val needStoreUpdatedNotification = intent.getBooleanExtra(NEED_STORE_UPDATED_NOTIFICATION, false)
        if (needStoreUpdatedNotification && savedInstanceState == null) showStoreUpdatedDialog()

        emptyStateBindings = DataBindingUtil.bind(findViewById(R.id.loyalty_empty_state))
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        disposable = viewModel.observeLoyaltyInfos(this)
                .toObservable()
                .mapState()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(
                        { state ->
                            when {
                                state.success -> displaySuccess(state.asSuccess().data)
                                state.loading -> progressBar.show()
                                state.error -> displayError(state.asError().throwable)
                            }
                        }
                )
    }


    private fun displaySuccess(data: LoyaltyInfoModel) {
        with(data) {
            progressBar.go()
            balanceLayout.bind(balance)
            bonusLayout.bind(bonus)
            visitsLayout.bind(visits)
            balanceLayout.show()
            bonusLayout.show()
            visitsLayout.show()
            advantagesLayout.show()
            emptyStateBindings.model = null
        }
    }

    private fun displayError(throwable: Throwable) {
        progressBar.go()
        balanceLayout.go()
        bonusLayout.go()
        visitsLayout.go()
        advantagesLayout.go()
        val errorRes = throwable.toCommonErrorStringRes()
        emptyStateBindings.model = EmptyStateViewModel(
                titleRes = errorRes,
                actions = listOf(ActionViewModel(
                        actionRes = R.string.retry,
                        onClick = ::loadData,
                        isPrimary = false
                ))
        )
    }

    override fun onPause() {
        super.onPause()
        alertDialog?.dismiss()
        disposable?.dispose()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.loyalty_delete_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem?): Boolean {
        return when (item?.itemId) {
            R.id.loyalty_delete_menu_item_delete -> {
                startActivityForResult(LoyaltyDeleteActivity.createIntent(this), DELETE_REQUEST_CODE)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    //================================================
    // Private methods
    //================================================

    private fun showStoreUpdatedDialog() {
        alertDialog = showAlertDialog {
            setTitle(R.string.account_profile_store_updated_dialog_title)
            setMessage(R.string.account_profile_store_updated_dialog_msg)
            setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
        }
    }
}
