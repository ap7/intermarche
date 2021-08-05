package com.intermarche.moninter.ui.account.activation

import com.intermarche.moninter.domain.account.EmailActivationService
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Completable
import io.reactivex.android.schedulers.AndroidSchedulers

class EmailActivationViewModel(private val emailActivationService: EmailActivationService) {


    fun activateEmail(token: String): Completable {
        return emailActivationService.activateEmail(token)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
    }
}