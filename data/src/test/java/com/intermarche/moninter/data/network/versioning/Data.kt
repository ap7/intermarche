package com.intermarche.moninter.data.network.versioning

import com.intermarche.moninter.domain.versioning.AppVersionInfos

class Data {

    val domain by lazy { Domain() }
    val json by lazy { Json() }

    class Json {
        val updateToDate by lazy { VersionResponseJson.ApplicationJson("android", "1.0.0", "url", "validated", "0.9.0", null) }
        val deprecated by lazy { VersionResponseJson.ApplicationJson("android", "1.0.0", "url", "deprecated", "0.9.0", VersionResponseJson.ApplicationJson.UpdateJson("title", "message")) }
        val blocked by lazy { VersionResponseJson.ApplicationJson("android", "1.0.0", "url", "blocked", "0.9.0", VersionResponseJson.ApplicationJson.UpdateJson("title", "message")) }
    }

    class Domain {
        val updateToDate by lazy { AppVersionInfos("1.0.0", null) }
        val deprecated by lazy { AppVersionInfos("1.0.0", AppVersionInfos.UpdateInfos(false, "title", "message", "url")) }
        val blocked by lazy { AppVersionInfos("1.0.0", AppVersionInfos.UpdateInfos(true, "title", "message", "url")) }
    }
}