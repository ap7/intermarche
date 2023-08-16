package com.intermarche.moninter.domain.loyalty

import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.utils.BuildConfig
import io.reactivex.Single
import kotlinx.parcelize.Parcelize

class VerifyLoyaltyCardUseCase(
    private val repository: LoyaltyRepository,
    private val now: Now
) {

    fun execute(loyaltyIdentifiers: LoyaltyIdentifiers): Single<LoyaltyState> {
        return repository.getLoyaltyInfos(
            loyaltyIdentifiers,
            dateTime = now.zonedDateTime(),
            forceLoad = true
        )
    }
}

@Keep
data class LoyaltyException(val type: Type) : Exception() {
    @Keep
    @Parcelize
    enum class Type : Parcelable {
        CARD_RESILATED, BAD_MATCHING, CARD_INVALID, CARD_OUTDATED, UNKNOWN_ERROR,
        LOYALTY_CARD_ALREADY_ASSOCIATED, LOYALTY_CLOSED_STORE, INVALID_CARD_STATUS, BIN_INVALID
    }
}

fun LoyaltyException.shouldRedirectToSav() = if (BuildConfig.FLAVOR == "fr") {
    when (type) {
        LoyaltyException.Type.CARD_RESILATED,
        LoyaltyException.Type.BAD_MATCHING,
        LoyaltyException.Type.CARD_INVALID -> true

        else -> false
    }
} else {
    false
}
