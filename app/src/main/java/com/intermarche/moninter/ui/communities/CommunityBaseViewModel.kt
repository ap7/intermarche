package com.intermarche.moninter.ui.communities

import android.database.Cursor
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.community.CommunityFamilyUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.InputStream

open class CommunityBaseViewModel(
    private val useCase: CommunityFamilyUseCase,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    companion object {
        const val B_TO_KB = 1000
        const val FILE_MAX_SIZE = 10000
    }

    protected val listFiles = arrayListOf<Triple<InputStream, Uri, String>>()

    protected val protectedAttachmentFiles = MutableStateFlow(CommunityAttachmentState())
    val attachmentFiles: StateFlow<CommunityAttachmentState> = protectedAttachmentFiles

    val communityCancelation = MutableLiveData<Pair<Boolean, String>>()

    val infosUrl: MutableLiveData<String> = MutableLiveData()

    fun addAttachment(uri: Uri, cursor: Cursor?, unsafeInputStream: InputStream?) {
        unsafeInputStream?.let { inputStream ->
            val fileInfos = getFileInfos(cursor)
            val filesTotalSize = protectedAttachmentFiles.value.attachmentsInfos.sumOf { it.second }
            when {
                fileInfos.second > FILE_MAX_SIZE -> {
                    protectedAttachmentFiles.update {
                        it.copy(errorWording = R.string.community_family_attachment_upload_error_size)
                    }
                }
                (filesTotalSize + fileInfos.second) > FILE_MAX_SIZE -> {
                    protectedAttachmentFiles.update {
                        it.copy(errorWording = R.string.community_family_attachment_upload_error_total_size)
                    }
                }
                fileInfos.second == 0 -> {
                    protectedAttachmentFiles.update {
                        it.copy(errorWording = R.string.community_family_attachment_upload_error_size_empty)
                    }
                }
                listFiles.any { it.third == fileInfos.first } -> {
                    protectedAttachmentFiles.update {
                        it.copy(
                            errorWording = R.string.community_family_attachment_upload_error_already_added,
                        )
                    }
                }
                else -> {
                    listFiles.add(Triple(inputStream, uri, fileInfos.first))
                    protectedAttachmentFiles.update {
                        val newList = it.attachmentsInfos.toMutableList()
                        newList.add(fileInfos)
                        it.copy(
                            attachmentsInfos = newList,
                            errorWording = null,
                            validateEnabled = true,
                        )
                    }
                }
            }
        }
    }

    private fun getFileInfos(cursor: Cursor?): Pair<String, Int> {
        cursor?.use {
            if (it.moveToFirst()) {
                val name: String = it.getString(it.getColumnIndex(OpenableColumns.DISPLAY_NAME))
                    // Slash in files (allowed on some versions of Android) breaks the API
                    // To remove once API sanitizes the uploads
                    .replace("/", "_")
                val sizeIndex: Int = it.getColumnIndex(OpenableColumns.SIZE)
                val size: Int = if (!it.isNull(sizeIndex)) {
                    var sizeInt: Int = it.getString(sizeIndex).toIntOrNull() ?: 1
                    sizeInt /= B_TO_KB
                    sizeInt
                } else {
                    0
                }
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
        protectedAttachmentFiles.update {
            val newList = it.attachmentsInfos.toMutableList()
            newList.removeAt(pos)
            it.copy(
                attachmentsInfos = newList,
                validateEnabled = listFiles.isNotEmpty(),
                errorWording = null,
            )
        }
    }

    fun cancelCommunity(cancelCommunityType: String) {
        viewModelScope.launch(backgroundDispatcher) {
            val result = useCase.deleteCommunityMembership(cancelCommunityType)
            if (result.isSuccess) {
                communityCancelation.postValue(true to cancelCommunityType)
            }
        }
    }

    fun updateTextConditionsVisibility() {
        protectedAttachmentFiles.update {
            it.copy(conditionsExtended = !it.conditionsExtended)
        }
    }

    fun getBudgetAttachmentUrl() {
        viewModelScope.launch(backgroundDispatcher) {
            infosUrl.postValue(useCase.getBudgetUrl())
        }
    }

    fun getFamilyAttachmentUrl() {
        viewModelScope.launch(backgroundDispatcher) {
            infosUrl.postValue(useCase.getFamilyUrl())
        }
    }
}

data class CommunityAttachmentState(
    val attachmentsInfos: List<Pair<String, Int>> = emptyList(),
    val errorWording: Int? = null,
    val validateEnabled: Boolean = false,
    val conditionsExtended: Boolean = false,
    val loading: Boolean = false,
)
