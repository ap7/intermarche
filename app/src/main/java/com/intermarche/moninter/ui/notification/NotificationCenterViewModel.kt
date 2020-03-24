package com.intermarche.moninter.ui.notification

import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableField
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.R
import com.intermarche.moninter.data.network.notification.NotificationRepository
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import io.reactivex.disposables.CompositeDisposable

class NotificationCenterViewModel(val notificationRepository: NotificationRepository) : ViewModel() {

    val disposable = CompositeDisposable()

    val notificationsModels = ObservableArrayList<AutobindedViewModel>()

    val emptyState = ObservableField<EmptyStateViewModel>()

    init {
        checkAvailableNotifications()
    }

    private fun checkAvailableNotifications() {
        val availableNotifications = notificationRepository.getAvailableNotifications()
        if (availableNotifications.isNotEmpty()) {

            updateState(false)
        } else {
            updateState(true)
        }
    }

    private fun updateState(isEmpty: Boolean){
        if (isEmpty) {
            emptyState.set(EmptyStateViewModel(
                    titleRes = R.string.empty_notification_title,
                    infoRes = R.string.empty_notification_msg,
                    imageRes = R.drawable.ic_empty_notifications))
        } else {
            emptyState.set(null)
        }
    }

    override fun onCleared() {
        disposable.clear()
        super.onCleared()
    }

}

class NotificationCenterViewModelFactory(val notificationRepository: NotificationRepository) {
    fun supply(): NotificationCenterViewModel {

        return NotificationCenterViewModel(notificationRepository)
    }
}
