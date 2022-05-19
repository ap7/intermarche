package com.intermarche.moninter.domain.bilanconso

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.remoteconfig.RemotePilotPdvRepo
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Single
import java.util.Calendar
import org.threeten.bp.Month

class SavingsUseCase(
    val repository: BilanConsoSavingsRepository,
    val userProfile: UserProfile,
    val pdvsPilot: RemotePilotPdvRepo,
    val onlinePreferences: OnlinePreferences,
    val now: Now
) {

    fun getAccountId() = userProfile.getAuthProfile()?.accountId ?: ""

    fun canRequestYearSavings(): Boolean {
        val currentMonth = now.localDate().month
        return !(
            !FeatureFlippingConfig.isConsomieuxPeriodeEnabled() ||
                currentMonth == Month.JANUARY ||
                currentMonth == Month.FEBRUARY ||
                currentMonth == Month.MARCH
            )
    }

    fun getSavingsForCurrentTime(): Single<BilanConsoSavings> {
        return if (canRequestYearSavings()) getSavingsForYear() else getSavingsForTrimester()
    }

    fun getSavingsForMonth(): Single<BilanConsoSavings> {
        return repository.getSavingsByMonths(getAccountId(), 1).subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
    }

    fun getSavingsForTrimester(): Single<BilanConsoSavings> {
        return repository.getSavingsByMonths(getAccountId(), 3).subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
    }

    fun getSavingsForYear(): Single<BilanConsoSavings> {
        return repository.getSavingsByYears(
            getAccountId(),
            Calendar.getInstance().get(Calendar.YEAR)
        ).subscribeOn(ItmSchedulers.io()).observeOn(ItmSchedulers.mainThread())
    }

    fun getSavingsForLastYear(): Single<BilanConsoSavings> {
        return repository.getSavingsByYears(
            getAccountId(),
            Calendar.getInstance().get(Calendar.YEAR) - 1
        ).subscribeOn(ItmSchedulers.io()).observeOn(ItmSchedulers.mainThread())
    }

    fun isUserInPdvWithoutUpdatedSavings(): Single<Boolean> {
        return pdvsPilot.getPilotPdvList(RemotePilotPdvRepo.PilotPdvListType.PILOT_BILAN_CONSO.key)
            .map {
                onlinePreferences.getAccount()?.storeId in it
            }
    }
}
