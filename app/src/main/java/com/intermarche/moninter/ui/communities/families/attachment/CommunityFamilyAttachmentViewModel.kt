package com.intermarche.moninter.ui.communities.families.attachment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.community.CommunityFamilyChild
import com.intermarche.moninter.domain.community.CommunityFamilyUseCase
import com.intermarche.moninter.domain.community.CommunityStatusType
import com.intermarche.moninter.ui.communities.CommunityBaseViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

class CommunityFamilyAttachmentViewModelFactory(val useCase: CommunityFamilyUseCase) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CommunityFamilyAttachmentViewModel(useCase) as T
    }
}

class CommunityFamilyAttachmentViewModel(
    private val useCase: CommunityFamilyUseCase,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : CommunityBaseViewModel(useCase) {

    private val _singleEvent = MutableSharedFlow<SubscriptionEvent>()
    val singleEvent: SharedFlow<SubscriptionEvent> = _singleEvent

    private val listChildrenData = arrayListOf<CommunityFamilyChild>()

    fun validateSubscription(type: CommunityStatusType) {
        viewModelScope.launch(backgroundDispatcher) {
            protectedAttachmentFiles.update {
                it.copy(loading = true)
            }
            val response = useCase.adhereToFamily(
                listChildrenData,
                listFiles.map {
                    Pair(it.first, it.third)
                },
                type,
            )
            _singleEvent.emit(
                if (response.isSuccess) {
                    SubscriptionEvent.SubscriptionSuccess
                } else {
                    protectedAttachmentFiles.update {
                        it.copy(loading = false)
                    }
                    SubscriptionEvent.SubscriptionFailure(
                        R.string.community_family_attachment_upload_error_generic,
                    )
                },
            )
            Timber.d(response.toString())
        }
    }

    fun storeChildren(children: ArrayList<CommunityFamilyChild>?) {
        children?.let {
            listChildrenData.addAll(it)
        }
    }
}

sealed class SubscriptionEvent {
    object SubscriptionSuccess : SubscriptionEvent()
    class SubscriptionFailure(val errorMessage: Int) : SubscriptionEvent()
}
