package com.intermarche.moninter.app

import com.intermarche.moninter.tools.environmentswitch.LocalEnvironmentSwitch

abstract class BuildTypeApplication : BaseApplication() {

    override fun onCreate() {
        super.onCreate()
        LocalEnvironmentSwitch.init(this)
    }
}