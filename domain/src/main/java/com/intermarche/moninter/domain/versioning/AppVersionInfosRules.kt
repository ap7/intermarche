package com.intermarche.moninter.domain.versioning

val AppVersionInfos.isUpdateAvailable: Boolean
    get() = status == AppVersionInfos.Status.OPTIONAL_UPDATE || status == AppVersionInfos.Status.MANDATORY_UPDATE
