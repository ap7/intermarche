package com.intermarche.moninter.ui

import android.os.Bundle
import android.support.design.widget.Snackbar
import android.support.v7.app.AppCompatActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.makeSnackbar

class CallbackActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.callback_activity)

        if (intent.data.toString() in FEEDBACK_CALLBACK_URLS) {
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
}

private val FEEDBACK_CALLBACK_URLS = listOf("http://www.intermarche.com/feedback", "https://www.intermarche.com/feedback")
