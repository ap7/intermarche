package com.intermarche.moninter.ui.account.activation

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.intermarche.moninter.R
import timber.log.Timber

class ActivationEmailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_activation_email)
        Timber.e(intent?.data.toString())
    }

    /**
     * Take care of popping the fragment back stack or finishing the activity
     * as appropriate.
     */
    override fun onBackPressed() {
        finishAffinity()
    }
}
