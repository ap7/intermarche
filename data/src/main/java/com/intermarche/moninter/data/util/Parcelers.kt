package com.intermarche.moninter.data.util

import android.os.Parcel
import com.intermarche.moninter.utils.toEpochMilli
import kotlinx.android.parcel.Parceler
import org.threeten.bp.Instant
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime

object ZonedDateTimeParceler : Parceler<ZonedDateTime> {

    override fun create(parcel: Parcel): ZonedDateTime {
        val epoch = parcel.readLong()
        val zone = parcel.readString()
        return ZonedDateTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneId.of(zone))
    }

    override fun ZonedDateTime.write(parcel: Parcel, flags: Int) {
        parcel.writeLong(toEpochMilli())
        parcel.writeString(zone.id)
    }
}