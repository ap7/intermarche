package com.intermarche.moninter.tools.userfeedback

import android.app.Application

const val USE_APPTENTIVE = false

class LocalApptentiveService: ApptentiveService {

    companion object {
        const val APPTENTIVE_JWT_SECRET = ""
    }

    override fun start(application: Application) {
        // Do nothing
    }

}