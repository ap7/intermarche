package com.intermarche.moninter.ui.utils

import androidx.databinding.ObservableList.OnListChangedCallback
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.inOrder
import com.intermarche.moninter.utils.same
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class ObservableTransactionalListTest {

    @Mock
    private lateinit var callback: OnListChangedCallback<ObservableTransactionalList<Int>>

    private val list by lazy {
        ObservableTransactionalList<Int>()
    }

    @Test
    fun should_add_an_item_then_notify_when_add() {
        // Given
        list.addOnListChangedCallback(callback)

        // When
        list.add(1)

        // Then
        assertThat(list).hasSize(1)
        assertThat(list).containsExactly(1)
        verify(callback).onItemRangeInserted(same(list), eq(0), eq(1))
    }

    @Test
    fun should_replace_all_items_then_notify_once_when_replace() {
        // Given
        list.addAll(listOf(1, 2, 3, 4, 5))
        list.addOnListChangedCallback(callback)

        // When
        list.replaceAll(listOf(6, 7, 8, 9, 0))

        // Then
        assertThat(list).hasSize(5)
        assertThat(list).containsExactly(6, 7, 8, 9, 0)
        verify(callback).onItemRangeChanged(same(list), eq(0), eq(5))
        verifyNoMoreInteractions(callback)
    }

    @Test
    fun should_replace_all_items_then_notify_once_when_replace_greater_list() {
        // Given
        list.addAll(listOf(1, 2, 3, 4, 5))
        list.addOnListChangedCallback(callback)

        // When
        list.replaceAll(listOf(6, 7, 8, 9, 0, 1))

        // Then
        assertThat(list).hasSize(6)
        assertThat(list).containsExactly(6, 7, 8, 9, 0, 1)
        inOrder(callback) {
            verify(callback).onItemRangeChanged(same(list), eq(0), eq(5))
            verify(callback).onItemRangeInserted(same(list), eq(5), eq(1))
            verifyNoMoreInteractions()
        }
    }

    @Test
    fun should_notify_only_once_when_operations_done_in_transaction() {
        // Given
        list.addAll(listOf(0, 1, 2, 3, 4))
        list.addOnListChangedCallback(callback)

        // When
        list.doInTransaction {
            add(5)
            removeAt(3)
            removeAt(2)
            removeAt(1)
            addAll(listOf(6, 7))
        }

        // Then
        assertThat(list).hasSize(5)
        assertThat(list).containsExactly(0, 4, 5, 6, 7)
        inOrder(callback) {
            verify(callback).onItemRangeChanged(same(list), eq(0), eq(5))
            verifyNoMoreInteractions()
        }
    }
}
