package com.intermarche.moninter.data.analytics.trackers

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.contentsquare.android.ContentSquare
import io.reactivex.subjects.BehaviorSubject
import kotlin.properties.Delegates
import kotlin.reflect.KProperty

object DidomiFeatureFlipping {
    var googleAnalyticsEnabled by Delegates.observable<Boolean>(false, { _, oldValue, newValue ->
        if (oldValue != newValue) googleAnalyticsEnableListener?.invoke(newValue)
    })
    var contentSquareEnabled by Delegates.observable<Boolean>(false, { _, oldValue, newValue ->
        if (oldValue != newValue) contentSquareEnableListener?.invoke(newValue)
    })
    var adjustEnabled by Delegates.observable<Boolean>(false, { _, oldValue, newValue ->
        if (oldValue != newValue) adjustEnabledListener?.invoke(newValue)
    })

    var contentSquareEnableListener: ((Boolean) -> Unit)? = null
    var googleAnalyticsEnableListener: ((Boolean) -> Unit)? = null
    var adjustEnabledListener: ((Boolean) -> Unit)? = null

}