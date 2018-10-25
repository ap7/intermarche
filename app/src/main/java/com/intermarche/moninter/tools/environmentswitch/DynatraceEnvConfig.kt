package com.intermarche.moninter.tools.environmentswitch;

class DynatraceEnvConfig private constructor(val dynatraceAppId: String,
                                             val dynatraceEnvId: String,
                                             val dynatraceCluster: String) {

    companion object {

        //TODO Temporarely in QA for testing. To be changed when we get a QA key
        val QA = DynatraceEnvConfig(dynatraceAppId = "b6fba472-e572-4016-8b35-09f3a21727ce",
                                    dynatraceEnvId = "46e9d3e7-62c8-4faf-9315-b82245ed8e2b",
                                    dynatraceCluster = "https://pp-dynatrace-gw-red.mousquetaires.com:443")

        val INTEG = null

        val PREPROD = DynatraceEnvConfig(dynatraceAppId = "b6fba472-e572-4016-8b35-09f3a21727ce",
                                         dynatraceEnvId = "46e9d3e7-62c8-4faf-9315-b82245ed8e2b",
                                         dynatraceCluster = "https://pp-dynatrace-gw-red.mousquetaires.com:443")

        val POSTPROD = DynatraceEnvConfig(dynatraceAppId = "b6fba472-e572-4016-8b35-09f3a21727ce",
                                          dynatraceEnvId = "46e9d3e7-62c8-4faf-9315-b82245ed8e2b",
                                          dynatraceCluster = "https://pp-dynatrace-gw-red.mousquetaires.com:443")

        val PROD = DynatraceEnvConfig(dynatraceAppId = "6b16100c-5458-4975-9d9c-521c42c23a17",
                                      dynatraceEnvId = "98b6bebd-8629-4300-bdf2-bd04724ff822",
                                      dynatraceCluster = "https://dynatrace-gw-red.mousquetaires.com:443")
        val GCPPREPROD = null
    }
}
