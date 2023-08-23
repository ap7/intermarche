package com.intermarche.moninter.ui.order.mkp.rating

import androidx.annotation.Keep
import com.intermarche.moninter.domain.order.marketplace.rating.RatingSubject

@Keep
data class UiRatingFormState(
    val ratingFormList: List<UiRatingSubject>? = null,
    val globalRating: Int? = null,
    val isLoading: Boolean = false,
    val error: Throwable? = null,
    val isValidationLoading: Boolean = false,
)

@Keep
data class UiRatingSubject(
    val code: String,
    val label: String,
    val type: RatingSubject.UiType,
    val chosenValue: String? = null,
)

@Keep
sealed class SellerRatingFormActions {
    @Keep
    data class GlobalRatingChange(val rating: Float) : SellerRatingFormActions()

    @Keep
    data class FormSubjectValueChange(val uiRatingSubject: UiRatingSubject) :
        SellerRatingFormActions()

    @Keep
    object SendRatings : SellerRatingFormActions()

    @Keep
    object RetryFetchForm : SellerRatingFormActions()
}
