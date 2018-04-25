package com.intermarche.moninter.ui.account.management.preferences

import android.arch.lifecycle.ViewModel
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.UpdateOptInsUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.account.signup.OptinValue
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.ui.map
import com.intermarche.moninter.ui.toState
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject
import io.reactivex.subjects.PublishSubject

class NotificationsViewModel(private val updateOptInsUseCase: UpdateOptInsUseCase,
                             private val userPreferences: OnlinePreferences,
                             val optInValues: List<OptinValue>) : ViewModel() {

    private val optInsForm = BehaviorSubject.create<UiOptIns>()
    private val retry = PublishSubject.create<Unit>()

    val optIns: Observable<State<UiOptIns>> = optInsForm.observeOn(ItmSchedulers.io())
            .flatMap { uiOptIns ->
                Observable.just(loading<Account.Optins>())
                        .concatWith(updateOptInsUseCase.execute(email = uiOptIns.email!!.value,
                                                                sms = uiOptIns.sms!!.value,
                                                                mail = uiOptIns.mail!!.value,
                                                                shareDetails = uiOptIns.shareDetails!!.value)
                                            .toObservable<State<Account.Optins>>()
                                            .onErrorResumeNext { throwable: Throwable -> Observable.just(throwable.toState()) })
                        .concatWith(Observable.fromCallable { localOptIns()!!.toState() })
            }
            .mergeWith(retry.map { localOptIns()!!.toState() })
            .startWith(Observable.just(loading<Account.Optins>())
                               .concatWith(Observable.fromCallable { localOptIns()!!.toState() }))
            .map { state -> state.map { it.toUiOptIns(optInValues) } }

    fun refresh() {
        retry.onNext(Unit)
    }

    fun updateOptIns(uiOptIns: UiOptIns) = optInsForm.onNext(uiOptIns)

    fun hasValidMobilePhone(): Boolean = !userPreferences.getAccount()?.cellPhone.isNullOrBlank()

    private fun localOptIns() = userPreferences.getAccount()?.optins

}

class NotificationsViewModelFactory(private val updateOptInsUseCase: UpdateOptInsUseCase,
                                    private val userPreferences: OnlinePreferences,
                                    private val optInValues: List<OptinValue>) {
    fun create() = NotificationsViewModel(updateOptInsUseCase,
                                          userPreferences,
                                          optInValues)
}

fun Account.Optins?.toUiOptIns(optInValues: List<OptinValue>) = UiOptIns(email = this?.email?.run { optInValues.find { it.value == this } },
                                                                         sms = this?.sms?.run { optInValues.find { it.value == this } },
                                                                         mail = this?.mail?.run { optInValues.find { it.value == this } },
                                                                         shareDetails = this?.shareDetails?.run { optInValues.find { it.value == this } })

data class UiOptIns(val email: OptinValue?,
                    val sms: OptinValue?,
                    val mail: OptinValue?,
                    val shareDetails: OptinValue?)



