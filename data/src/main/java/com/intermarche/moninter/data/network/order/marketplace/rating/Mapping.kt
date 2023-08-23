package com.intermarche.moninter.data.network.order.marketplace.rating

import com.intermarche.moninter.data.network.order.marketplace.rating.entity.RatingSubjectsResponseJson.RatingSubjectJson
import com.intermarche.moninter.domain.order.marketplace.rating.RatingSubject

fun RatingSubjectJson.toDomain() = RatingSubject(
    code = code,
    label = label,
    type = type.toDomain(),
)

fun RatingSubjectJson.RatingSubjectTypeJson.toDomain() = when (this) {
    RatingSubjectJson.RatingSubjectTypeJson.BOOLEAN -> RatingSubject.UiType.RADIO_BUTTON
    RatingSubjectJson.RatingSubjectTypeJson.GRADE -> RatingSubject.UiType.RATING
}
