package com.intermarche.moninter.utils

import android.text.TextUtils
import org.parceler.ParcelConverter

class CharSequenceParcelConverter : ParcelConverter<CharSequence> {
    override fun fromParcel(parcel: android.os.Parcel): CharSequence? {
        return TextUtils.CHAR_SEQUENCE_CREATOR.createFromParcel(parcel)
    }

    override fun toParcel(input: CharSequence?, parcel: android.os.Parcel) {
        TextUtils.writeToParcel(input, parcel, 0)
    }

}

