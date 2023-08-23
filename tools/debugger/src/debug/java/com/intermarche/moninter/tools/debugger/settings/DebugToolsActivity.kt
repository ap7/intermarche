package com.intermarche.moninter.tools.debugger.settings

import android.os.Bundle
import android.os.Process
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.preference.PreferenceFragmentCompat
import com.intermarche.moninter.tools.debugger.R
import com.intermarche.moninter.tools.debugger.RestartApplicationActivity

class DebugToolsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.settings_activity)
        if (savedInstanceState == null) {
            supportFragmentManager
                .beginTransaction()
                .replace(R.id.settings, SettingsFragment())
                .commit()
        }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        findViewById<Button>(R.id.restartApplication)?.apply {
            isClickable = true
            isEnabled = true

            setOnClickListener {
                RestartApplicationActivity.restartApplication(
                    context = context,
                    applicationPackageName = applicationContext.packageName,
                    killProcessPid = Process.myPid(),
                )
            }
        }
    }

    class SettingsFragment : PreferenceFragmentCompat() {
        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
            setPreferencesFromResource(R.xml.root_preferences, rootKey)
        }
    }
}
