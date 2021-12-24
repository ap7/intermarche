package com.intermarche.moninter.data.local.feedback

import com.intermarche.moninter.domain.feedback.FeedbackType
import org.junit.Assert.assertEquals
import org.junit.Test

class MappingTest {

    @Test
    fun test_feedback_mapping() {
        assertEquals(FeedbackType.IN_APP_GENERIC.urlSuffix, "7GRBWB9")
        assertEquals(FeedbackType.BETA_TESTERS_CONTACT_US.urlSuffix, "GLS762F")
        assertEquals(FeedbackType.ACCOUNT_CREATION.urlSuffix, "CDDBZDH")
        assertEquals(FeedbackType.PDV_CHOICE.urlSuffix, "2ZDQ7WP")
        assertEquals(FeedbackType.FID_ASSOC.urlSuffix, "C7MNQY2")
        assertEquals(FeedbackType.ACCOUNT_UPDATE.urlSuffix, "CVGNJJ3")
        assertEquals(FeedbackType.NAVIGATE_UNIVERSES.urlSuffix, "C977DQQ")
        assertEquals(FeedbackType.SEARCH.urlSuffix, "C9XLS6D")
        assertEquals(FeedbackType.ADD_TO_CART.urlSuffix, "2HVK3T5")
        assertEquals(FeedbackType.NO_ADD_TO_CART.urlSuffix, "CDBZN2R")
        assertEquals(FeedbackType.FILTERS.urlSuffix, "2BW5CGM")
        assertEquals(FeedbackType.APP_LAUNCH.urlSuffix, "CYC58GW")
        assertEquals(FeedbackType.ORDER.urlSuffix, "2GSRLRK")
    }
}
