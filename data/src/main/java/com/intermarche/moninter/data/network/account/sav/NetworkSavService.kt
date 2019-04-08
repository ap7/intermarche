package com.intermarche.moninter.data.network.account.sav

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.sav.SavRepository
import com.intermarche.moninter.domain.sav.SavService
import com.intermarche.moninter.domain.sav.SendMessageRequest
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Completable
import io.reactivex.android.schedulers.AndroidSchedulers

class NetworkSavService(val savRepository: SavRepository, val onlinePreferences: OnlinePreferences) : SavService {
    override fun sendMessageToSav(objet: String, message: String, commandNumber: String?): Completable {
        val clientId = onlinePreferences.getAuthProfile()?.accountId
                ?: return Completable.error(UserNotLogOnException())
        return savRepository
                .sendMessageToSav(clientId = clientId,
                                              sendMessageRequest = SendMessageRequest(
                                                      objet = objet,
                                                      message = message,
                                                      commandNumber = commandNumber
                                              ))
                .subscribeOn(ItmSchedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
    }

}

class UserNotLogOnException() : Throwable()