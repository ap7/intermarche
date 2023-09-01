package com.intermarche.moninter.domain.savings

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.remoteconfig.RemotePilotPdvRepo
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Single
import org.threeten.bp.Month
import java.util.Calendar

class SavingsUseCase(
    val repository: SavingsRepository,
    val userProfile: UserProfile,
    val pdvsPilot: RemotePilotPdvRepo,
    val onlinePreferences: OnlinePreferences,
    val now: Now,
) {

    private fun getAccountId() = userProfile.getAuthProfile()?.accountId ?: ""

    fun canRequestYearSavings(): Boolean {
        val currentMonth = now.localDate().month
        return !(
            currentMonth == Month.JANUARY ||
                currentMonth == Month.FEBRUARY ||
                currentMonth == Month.MARCH
            )
    }

    fun getSavingsForMonth(): Single<LoyaltySavings> {
        return repository.getSavingsByMonths(getAccountId(), 1).subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
    }

    fun getSavingsForTrimester(): Single<LoyaltySavings> {
        return repository.getSavingsByMonths(getAccountId(), 3).subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
    }

    fun getSavingsForYear(): Single<LoyaltySavings> {
        return repository.getSavingsByYears(
            getAccountId(),
            Calendar.getInstance().get(Calendar.YEAR),
        ).subscribeOn(ItmSchedulers.io()).observeOn(ItmSchedulers.mainThread())
    }

    fun getSavingsForLastYear(): Single<LoyaltySavings> {
        return repository.getSavingsByYears(
            getAccountId(),
            Calendar.getInstance().get(Calendar.YEAR) - 1,
        ).subscribeOn(ItmSchedulers.io()).observeOn(ItmSchedulers.mainThread())
    }

    fun isUserInPdvWithoutUpdatedSavings(): Single<Boolean> {
        return pdvsPilot.getPilotPdvList(RemotePilotPdvRepo.PilotPdvListType.PILOT_BILAN_CONSO.key)
            .map {
                onlinePreferences.getAccount()?.storeId in it
            }
    }
}
