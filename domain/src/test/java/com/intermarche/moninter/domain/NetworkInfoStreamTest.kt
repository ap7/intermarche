package com.intermarche.moninter.domain

import io.reactivex.observers.TestObserver
import org.junit.Test

class NetworkInfoStreamTest {

    class NetworkStream {
        var listener: (NetworkInfo) -> Unit = {}
        fun add(element: NetworkInfo) = listener(element)
    }

    @Test
    fun should_emit_network_state_properly() {
        val stream = NetworkStream()
        val networkInfoService = NetworkInfoStream { emitter -> stream.listener = emitter::onNext }

        val observer = TestObserver<NetworkInfo>()
        networkInfoService.observeNetworkInfo().subscribe(observer)

        stream.add(NetworkInfo(true))
        stream.add(NetworkInfo(false))

        observer.assertValueCount(2)
        observer.assertValueAt(0) { it.isConnected }
        observer.assertValueAt(1) { !it.isConnected }
    }

    @Test
    fun should_not_complete() {
        val stream = NetworkStream()
        val networkInfoService = NetworkInfoStream { emitter -> stream.listener = emitter::onNext }

        val observer = TestObserver<NetworkInfo>()
        networkInfoService.observeNetworkInfo().subscribe(observer)

        stream.add(NetworkInfo(false))
        observer.assertNotComplete()
    }

    @Test
    fun should_retain_last_emitted_element() {
        val stream = NetworkStream()
        val networkInfoService = NetworkInfoStream { emitter -> stream.listener = emitter::onNext }

        val observer1 = TestObserver<NetworkInfo>()
        networkInfoService.observeNetworkInfo().subscribe(observer1)

        stream.add(NetworkInfo(false))

        val observer2 = TestObserver<NetworkInfo>()
        networkInfoService.observeNetworkInfo().subscribe(observer2)

        observer1.assertValueCount(1)
        observer2.assertValueCount(1)
    }

    @Test
    fun should_not_emit_twice_the_same_value() {
        val stream = NetworkStream()
        val networkInfoService = NetworkInfoStream { emitter -> stream.listener = emitter::onNext }

        val observer = TestObserver<NetworkInfo>()
        networkInfoService.observeNetworkInfo().subscribe(observer)

        stream.add(NetworkInfo(false))
        stream.add(NetworkInfo(true))
        stream.add(NetworkInfo(true))
        observer.assertValueCount(2)
    }

}