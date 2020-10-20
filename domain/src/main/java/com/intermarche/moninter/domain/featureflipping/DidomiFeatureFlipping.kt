package com.intermarche.moninter.tools.featureflipping

import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import kotlin.properties.Delegates

object DidomiFeatureFlipping {
    var googleAnalyticsEnabled by Delegates.observable<Boolean>(!(LocalFeatureFlipping.isDidomiEnabled()), { _, oldValue, newValue ->
        if (oldValue != newValue) googleAnalyticsEnableListener?.invoke(newValue)
    })
    var contentSquareEnabled by Delegates.observable<Boolean>(!(LocalFeatureFlipping.isDidomiEnabled()), { _, oldValue, newValue ->
        if (oldValue != newValue) contentSquareEnableListener?.invoke(newValue)
    })
    var adjustEnabled by Delegates.observable<Boolean>(!(LocalFeatureFlipping.isDidomiEnabled()), { _, oldValue, newValue ->
        if (oldValue != newValue) adjustEnabledListener?.invoke(newValue)
    })

    var contentSquareEnableListener: ((Boolean) -> Unit)? = null
    var googleAnalyticsEnableListener: ((Boolean) -> Unit)? = null
    var adjustEnabledListener: ((Boolean) -> Unit)? = null

}