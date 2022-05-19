package com.intermarche.moninter.ui

import android.content.SharedPreferences
import android.os.Build
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.favourite.FavouriteActivity
import com.intermarche.moninter.ui.galleries.GalleriesActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.eq
import org.mockito.kotlin.verify
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class BottomNavigationTest {
    @Mock
    lateinit var activity: NavigableActivity

    @Mock
    lateinit var mockPref: SharedPreferences

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        FeatureFlippingLocal.init(mockPref)
    }

    @Test
    fun should_be_redirect_to_home_when_click_on_home_tab() {
        NavigableActivity.Type.HOME.actionSelection(activity)
        verify(activity).startActivity(eq(HomeActivity.createIntent(activity)))
    }

    @Test
    fun should_be_redirect_to_galeries_when_click_on_promo_tab() {
        NavigableActivity.Type.PROMO.actionSelection(activity)
        verify(activity).startActivity(eq(GalleriesActivity.createIntent(activity)))
    }

    @Test
    fun should_be_redirect_to_univers_when_click_on_shelves_tab() {
        NavigableActivity.Type.SHELVES.actionSelection(activity)
        verify(activity).startActivity(eq(ProductUniversesActivity.createIntent(activity)))
    }

    @Test
    fun should_be_redirect_to_FavouriteActivity_when_click_on_QUICK_SHOPPING_tab() {
        NavigableActivity.Type.QUICK_SHOPPING.actionSelection(activity)
        verify(activity).startActivity(eq(FavouriteActivity.createIntent(activity)))
    }

    @Test
    fun should_be_redirect_to_AccountActivity_when_click_on_QUICK_SHOPPING_tab() {
        NavigableActivity.Type.ACCOUNT.actionSelection(activity)
        verify(activity).startActivity(eq(AccountActivity.createIntent(activity)))
    }
}
