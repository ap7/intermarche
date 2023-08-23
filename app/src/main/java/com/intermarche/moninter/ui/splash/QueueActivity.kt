package com.intermarche.moninter.ui.splash

import android.app.Activity
import android.os.Bundle
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.injector
import com.queue_it.androidsdk.Error
import com.queue_it.androidsdk.QueueDisabledInfo
import com.queue_it.androidsdk.QueueITEngine
import com.queue_it.androidsdk.QueueITException
import com.queue_it.androidsdk.QueueListener
import com.queue_it.androidsdk.QueuePassedInfo
import timber.log.Timber

class QueueActivity : BaseActivity(0) {

    var queueDisplayed = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        val engine = QueueITEngine(
            this,
            BuildConfig.QUEUE_CUSTOMER_ID,
            BuildConfig.QUEUE_EVENT_ALIAS,
            "",
            countryLocale.language,
            object : QueueListener() {
                override fun onQueuePassed(queuePassedInfo: QueuePassedInfo?) {
                    setResult(RESULT_OK)
                    finish()
                }

                override fun onQueueItUnavailable() {
                    Timber.e("Queue It Unavailable")
                    setResult(RESULT_CANCELED)
                }

                override fun onQueueViewWillOpen() {
                    queueDisplayed = true
                }

                override fun onQueueDisabled(queueDisabledInfo: QueueDisabledInfo?) {
                    Timber.e("Queue It disabled")
                    setResult(RESULT_CANCELED)
                    finish()
                }

                override fun onError(error: Error?, errorMessage: String?) {
                    setResult(RESULT_CANCELED)
                    finish()
                }
            },
        )
        try {
            engine.run(this)
        } catch (e: QueueITException) {
            Timber.e(e.toString())
            setResult(Activity.RESULT_CANCELED)
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        if (queueDisplayed) {
            setResult(Activity.RESULT_CANCELED)
            finish()
        }
    }
}
