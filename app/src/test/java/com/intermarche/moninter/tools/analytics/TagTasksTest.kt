package com.intermarche.moninter.tools.analytics

import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.StoreStatusUnknown
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserShouldChooseBetween
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.account.Data.store
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.twice
import io.reactivex.subjects.BehaviorSubject
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class TagTasksTest {

    @Mock private lateinit var userStoresManager: UserStoresManager
    @Mock private lateinit var tagManager: TagManager
    lateinit var tagTasks: TagTasks

    @Before
    fun setUp() {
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
        tagTasks.init()

        // Then
        verify(tagManager).send(eq(TagReference.CURRENT_ACTIVE_STORE), any())
    }

    @Test
    fun should_send_only_once_when_store_is_same() {
        val status = BehaviorSubject.create<StoreStatus>()
        given(userStoresManager.observeStoreStatus()).willReturn(status)
        status.onNext(StorePresent(store))

        // When
        tagTasks.init()
        status.onNext(StorePresent(store))
        status.onNext(StorePresent(store))

        // Then
        verify(tagManager, once()).send(eq(TagReference.CURRENT_ACTIVE_STORE), any())
    }

    @Test
    fun should_ignore_when_store_is_unknown_or_to_be_chosen() {
        val status = BehaviorSubject.create<StoreStatus>()
        given(userStoresManager.observeStoreStatus()).willReturn(status)
        status.onNext(StorePresent(store))

        // When
        tagTasks.init()
        status.onNext(StoreStatusUnknown(RuntimeException("test")))
        status.onNext(StorePresent(store))
        status.onNext(UserShouldChoose)
        status.onNext(UserShouldChooseBetween(listOf(store, store.copy(id = "anotherStore"))))
        status.onNext(StorePresent(store.copy(id = "anotherStore")))

        // Then
        verify(tagManager, twice()).send(eq(TagReference.CURRENT_ACTIVE_STORE), any())
    }

}