package com.intermarche.moninter.ui.order.mkp.contact

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.order.marketplace.contact.MkpSellerContactUseCases
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MkpSellerContactFormViewModel(
    private val mkpSellerContactUseCases: MkpSellerContactUseCases,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val _state: MutableStateFlow<ContactFormState> = MutableStateFlow(ContactFormState())
    val state: StateFlow<ContactFormState> = _state

    fun initForm(isReplyFlow: Boolean, subject: String) {
        _state.update {
            it.copy(
                subject = subject,
                isReplyFlow = isReplyFlow,
            )
        }
    }

    fun resetError() {
        _state.update {
            it.copy(
                isError = false,
            )
        }
    }

    fun updateSubject(subject: String) {
        _state.update {
            it.copy(
                subject = subject,
            )
        }
    }

    fun updateMessage(message: String) {
        _state.update {
            it.copy(
                message = message,
            )
        }
    }

    fun sendMessage(
        orderId: String,
        sellerId: String,
        subject: String,
        message: String,
        threadId: String?,
    ) {
        _state.update {
            it.copy(
                subject = subject,
                message = message,
                isLoading = true,
            )
        }
        viewModelScope.launch(backgroundDispatcher) {
            val result = threadId?.let {
                mkpSellerContactUseCases.sendReplyMessage(
                    orderId,
                    sellerId,
                    threadId,
                    message,
                    subject,
                )
            } ?: mkpSellerContactUseCases.sendNewMessage(
                orderId,
                sellerId,
                subject,
                message,
            )
            result.onSuccess { resultThreadId ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        isError = false,
                        createdThreadId = resultThreadId,
                    )
                }
            }.onFailure {
                _state.update {
                    it.copy(
                        isLoading = false,
                        isError = true,
                    )
                }
            }
        }
    }

    data class ContactFormState(
        var isReplyFlow: Boolean = false,
        var subject: String = "",
        var message: String = "",
        var isError: Boolean = false,
        var isLoading: Boolean = false,
        var createdThreadId: String? = null,
    )

    sealed class ContactFormAction {
        data class SendMessage(val contactState: ContactFormState) : ContactFormAction()
        object ShowErrorDialog : ContactFormAction()
        data class ChangeSubject(val subject: String) : ContactFormAction()
        data class ChangeMessage(val message: String) : ContactFormAction()
        data class ShowCreatedDiscussionDetail(val threadId: String) : ContactFormAction()
    }
}

class MkpSellerContactFormViewModelFactory(
    private val mkpSellerContactUseCases: MkpSellerContactUseCases,

) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MkpSellerContactFormViewModel(mkpSellerContactUseCases) as T
    }
}
