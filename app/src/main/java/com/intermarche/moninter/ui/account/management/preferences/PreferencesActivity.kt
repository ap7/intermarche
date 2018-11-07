package com.intermarche.moninter.ui.account.management.preferences

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.utils.forceLoad
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.unsafeLazy
import javax.inject.Inject

class PreferencesActivity : NavigableActivity(R.layout.account_preferences_activity, Type.ACCOUNT, false) {

    @Inject override lateinit var tagManager: TagManager

    private val notificationView by unsafeLazy {
        findViewById<View>(R.id.account_preferences_notifications).apply {
            setOnClickListener { goTo(NotificationsActivity.createIntent(this@PreferencesActivity)) }
        }
    }


    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        notificationView.forceLoad()
    }


    /* ***************** */
    /*       Static      */
    /* ***************** */

    companion object {
        fun createIntent(source: Context) = source.intentFor<PreferencesActivity>()
    }
}
