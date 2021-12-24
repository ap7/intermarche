package com.intermarche.moninter.utils

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CollectionExtensionsKtTest {

    @Test
    fun should_not_remove_items_when_do_not_match_predicate() {
        // Given
        val list = mutableListOf("a", "b", "c")

        // When
        list.deleteIf { it == "d" }

        // Then
        assertThat(list).isEqualTo(listOf("a", "b", "c"))
    }

    @Test
    fun should_remove_when_predicate_matches() {
        // Given
        val list = mutableListOf("a", "b", "c")

        // When
        list.deleteIf { it == "b" }

        // Then
        assertThat(list).isEqualTo(listOf("a", "c"))
    }

    @Test
    fun should_remove_mutliple_items_when_multiple_match() {
        // Given
        val set = mutableSetOf("aa", "ba", "ca", "de", "fa")

        // When
        set.deleteIf { it.endsWith("a") }

        // Then
        assertThat(set).isEqualTo(setOf("de"))
    }
}
