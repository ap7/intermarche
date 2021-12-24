package com.intermarche.moninter.system

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.intentFor

/**
 * Intermediate activity to redirect shortcut action according to the app state.
 */
class ShortcutInterceptorActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if ((application as MonInterApplication).isAppRunning(this)) {
            ShortcutToIntentMapper(this, intent.action).redirectionIntent?.let {
                goTo(it)
            }
        } else {
            goTo(intentFor<LinkDispatcherActivity>().apply { action = intent.action })
        }
        finish()
    }
}
