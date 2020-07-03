package com.intermarche.moninter.ui.notification

import android.content.res.Resources
import android.net.Uri
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.Lifecycle.Event.ON_RESUME
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ViewModel
import com.batch.android.BatchLandingMessage
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.notification.NotificationModel
import com.intermarche.moninter.domain.notification.NotificationRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.MobileNotificationsManager
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import io.reactivex.subjects.PublishSubject

class NotificationCenterViewModel(private val notificationRepository: NotificationRepository, val resources: Resources, private val notificationsManager: MobileNotificationsManager) : ViewModel(), LifecycleObserver {

    val disposable = CompositeDisposable()

    val notificationsModels = ObservableArrayList<NotificationItemViewModel>()

    val isLoading = ObservableBoolean(true)
    val headerViewModel = ObservableField<NotificationCenterHeaderViewModel>().apply {
        this.set(null)
    }
    val hasNotification: Boolean
        get() = notificationRepository.getAvailableNotifications().isNotEmpty()

    var redirectObservable: PublishSubject<Uri> = PublishSubject.create()
    var landingMessageObservable :PublishSubject<BatchLandingMessage> = PublishSubject.create()
    var emptyStateViewModel = ObservableField<EmptyStateViewModel>().apply {
        this.set(null)
    }
    val showAppNotificationDialogListener = MutableLiveData<Boolean>().apply {
        this.value = false
    }
    val onUserEnableNotificationListener = MutableLiveData<Boolean>().apply {
        this.value = false
    }

    private var enableSwipeIndicator: Boolean = true

    @OnLifecycleEvent(ON_RESUME)
    fun checkNotifications() {
        isLoading.set(true)
        headerViewModel.set(null)
        val availableNotifications = notificationRepository.getAvailableNotifications()
        disposable += notificationRepository
                .fetchNotifications()
                .onErrorReturn {
                    if (availableNotifications.isEmpty()) {
                        throw  it
                    } else {
                        availableNotifications
                    }
                }
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               isLoading.set(false)
                               updateData(notificationItems = it)
                           }, {
                               Timber.e(it)
                               isLoading.set(false)
                               emptyStateViewModel.set(it.toNotificationCenterErrorState())

                           })
    }

    private fun updateData(notificationItems: List<NotificationModel>) {
        if (notificationItems.isNotEmpty()) {
            emptyStateViewModel.set(null)
            if (!notificationsManager.isNotificationEnabled()) {
                headerViewModel.set(NotificationCenterHeaderViewModel(enableNotification = {
                    enableNotification()
                }))
            }
            addItems(notificationItems)
        } else {
            emptyStateViewModel.set(buildEmptyState())
        }
    }

    private fun addItems(notificationItems: List<NotificationModel>) {
        notificationsModels.clear()
        var addedSwipeIndicatorFlag = false
        notificationsModels.addAll(notificationItems.map { notification ->
            notification.toItemModel(!addedSwipeIndicatorFlag && enableSwipeIndicator).also {
                addedSwipeIndicatorFlag = true
                enableSwipeIndicator = false
            }
        })
    }

    private fun NotificationModel.toItemModel(shouldShowIndicator: Boolean): NotificationItemViewModel {
        return NotificationItemViewModel(resources,
                                         notificationId = notificationId,
                                         title = title,
                                         body = message,
                                         source = imageUrl,
                                         unread = isUnread,
                                         notificationDate = date,
                                         shouldShowIndicator = shouldShowIndicator,
                                         clickAction = {
                                             notificationClickAction(this)
                                         },
                                         deleteAction = { notificationItem ->
                                             notificationRepository.markNotificationAsDeleted(notificationItem.notificationId)
                                             notificationsModels.remove(notificationItem)
                                             if (!hasNotification) {
                                                 headerViewModel.set(null)
                                                 emptyStateViewModel.set(buildEmptyState())
                                             }
                                         },
                                         markAsReadAction = {
                                             markNotificationAsRead(this)
                                         })
    }

    private fun notificationClickAction(notification: NotificationModel) {
        val landingMessage = notification.landingMessage
        if (landingMessage is BatchLandingMessage) {
            landingMessageObservable.onNext(landingMessage)
            return
        }
        notification.deepLink?.let {
            redirectObservable.onNext(Uri.parse(it))
        }
        markNotificationAsRead(notification)
    }

    private fun markNotificationAsRead(notification: NotificationModel) {
        notificationRepository.markNotificationAsRead(notification.notificationId)
        notificationsModels.clear()
        notificationsModels.addAll(notificationRepository.getAvailableNotifications().map { it.toItemModel(false) })
    }

    fun markNotificationAsRead(position: Int) {
        notificationsModels[position].unread = false
        notificationRepository.markNotificationAsRead(notificationsModels[position].notificationId)
    }

    fun markNotificationAsDeleted(position: Int) {
        notificationRepository.markNotificationAsDeleted(notificationsModels[position].notificationId)
        notificationsModels.removeAt(position)
        if (!hasNotification) {
            headerViewModel.set(null)
            emptyStateViewModel.set(buildEmptyState())
        }
    }

    fun markAsAllRead() {
        notificationRepository.markAllNotificationsAsRead()
        notificationsModels.clear()
        notificationsModels.addAll(notificationRepository.getAvailableNotifications().map { it.toItemModel(false) })

    }


    fun onSwipeToRefresh() {
        checkNotifications()
    }


    override fun onCleared() {
        disposable.clear()
        super.onCleared()
    }

    private fun Throwable.toNotificationCenterErrorState(): EmptyStateViewModel {
        return EmptyStateViewModel(titleRes = this.toCommonErrorStringRes(),
                                   actions = listOf(ActionViewModel(R.string.retry, {
                                       checkNotifications()
                                   })))
    }

    private fun buildEmptyState(): EmptyStateViewModel {
        val notificationEnabled = notificationsManager.isNotificationEnabled()
        return EmptyStateViewModel(titleRes = R.string.empty_notification_title,
                                   imageRes = R.drawable.ic_notifications_empty_state,
                                   infoRes = if (notificationEnabled) R.string.empty_notification_msg else R.string.empty_notification_disabled_msg,
                                   actions = if (!notificationEnabled)
                                       listOf(ActionViewModel(R.string.empty_notification_inactive_cta,
                                                              {
                                                                  enableNotification()
                                                              }))
                                   else {
                                       emptyList()
                                   }
        )
    }

    private fun enableNotification() {
        notificationsManager.setNotificationOptin(true)
        if (!notificationsManager.isSystemNotificationEnabled()) {
            showAppNotificationDialogListener.value = true
        } else {
            onUserEnableNotificationListener.value = true
        }
        checkNotifications()
    }

}

class NotificationCenterViewModelFactory(private val notificationRepository: NotificationRepository, val resources: Resources, private val notificationsManager: MobileNotificationsManager) {
    fun supply(): NotificationCenterViewModel {

        return NotificationCenterViewModel(notificationRepository, resources, notificationsManager)
    }
}

