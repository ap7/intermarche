package com.intermarche.moninter.ui.account.sav

import androidx.lifecycle.ViewModel
import com.intermarche.moninter.domain.sav.SavService
import io.reactivex.Completable

class SendMessageViewModel(private val savService: SavService) : ViewModel() {
    fun sendMessage(objet: String, message: String, commandNumber: String? = null): Completable =
        savService.sendMessageToSav(objet, message, commandNumber)
}

class SendMessageViewModelFactory(val savService: SavService) {
    fun supply() = SendMessageViewModel(savService)
}
