package com.intermarche.moninter.data.network.account.sav

import com.intermarche.moninter.domain.sav.SavRepository
import com.intermarche.moninter.domain.sav.SendMessageRequest

class NetworkSavRepository(val savApi: SavApi) : SavRepository {
    override fun sendMessageToSav(clientId: String, sendMessageRequest: SendMessageRequest) =
            savApi.sendMessageToSav(clientId = clientId, sendMessageRequestJson = sendMessageRequest.toSendMessageRequestJson())
}