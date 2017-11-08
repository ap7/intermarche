package com.intermarche.moninter.domain

import com.intermarche.moninter.domain.BusEvent.SigninEvent
import com.intermarche.moninter.domain.BusEvent.SignoutEvent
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
        val observer = TestObserver<SigninEvent>()
        val signinEvent = SigninEvent()
        eventBus.observe(SigninEvent::class.java).subscribe(observer)

        eventBus.publish(signinEvent)

        observer.assertValueCount(1)
        observer.assertValue(signinEvent)
        observer.assertNotComplete()
    }

    @Test
    fun shouldObserveSignoutEvent() {
        val observer = TestObserver<SignoutEvent>()
        val signoutEvent = SignoutEvent()
        eventBus.observe(SignoutEvent::class.java).subscribe(observer)

        eventBus.publish(signoutEvent)

        observer.assertValueCount(1)
        observer.assertValue(signoutEvent)
        observer.assertNotComplete()
    }

}