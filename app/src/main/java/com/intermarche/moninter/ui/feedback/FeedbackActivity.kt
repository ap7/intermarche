package com.intermarche.moninter.ui.feedback

import android.content.Context
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor

class FeedbackActivity : BaseActivity(R.layout.frame_activity) {

    companion object {
        private const val ARG_FORM_ID = "FORM_ID"
        const val FEEDBACK_SEGMENT_KEY = "feedback"

        fun createIntent(context: Context, formID: String?) =
            context.intentFor<FeedbackActivity>().apply {
                putExtra(ARG_FORM_ID, formID)
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        injector.appComponent().inject(this)
        forceLoadUsabilla(
            intent.getStringExtra(ARG_FORM_ID) ?: "",
            onLoadFail = { finish() },
            onFragmentDismissed = { finish() }
        )
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
