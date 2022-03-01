package com.intermarche.moninter.ui.account.management.discount

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.GenericActivityNocartComposeBinding
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.loyalty.FullScreenLoyaltyCardActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyLinkingActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyStoreActivity
import com.intermarche.moninter.ui.account.loyalty.voucher.DownloadableVouchersActivity
import com.intermarche.moninter.ui.shared.composable.MonInterTheme
import com.intermarche.moninter.ui.splash.view.SplashFidHelperActivity
import com.intermarche.moninter.ui.stickers.StickersActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject

class AccountAdvantagesActivity :
    NavigableActivity(R.layout.generic_activity_nocart_compose, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<AccountAdvantagesActivity>()
    }

    @Inject
    lateinit var viewModelFactory: AccountAdvantagesViewModelFactory
    private val viewModel by viewModels<AccountAdvantagesViewModel> { viewModelFactory }

    private val bindings by bind<GenericActivityNocartComposeBinding>(R.id.generic_layout_compose)

    private val disposable = CompositeDisposable()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        bindings.genericComposeView.setContent {
            MonInterTheme {
                AccountAdvantagesActivityCompose(listenerFidelity, viewModel)
            }
        }
        viewModel.prepareAccountAdvantagesInfos()
    }

    private val listenerFidelity: (FidelityActions) -> Unit = {
        it.action(this)
    }

    override fun onDestroy() {
        disposable.clear()
        super.onDestroy()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }
}

sealed class FidelityActions {

    abstract fun action(activity: Activity)

    object CardRedirect : FidelityActions() {
        override fun action(activity: Activity) {
            activity.goTo(
                FullScreenLoyaltyCardActivity.createIntent(activity),
                SplashFidHelperActivity.LOYALTY_CLOSED
            )
        }
    }

    object CardCreate : FidelityActions() {
        override fun action(activity: Activity) {
            activity.goTo(LoyaltyStoreActivity.createIntent(activity))
        }
    }

    object CardLink : FidelityActions() {
        override fun action(activity: Activity) {
            activity.goTo(LoyaltyLinkingActivity.createIntent(activity))
        }
    }

    object StickersLink : FidelityActions() {
        override fun action(activity: Activity) {
            activity.goTo(StickersActivity.createIntent(activity))
        }
    }

    object VouchersLink : FidelityActions() {
        override fun action(activity: Activity) {
            activity.goTo(
                AccountDiscountsActivityLegacy.createIntent(
                    activity,
                    DiscountLegacyFragmentDisplay.Coupons
                )
            )
        }
    }

    object CustomOffersLink : FidelityActions() {
        override fun action(activity: Activity) {
            activity.goTo(DownloadableVouchersActivity.createIntent(activity, false))
        }
    }
}
