package com.intermarche.moninter.domain.versioning

val AppVersionInfos.isUpdateAvailable: Boolean
    get() = updateInfos != null

val AppVersionInfos.isUpdateMandatory: Boolean
    get() = isUpdateAvailable && updateInfos?.isMandatory ?: false