package com.intermarche.moninter.ui.splash

import android.os.Bundle
import com.intermarche.moninter.utils.injector
import com.queue_it.androidsdk.Error
import com.queue_it.androidsdk.QueueITEngine
import com.queue_it.androidsdk.QueueITException
import com.queue_it.androidsdk.QueueListener
import com.queue_it.androidsdk.QueuePassedInfo
import timber.log.Timber
import java.util.Locale

class QueueActivity : BaseAppLauncherActivity(0), QueueListener {

    override fun onQueuePassed(queuePassedInfo: QueuePassedInfo?) {
        lunchApp()
    }

    override fun onQueueItUnavailable() {
        Timber.e("Queue It Unavailable")
        lunchApp()
    }

    override fun onQueueViewWillOpen() {
        queueDisplayed = true
    }

    override fun onQueueDisabled() {
        Timber.e("Queue It disabled")
        lunchApp()
    }

    override fun onError(error: Error?, errorMessage: String?) {
        lunchApp()
    }

    companion object {
        const val QUEUE_CUSTOMER_ID = "intermarche"
        const val QUEUE_EVENT_ID = "testevent1"
        const val QUEUE_LAYOUT_NAME = "PPR test event"
    }

    var queueDisplayed = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        val engine = QueueITEngine(this, QUEUE_CUSTOMER_ID, QUEUE_EVENT_ID, QUEUE_LAYOUT_NAME, Locale.FRANCE.language, this)
        try {
            engine.run(this)
        } catch (e: QueueITException) {
            Timber.e(e.toString())
            lunchApp()
        }
    }

    override fun onResume() {
        super.onResume()
        if (queueDisplayed) {
            finish()
        }
    }

    override fun onDestroy() {
        tagManager.setBatchDoNotDisturbMode(false)
        super.onDestroy()

    }


}
