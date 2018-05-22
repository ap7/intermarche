package com.intermarche.moninter.tools.environmentswitch

object LocalEnvironmentSwitch : EnvironmentSwitch {
    override fun selectedEnvironment(): EnvironmentEnum = EnvironmentEnum.PROD
    override fun updateSelectedEnvironment(environment: Environment) {}
}
