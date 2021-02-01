package com.intermarche.moninter.domain.utils

import org.mockito.ArgumentCaptor

// https://github.com/android/architecture-components-samples/blob/master/BasicRxJavaSampleKotlin/app/src/test/java/com/example/android/observability/MockitoKotlinHelpers.kt
fun <T> capture(argumentCaptor: ArgumentCaptor<T>): T = argumentCaptor.capture()
