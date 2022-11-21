package com.intermarche.moninter.ui.account.consomieux

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.compose.ui.platform.ComposeView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.management.smartconso.recap.SmartConsoPrefencesRecapActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor

class AccountConsoMieuxActivity :
    NavigableActivity(R.layout.generic_activity_nocart_compose, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<AccountConsoMieuxActivity>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            MonInterTheme {
                AccountConsoMieuxComposeActivity {
                    it.action(this)
                }
            }
        }
        toolbar?.setNavigationOnClickListener { finish() }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }

    override fun onBackPressed() {
        handleBack(AccountActivity.createIntent(this))
    }
}

sealed class ConsoMieuxActions {

    abstract fun action(activity: AccountConsoMieuxActivity)

    object SavingsAction : ConsoMieuxActions() {
        override fun action(activity: AccountConsoMieuxActivity) {
            activity.goTo(BilanConsoSavingsActivity.createIntent(activity))
            activity.tagManager.tagEvent(
                appellant = activity.getString(R.string.interaction_sous_rubrique_mon_compte),
                eventLabel = "consomieux::mes_euros_economises"
            )
        }
    }

    object PreferencesAction : ConsoMieuxActions() {
        override fun action(activity: AccountConsoMieuxActivity) {
            activity.goTo(SmartConsoPrefencesRecapActivity.createIntent(activity))
            activity.tagManager.tagEvent(
                appellant = activity.getString(R.string.interaction_sous_rubrique_mon_compte),
                eventLabel = "consomieux::mes_preferences_alimentaires"
            )
        }
    }

    object ReportsAction : ConsoMieuxActions() {
        override fun action(activity: AccountConsoMieuxActivity) {
            activity.goTo(BilanConsoReportsActivity.createIntent(activity))
            activity.tagManager.tagEvent(
                appellant = activity.getString(R.string.interaction_sous_rubrique_mon_compte),
                eventLabel = "consomieux::ma_consommation_en_detail"
            )
        }
    }
}
