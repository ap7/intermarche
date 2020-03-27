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
import com.intermarche.moninter.system.MobileNotificationsManager
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import java.util.*

class NotificationCenterViewModel(val notificationRepository: NotificationRepository, val resources: Resources, val notificationsManager: MobileNotificationsManager) : ViewModel() {

    val disposable = CompositeDisposable()

    val notificationsModels = ObservableArrayList<AutobindedViewModel>()

    val isLoading = ObservableBoolean(true)
    val headerViewModel = NotificationCenterHeaderViewModel(notificationsManager)

    init {
        updateData(notificationRepository.getAvailableNotifications())
        checkNotifications()
    }

    private fun checkNotifications() {
        isLoading.set(true)
        disposable += notificationRepository
                .fetchNotifications()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doFinally {
                    isLoading.set(false)
                }
                .subscribe({
                               updateData(notificationItems = it)
                           }, {
                               Timber.e(it)

                           })
    }

    private fun updateData(notificationItems: List<BatchInboxNotificationContent>) {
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
        }
    }


    fun onSwipeToRefresh() {
        checkNotifications()
    }


    override fun onCleared() {
        disposable.clear()
        super.onCleared()
    }

}

class NotificationCenterViewModelFactory(val notificationRepository: NotificationRepository, val resources: Resources, private val notificationsManager: MobileNotificationsManager) {
    fun supply(): NotificationCenterViewModel {

        return NotificationCenterViewModel(notificationRepository, resources, notificationsManager)
    }
}
