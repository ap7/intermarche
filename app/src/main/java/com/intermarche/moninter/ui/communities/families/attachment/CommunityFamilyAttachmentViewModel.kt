package com.intermarche.moninter.ui.communities.families.attachment

import android.database.Cursor
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.community.CommunityFamilyChild
import com.intermarche.moninter.domain.community.CommunityFamilyUseCase
import java.io.InputStream
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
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
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) :
    ViewModel() {

    companion object {
        const val B_TO_KB = 1000
        const val FILE_MAX_SIZE = 10000
    }

    private val _singleEvent = MutableSharedFlow<SubscriptionEvent>()
    val singleEvent: SharedFlow<SubscriptionEvent> = _singleEvent

    private val listFiles = arrayListOf<Triple<InputStream, Uri, String>>()
    private val listChildrenData = arrayListOf<CommunityFamilyChild>()

    private val _attachment = MutableStateFlow(CommunityFamilyAttachmentState())
    val attachment: StateFlow<CommunityFamilyAttachmentState> = _attachment

    fun addAttachment(uri: Uri, cursor: Cursor?, unsafeInputStream: InputStream?) {
        unsafeInputStream?.let { inputStream ->
            val fileInfos = getFileInfos(cursor)
            if (fileInfos.second > FILE_MAX_SIZE) {
                _attachment.update {
                    it.copy(errorWording = R.string.community_family_attachment_upload_error_size)
                }
            } else if (listFiles.any { it.third == fileInfos.first }) {
                _attachment.update {
                    it.copy(
                        errorWording =
                        R.string.community_family_attachment_upload_error_already_added
                    )
                }
            } else {
                listFiles.add(Triple(inputStream, uri, fileInfos.first))
                _attachment.update {
                    val newList = it.attachmentsInfos.toMutableList()
                    newList.add(fileInfos)
                    it.copy(attachmentsInfos = newList, errorWording = null, validateEnabled = true)
                }
            }
        }
    }

    private fun getFileInfos(cursor: Cursor?): Pair<String, Int> {
        cursor?.use {
            if (it.moveToFirst()) {
                val name: String = it.getString(it.getColumnIndex(OpenableColumns.DISPLAY_NAME))
                val sizeIndex: Int = it.getColumnIndex(OpenableColumns.SIZE)
                val size: Int = if (!it.isNull(sizeIndex)) {
                    var sizeInt: Int = it.getString(sizeIndex).toIntOrNull() ?: 1
                    sizeInt /= B_TO_KB
                    sizeInt
                } else 0
                return Pair(name, size)
            }
        }
        return Pair("", 0)
    }

    fun getAttachment(pos: Int): Uri {
        return listFiles[pos].second
    }

    fun deleteAttachment(pos: Int) {
        listFiles.removeAt(pos)
        _attachment.update {
            val newList = it.attachmentsInfos.toMutableList()
            newList.removeAt(pos)
            it.copy(attachmentsInfos = newList, validateEnabled = listFiles.isNotEmpty())
        }
    }

    fun validateSubscription() {
        viewModelScope.launch(backgroundDispatcher) {
            val response = useCase.adhereToFamily(
                listChildrenData,
                listFiles.map { Pair(it.first, it.third) }
            )
            _singleEvent.emit(
                if (response.isSuccess) {
                    SubscriptionEvent.SubscriptionSuccess
                } else {
                    SubscriptionEvent.SubscriptionFailure(
                        R.string.community_family_attachment_upload_error_generic
                    )
                }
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

data class CommunityFamilyAttachmentState(
    val attachmentsInfos: List<Pair<String, Int>> = emptyList(),
    val errorWording: Int? = null,
    val validateEnabled: Boolean = false
)

sealed class SubscriptionEvent {
    object SubscriptionSuccess : SubscriptionEvent()
    class SubscriptionFailure(val errorMessage: Int) : SubscriptionEvent()
}
