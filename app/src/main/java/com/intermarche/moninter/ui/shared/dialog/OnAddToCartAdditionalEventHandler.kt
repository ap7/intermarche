package com.intermarche.moninter.ui.shared.dialog

import com.intermarche.moninter.system.event.LiveEvent
import java.util.concurrent.atomic.AtomicBoolean

object OnAddToCartAdditionalEventHandler {
    val firstTimeShowingCompletionPopup = AtomicBoolean(true)
    val addToCartEvents: LiveEvent<ActionOnAddToCart> = LiveEvent()

    sealed class ActionOnAddToCart {
        object PushUserToConnect : ActionOnAddToCart()
        object PushUserToCompleteAccount : ActionOnAddToCart()
    }
}
