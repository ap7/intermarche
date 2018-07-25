package com.intermarche.moninter.data.local.feedback

import com.intermarche.moninter.domain.feedback.FeedbackType

val FeedbackType.urlSuffix
    get() = when (this) {
        FeedbackType.IN_APP_GENERIC -> "7GRBWB9"
        FeedbackType.BETA_TESTERS_CONTACT_US -> "GLS762F"
        FeedbackType.ACCOUNT_CREATION -> "CDDBZDH"
        FeedbackType.PDV_CHOICE -> "2ZDQ7WP"
        FeedbackType.FID_ASSOC -> "C7MNQY2"
        FeedbackType.ACCOUNT_UPDATE -> "CVGNJJ3"
        FeedbackType.NAVIGATE_UNIVERSES -> "C977DQQ"
        FeedbackType.SEARCH -> "C9XLS6D"
        FeedbackType.ADD_TO_CART -> "2HVK3T5"
        FeedbackType.NO_ADD_TO_CART -> "CDBZN2R"
        FeedbackType.FILTERS -> "2BW5CGM"
        FeedbackType.APP_LAUNCH -> "CYC58GW"
        FeedbackType.ORDER -> "2GSRLRK"
    }
