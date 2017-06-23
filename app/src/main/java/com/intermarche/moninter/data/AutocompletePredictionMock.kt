package com.intermarche.moninter.data

import android.text.style.CharacterStyle
import com.google.android.gms.location.places.AutocompletePrediction

/**
 * Created by hmaklouc on 23/06/2017.
 */
class AutocompletePredictionMock(private val placeId: String, private val fulltext: String) : AutocompletePrediction {


    override fun isDataValid(): Boolean {
        TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }

    override fun getPrimaryText(p0: CharacterStyle?): CharSequence {
        TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }

    override fun getPlaceId(): String? {
        return placeId
    }

    override fun getPlaceTypes(): MutableList<Int> {
        TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }

    override fun getSecondaryText(p0: CharacterStyle?): CharSequence {
        TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }

    override fun getFullText(p0: CharacterStyle?): CharSequence {
        return fulltext //To change body of created functions use File | Settings | File Templates.
    }

    override fun freeze(): AutocompletePrediction {
        TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }
}
