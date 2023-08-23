package com.intermarche.moninter.ui.account.loyalty

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.AccountAdvantagesUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber

class FullScreenLoyaltyCardViewModelFactory(
    val useCase: AccountAdvantagesUseCase,
    val userProfile: UserProfile,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return FullScreenLoyaltyCardViewModel(useCase, userProfile) as T
    }
}

class FullScreenLoyaltyCardViewModel(
    private val useCase: AccountAdvantagesUseCase,
    private val userProfile: UserProfile,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    val walletActivationUrl = MutableLiveData<String?>()
    val userData = MutableLiveData<FullScreenCardLoyaltyInfos>()
    val finishScreen = MutableLiveData<Boolean>()

    fun getUserAccountInfos() {
        viewModelScope.launch(backgroundDispatcher) {
            kotlin.runCatching {
                val account = userProfile.getAccount()
                val cardNumber = account?.loyaltyCard?.cardNumber
                if (account != null && cardNumber != null) {
                    userData.postValue(
                        FullScreenCardLoyaltyInfos(
                            account.firstName ?: "",
                            account.lastName ?: "",
                            cardNumber,
                        ),
                    )
                } else {
                    finishScreen.postValue(true)
                }
            }.onFailure {
                finishScreen.postValue(true)
            }
        }
    }

    fun getWalletActivationUrl() {
        viewModelScope.launch(backgroundDispatcher) {
            val walletData =
                useCase.getWalletActivationID(userProfile.getAuthProfile()?.accountId ?: "")
            walletData.getOrNull()?.redirectUrl?.let {
                walletActivationUrl.postValue(it)
            } ?: kotlin.run {
                walletActivationUrl.postValue(null)
                Timber.e("Error while handling captain wallet response")
            }
        }
    }
}

data class FullScreenCardLoyaltyInfos(
    val firstName: String,
    val lastName: String,
    val cardNumber: String,
)
