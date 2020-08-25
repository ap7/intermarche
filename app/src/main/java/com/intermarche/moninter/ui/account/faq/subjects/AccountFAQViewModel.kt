package com.intermarche.moninter.ui.account.faq.subjects

import android.annotation.SuppressLint
import android.content.Context
import androidx.databinding.ObservableArrayList
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.recyclerview.widget.GridLayoutManager
import com.intermarche.moninter.domain.faq.FAQEntry
import com.intermarche.moninter.domain.faq.FAQRepository
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class AccountFAQViewModelFactory(private val faqRepository: FAQRepository) {
    fun supply() = AccountFAQViewModel(faqRepository)
}

class AccountFAQViewModel(private val faqRepository: FAQRepository) : ViewModel() {

    companion object {
        const val FAQCDNUrl: String = "https://cdn.intermarche.com/faq/"
    }

    val faqEntryClicked: MutableLiveData<FAQEntry> = MutableLiveData()
    val faqEntriesList = ObservableArrayList<AutobindedViewModel>()

    @SuppressLint("CheckResult")
    fun getFAQEntries() {
        faqRepository.getFAQ().subscribe({response ->
            faqEntriesList.clear()
            faqEntriesList.addAll(response.faq.map {
                AccountFAQEntryViewModel(it, ::onFAQClicked)
            })
        }, {

        })
    }

    private fun onFAQClicked(entry: FAQEntry) {
        faqEntryClicked.value = entry
    }

    fun getLayoutManager(context: Context) = GridLayoutManager(context, 2)

}
