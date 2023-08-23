package com.intermarche.moninter.featureflipping

import com.intermarche.moninter.iannotation.Feature
import io.reactivex.Observable

interface FeatureFlippingRepository {

    fun fetchAppFeatures(): Observable<List<Feature>>

    fun getAllFeatures(): List<Feature>
}
