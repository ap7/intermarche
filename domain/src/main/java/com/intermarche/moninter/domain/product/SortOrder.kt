package com.intermarche.moninter.domain.product

enum class SortOrder(val value: Int) {
    DEFAULT(0),
    PRICE_ASC(1),
    PRICE_DESC(2),
    CAP_ASC(3),
    CAP_DESC(4)
}