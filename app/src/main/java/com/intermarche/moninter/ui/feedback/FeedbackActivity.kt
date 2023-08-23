package com.intermarche.moninter.ui.feedback

import android.content.Context
import android.os.Bundle
import android.os.CountDownTimer
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor

class FeedbackActivity : BaseActivity(R.layout.frame_activity) {

    private var countDownTimerUsabilaLoader: CountDownTimer? = null
    private var isUsabilaFeedBackFragmentLoaded: Boolean = false
    private var isUsabilaForceLoadStarted: Boolean = false

    companion object {
        private const val ARG_FORM_ID = "FORM_ID"
        const val FEEDBACK_SEGMENT_KEY = "feedback"
        private const val TIME_OUT_USABILA = 5000L

        fun createIntent(context: Context, formID: String?) =
            context.intentFor<FeedbackActivity>().apply {
                putExtra(ARG_FORM_ID, formID)
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        injector.appComponent().inject(this)
        countDownTimerUsabilaLoader = object : CountDownTimer(TIME_OUT_USABILA, 200) {
            override fun onTick(p0: Long) {
                if (!isUsabilaForceLoadStarted &&
                    (application as MonInterApplication).isUsabillaInitialized
                ) {
                    isUsabilaForceLoadStarted = true
                    forceLoadUsabilla(
                        intent.getStringExtra(ARG_FORM_ID) ?: "",
                        onLoadFail = { finish() },
                        onLoaded = { isUsabilaFeedBackFragmentLoaded = true },
                        onFragmentDismissed = { finish() },
                    )
                }

                if (isUsabilaFeedBackFragmentLoaded) {
                    this.cancel()
                    countDownTimerUsabilaLoader = null
                }
            }

            override fun onFinish() {
                if (!isFinishing && !isUsabilaFeedBackFragmentLoaded) {
                    finish()
                }
            }
        }
        countDownTimerUsabilaLoader?.start()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    override fun onDestroy() {
        countDownTimerUsabilaLoader?.cancel()
        countDownTimerUsabilaLoader = null
        super.onDestroy()
    }
}
