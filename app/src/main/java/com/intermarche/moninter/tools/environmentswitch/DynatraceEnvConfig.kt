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

        val PREPROD = DynatraceEnvConfig(dynatraceAppId = "cac8f159-834e-41b8-b012-6f3171e2f630",
                                         dynatraceEnvId = "f9055582-e030-4b77-b662-3faccb83a5f7",
                                         dynatraceCluster = "https://pp-dynatrace-gw-red.mousquetaires.com:443")

        val PROD = DynatraceEnvConfig(dynatraceAppId = "e706d1c1-0af8-481f-85c5-99bd6167a81d",
                                      dynatraceEnvId = "42b3e8e4-5071-4b16-9478-0023fdb16435",
                                      dynatraceCluster = "https://dynatrace-gw-red.mousquetaires.com:443")
    }
}
