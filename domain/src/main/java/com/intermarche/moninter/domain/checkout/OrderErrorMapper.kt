package com.intermarche.moninter.domain.checkout

interface ErrorMapper {

    fun getErrorFromException(throwable: Throwable) : Throwable
}