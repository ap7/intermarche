package com.intermarche.moninter.domain.versioning

data class AppVersionInfos(val status: Status,
                           val lastAppVersion: String,
                           val lastAppUrl: String,
                           val message: Message?) {

    data class Message(val title: String,
                       val text: String)

    enum class Status { UP_TO_DATE, BLOCKED, OPTIONAL_UPDATE, MANDATORY_UPDATE }
}

