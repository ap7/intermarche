package com.intermarche.moninter.utils

import kotlin.annotation.AnnotationTarget.ANNOTATION_CLASS
import kotlin.annotation.AnnotationTarget.CLASS
import kotlin.annotation.AnnotationTarget.CONSTRUCTOR
import kotlin.annotation.AnnotationTarget.FUNCTION
import kotlin.annotation.AnnotationTarget.PROPERTY_GETTER
import kotlin.annotation.AnnotationTarget.PROPERTY_SETTER

@RequiresOptIn(
    level = RequiresOptIn.Level.ERROR,
    message = "This is \"internal\" API for Compose. Do not use outside of package",
)
@Retention(AnnotationRetention.BINARY)
@Target(ANNOTATION_CLASS, CLASS, FUNCTION, PROPERTY_GETTER, PROPERTY_SETTER, CONSTRUCTOR)
/**
 * Use in Compose code to protect from being used outSide of the package.
 */
annotation class ComposePackagePrivate
