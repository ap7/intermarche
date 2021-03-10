package com.intermarche.moninter.ui.utils

import androidx.databinding.ObservableBoolean
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.data.local.SharedPreferencesUnavailableRepository

class BottomViewUnavailableModel(val unavailable: Boolean, val repository: SharedPreferencesUnavailableRepository) : ViewModel() {

    // We allow this screen for first, third and fifth screen view
    val eligibleScreenViews = arrayListOf(0, 2, 4)

    val viewVisible = ObservableBoolean(unavailable && canShowUnavailableView())

    val ctaClicked = MutableLiveData<Boolean>()
    private val viewClicked = MutableLiveData<Boolean>()

    init {
        if (unavailable) {
            repository.increaseSeenNumber()
        }
    }

    fun onCTAClicked() {
        viewVisible.set(false)
        repository.seenForm()
        ctaClicked.value = true
    }

    fun onViewClicked() {
        viewVisible.set(false)
        viewClicked.value = true
    }

    private fun canShowUnavailableView(): Boolean {
        return !(repository.hasSeenForm() || !eligibleScreenViews.contains(repository.getUnavailableSeen()))
    }
}
