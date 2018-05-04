package com.intermarche.moninter.utils

import com.google.common.truth.Correspondence
import com.google.common.truth.IterableSubject

fun IterableSubject.withPredicates() = this.comparingElementsUsing(PredicateCorrespondence)

object PredicateCorrespondence : Correspondence<Any, ((Any) -> Boolean)>() {
    override fun toString(): String = "Elements that match predicate"

    override fun compare(actual: Any?, expected: ((Any) -> Boolean)?): Boolean {
        return actual?.let { expected!!(it) } ?: false
    }
}
