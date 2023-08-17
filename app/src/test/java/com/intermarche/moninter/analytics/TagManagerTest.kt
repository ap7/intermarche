package com.intermarche.moninter.data.analytics

import android.content.SharedPreferences
import android.os.Build
import com.intermarche.moninter.analytics.ADD_TO_CART_FROM
import com.intermarche.moninter.analytics.TagLooper
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.domain.account.Account.OptOuts
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.some
import com.intermarche.moninter.utils.twice
import io.reactivex.Observable
import kotlinx.coroutines.flow.flow
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.threeten.bp.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class TagManagerTest {

    private lateinit var tagManager: TagManager
    private lateinit var tagLooper: TagLooper
    private lateinit var sharedPref: SharedPreferences

    @Before
    fun setUp() {
        tagLooper = mock()
        sharedPref = mock()
        ItmSchedulers.initForTests()
        MockitoAnnotations.openMocks(this)
        FeatureFlippingLocal.init(sharedPref)
        val onlinePreferences = mock<OnlinePreferences>()
        val userProfile = mock<UserProfile>()
        val partAccount = Account(
            isPro = false,
            email = "part@part.fr",
            password = "password",
            gender = Gender(1, "Unknown"),
            address = null,
            birthDate = LocalDate.of(2000, 1, 1),
            cellPhone = null,
            corporation = null,
            firstName = "FirstName",
            lastName = "LastName",
            isLoyaltyPending = false,
            loyaltyCard = null,
            optins = null,
            phone = "0100000000",
            storeId = "StoreId",
            optOuts = OptOuts(),
            nif = null
        )
        given(onlinePreferences.observeAccount()).willReturn(Observable.just(some(partAccount)))
        given(onlinePreferences.observeAccountId()).willAnswer {
            flow<String?> {
                emit("test_account_id")
            }
        }
        tagManager = TagManager(
            tagLooper = tagLooper,
            batchTagManager = mock(),
            dynatraceTagManager = mock(),
            adjustTagManager = mock(),
            isDynatraceEnabled = false,
            fireBaseTagManager = mock(),
            tagContext = mock(),
            contentSquareTagManager = mock(),
            onlinePreferences = onlinePreferences,
            userProfile = userProfile,
            retailMediaUseCase = mock(),
            pixieTagManager = mock(),
            context = mock(),
            winePartnerProvider = mock()
        )
    }

    @Test
    fun shouldSendTwoAdjustEvents() {
        // When
        tagManager.tagAddToCart(
            product = mock(), 7,
            5,
            ADD_TO_CART_FROM.CLASSIC,
            false
        )

        // Then
        Mockito.verify(tagLooper, twice()).sendTag(any())
    }

    @Test
    fun shouldNotSendAdjustEvents() {
        // When
        tagManager.tagAddToCart(
            product = mock(),
            2,
            2,
            ADD_TO_CART_FROM.CLASSIC,
            false
        )

        // Then
        Mockito.verify(tagLooper, never()).sendTag(any())
    }

    @Test
    fun shouldSendOneAdjustEvent() {
        // When
        tagManager.tagAddToCart(
            product = mock(),
            3,
            2,
            ADD_TO_CART_FROM.CLASSIC,
            false
        )

        // Then
        Mockito.verify(tagLooper, once()).sendTag(any())
    }
}
