package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.os.Bundle
import android.support.design.widget.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.utils.SnackbarType.ERROR
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.Disposable
import java.util.Locale
import javax.inject.Inject

class LoyaltyActivity : NavigableActivity(R.layout.loyalty_activity, Type.LOYALTY, true) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<LoyaltyActivity>()
    }

    @Inject lateinit var viewModel: LoyaltyViewModel
    @Inject lateinit var userProfile: UserProfile

    private var disposable: Disposable? = null
    private val bonusLayout by bindView<LoyaltyBonusLayout>(R.id.loyalty_bonus)
    private val visitsLayout by bindView<LoyaltyVisitsLayout>(R.id.loyalty_visits)
    private val balanceLayout by bindView<LoyaltyBalanceLayout>(R.id.loyalty_balance)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        if (!userProfile.hasLoyaltyCard()) {
            if (!userProfile.isLoyaltyPending()) {
                goTo(LoyaltySetupActivity.createIntent(this))
            } else {
                goTo(LoyaltyPendingActivity.createIntent(this))
            }
        }
    }

    override fun onResume() {
        super.onResume()
        disposable = viewModel.observeLoyaltyInfos(this, Locale.getDefault())
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(
                        { (balance, visits, bonus) ->
                            balanceLayout.bind(balance)
                            bonusLayout.bind(bonus)
                            visitsLayout.bind(visits)
                        },
                        {
                            displaySnackbar(R.string.error_unexpected, R.string.cancel, Snackbar.LENGTH_INDEFINITE, ERROR) { it.dismiss() }
                        }
                )

    }

    override fun onPause() {
        super.onPause()
        disposable?.dispose()
    }
}