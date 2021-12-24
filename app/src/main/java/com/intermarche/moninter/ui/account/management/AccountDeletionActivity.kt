package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.safeSubscribe
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.SnackbarType
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.observeClicks
import io.reactivex.Observable
import io.reactivex.disposables.Disposable
import javax.inject.Inject

class AccountDeletionActivity : BaseActivity(R.layout.account_deletion_activity) {

    companion object {
        fun createIntent(source: Context): Intent {
            return source.intentFor<AccountDeletionActivity>()
        }
    }

    private val button by bindView<LoadingButton>(R.id.account_deletion_action)

    @Inject
    lateinit var viewModel: AccountDeletionViewModel

    private var disposable: Disposable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onResume() {
        super.onResume()
        disposable = button.observeClicks()
            .switchMap { viewModel.deleteAccount().subscribeOn(ItmSchedulers.io()) }
            .startWith(AccountDeletionViewModel.AccountDeletionState(false, false, false))
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .safeSubscribe { state ->
                when {
                    state.loading -> button.startAnimation()
                    state.success -> {
                        tagManager.tagEvent(
                            context = this,
                            appellant = getString(R.string.interaction_delete_account),
                            eventLabel = getString(R.string.event_label_succes)
                        )
                        button.revertAnimation()
                        setResult(Activity.RESULT_OK)
                        finish()
                    }
                    state.error -> {
                        tagManager.tagEvent(
                            context = this,
                            appellant = getString(R.string.interaction_delete_account),
                            eventLabel = getString(R.string.event_label_fail)
                        )
                        button.revertAnimation()
                        displaySnackbar(
                            R.string.error_ws,
                            R.string.ok,
                            Snackbar.LENGTH_INDEFINITE,
                            SnackbarType.ERROR
                        ) { it.dismiss() }
                    }
                }
            }
    }

    override fun onPause() {
        super.onPause()
        disposable?.dispose()
    }

    override fun onSupportNavigateUp() = finish().let { true }
}

class AccountDeletionViewModel @Inject constructor(
    val accountRepository: AccountService,
    val userProfile: UserProfile,
    val userSession: UserSession
) {

    fun deleteAccount(): Observable<AccountDeletionState> {
        return accountRepository
            .delete(userProfile.getAuthProfile()!!.accountId)
            .doOnComplete {
                userSession.signOut()
            }
            .andThen(Observable.fromCallable { AccountDeletionState(false, true, false) })
            .onErrorReturn { AccountDeletionState(false, false, true) }
            .startWith(AccountDeletionState(true, false, false))
    }

    data class AccountDeletionState(val loading: Boolean, val success: Boolean, val error: Boolean)
}
