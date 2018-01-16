package com.intermarche.moninter.ui.account.loyalty

import android.content.Context
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.ui.account.loyalty.LoyaltyViewModel.LoyaltyInfoModel
import com.intermarche.moninter.ui.account.management.AuthConfig
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.TimeFormatter
import com.intermarche.moninter.utils.getColorCompat
import io.reactivex.Single
import net.openid.appauth.AuthorizationService
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime
import java.util.Locale
import javax.inject.Inject

class LoyaltyViewModel @Inject constructor(private val loyaltyRepository: LoyaltyRepository,
                                           private val userProfile: UserProfile,
                                           private val authStateManager: AuthStateManager) {

    fun observeLoyaltyInfos(context: Context,
                            locale: Locale = Locale.getDefault(),
                            now: ZonedDateTime = ZonedDateTime.now(),
                            targetZoneId: ZoneId = ZoneId.systemDefault()): Single<LoyaltyInfoModel> {
//        return loyaltyRepository.getLoyaltyInfos(userProfile.getAccount()!!.loyaltyCard!!.cardNumber,
//                                                 userProfile.getAccount()!!.firstName!!,
//                                                 userProfile.getAccount()!!.lastName!!,
//                                                 now).map { it.infos!! }
//                .map { it.toLoyaltyInfoModel(context, locale, targetZoneId) }

        return AuthConfig(authStateManager, AuthorizationService(context)).makeNetworkRequest {
                loyaltyRepository.getLoyaltyInfos(userProfile.getAccount()!!.loyaltyCard!!.cardNumber,
                                                  userProfile.getAccount()!!.firstName!!,
                                                  userProfile.getAccount()!!.lastName!!,
                                                  now)
                        .map { it.infos!! }
                        .map { it.toLoyaltyInfoModel(context, locale, targetZoneId) }
            }
        }

    data class LoyaltyInfoModel(val balance: Balance,
                                val visits: Visits,
                                val bonus: Bonus) {

        data class Balance(val value: CharSequence,
                           val timeStamp: CharSequence,
                           val resetSentence: CharSequence?)

        data class Visits(val visitsTitle: CharSequence,
                          val visitsDescription: CharSequence,
                          val visitsIcon: Int)

        data class Bonus(val bonusTitle: CharSequence,
                         val bonusDescription: CharSequence,
                         val bonusIcon: Int)
    }
}

private fun LoyaltyState.Infos.toLoyaltyInfoModel(context: Context, locale: Locale, targetZoneId: ZoneId): LoyaltyInfoModel {
    val currentMonth = context.resources.getStringArray(R.array.months)[dateTime.monthValue - 1]
    val balanceValue = PriceFormatter.format(locale, currency, balance / 100.0)
    val timeStamp = context.getString(R.string.loyalty_balance_timestamp, DateFormatter.format(dateTime), TimeFormatter.format(dateTime, locale, targetZoneId))
    val balanceReset = balanceReset?.let {
        context.getString(R.string.loyalty_reset_warn_sentence, PriceFormatter.format(locale, currency, it.amount / 100.0), DateFormatter.format(it.endDate), DateFormatter.format(it.lastUpdateDate))
    }
    val balance = LoyaltyInfoModel.Balance(balanceValue, timeStamp, balanceReset)

    val visitsTitle = context.getString(R.string.loyalty_visits_title, currentMonth)
    val visitsDescription = when (visitsInProgress) {
        0 -> context.getString(R.string.loyalty_visits_description_0)
        1 -> context.getString(R.string.loyalty_visits_description_1, currentBonusRate / 100)
        2 -> context.getString(R.string.loyalty_visits_description_2, currentBonusRate / 100)
        3 -> context.getString(R.string.loyalty_visits_description_3, currentBonusRate / 100)
        else -> context.getString(R.string.loyalty_visits_description_4, currentBonusRate / 100)
    }
    val visitsIcon = when (visitsInProgress) {
        0 -> R.drawable.ic_cadis_0
        1 -> R.drawable.ic_cadis_1
        2 -> R.drawable.ic_cadis_2
        3 -> R.drawable.ic_cadis_3
        else -> R.drawable.ic_cadis_4
    }
    val visits = LoyaltyInfoModel.Visits(visitsTitle, visitsDescription, visitsIcon)

    val bonusOk = visitsInProgress > 3
    val bonusDescription = context.getString(R.string.loyalty_bonus_description, currentBonusRate / 100, currentMonth)
    val bonusTitle = if (bonusOk) {
        context.getString(R.string.loyalty_bonus_title_ok, PriceFormatter.format(locale, currency, currentBonus / 100.0)).run {
            SpannableString(this).apply { setSpan(ForegroundColorSpan(context.getColorCompat(R.color.accent)), 0, length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE) }
        }
    } else {
        context.getString(R.string.loyalty_bonus_title_nok, PriceFormatter.format(locale, currency, currentBonus / 100.0))
    }
    val bonusIcon = if (bonusOk) R.drawable.ic_bonus_check else R.drawable.ic_loyalty_bonus_gift
    val bonus = LoyaltyInfoModel.Bonus(bonusTitle, bonusDescription, bonusIcon)
    return LoyaltyInfoModel(balance, visits, bonus)
}



