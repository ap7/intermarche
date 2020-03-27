package com.intermarche.moninter.ui.notification

import android.content.res.Resources
import android.net.Uri
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.domain.notification.NotificationModel
import com.intermarche.moninter.domain.notification.NotificationRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.MobileNotificationsManager
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import io.reactivex.subjects.PublishSubject

class NotificationCenterViewModel(val notificationRepository: NotificationRepository, val resources: Resources, val notificationsManager: MobileNotificationsManager) : ViewModel() {

    val disposable = CompositeDisposable()

    val notificationsModels = ObservableArrayList<AutobindedViewModel>()

    val isLoading = ObservableBoolean(true)
    val headerViewModel = NotificationCenterHeaderViewModel(notificationsManager)

    var redirectObservable: PublishSubject<Uri> = PublishSubject.create()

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
                .doOnNext {
                    isLoading.set(false)
                }
                .subscribe({
                               updateData(notificationItems = it)
                           }, {
                               Timber.e(it)

                           })
    }

    private fun updateData(notificationItems: List<NotificationModel>) {
        if (notificationItems.isNotEmpty()) {
            notificationsModels.clear()
            notificationsModels.addAll(notificationItems.map { notification ->
                NotificationItemViewModel(resources,
                        title = notification.title,
                        body = notification.message,
                        source = notification.imageUrl,
                        unread = notification.isUnread,
                        notificationDate = notification.date) { notificationItem ->
                    notificationClickAction(notificationItem, notification)
                }
            })
        }
    }

    private fun notificationClickAction(notificationItem: NotificationItemViewModel, notification: NotificationModel) {
        notificationItem.unread = false
        notificationRepository.markNotificationAsRead(notification)
        notification.deepLink?.let {
            redirectObservable.onNext(Uri.parse(it))
        }
        for (i in 0..notificationsModels.size) {
            val notificationModel = notificationsModels[i]
            if (notificationModel == notificationItem) {
                notificationsModels.removeAt(i)
                notificationsModels.add(i, notificationItem)
                return
            }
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
