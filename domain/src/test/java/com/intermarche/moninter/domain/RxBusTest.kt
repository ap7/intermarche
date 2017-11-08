package com.intermarche.moninter.domain

import io.reactivex.observers.TestObserver
import org.junit.Before
import org.junit.Test

class RxBusTest {

    private lateinit var eventBus: RxBus

    @Before
    fun before() {
        eventBus = RxBus()
    }

    @Test
    fun shouldObserveSigninEvent() {
        val observer = TestObserver<SignInEvent>()
        val signInEvent = SignInEvent()
        eventBus.observe<SignInEvent>().subscribe(observer)

        eventBus.publish(signInEvent)

        observer.assertValueCount(1)
        observer.assertValue(signInEvent)
        observer.assertNotComplete()
    }

    @Test
    fun shouldObserveSignoutEvent() {
        val observer = TestObserver<SignOutEvent>()
        val signOutEvent = SignOutEvent()
        eventBus.observe<SignOutEvent>().subscribe(observer)

        eventBus.publish(signOutEvent)

        observer.assertValueCount(1)
        observer.assertValue(signOutEvent)
        observer.assertNotComplete()
    }

}