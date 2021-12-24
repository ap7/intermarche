package com.intermarche.moninter.data.local

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.data.network.IntermarcheOnlinePreferencesTest.MemoryPreferenceStorage
import com.intermarche.moninter.domain.feedback.FeedbackType
import com.intermarche.moninter.domain.gasstation.GasPrice
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.E10
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.E85
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.GAZOLE
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.GPL
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.SP95
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.SP98
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IntermarcheLocalPreferencesTest {

    @Test
    fun should_keep_access_to_one_store_when_granted() {
        // Given
        val preferences = IntermarcheLocalPreferences(MemoryPreferenceStorage())
        val storeId = "myPrivateStore"

        // When
        val hadAccess = preferences.hasAccessToStore(storeId)
        preferences.grantAccessToStore(storeId)
        val hasAccess = preferences.hasAccessToStore(storeId)

        // Then
        assertThat(hadAccess).isFalse()
        assertThat(hasAccess).isTrue()
    }

    @Test
    fun should_remember_if_question_has_been_answered() {
        // Given
        val preferences = IntermarcheLocalPreferences(MemoryPreferenceStorage())

        // When
        val hadAlreadyAnswered = preferences.hasAnsweredBetaQuestion(FeedbackType.ACCOUNT_CREATION)
        preferences.answeredBetaQuestion(FeedbackType.ACCOUNT_CREATION)

        val hasAlreadyAnswered = preferences.hasAnsweredBetaQuestion(FeedbackType.ACCOUNT_CREATION)

        // Then
        assertThat(hadAlreadyAnswered).isFalse()
        assertThat(hasAlreadyAnswered).isTrue()
    }

    @Test
    fun should_get_empty_gas_order_at_first() {
        // Given
        val preferences = IntermarcheLocalPreferences(MemoryPreferenceStorage())

        // When
        val res = preferences.getGasPricesOrder()

        // Then
        assertEquals(emptyList<GasPrice.Type>(), res)
    }

    @Test
    fun should_save_gas_order() {
        // Given
        val order = listOf(GAZOLE, GPL, E10, SP98, SP95, E85)
        val preferences = IntermarcheLocalPreferences(MemoryPreferenceStorage())

        // When
        preferences.setGasPricesOrder(order)
        val res = preferences.getGasPricesOrder()

        // Then
        assertEquals(order, res)
    }

    @Test
    fun should_save_own_bags_choice() {
        // Given
        val preferences = IntermarcheLocalPreferences(MemoryPreferenceStorage())

        // When
        val hasChoice = preferences.isUseOwnBagsChoiceSaved()

        // Then
        assertFalse(hasChoice)

        // When
        preferences.setUseOwnBags(true)

        // Then
        assertTrue(preferences.isUseOwnBagsChoiceSaved())
        assertTrue(preferences.isUseOwnBags())
    }
}
