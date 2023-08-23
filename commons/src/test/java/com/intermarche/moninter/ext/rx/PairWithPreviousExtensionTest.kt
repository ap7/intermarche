package com.intermarche.moninter.ext.rx

import io.reactivex.schedulers.Schedulers
import io.reactivex.subjects.BehaviorSubject
import org.junit.Before
import org.junit.Test
import org.mockito.MockitoAnnotations

class PairWithPreviousExtensionTest {

    data class TestType(val value: Int)

    private val first = TestType(1)
    private val second = TestType(2)
    private val third = TestType(3)

    private lateinit var testSubject: BehaviorSubject<TestType>

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        testSubject = BehaviorSubject.create()
        ItmSchedulers.init(
            Schedulers.trampoline(),
            Schedulers.trampoline(),
            Schedulers.trampoline(),
            Schedulers.trampoline(),
        )
    }

    @Test
    fun should_observe_through_scan() {
        testSubject
            .pairWithPrevious()
            .test()
            .assertNotComplete()
            .assertNoErrors()
    }

    @Test
    fun should_scan_return_initial_type_as_default_element() {
        // given
        val observer = testSubject
            .pairWithPrevious()
            .test()
        // then
        observer.assertValueCount(1)
            .assertValueAt(0) { it.isInitial }
    }

    @Test
    fun should_scan_return_first_type_for_first_actual_element() {
        // given
        val observer = testSubject
            .pairWithPrevious()
            .test()
        // when
        testSubject.onNext(first)
        // then
        observer.assertValueCount(2)
            .assertValueAt(1) { it.isFirst }
    }

    @Test
    fun should_scan_return_valid_for_second_actual_element() {
        // given
        val observer = testSubject
            .pairWithPrevious()
            .test()
        // when
        testSubject.onNext(first)
        testSubject.onNext(second)
        // then
        observer.assertValueCount(3)
            .assertValueAt(2) { it.isValid }
    }

    @Test
    fun should_scan_return_valid_for_all_elements_subsequent_to_second_element() {
        // given
        val observer = testSubject
            .pairWithPrevious()
            .test()
        // when
        testSubject.onNext(first)
        testSubject.onNext(second)
        testSubject.onNext(third)
        // then
        observer.assertValueCount(4)
            .assertValueAt(3) { it.isValid }
    }

    @Test
    fun should_valid_element_always_contain_two_last_elements_emitted() {
        // given
        val observer = testSubject
            .pairWithPrevious()
            .test()
        // when
        testSubject.onNext(first)
        testSubject.onNext(second)
        testSubject.onNext(third)
        // then
        observer.assertValueAt(3) { it.asValid().old == second && it.asValid().new == third }
    }
}
