package com.intermarche.moninter.ui.account.management.discount

import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class AccountDiscountsViewModelTest {

    @Mock
    private lateinit var coupons: AccountCouponsViewModel

    @Mock
    private lateinit var codes: AccountDiscountCodesViewModel

    private val viewModel by lazy {
        AccountDiscountsViewModel(coupons, codes)
    }

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
    }

    @Test
    fun should_init_sub_viewModels_when_loadData() {
        // Given

        // When
        viewModel.loadData()

        // Then
        verify(coupons).loadData()
        verify(codes).loadData()
    }

    @Test
    fun should_tearDown_sub_viewModels_when_tearDown() {
        // Given

        // When
        viewModel.tearDown()

        // Then
        verify(coupons).tearDown()
        verify(codes).tearDown()
    }
}
