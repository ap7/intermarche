package com.intermarche.moninter.ui.account.management.smartconso.optin

import android.net.Uri
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.UpdateAccountInformationsUseCase
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.CGU
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.URL
import com.intermarche.moninter.ui.utils.databinding.TextViewLinkHandler
import io.reactivex.disposables.CompositeDisposable
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

abstract class BaseBetaSmartConsoViewModel : ViewModel()

abstract class BaseSmartConsoOptinViewModel(
    val accountService: AccountService,
    val userProfile: UserProfile,
    val onlinePreferences: OnlinePreferences,
    val updateAccountInformationsUseCase: UpdateAccountInformationsUseCase,
    val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : BaseBetaSmartConsoViewModel() {
    val loading: ObservableBoolean = ObservableBoolean(false)
    val compositeDisposable = CompositeDisposable()
    val updateOptinFailed: MutableLiveData<Throwable> = MutableLiveData()
    val updateAnswersFailed: MutableLiveData<Boolean> = MutableLiveData()
    val redirectionLiveData: MutableLiveData<SmartConsoRedirection> = MutableLiveData()
    val linkClickInterceptor = ObservableField<TextViewLinkHandler>().apply {
        this.set(object : TextViewLinkHandler() {
            override fun onLinkClick(url: String?) {
                url?.let { it ->
                    redirectionLiveData.value = if (it == "tos") CGU else URL(Uri.parse(it))
                }
            }
        })
    }

    fun getOptin() = userProfile.getAccount()?.optins?.smartConso ?: false

    fun updateOptinSmartConso(optin: Boolean) {
        loading.set(true)
        viewModelScope.launch(backgroundDispatcher) {
            val accountRequest = AccountRequestBuilder.createAccountRequest {
                optins {
                    this.smartConso = optin
                }
            }
            updateAccountInformationsUseCase.execute(accountRequest)
                .onSuccess {
                    onOptinUpdateComplete(optin)
                }
                .onFailure {
                    withContext(Dispatchers.Main) {
                        onOptinUpdateFailed(optin, it)
                    }
                }
        }
    }

    open fun onOptinUpdateComplete(optin: Boolean) {
        loading.set(false)
    }

    open fun onOptinUpdateFailed(optin: Boolean, throwable: Throwable) {
        loading.set(false)
        updateOptinFailed.value = throwable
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
    object CGU : SmartConsoRedirection()
    data class URL(val url: Uri) : SmartConsoRedirection()
}
