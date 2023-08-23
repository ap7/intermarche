package com.intermarche.moninter.data.network.home

import com.google.common.truth.Truth
import com.google.gson.Gson
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.remoteconfig.HomeRemoteRowModel
import com.intermarche.moninter.domain.remoteconfig.Position
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.remoteconfig.RemoteHomeRowRepo
import com.intermarche.moninter.domain.remoteconfig.resolveHomeRemoteCondition
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.now
import io.reactivex.Observable
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.format.DateTimeFormatter

@RunWith(MockitoJUnitRunner::class)
class RemoteHomeRowRepoImplTest {
    val homeRow = HomeRemoteRowModel(
        id = 1,
        textColor = "1FFFF",
        alignText = true,
        backgroundColor = null,
        backgroundImage = null,
        buttonColor = null,
        buttonPosition = "end",
        buttonTextColor = null,
        conditionToShow = "user_ses_optin",
        cta = "test",
        eventName = "event_name",
        image = "image",
        isEnabled = true,
        link = "link",
        message = "message",
        position = Position("top", 1),
        removeOnClick = true,
        strokeColor = "1DEDF",
        template = "",
        textAlignment = null,
        title = "Test",
        startDate = null,
        endDate = null,
    )

    @Mock
    lateinit var onlinePreferences: OnlinePreferences

    @Mock
    lateinit var remoteConfigContract: RemoteConfigContract
    lateinit var repo: RemoteHomeRowRepo

    @Before
    fun setup() {
        repo = RemoteHomeRowRepoImpl(remoteConfigContract, onlinePreferences)
    }

    @Test
    fun should_filter_home_row() {
        given(onlinePreferences.isHomeRemoteRowHide(1)).willAnswer { false }
        val homeRowEnabled =
            homeRow.copy(isEnabled = true, conditionToShow = "!user_ses_optin", id = 1)
        val homeRowNotEnabled =
            homeRow.copy(isEnabled = false, conditionToShow = "!user_ses_optin", id = 2)
        val homeRowEnabledConditionKo =
            homeRow.copy(isEnabled = false, conditionToShow = "user_ses_optin", id = 3)
        given(remoteConfigContract.getRemoteConfigString("edito")).willAnswer {
            Observable.just(
                Gson().toJson(
                    EditoResponse(
                        listOf(
                            homeRowEnabled,
                            homeRowEnabledConditionKo,
                            homeRowNotEnabled,
                        ),
                    ),
                ),
            )
        }
        val userProperties: MutableMap<String, Any?> = mutableMapOf()
        userProperties.put("user_ses_optin", 0)
        val observer = repo.fetchRemoteHomeRowModel(userProperties).test()
        observer.assertValueCount(1)
            .assertValueAt(0) {
                assert(it.size == 1)
                assert(it.first().id == 1)
                true
            }
    }

    @Test
    fun should_filter_home_row_all() {
        given(onlinePreferences.isHomeRemoteRowHide(1)).willAnswer { true }
        val homeRowEnabled =
            homeRow.copy(isEnabled = true, conditionToShow = "!user_ses_optin", id = 1)
        val homeRowNotEnabled =
            homeRow.copy(isEnabled = false, conditionToShow = "!user_ses_optin", id = 2)
        val homeRowEnabledConditionKo =
            homeRow.copy(isEnabled = false, conditionToShow = "user_ses_optin", id = 3)
        given(remoteConfigContract.getRemoteConfigString("edito")).willAnswer {
            Observable.just(
                Gson().toJson(
                    EditoResponse(
                        listOf(
                            homeRowEnabled,
                            homeRowEnabledConditionKo,
                            homeRowNotEnabled,
                        ),
                    ),
                ),
            )
        }
        val userProperties: MutableMap<String, Any?> = mutableMapOf()
        userProperties.put("user_ses_optin", 0)
        val observer = repo.fetchRemoteHomeRowModel(userProperties).test()
        observer.assertValueCount(1)
            .assertValueAt(0) {
                assert(it.isEmpty())
                true
            }
    }

    @Test
    fun should_home_row_be_conditioned() {
        val userProperties: MutableMap<String, Any?> = mutableMapOf()
        userProperties.put("user_ses_optin", 0)
        assert(!homeRow.resolveHomeRemoteCondition(userProperties))
        val homeCleanDate = homeRow.copy(
            startDate = now().plusDays(-2).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
            endDate = now().plusDays(2).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
        )
        userProperties.put("user_ses_optin", 1)
        assert(homeCleanDate.resolveHomeRemoteCondition(userProperties))
        userProperties.remove("user_ses_optin")
        assert(!homeRow.resolveHomeRemoteCondition(userProperties))
        userProperties.put("user_ses_optin", 0)
        assert(
            homeRow.copy(conditionToShow = "!user_ses_optin")
                .resolveHomeRemoteCondition(userProperties),
        )
        userProperties.remove("user_ses_optin")
        assert(
            homeRow.copy(conditionToShow = "!user_ses_optin")
                .resolveHomeRemoteCondition(userProperties),
        )
        userProperties.put("user_ses_optin", 1)
        assert(
            !homeRow.copy(conditionToShow = "!user_ses_optin")
                .resolveHomeRemoteCondition(userProperties),
        )
    }

    @Test
    fun should_home_row_be_conditioned_date() {
        val homeCleanDate = homeRow.copy(
            conditionToShow = null,
            startDate = now().plusDays(-2).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
            endDate = now().plusDays(2).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
        )
        Truth.assertThat(homeCleanDate.resolveHomeRemoteCondition()).isTrue()
        val userProperties: MutableMap<String, Any?> = mutableMapOf()

        val homeDateStartAfterNow = homeRow.copy(
            startDate = now().plusDays(2).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
            endDate = now().plusDays(21).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
        )
        userProperties.put("user_ses_optin", 1)

        Truth.assertThat(homeDateStartAfterNow.resolveHomeRemoteCondition(userProperties)).isFalse()

        val homeDateEndBeforeNow = homeRow.copy(
            conditionToShow = null,
            startDate = now().plusDays(-3).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
            endDate = now().plusDays(-2).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
        )
        Truth.assertThat(homeDateEndBeforeNow.resolveHomeRemoteCondition()).isFalse()
    }
}
