package com.intermarche.moninter.ui.account.activation

import com.intermarche.moninter.data.network.account.activation.EmailActivationApi
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Completable
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable

class EmailActivationViewModel(private val emailActivationApi: EmailActivationApi) {


    fun activateEmail(token: String): Completable {
        return emailActivationApi.activationAccount(token)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
    }
}