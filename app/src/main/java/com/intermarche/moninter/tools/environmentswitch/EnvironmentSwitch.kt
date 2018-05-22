package com.intermarche.moninter.tools.environmentswitch

import com.intermarche.moninter.tools.environmentswitch.EnvironmentEnum.PROD


interface EnvironmentSwitch {
    fun selectedEnvironment(): EnvironmentEnum = PROD
    fun updateSelectedEnvironment(environment: Environment)
}
