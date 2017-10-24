package com.intermarche.moninter.ui.cart

import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner


@RunWith(MockitoJUnitRunner::class)
class ShoppingCartViewTest {

    @Mock
    private lateinit var filledView: FilledCartView
    @Mock
    private lateinit var emptyView: EmptyCartView

    private lateinit var cartView: ShoppingCartView

    @Before
    fun before() {
        cartView = ShoppingCartView(filledView, emptyView, {})
    }

    @Test
    fun should_display_empty_view() {
        // When
        cartView.setData(listOf())

        // Then
        then(emptyView).should(once()).show()
        then(emptyView).should(never()).hide()
        then(filledView).should(never()).show()
        then(filledView).should(once()).hide()
    }

    @Test
    fun should_display_filled_view() {
        // When
        cartView.setData(listOf(mock()))

        // Then
        then(filledView).should(once()).show()
        then(filledView).should(never()).hide()
        then(emptyView).should(never()).show()
        then(emptyView).should(once()).hide()
    }
}