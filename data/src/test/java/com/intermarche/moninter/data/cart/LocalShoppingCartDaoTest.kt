package com.intermarche.moninter.data.cart

import android.content.SharedPreferences
import android.os.Build
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.data.cart.DaoCartEventType.CLEAR
import com.intermarche.moninter.data.cart.DaoCartEventType.QUANTITY
import com.intermarche.moninter.data.cart.DaoCartEventType.SNAPSHOT
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.now
import com.intermarche.moninter.utils.once
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment.application
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [Build.VERSION_CODES.P])
class LocalShoppingCartDaoTest {

    private val wrappedDao: ShoppingCartItemsDao = mock()

    private val dao: LocalShoppingCartDao by lazy {
        LocalShoppingCartDao(wrappedDao = wrappedDao, context = application)
    }

    @Mock
    private val sharedPreferences = mock<SharedPreferences>()

    @Before
    fun setUp() {
        FeatureFlippingLocal.init(sharedPreferences)
        ItmSchedulers.initForTests()
    }

    @Test
    fun should_replace_snapshots_and_event_and_save_cart_date_and_substitution_when_replace_snapshot() {
        // Given
        val isUserConnected = true
        val validateIds = listOf(1L)
        val newEvents = listOf(
            snapshotEvent(
                "productId",
                "-----private--data",
                "-----------productJSON--------",
                2,
                true,
                12.7,
                1243564L
            )
        )
        val substitutionStatus = false
        val lastSnapShotDate = now()
        val isPresentAlcoholProduct = true

        // When
        dao.replaceSnapshot(
            validatedEventIds = validateIds,
            newEvents = newEvents,
            lastSnapshotDate = lastSnapShotDate,
            substitutionStatus = substitutionStatus,
            snapshotPrice = 27.3,
            detailsPaniers = null,
            isUserConnected = isUserConnected,
            cartId = "CART_ID",
            isPresentAlcoholProduct = isPresentAlcoholProduct
        ).test()

        // Then
        verify(wrappedDao, once()).replaceSnapshot(
            eq(validateIds),
            eq(newEvents),
            eq(isUserConnected)
        )
        assertThat(dao.lastSnapshotDate).isEqualTo(lastSnapShotDate)
        assertThat(dao.substitutable).isFalse()
        assertThat(dao.cartId).isEqualTo("CART_ID")
        assertThat(dao.snapshotPrice).isEqualTo(27.3)
        assertThat(dao.isAlcoholPresentProduct).isTrue()
    }

    @Test
    fun should_getEvents_fetch_SNAPSHOT_first_then_other_events_in_order_when_both_exist_in_DB() {
        // Given
        given(wrappedDao.getAllEvents()).willReturn(
            listOf(
                cartEvent(5L, QUANTITY),
                cartEvent(6L, QUANTITY),
                cartEvent(7L, SNAPSHOT),
                cartEvent(8L, SNAPSHOT),
                cartEvent(9L, SNAPSHOT),
                cartEvent(10L, CLEAR),
                cartEvent(11L, QUANTITY),
                cartEvent(12L, QUANTITY)
            )
        )

        // When
        val allEvents = dao.getAllEvents().test()

        // Then
        val result = allEvents.values()[0]
        assertThat(result.map { it.id }).containsExactly(
            7L, 8L, 9L, // SNAPSHOT
            5L, 6L, 10L, 11L, 12L // Other events in order
        ).inOrder()
    }

    @Test
    fun should_getEvents_fetch_SNAPSHOT_first_then_other_events_in_order_when_both_exist_in_DB_when_MKP_is_ON() {
        // Given
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getMkpV2Id()),
                any()
            )
        ).willReturn(true)
        given(wrappedDao.getAllEventsV2()).willReturn(
            listOf(
                cartEvent(5L, QUANTITY, "1"),
                cartEvent(6L, QUANTITY, "1"),
                cartEvent(7L, SNAPSHOT, "1"),
                cartEvent(8L, SNAPSHOT, "1"),
                cartEvent(9L, SNAPSHOT, "1"),
                cartEvent(10L, CLEAR, "1"),
                cartEvent(11L, QUANTITY, "1"),
                cartEvent(12L, QUANTITY, "1")
            )
        )

        // When
        val allEvents = dao.getAllEvents().test()

        // Then
        val result = allEvents.values()[0]
        assertThat(result.map { it.id }).containsExactly(
            7L, 8L, 9L, // SNAPSHOT
            5L, 6L, 10L, 11L, 12L // Other events in order
        ).inOrder()
    }

    private fun cartEvent(id: Long, type: DaoCartEventType, itemId: String? = null) =
        DaoCartEvent(
            productId = "product$id",
            privateData = "privateData$id",
            productJson = "productJson$id",
            quantityDiff = 1,
            acceptsSubstitution = false,
            type = type,
            date = System.currentTimeMillis(),
            amount = null,
            id = id,
            comment = "",
            itemId = itemId
        )
}
