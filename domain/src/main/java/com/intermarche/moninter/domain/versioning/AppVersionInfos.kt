package com.intermarche.moninter.domain.versioning

data class AppVersionInfos(val lastAvailableVersion: String,
                           val updateInfos: UpdateInfos?) {

    data class UpdateInfos(val isMandatory: Boolean,
                           val title: String,
                           val message: String,
                           val appUrl: String)
}

