package com.intermarche.moninter.ui.account.faq.detail

import android.content.Context
import androidx.databinding.ObservableArrayList
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.recyclerview.widget.LinearLayoutManager
import com.intermarche.moninter.domain.faq.FAQAction
import com.intermarche.moninter.domain.faq.FAQQuestion

class AccountFAQDetailViewModelFactory {
    fun supply(faqQuestions: List<FAQQuestion>) = AccountFAQDetailViewModel(faqQuestions)
}

class AccountFAQDetailViewModel(private val faqQuestions: List<FAQQuestion>) : ViewModel() {

    val faqObservableQuestions = ObservableArrayList<AccountFAQEntryDetailViewModel>().apply {
        addAll(
            faqQuestions.map {
                AccountFAQEntryDetailViewModel(
                    it,
                    ::onFAQRedirectionClicked,
                    onFaqExpanded = { label -> onFaqQuestionExpanded(label) }
                )
            }
        )
    }

    val customTabRedirection: MutableLiveData<String> = MutableLiveData()
    val emailRedirection: MutableLiveData<String> = MutableLiveData()

    fun getLayoutManager(context: Context) =
        LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)

    private fun onFAQRedirectionClicked(action: FAQAction) {
        when (action.type) {
            "redirection" -> {
                customTabRedirection.value = action.value
            }
            "email" -> {
                emailRedirection.value = action.value
            }
        }
    }

    private fun onFaqQuestionExpanded(label: String) {
        faqObservableQuestions.forEach {
            if (it.faqQuestion.label != label && it.isTileExpanded.get()) {
                it.refreshViewsStates()
            }
        }
    }
}
