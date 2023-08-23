package com.intermarche.moninter.ui.product

import android.content.SharedPreferences
import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.robolectric.annotation.Config
import java.util.Locale

@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class ProductLegalMentionTest {
    private val dispatcher = StandardTestDispatcher()

    @Mock
    private lateinit var androidResources: AndroidResources

    @Mock
    private lateinit var mockPreferences: SharedPreferences

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        FeatureFlippingLocal.init(mockPreferences)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun should_origin_be_upper_case() {
        // GIVEN
        val product = Data().domain.product.copy(productOrigin = "afrique du sud")
        // when
        val cellModel = product.toCellModel(
            item = null,
            resources = androidResources,
            locale = Locale.getDefault(),
        )
        Truth.assertThat(cellModel.productOrigin).isEqualTo("AFRIQUE DU SUD")
    }

    @Test
    fun should_origin_be_empty_when_is_() {
        // GIVEN
        val product = Data().domain.product.copy(productOrigin = "-")
        // when
        val cellModel = product.toCellModel(
            item = null,
            resources = androidResources,
            locale = Locale.getDefault(),
        )
        Truth.assertThat(cellModel.productOrigin.isBlank()).isTrue()
    }
}
