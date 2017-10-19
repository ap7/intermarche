package com.intermarche.moninter.ui.account

import android.app.Activity
import android.os.Bundle
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.data.UserProfile
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class AccountActivity : NavigableActivity(R.layout.account_activity, 4) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<AccountActivity>()
    }

    @Inject lateinit var userProfile: UserProfile

    private val name by bindView<TextView>(R.id.account_user_name)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        setSupportActionBar(findViewById(R.id.account_toolbar))
        supportActionBar?.setDisplayShowTitleEnabled(true)

        name.text = userProfile.getAccount().let {
            "${it?.firstName} ${it?.lastName}"
        }

    }
}