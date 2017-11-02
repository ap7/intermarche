package com.intermarche.moninter.app

import com.intermarche.moninter.app.BaseApplication
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping

open abstract class BuildTypeApplication : BaseApplication() {

    override fun onCreate() {
        super.onCreate()
        LocalFeatureFlipping.init(this)
    }
}