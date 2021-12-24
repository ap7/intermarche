package com.intermarche.moninter.ui.account.loyalty

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.shared.views.BarcodeView
import com.intermarche.moninter.ui.utils.databinding.wording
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
    lateinit var userProfile: UserProfile

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.loyalty_card_dialog_fullscreen)

        injector.appComponent().inject(this)

        val account = userProfile.getAccount() ?: return finish()
        val card = account.loyaltyCard ?: return finish()

        findViewById<BarcodeView>(R.id.kiwi_barcode).code = card.cardNumber
        findViewById<TextView>(R.id.kiwi_code).wording = card.cardNumber
        findViewById<TextView>(R.id.kiwi_firstname).wording = account.firstName
        findViewById<TextView>(R.id.kiwi_lastname).wording = account.lastName
        findViewById<View>(R.id.close_button).setOnClickListener { finish() }
    }

    override fun onStart() {
        super.onStart()
        setLocalBrightness(1f)
    }

    override fun shouldLockOrientation(): Boolean {
        return false
    }
}
