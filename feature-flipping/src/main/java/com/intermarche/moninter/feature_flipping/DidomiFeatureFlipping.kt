package com.intermarche.moninter.feature_flipping
import kotlin.properties.Delegates

object DidomiFeatureFlipping {
    var googleAnalyticsEnabled by Delegates.observable(!(FeatureFlippingConfig.isDidomiEnabled()), { _, oldValue, newValue ->
        if (oldValue != newValue) googleAnalyticsEnableListener?.invoke(newValue)
    })
    var contentSquareEnabled by Delegates.observable(!(FeatureFlippingConfig.isDidomiEnabled()), { _, oldValue, newValue ->
        if (oldValue != newValue) contentSquareEnableListener?.invoke(newValue)
    })
    var adjustEnabled by Delegates.observable(!(FeatureFlippingConfig.isDidomiEnabled()), { _, oldValue, newValue ->
        if (oldValue != newValue) adjustEnabledListener?.invoke(newValue)
    })

    var contentSquareEnableListener: ((Boolean) -> Unit)? = null
    var googleAnalyticsEnableListener: ((Boolean) -> Unit)? = null
    var adjustEnabledListener: ((Boolean) -> Unit)? = null

}