package com.intermarche.moninter.utils

import io.reactivex.observers.TestObserver

/**
 * Extension on testObservers.
 * Instead of checking a long predicate, with [TestObserver.assertValueAt], proceed to JUnit assertions inside the `check` block.
 *
 * Example :
 * ```
 *     test.assertValueAt(0) {
 *         it.size == 1 && it[0].data == "toto" && it[1].data == "tata"
 *     }
 * ```
 * becomes
 * ```
 *     test.check(0) {
 *         assertThat(it).hasSize(1)
 *         assertThat(it[0].data).isEqualTo("toto")
 *         assertThat(it[1].data).isEqualTo("tata")
 *     }
 * ```
 * which has more consistent error reports when an error happens.
 */
inline fun <T> TestObserver<T>.check(
    index: Int,
    crossinline assertions: (T) -> Unit,
): TestObserver<T> = this.assertValueAt(index) {
    assertions(it)
    true
}
