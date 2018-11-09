package com.intermarche.moninter.tools.userfeedback

import android.app.Application
import com.apptentive.android.sdk.Apptentive
import com.apptentive.android.sdk.ApptentiveConfiguration
import com.intermarche.moninter.BuildConfig

const val USE_APPTENTIVE = true

class LocalApptentiveService : ApptentiveService {

    companion object {
        const val APPTENTIVE_JWT_SECRET = BuildConfig.APPTENTIVE_JWT_SECRET
    }

    /**
     * Initialize apptentive.
     */
    @Suppress("ConstantConditionIf")
    override fun start(application: Application) {
        if (!USE_APPTENTIVE) return

        val configuration = ApptentiveConfiguration(BuildConfig.APPTENTIVE_KEY, BuildConfig.APPTENTIVE_SIGNATURE)
        Apptentive.register(application, configuration)
    }

}