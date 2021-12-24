package com.intermarche.moninter.ui.shared.viewmodel

import android.os.Build
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.product.Product.Collector
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class CollectorViewModelTest {

    private val collector: Collector = Collector("joker", "http://testJoker", 10)
    private lateinit var viewModel: CollectorViewModel

    @Before
    fun before() {
        viewModel = CollectorViewModel(collector = collector)
    }

    @Test
    fun should_show_collector_when_has_collector() {
        // Given
        val label = "joker"
        val url = "http://test.com/Joker.jng"
        val point = 10
        val collector = Collector(label, url, point)

        // When
        viewModel = CollectorViewModel(collector = collector)

        // Then
        assertThat(viewModel.imageUrl).isEqualTo(url)
        assertThat(viewModel.label).isEqualTo(label)
        assertThat(viewModel.points).isEqualTo("+$point")
    }
}
