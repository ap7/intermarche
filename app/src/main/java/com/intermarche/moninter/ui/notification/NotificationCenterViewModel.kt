package com.intermarche.moninter.ui.notification

import androidx.databinding.ObservableArrayList
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import io.reactivex.disposables.CompositeDisposable

class NotificationCenterViewModel : ViewModel() {

    val disposable = CompositeDisposable()

    val notificationsModels = ObservableArrayList<AutobindedViewModel>()

    override fun onCleared() {
        disposable.clear()
        super.onCleared()
    }

}

class NotificationCenterViewModelFactory {
    fun supply(): NotificationCenterViewModel {

        return NotificationCenterViewModel()
    }
}
