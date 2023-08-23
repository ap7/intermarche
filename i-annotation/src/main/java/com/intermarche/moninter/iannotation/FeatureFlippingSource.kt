package com.intermarche.moninter.iannotation

@Retention(AnnotationRetention.SOURCE)
@Target(AnnotationTarget.CLASS)
annotation class FeatureFlippingSource(val source: String = "")
