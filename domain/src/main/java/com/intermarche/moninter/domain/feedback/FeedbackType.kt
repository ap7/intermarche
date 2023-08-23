package com.intermarche.moninter.domain.feedback

import androidx.annotation.Keep

@Keep
enum class FeedbackType {
    IN_APP_GENERIC,
    BETA_TESTERS_CONTACT_US,
    ACCOUNT_CREATION,
    PDV_CHOICE,
    FID_ASSOC,
    ACCOUNT_UPDATE,
    NAVIGATE_UNIVERSES,
    SEARCH,
    ADD_TO_CART,
    NO_ADD_TO_CART,
    FILTERS,
    APP_LAUNCH,
    ORDER,
}
