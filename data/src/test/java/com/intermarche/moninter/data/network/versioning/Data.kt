package com.intermarche.moninter.data.network.versioning

import com.intermarche.moninter.domain.versioning.AppVersionInfos

class Data {

    val domain by lazy { Domain() }
    val json by lazy { Json() }

    class Json {
        val updateToDate by lazy {
            VersionResponseJson.ApplicationJson(
                "android",
                "1.0.0",
                "url",
                "validated",
                "1.0.0",
                null,
            )
        }
        val notFound by lazy {
            VersionResponseJson.ApplicationJson(
                "android",
                "1.0.0",
                "url",
                "not_found",
                "1.0.0",
                null,
            )
        }
        val optionalUpdate by lazy {
            VersionResponseJson.ApplicationJson(
                "android",
                "1.0.0",
                "url",
                "deprecated",
                "0.9.0",
                VersionResponseJson.ApplicationJson.UpdateJson("title", "message"),
            )
        }
        val mandatoryUpdate by lazy {
            VersionResponseJson.ApplicationJson(
                "android",
                "1.0.0",
                "url",
                "blocked",
                "0.9.0",
                VersionResponseJson.ApplicationJson.UpdateJson("title", "message"),
            )
        }
        val blocked by lazy {
            VersionResponseJson.ApplicationJson(
                "android",
                "1.0.0",
                "url",
                "blocked",
                "1.0.0",
                VersionResponseJson.ApplicationJson.UpdateJson("title", "message"),
            )
        }
    }

    class Domain {
        val updateToDate by lazy {
            AppVersionInfos(
                AppVersionInfos.Status.UP_TO_DATE,
                "1.0.0",
                "url",
                null,
            )
        }
        val notFound by lazy {
            AppVersionInfos(
                AppVersionInfos.Status.NOT_FOUND,
                "1.0.0",
                "url",
                null,
            )
        }
        val optionalUpdate by lazy {
            AppVersionInfos(
                AppVersionInfos.Status.OPTIONAL_UPDATE,
                "1.0.0",
                "url",
                AppVersionInfos.Message("title", "message"),
            )
        }
        val mandatoryUpdate by lazy {
            AppVersionInfos(
                AppVersionInfos.Status.MANDATORY_UPDATE,
                "1.0.0",
                "url",
                AppVersionInfos.Message("title", "message"),
            )
        }
        val blocked by lazy {
            AppVersionInfos(
                AppVersionInfos.Status.BLOCKED,
                "1.0.0",
                "url",
                AppVersionInfos.Message("title", "message"),
            )
        }
    }
}
