package com.intermarche.moninter.utils

fun countNumberOfPages(numberOfObjects: Int, pageMaximumSize: Int): Int {
    return ((numberOfObjects / pageMaximumSize) + (if (numberOfObjects % pageMaximumSize == 0) 0 else 1))
}