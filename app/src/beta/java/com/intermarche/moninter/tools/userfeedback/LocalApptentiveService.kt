package com.intermarche.moninter.tools.userfeedback

import android.app.Application
import com.apptentive.android.sdk.Apptentive
import com.apptentive.android.sdk.ApptentiveConfiguration
import com.intermarche.moninter.BuildConfig

class LocalApptentiveService: ApptentiveService {

    /**
     * Initialize apptentive.
     */
    @Suppress("ConstantConditionIf")
    override fun start(application: Application) {
        if (!BuildConfig.USE_APPTENTIVE) return

        val configuration = ApptentiveConfiguration(BuildConfig.APPTENTIVE_KEY, BuildConfig.APPTENTIVE_SIGNATURE)
        Apptentive.register(application, configuration)
    }

}