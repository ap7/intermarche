package com.intermarche.moninter.ui.account.activation

import com.intermarche.moninter.domain.account.EmailActivationRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Completable
import io.reactivex.android.schedulers.AndroidSchedulers

class EmailActivationViewModel(private val emailActivationRepository: EmailActivationRepository) {


    fun activateEmail(token: String): Completable {
        return emailActivationRepository.emailActivation(token)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
    }
}