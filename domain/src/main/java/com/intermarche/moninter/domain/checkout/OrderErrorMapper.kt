package com.intermarche.moninter.domain.checkout

interface OrderErrorMapper {

    fun getErrorFromException(throwable: Throwable) : Throwable
}