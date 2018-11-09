package com.intermarche.moninter.tools.userfeedback

import android.app.Application
import com.apptentive.android.sdk.Apptentive
import com.apptentive.android.sdk.ApptentiveConfiguration
import com.intermarche.moninter.BuildConfig

const val USE_APPTENTIVE = false

class LocalApptentiveService: ApptentiveService {


    companion object {
        const val APPTENTIVE_JWT_SECRET = ""
    }

    override fun start(application: Application) {
        // Do nothing
    }

}