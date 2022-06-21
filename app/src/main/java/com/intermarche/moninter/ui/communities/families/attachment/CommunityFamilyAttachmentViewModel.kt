package com.intermarche.moninter.ui.communities.families.attachment

import android.database.Cursor
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.R
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class CommunityFamilyAttachmentViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CommunityFamilyAttachmentViewModel() as T
    }
}

class CommunityFamilyAttachmentViewModel : ViewModel() {

    companion object {
        const val B_TO_KB = 1000
        const val FILE_MAX_SIZE = 2000
    }

    private val listFiles = arrayListOf<Pair<File, Uri>>()

    private val _attachment = MutableStateFlow(CommunityFamilyAttachmentState())
    val attachment: StateFlow<CommunityFamilyAttachmentState> = _attachment

    fun addAttachment(uri: Uri, cursor: Cursor?) {
        uri.path?.let { pathFile ->
            val fileInfos = getFileInfos(cursor)
            if (fileInfos.second > FILE_MAX_SIZE) {
                _attachment.update {
                    it.copy(errorWording = R.string.community_family_attachment_upload_error_size)
                }
            } else {
                val attachment = File(pathFile)
                listFiles.add(Pair(attachment, uri))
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
}

data class CommunityFamilyAttachmentState(
    val attachmentsInfos: List<Pair<String, Int>> = emptyList(),
    val errorWording: Int? = null,
    val validateEnabled: Boolean = false
)
