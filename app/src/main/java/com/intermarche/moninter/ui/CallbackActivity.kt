package com.intermarche.moninter.ui

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.makeSnackbar

class CallbackActivity : AppCompatActivity() {

    companion object {

        fun createIntent(source: Context) = source.intentFor<CallbackActivity>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.callback_activity)

        makeSnackbar(R.string.feedback_callback_message, Snackbar.LENGTH_LONG).apply {
            addCallback(object : Snackbar.Callback() {
                override fun onDismissed(snackbar: Snackbar, event: Int) {
                    super.onDismissed(snackbar, event)
                    finish()
                }
            })
            show()
        }
    }
}
