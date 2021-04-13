package com.intermarche.moninter.domain.favourite.memo

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class MemoItem(val timeStamp: Long, val value: String, val done: Boolean, val accountId: String) : Parcelable


