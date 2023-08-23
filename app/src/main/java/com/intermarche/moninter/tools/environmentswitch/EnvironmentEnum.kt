package com.intermarche.moninter.tools.environmentswitch

enum class EnvironmentEnum(
    val urlEnvConfig: UrlEnvConfig,
    val dynatraceEnvConfig: DynatraceEnvConfig?,
    val keyEnvConfig: KeyEnvConfig,
) {
    INT(UrlEnvConfig.INTEG, DynatraceEnvConfig.INTEG, KeyEnvConfig.INTEG),
    QA(UrlEnvConfig.QA, DynatraceEnvConfig.QA, KeyEnvConfig.QA),
    PREPROD(UrlEnvConfig.PREPROD, DynatraceEnvConfig.PREPROD, KeyEnvConfig.PREPROD),
    PROD(UrlEnvConfig.PROD, DynatraceEnvConfig.PROD, KeyEnvConfig.PROD),
    HOMOLOGATION(UrlEnvConfig.HOMOLOGATION, DynatraceEnvConfig.PREPROD, KeyEnvConfig.HOMOLOGATION),
    HOMOLOGATION_EXTERNAL(
        UrlEnvConfig.HOMOLOGATION_EXTERNAL,
        DynatraceEnvConfig.PREPROD,
        KeyEnvConfig.HOMOLOGATION_EXTERNAL,
    ),
    POSTPROD(UrlEnvConfig.POSTPROD, DynatraceEnvConfig.PREPROD, KeyEnvConfig.POSTPROD),
}
