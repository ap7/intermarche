package com.intermarche.moninter.ui.shared.viewmodel

import com.intermarche.moninter.app.TestApplication
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.product.Product.Collector
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class CollectorViewModelTest {

    private val collector: Collector = Collector("joker", "http://testJoker", 10)
    private lateinit var viewModel: CollectorViewModel

    @Before
    fun before() {
        viewModel = CollectorViewModel(collector = collector)
    }


    @Test
    fun should_show_collector_when_has_collector() {
        //Given
        val label = "joker"
        val url = "http://test.com/Joker.jng"
        val point = 10
        val collector: Collector = Collector(label, url, point)

        //When
        viewModel = CollectorViewModel(collector = collector)

        //Then
        assertThat(viewModel.isCollector).isTrue()
        assertThat(viewModel.imageUrl).isEqualTo(url)
        assertThat(viewModel.label).isEqualTo(label)
        assertThat(viewModel.pointNumber[0]).isEqualTo(point)

    }

    @Test
    fun should_show_no_collector_when_has_no_collector() {
        //Given


        //When
        viewModel = CollectorViewModel(collector = null)

        //Then
        assertThat(viewModel.isCollector).isFalse()
        assertThat(viewModel.imageUrl).isEqualTo(null)
        assertThat(viewModel.label).isEqualTo(null)
        assertThat(viewModel.pointNumber[0]).isEqualTo(0)

    }
}