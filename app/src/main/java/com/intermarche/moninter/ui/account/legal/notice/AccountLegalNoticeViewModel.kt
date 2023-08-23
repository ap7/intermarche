package com.intermarche.moninter.ui.account.legal.notice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.tools.AppVariantConfig
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.account.legal.notice.ui.LegalNoticeItem
import com.intermarche.moninter.ui.account.legal.notice.ui.LegalNoticeMapper
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.ui.toState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await

class AccountLegalNoticeViewModel(
    private val userStoresManager: UserStoresManager,
    private val mapper: LegalNoticeMapper,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val _uiState = MutableStateFlow<State<List<LegalNoticeItem>>>(loading())
    val uiState: StateFlow<State<List<LegalNoticeItem>>> = _uiState

    init {
        generateContent()
    }

    private fun generateContent() {
        viewModelScope.launch(backgroundDispatcher) {
            val marketPlaceCguUrl = BuildConfig.TOS_MKP_URL
            val storeId = userStoresManager.getStoreOrError().map { it.id }.onErrorReturnItem("")
                .await().takeIf { it.isNotBlank() }
            val itmCgvUrl = "${BuildConfig.TOS_BASE_URL}/$storeId"
            _uiState.value =
                mapper.map(itmCgvUrl, if (AppVariantConfig.isMkpEnabled) marketPlaceCguUrl else null)
                    .toState()
        }
    }
}

@Suppress("UNCHECKED_CAST")
class AccountLegalNoticeViewModelFactory(
    private val userStoresManager: UserStoresManager,
    private val mapper: LegalNoticeMapper,
) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AccountLegalNoticeViewModel(userStoresManager, mapper) as T
    }
}
