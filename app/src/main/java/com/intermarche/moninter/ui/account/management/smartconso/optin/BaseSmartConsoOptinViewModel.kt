package com.intermarche.moninter.ui.account.management.smartconso.optin

import android.net.Uri
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.domain.BuildConfig
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.CGU
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.URL
import com.intermarche.moninter.ui.account.management.smartconso.recap.NoAccountFound
import com.intermarche.moninter.ui.utils.databinding.TextViewLinkHandler
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable


abstract class BaseBetaSmartConsoViewModel : ViewModel() {
    val shouldDisplayBeta = FeatureFlippingConfig.isSmartconsoQestionnaireBetaEnabled()
}

abstract class BaseSmartConsoOptinViewModel(val accountService: AccountService, val userProfile: UserProfile, val onlinePreferences: OnlinePreferences) : BaseBetaSmartConsoViewModel() {
    val loading: ObservableBoolean = ObservableBoolean(false)
    val compositeDisposable = CompositeDisposable()
    val updateOptinFailed: MutableLiveData<Throwable> = MutableLiveData()
    val redirectionLiveData: MutableLiveData<SmartConsoRedirection> = MutableLiveData()
    val linkClickInterceptor = ObservableField<TextViewLinkHandler>().apply {
        this.set(object : TextViewLinkHandler() {
            override fun onLinkClick(url: String?) {
                url?.let{ it ->
                    redirectionLiveData.value= if (it=="tos") CGU else URL(Uri.parse(it))
                }
            }

        })
    }

    fun getOptin() = userProfile.getAccount()?.optins?.smartConso ?: false


    fun updateOptinSmartConso(optin: Boolean) {
        loading.set(true)
        val accountId = userProfile.getAuthProfile()?.accountId
        compositeDisposable.add(
                if (accountId != null) {
                    Single.just(accountId)
                } else {
                    Single.error(NoAccountFound())
                }.flatMap {
                    accountService.updateAccount(it, AccountRequestBuilder.createAccountRequest {
                        optins {
                            this.smartConso = optin
                        }
                    }).toSingleDefault(true)
                }.subscribeOn(ItmSchedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe({
                            onOptinUpdateComplete(optin)
                        }, {
                            onOptinUpdateFailed(optin, it)
                        }))


    }


    open fun onOptinUpdateComplete(optin: Boolean) {
        loading.set(false)

    }

    open fun onOptinUpdateFailed(optin: Boolean, throwable: Throwable) {
        loading.set(false)
        updateOptinFailed.value = throwable
    }


    fun clearSharedPreferencesDebug() {
        if (BuildConfig.DEBUG && BuildConfig.BUILD_TYPE !in arrayOf("rc", "ct")) {
            onlinePreferences.clearSmartConsoPrefences()
            updateOptinSmartConso(false)
        }
    }

    override fun onCleared() {
        compositeDisposable.clear()
        super.onCleared()
    }

}

sealed class SmartConsoRedirection {
    object OPTIN : SmartConsoRedirection()
    object ONBORDING : SmartConsoRedirection()
    object QUESTIONNAIRE : SmartConsoRedirection()
    object RECAP : SmartConsoRedirection()
    object FAQ : SmartConsoRedirection()
    object CGU :SmartConsoRedirection()
    data class URL(val url: Uri) : SmartConsoRedirection()

}


