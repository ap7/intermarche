package com.intermarche.moninter.ui.notification

import android.content.res.Resources
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.ViewModel
import com.batch.android.BatchInboxNotificationContent
import com.batch.android.BatchNotificationSource
import com.intermarche.moninter.R
import com.intermarche.moninter.data.network.notification.NotificationRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import java.util.*

class NotificationCenterViewModel(val notificationRepository: NotificationRepository, val resources: Resources) : ViewModel() {

    val disposable = CompositeDisposable()

    val notificationsModels = ObservableArrayList<AutobindedViewModel>()

    val emptyState = ObservableField<EmptyStateViewModel>()

    var isLoading = ObservableBoolean(false)

    init {
        updateData(notificationRepository.getAvailableNotifications())
        checkNotifications()
    }

    private fun checkNotifications(){
        isLoading.set(true)
        disposable += notificationRepository.fetchNotifications().subscribeOn(ItmSchedulers.io()).observeOn(ItmSchedulers.mainThread()).subscribe({
            updateState(false)
            isLoading.set(false)
        },{
            updateState(true)
            isLoading.set(false)
        })
    }

    private fun updateData(notificationItems :List<BatchInboxNotificationContent>){
        if (notificationItems.isNotEmpty()) {
            notificationsModels.clear()
            notificationsModels.addAll(notificationItems.map { notification ->
                NotificationItemViewModel(resources,
                        title = notification.title,
                        body = notification.body,
                        source = notification.pushPayload.getBigPictureURL(null), //TODO: needs context
                        unread = notification.isUnread,
                        notificationDate = notification.date) {
                    notificationRepository.markNotificationAsRead(notification)
                }
            })
            updateState(false)
        } else {
            updateState(true)
        }
    }

    private fun updateState(isEmpty: Boolean) {
        if (isEmpty) {
            if (isNotificationsAccepted()) {
                emptyState.set(EmptyStateViewModel(
                        titleRes = R.string.empty_notification_title,
                        infoRes = R.string.empty_notification_msg,
                        imageRes = R.drawable.ic_empty_notifications))
            } else {
                //TODO : notification settings + empty state with cta. wordings in strings
            }
        } else {
            emptyState.set(null)
        }
    }

    fun onSwipeToRefresh() {
        checkNotifications()
    }

    private fun isNotificationsAccepted(): Boolean {
        //TODO : handle notification settings
        return false
    }

    override fun onCleared() {
        disposable.clear()
        super.onCleared()
    }

}

class NotificationCenterViewModelFactory(val notificationRepository: NotificationRepository, val resources: Resources) {
    fun supply(): NotificationCenterViewModel {

        return NotificationCenterViewModel(notificationRepository, resources)
    }
}
