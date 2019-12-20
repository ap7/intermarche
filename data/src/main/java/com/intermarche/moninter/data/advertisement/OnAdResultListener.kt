package com.intermarche.moninter.data.advertisement

interface OnAdResultListener {
    fun onAdReady(banner: Banner)
    fun onError(message: String)
}