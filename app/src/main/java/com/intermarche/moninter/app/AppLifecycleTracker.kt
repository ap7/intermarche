package com.intermarche.moninter.app

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendAppGoesForegroundTag
import com.intermarche.moninter.tools.analytics.sendAppGoesBackgroundTag


class AppLifecycleTracker(val tagManager: TagManager) : Application.ActivityLifecycleCallbacks {

    private var activeActivityCount = 0
    // is ChangingConfiguration is true only during onPause and onStop so we have to keep it in class
    // field to avoid sending tag after screen rotation
    private var isChangingConfiguration = false

    override fun onActivityStarted(activity: Activity) {
        // if it's the first activity started and we're not coming from a changingConfiguration
        // the app is coming back foreground
        if (activeActivityCount == 0 && !isChangingConfiguration) {
            tagManager.sendAppGoesForegroundTag()
        }
        activeActivityCount++
    }

    override fun onActivityStopped(activity: Activity) {
        isChangingConfiguration = activity.isChangingConfigurations
        activeActivityCount--
        // if it's the last activity stopped and we're not coming from a changingConfiguration
        // the app is going background
        if (activeActivityCount == 0 && !isChangingConfiguration) {
            tagManager.sendAppGoesBackgroundTag()
        }
    }

    override fun onActivityPaused(activity: Activity) {}
    override fun onActivityResumed(activity: Activity) {}
    override fun onActivityDestroyed(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle?) {}
    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
}
