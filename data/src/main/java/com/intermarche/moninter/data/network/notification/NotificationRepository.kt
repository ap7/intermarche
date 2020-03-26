package com.intermarche.moninter.data.network.notification

import com.batch.android.BatchInboxFetcher
import com.batch.android.BatchInboxNotificationContent
import io.reactivex.Observable
import io.reactivex.subjects.PublishSubject
import java.lang.Exception

class NotificationRepository(val fetcher: BatchInboxFetcher) {

    private val notificationContent = mutableSetOf<BatchInboxNotificationContent>()

    init {
        notificationContent.addAll(fetcher.fetchedNotifications)
        fetcher.fetchNewNotifications(object : BatchInboxFetcher.OnNewNotificationsFetchedListener{
            override fun onFetchSuccess(content: MutableList<BatchInboxNotificationContent>, p1: Boolean, p2: Boolean) {
                notificationContent.addAll(content)
            }

            override fun onFetchFailure(p0: String) {

            }

        })
    }

    private fun getFetchedNotifications(withContent: List<BatchInboxNotificationContent>? = null) : List<BatchInboxNotificationContent>{
        withContent?.let {
            notificationContent.addAll(withContent)
        }

        return notificationContent.sortedByDescending { it.date.time }
    }

    fun getAvailableNotifications() : List<BatchInboxNotificationContent>{
        return getFetchedNotifications()
    }

    fun fetchNotifications() : Observable<List<BatchInboxNotificationContent>>{
        val publisher = PublishSubject.create<List<BatchInboxNotificationContent>>()
        fetcher.fetchNewNotifications(object : BatchInboxFetcher.OnNewNotificationsFetchedListener{
            override fun onFetchSuccess(content: MutableList<BatchInboxNotificationContent>, p1: Boolean, p2: Boolean) {
                val list = getFetchedNotifications(content)
                if (list.isEmpty()){
                    publisher.onError(Exception("No notification has been loaded"))
                } else {
                    publisher.onNext(getFetchedNotifications())
                }
            }

            override fun onFetchFailure(p0: String) {
                if (notificationContent.isEmpty()){
                    publisher.onError(Exception("No notification has been loaded"))
                } else {
                    publisher.onNext(getFetchedNotifications())
                }
            }
        })

        return publisher
    }

    fun markNotificationAsRead(batchInboxNotificationContent: BatchInboxNotificationContent){
        fetcher.markAsRead(batchInboxNotificationContent)
    }

}
