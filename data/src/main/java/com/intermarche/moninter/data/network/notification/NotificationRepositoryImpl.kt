package com.intermarche.moninter.data.network.notification

import android.content.Context
import com.batch.android.BatchInboxFetcher
import com.batch.android.BatchInboxNotificationContent
import com.intermarche.moninter.domain.notification.NotificationModel
import com.intermarche.moninter.domain.notification.NotificationRepository
import io.reactivex.Observable
import io.reactivex.subjects.PublishSubject
import java.lang.Exception

class NotificationRepositoryImpl(val fetcher: BatchInboxFetcher, val context: Context) : NotificationRepository {

    private val notificationContent = mutableMapOf<String, BatchInboxNotificationContent>()

    init {
        notificationContent.putAll(fetcher.fetchedNotifications.map { Pair(it.notificationIdentifier, it) })

        fetcher.fetchNewNotifications(object : BatchInboxFetcher.OnNewNotificationsFetchedListener {
            override fun onFetchSuccess(content: MutableList<BatchInboxNotificationContent>, p1: Boolean, p2: Boolean) {
                notificationContent.putAll(content.map { Pair(it.notificationIdentifier, it) })
            }

            override fun onFetchFailure(p0: String) {

            }

        })
    }

    private fun getFetchedNotifications(withContent: List<BatchInboxNotificationContent>? = null): List<NotificationModel> {
        withContent?.let {
            notificationContent.putAll(withContent.map { Pair(it.notificationIdentifier, it) })
        }

        return notificationContent.map { it.toModel() }.sortedByDescending { it.date.time }
    }

    private fun Map.Entry<String, BatchInboxNotificationContent>.toModel(): NotificationModel {
        return NotificationModel(value.isUnread, value.title, value.body, value.pushPayload.getBigPictureURL(context), value.date, value.pushPayload.deeplink, value.notificationIdentifier)
    }

    override fun getAvailableNotifications(): List<NotificationModel> {
        return getFetchedNotifications()
    }

    override fun markNotificationAsRead(notificationModel: NotificationModel) {
        notificationModel.isUnread = false
        notificationContent[notificationModel.notificationId]?.let {
            fetcher.markAsRead(it)
        }
    }

    override fun fetchNotifications(): Observable<List<NotificationModel>> {
        val publisher = PublishSubject.create<List<NotificationModel>>()
        fetcher.fetchNewNotifications(object : BatchInboxFetcher.OnNewNotificationsFetchedListener {
            override fun onFetchSuccess(content: MutableList<BatchInboxNotificationContent>, p1: Boolean, p2: Boolean) {
                val list = getFetchedNotifications(content)
                if (list.isEmpty()) {
                    publisher.onError(Exception("No notification has been loaded"))
                } else {
                    publisher.onNext(getFetchedNotifications())
                }
            }

            override fun onFetchFailure(p0: String) {
                if (notificationContent.isEmpty()) {
                    publisher.onError(Exception("No notification has been loaded"))
                } else {
                    publisher.onNext(getFetchedNotifications())
                }
            }
        })

        return publisher
    }

}
