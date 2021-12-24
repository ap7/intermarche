package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyDeleteViewModel.LoyaltyDeleteState
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.SnackbarType
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.observeClicks
import io.reactivex.Observable
import io.reactivex.disposables.Disposable
import java.util.concurrent.TimeUnit.SECONDS
import javax.inject.Inject
import timber.log.Timber

class LoyaltyDeleteActivity : BaseActivity(R.layout.loyalty_delete_activity) {

    companion object {
        fun createIntent(source: Context): Intent {
            return source.intentFor<LoyaltyDeleteActivity>()
        }
    }

    private val button by bindView<LoadingButton>(R.id.loyalty_delete_action)

    @Inject
    lateinit var viewModel: LoyaltyDeleteViewModel

    private var disposable: Disposable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onResume() {
        super.onResume()
        disposable = button.observeClicks()
            .switchMap { viewModel.deleteLoyaltyCard().subscribeOn(ItmSchedulers.io()) }
            .startWith(LoyaltyDeleteState(false, false, false))
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({ state ->
                when {
                    state.loading -> button.startAnimation()
                    state.success -> {
                        tagManager.tagEvent(
                            this,
                            eventLabel = getString(R.string.event_label_succes),
                            appellant = getString(R.string.interaction_loyalty_unlink_validate)
                        )
                        button.revertAnimation()
                        setResult(Activity.RESULT_OK)
                        finish()
                    }
                    state.error -> {
                        tagManager.tagEvent(
                            this,
                            eventLabel = getString(R.string.event_label_fail),
                            appellant = getString(R.string.interaction_loyalty_unlink_validate)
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
            }, {
                Timber.e(it.toString())
            })
    }

    override fun onPause() {
        super.onPause()
        disposable?.dispose()
    }

    override fun onSupportNavigateUp() = finish().let { true }
}

class LoyaltyDeleteViewModel @Inject constructor(
    private val loyaltyRepository: LoyaltyRepository,
    private val userProfile: UserProfile
) {

    fun deleteLoyaltyCard(): Observable<LoyaltyDeleteState> {
        return loyaltyRepository
            .deleteLoyaltyCard(
                userProfile.getAuthProfile()!!.accountId,
                firstName = userProfile.getAccount()?.firstName,
                lastName = userProfile.getAccount()?.lastName,
                oldCartNumber = userProfile.getAccount()?.loyaltyCard?.cardNumber
            )
            .delay(2, SECONDS)
            .andThen(Observable.fromCallable { LoyaltyDeleteState(false, true, false) })
            .onErrorReturn { LoyaltyDeleteState(false, false, true) }
            .startWith(LoyaltyDeleteState(true, false, false))
    }

    data class LoyaltyDeleteState(val loading: Boolean, val success: Boolean, val error: Boolean)
}
