package com.intermarche.moninter.ui.shared.views.product

import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.utils.mock
import junit.framework.TestCase
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class ProductListAdapterTest : TestCase() {

    lateinit var productListAdapter: ProductListAdapter

    @Before
    fun setup() {
        productListAdapter =
            ProductListAdapter(mock(), mock(), false, false, mock(), mock(), false, mock())
    }

    @Test
    fun testGetLuckyCartPositions() {
        val moduleSize = 200
        val positions = productListAdapter.getLuckyCartPositions(moduleSize, 5, 30)
        assertEquals(listOf(5, 35, 65, 95, 125, 155, 185), positions)
    }

    @Test
    fun testNoLuckyCart() {
        val moduleSize = 5
        val positions = productListAdapter.getLuckyCartPositions(moduleSize, 5, 30)
        // empty
        assertEquals(positions, listOf<Int>())
    }

    @Test
    fun testLuckyCartInputInList() {

        val bannerStartPosition = 2
        val bannerRepeatCycle = 10

        val modelList =
            arrayListOf("P", "P", "P", "P", "P", "P", "P", "P", "P", "P", "P", "P", "P", "P", "P")
        val expectedListWithBanner = listOf(
            "P",
            "P",
            "B",
            "P",
            "P",
            "P",
            "P",
            "P",
            "P",
            "P",
            "P",
            "P",
            "P",
            "B",
            "P",
            "P",
            "P"
        )

        val insertPositions = productListAdapter.getLuckyCartPositions(
            modelList.size,
            bannerStartPosition,
            bannerRepeatCycle
        )
        assertEquals(
            expectedListWithBanner,
            productListAdapter.addBannersToModules(insertPositions, modelList) { "B" }
        )
    }

    @Test
    fun testAlcoholBannerPositionMoreThanSix() {
        val modelsSize = 10
        val expectedList = 6

        assertEquals(expectedList, productListAdapter.getAlcoholBannerPositions(modelsSize))
    }

    @Test
    fun testAlcoholBannerPositionLessThanSix() {
        val modelsSize = 3
        val expectedList = 3

        assertEquals(expectedList, productListAdapter.getAlcoholBannerPositions(modelsSize))
    }

    @Test
    fun should_get_only_one_error() {
        productListAdapter.setError(error = "test", mock())
        productListAdapter.setError(error = "test2", mock())
        Truth.assertThat(productListAdapter.getItems()).isEqualTo(
            listOf(
                ErrorListItem("test2")
            )
        )
    }

    @Test
    fun sould_get_no_error() {
        productListAdapter.setError(error = "test", mock())
        productListAdapter.setError(error = null, mock())
        Truth.assertThat(productListAdapter.getItems()).isEmpty()
    }

    @Test
    fun should_get_only_one_Loader() {
        productListAdapter.setLoader(loading = true, mock())
        productListAdapter.setLoader(loading = true, mock())
        productListAdapter.setLoader(loading = true, mock())
        Truth.assertThat(productListAdapter.getItems()).isEqualTo(
            listOf(
                LoaderListItem
            )
        )
    }

    @Test
    fun sould_get_no_Loader() {
        productListAdapter.setLoader(loading = true, mock())
        productListAdapter.setLoader(loading = false, mock())
        Truth.assertThat(productListAdapter.getItems()).isEmpty()
    }
}
