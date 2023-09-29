package com.intermarche.moninter.utils

import com.google.gson.internal.ConstructorConstructor
import com.google.gson.reflect.TypeToken
import org.mockito.ArgumentCaptor
import org.mockito.BDDMockito
import org.mockito.InOrder
import org.mockito.Mockito
import org.mockito.invocation.InvocationOnMock
import org.mockito.stubbing.Answer
import java.lang.reflect.Proxy.newProxyInstance

//region Mockito
inline fun <reified T> ArgumentCaptor<T>.doCapture(): T = capture() ?: fakeInstance()

fun <T> given(methodCall: T) = BDDMockito.given(methodCall)
fun inOrder(vararg mocks: Any) = BDDMockito.inOrder(*mocks)
fun inOrder(vararg mocks: Any, closure: InOrder.() -> Unit) =
    BDDMockito.inOrder(*mocks).apply(closure)

fun atLeast(minNumberOfInvocations: Int) = BDDMockito.atLeast(minNumberOfInvocations)
fun ignore() = BDDMockito.atLeast(0)
fun times(wantedNumberOfInvocations: Int) = BDDMockito.times(wantedNumberOfInvocations)
fun once() = BDDMockito.times(1)
fun twice() = BDDMockito.times(2)
fun never() = BDDMockito.never()
fun <T> mock(type: Class<T>) = BDDMockito.mock(type)
inline fun <reified T : Any> mock(crossinline defaultAnswer: (InvocationOnMock) -> Any?) =
    BDDMockito.mock(
        T::class.java,
        Answer {
            defaultAnswer.invoke(it)
        },
    )

inline fun <reified T> argThat(noinline predicate: (T) -> Boolean): T {
    return Mockito.argThat<T> { arg -> predicate(arg) } ?: fakeInstance()
}

inline fun <reified T : Any> mock() = BDDMockito.mock(T::class.java)
inline fun <reified T : Any> fullMock() = BDDMockito.mock(T::class.java, BDDMockito.RETURNS_MOCKS)
inline fun <reified T : Any> deepMock() =
    BDDMockito.mock(T::class.java, BDDMockito.RETURNS_DEEP_STUBS)

fun <T> reset(vararg mock: T) = BDDMockito.reset(*mock)
fun <T> then(mock: T) = BDDMockito.then(mock)
fun thenNoMoreInteractions(vararg mocks: Any) = BDDMockito.verifyNoMoreInteractions(*mocks)
fun willThrow(toBeThrown: Throwable) = BDDMockito.willThrow(toBeThrown)
fun willThrow(toBeThrown: Class<out Throwable>) = BDDMockito.willThrow(toBeThrown)
fun willAnswer(answer: (InvocationOnMock) -> Unit) =
    BDDMockito.willAnswer {
        answer.invoke(it)
        Unit
    }

fun willDoNothing() = BDDMockito.willDoNothing()
fun willReturn(toBeReturned: Any) = BDDMockito.willReturn(toBeReturned)
fun willCallRealMethod() = BDDMockito.willCallRealMethod()

//region Matchers
inline fun <reified T> any(): T = BDDMockito.any() ?: fakeInstance()

inline fun <reified T> ArgumentCaptor<T>.kapture(): T {
    capture()
    return fakeInstance()
}

inline fun <reified T> any(fakeValueBecauseKotlinIsRubbish: T): T =
    BDDMockito.any() ?: fakeValueBecauseKotlinIsRubbish

inline fun <reified T> same(value: T): T = BDDMockito.same(value) ?: value ?: fakeInstance()
inline fun <reified T> eq(value: T): T = BDDMockito.eq(value) ?: value ?: fakeInstance()

//region Utils
val constructorConstructor = ConstructorConstructor(hashMapOf(), true)

inline fun <reified T> fakeInstance(): T {
    val type = ofType<T>()
    return if (type.rawType.isInterface) {
        newProxyInstance(
            type.rawType.classLoader,
            arrayOf(type.rawType),
            { p0, p1, p2 -> throw UnsupportedOperationException() },
        ) as T
    } else if (type.rawType.isArray) {
        java.lang.reflect.Array.newInstance(
            type.rawType.componentType,
            0,
        ) as T
    } else {
        constructorConstructor.get(type).construct()
    }
}

inline fun <reified T> ofType(): TypeToken<T> {
    return object : TypeToken<T>() {}
}
