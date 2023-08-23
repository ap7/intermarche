package com.intermarche.moninter.data.util

import android.app.Application
import android.os.Build
import android.os.Parcel
import android.os.Parcelable
import com.google.common.truth.Truth.assertThat
import kotlinx.parcelize.Parcelize
import kotlinx.parcelize.WriteWith
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.threeten.bp.ZonedDateTime

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [Build.VERSION_CODES.P])
class ZonedDateTimeParcelerTest {

    @Parcelize
    private data class MyWrapper(
        val date: @WriteWith<ZonedDateTimeParceler> ZonedDateTime,
    ) : Parcelable

    @Test
    fun should_get_zonedDateTime_when_parcelized_with_parceler() {
        // Given
        val date = ZonedDateTime.now()
        val myWrapper = MyWrapper(date)

        val parcel = Parcel.obtain()

        // When
        parcel.writeParcelable(myWrapper, myWrapper.describeContents())
        parcel.setDataPosition(0)

        val fromParcel = parcel.readParcelable<MyWrapper>(MyWrapper::class.java.classLoader)

        // Then
        assertThat(fromParcel).isEqualTo(myWrapper)
        assertThat(fromParcel).isNotSameAs(myWrapper)
    }
}
