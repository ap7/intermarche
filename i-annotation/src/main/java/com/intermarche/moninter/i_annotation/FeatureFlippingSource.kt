package com.intermarche.moninter.i_annotation

@Retention(AnnotationRetention.SOURCE)
@Target(AnnotationTarget.CLASS)
annotation class FeatureFlippingSource(val source: String = "")
