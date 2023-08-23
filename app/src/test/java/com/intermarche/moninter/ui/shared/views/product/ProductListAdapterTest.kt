package com.intermarche.moninter.ui.shared.views.product

import android.app.Activity
import android.os.Build
import android.os.Looper
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.utils.mock
import junit.framework.TestCase
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode

@RunWith(RobolectricTestRunner::class)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class ProductListAdapterTest : TestCase() {

    lateinit var productListAdapter: ProductListAdapter
    private lateinit var activityController: ActivityController<Activity>
    private lateinit var activity: Activity
    private lateinit var recyclerView: RecyclerView

    @Before
    fun setup() {
        productListAdapter =
            ProductListAdapter(mock(), mock(), false, mock(), mock(), false, mock())

        activityController = Robolectric.buildActivity(Activity::class.java)
        activity = activityController.get()
        recyclerView = RecyclerView(activity)
        activity.findViewById<ViewGroup>(android.R.id.content)?.addView(recyclerView)
        activityController.setup()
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
            "P",
        )

        val insertPositions = productListAdapter.getLuckyCartPositions(
            modelList.size,
            bannerStartPosition,
            bannerRepeatCycle,
        )
        assertEquals(
            expectedListWithBanner,
            productListAdapter.addBannersToModules(insertPositions, modelList) { "B" },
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
        productListAdapter.setError(error = "test", recyclerView)
        productListAdapter.setError(error = "test2", recyclerView)
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        Truth.assertThat(productListAdapter.getItems()).isEqualTo(
            listOf(
                ErrorListItem("test2"),
            ),
        )
    }

    @Test
    fun sould_get_no_error() {
        productListAdapter.setError(error = "test", recyclerView)
        productListAdapter.setError(error = null, recyclerView)
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        Truth.assertThat(productListAdapter.getItems()).isEmpty()
    }

    @Test
    fun should_get_only_one_Loader() {
        productListAdapter.setLoader(loading = true, recyclerView)
        productListAdapter.setLoader(loading = true, recyclerView)
        productListAdapter.setLoader(loading = true, recyclerView)
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        Truth.assertThat(productListAdapter.getItems()).isEqualTo(
            listOf(
                LoaderListItem,
            ),
        )
    }

    @Test
    fun sould_get_no_Loader() {
        productListAdapter.setLoader(loading = true, recyclerView)
        productListAdapter.setLoader(loading = false, recyclerView)
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        Truth.assertThat(productListAdapter.getItems()).isEmpty()
    }
}
