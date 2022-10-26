package com.intermarche.moninter.ui.account.loyalty

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.viewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.shared.views.BarcodeView
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.setLocalBrightness
import javax.inject.Inject

class FullScreenLoyaltyCardActivity : BaseActivity() {

    companion object {
        fun createIntent(context: Context): Intent =
            context.intentFor<FullScreenLoyaltyCardActivity>()
    }

    @Inject
    lateinit var factory: FullScreenLoyaltyCardViewModelFactory
    private val viewModel by viewModels<FullScreenLoyaltyCardViewModel> { factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.loyalty_card_dialog_fullscreen)

        injector.appComponent().inject(this)

        viewModel.walletActivationUrl.observe(this) {
            it?.let {
                openCustomTab(it)
            } ?: kotlin.run {
                displaySnackbar(R.string.error_tech_message)
            }
        }
        viewModel.userData.observe(this) { infos ->
            findViewById<BarcodeView>(R.id.kiwi_barcode).code = infos.cardNumber
            findViewById<TextView>(R.id.kiwi_code).wording = infos.cardNumber
            findViewById<TextView>(R.id.kiwi_firstname).wording = infos.firstName
            findViewById<TextView>(R.id.kiwi_lastname).wording = infos.lastName
        }
        viewModel.finishScreen.observe(this) {
            finish()
        }

        viewModel.getUserAccountInfos()
        findViewById<View>(R.id.close_button).setOnClickListener { finish() }
        findViewById<View>(R.id.save_wallet).apply {
            if (!FeatureFlippingConfig.isAddToWalletEnabled()) go()
            setOnClickListener {
                viewModel.getWalletActivationUrl()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        setLocalBrightness(1f)
    }

    override fun shouldLockOrientation(): Boolean {
        return false
    }
}
