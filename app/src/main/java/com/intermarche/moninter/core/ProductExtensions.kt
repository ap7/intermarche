package com.intermarche.moninter.core

import com.intermarche.moninter.domain.product.Product

val Product.measureUnit: String?
    get() = when (type) {
        Product.ProductType.PU -> null
        Product.ProductType.PVI, Product.ProductType.PUP, Product.ProductType.PPV -> "g"
        Product.ProductType.PUV -> "ml"
    }