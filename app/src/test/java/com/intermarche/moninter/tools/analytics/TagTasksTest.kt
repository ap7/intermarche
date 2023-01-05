package com.intermarche.moninter.tools.analytics

import android.os.Build
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.StoreStatusUnknown
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserShouldChooseBetween
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.account.Data.store
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.twice
import io.reactivex.subjects.BehaviorSubject
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class TagTasksTest {

    @Mock
    private lateinit var userStoresManager: UserStoresManager

    @Mock
    private lateinit var tagManager: TagManager
    lateinit var tagTasks: TagTasks

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        ItmSchedulers.initForTests()
        tagTasks = TagTasks(storesManager = userStoresManager, tagManager = tagManager)
    }

    @Test
    fun should_send_tag_when_store_changed() {
        // Given
        val status = BehaviorSubject.create<StoreStatus>()
        given(userStoresManager.observeStoreStatus()).willReturn(status)
        status.onNext(StorePresent(store))

        // When
        tagTasks.startupWork()

        // Then
        verify(tagManager).sendUserActiveStore()
    }

    @Test
    fun should_send_only_once_when_store_is_same() {
        val status = BehaviorSubject.create<StoreStatus>()
        given(userStoresManager.observeStoreStatus()).willReturn(status)
        status.onNext(StorePresent(store))

        // When
        tagTasks.startupWork()
        status.onNext(StorePresent(store))
        status.onNext(StorePresent(store))

        // Then
        verify(tagManager, once()).sendUserActiveStore()
    }

    @Test
    fun should_ignore_when_store_is_unknown_or_to_be_chosen() {
        val status = BehaviorSubject.create<StoreStatus>()
        given(userStoresManager.observeStoreStatus()).willReturn(status)
        status.onNext(StorePresent(store))

        // When
        tagTasks.startupWork()
        status.onNext(StoreStatusUnknown(RuntimeException("test")))
        status.onNext(StorePresent(store))
        status.onNext(UserShouldChoose)
        status.onNext(UserShouldChooseBetween(listOf(store, store.copy(id = "anotherStore"))))
        status.onNext(StorePresent(store.copy(id = "anotherStore")))

        // Then
        verify(tagManager, twice()).sendUserActiveStore()
    }
}
