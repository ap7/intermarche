package com.intermarche.moninter.tools.environmentswitch

enum class EnvironmentEnum(
    val urlEnvConfig: UrlEnvConfig,
    val dynatraceEnvConfig: DynatraceEnvConfig?
) {
    INT(UrlEnvConfig.INTEG, DynatraceEnvConfig.INTEG),
    QA(UrlEnvConfig.QA, DynatraceEnvConfig.QA),
    PREPROD(UrlEnvConfig.PREPROD, DynatraceEnvConfig.PREPROD),
    PROD(UrlEnvConfig.PROD, DynatraceEnvConfig.PROD),
    HOMOLOGATION(UrlEnvConfig.HOMOLOGATION, DynatraceEnvConfig.PREPROD),
    HOMOLOGATION_EXTERNAL(UrlEnvConfig.HOMOLOGATION_EXTERNAL, DynatraceEnvConfig.PREPROD),
    POSTPROD(UrlEnvConfig.POSTPROD, DynatraceEnvConfig.PREPROD)
}
