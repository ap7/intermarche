package com.intermarche.moninter.data.utils

import com.intermarche.moninter.data.network.product.search.ProductSearchApiTest

fun readStringContentFile(fileName: String) = ProductSearchApiTest::class.java
    .classLoader?.getResource(fileName)?.readText() ?: ""
