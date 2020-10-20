package com.intermarche.moninter.feature_flipping

import com.intermarche.moninter.i_annotation.Feature
import io.reactivex.Observable

interface FeatureFlippingRepository {

    fun fetchAppFeatures(): Observable<List<Feature>>

    fun getAllFeatures(): List<Feature>
}