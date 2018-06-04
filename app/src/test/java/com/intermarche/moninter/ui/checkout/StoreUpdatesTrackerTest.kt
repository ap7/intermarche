package com.intermarche.moninter.ui.checkout

import com.intermarche.moninter.core.StoreUpdatesTracker
import com.intermarche.moninter.data.local.IntermarcheLocalPreferences
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.TagReference.CURRENT_ACTIVE_STORE
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.some
import io.reactivex.Observable
import io.reactivex.schedulers.Schedulers
import io.reactivex.subjects.BehaviorSubject
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyZeroInteractions
import org.mockito.MockitoAnnotations

class StoreUpdatesTrackerTest {

    @Mock private lateinit var localPreferences: IntermarcheLocalPreferences
    @Mock private lateinit var initialStore: Store
    @Mock private lateinit var tagManager: TagManager
    private lateinit var storeUpdatesTracker: StoreUpdatesTracker
    private lateinit var storeSubject: BehaviorSubject<Optional<Store>>

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        ItmSchedulers.init(Schedulers.trampoline(), Schedulers.trampoline(), Schedulers.trampoline(), Schedulers.trampoline())

        storeSubject = BehaviorSubject.createDefault<Optional<Store>>(some(initialStore))
        given(localPreferences.observeStore()).willReturn(storeSubject)
        storeUpdatesTracker = StoreUpdatesTracker(localPreferences, tagManager)
    }

    @Test
    fun should_observe_store_updates() {
        //when
        storeUpdatesTracker.observeUpdatesSubject()
                .test()
                //then
                .assertNotComplete()
    }

    @Test
    fun should_updated_store_be_initialized_to_false() {
        //given
        given(localPreferences.observeStore()).willAnswer {
            Observable.create<Store> { emitter ->
                emitter.onComplete()
            }
        }
        val storeUpdatesTracker = StoreUpdatesTracker(localPreferences, tagManager)
        //when
        storeUpdatesTracker.observeUpdatesSubject().test()
                //then
                .assertValueCount(1)
                .assertValueAt(0) { storeHasBeenUpdated -> !storeHasBeenUpdated }
                .assertNotComplete()
        verifyZeroInteractions(tagManager)
    }

    @Test
    fun should_updated_store_be_true() {
        //given
        val differentStore = mock<Store>()
        val observer = storeUpdatesTracker.observeUpdatesSubject()
                .test()
        //when
        storeSubject.onNext(some(differentStore))

        //then
        observer.assertValueCount(2) //Initial + onNext values
                .assertValueAt(0) { storeHasBeenUpdated -> !storeHasBeenUpdated } //StoreUpdated on initial value = false
                .assertValueAt(1) { storeHasBeenUpdated -> storeHasBeenUpdated } //StoreUpdated onNext value = true
        verify(tagManager).send(argThat { it == CURRENT_ACTIVE_STORE }, any())
    }

    @Test
    fun should_updated_store_be_false() {
        //given
        val sameStore = initialStore
        val observer = storeUpdatesTracker.observeUpdatesSubject()
                .test()
        //when
        storeSubject.onNext(some(sameStore))

        //then
        observer.assertValueCount(2) //Initial + onNext values
                .assertValueAt(0) { storeHasBeenUpdated -> !storeHasBeenUpdated } //StoreUpdated on initial value = false
                .assertValueAt(1) { storeHasBeenUpdated -> !storeHasBeenUpdated } //StoreUpdated onNext value = false (same store)
        verifyZeroInteractions(tagManager)
    }
}