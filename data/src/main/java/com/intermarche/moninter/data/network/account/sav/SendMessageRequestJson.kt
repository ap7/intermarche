package com.intermarche.moninter.data.network.account.sav

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.sav.SendMessageRequest

data class SendMessageRequestJson(@SerializedName("thematique") val objet: String,
                                  @SerializedName("contenu") val message: String,
                                  @SerializedName("numeroCommande") val commandNumber: String?)

fun SendMessageRequest.toSendMessageRequestJson(): SendMessageRequestJson {
    return SendMessageRequestJson(objet = objet, message = message, commandNumber = commandNumber)
}