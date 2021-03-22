package com.intermarche.moninter.ui.account.consomieux

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountConsomieuxAccountActivityBinding
import com.intermarche.moninter.databinding.BilanSavedMoneyActivityBinding
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.smartconso.recap.SmartConsoPrefencesRecapActivity
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class BilanSavedMoneyActivity : NavigableActivity(R.layout.bilan_saved_money_activity, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<BilanSavedMoneyActivity>()
    }

    private val bindings by bind<BilanSavedMoneyActivityBinding>(R.id.bilan_saved_layout)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        //TODO will be activated in ECITM-12276
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }
}
