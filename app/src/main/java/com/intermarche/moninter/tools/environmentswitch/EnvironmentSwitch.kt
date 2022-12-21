package com.intermarche.moninter.tools.environmentswitch

import android.content.Context
import com.intermarche.moninter.tools.environmentswitch.EnvironmentEnum.PROD

interface EnvironmentSwitch {
    fun init(context: Context) {
    }
    fun selectedEnvironment(): EnvironmentEnum = PROD
    fun updateSelectedEnvironment(environment: Environment)
}
