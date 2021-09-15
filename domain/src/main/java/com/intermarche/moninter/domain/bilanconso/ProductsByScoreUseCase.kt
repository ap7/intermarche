package com.intermarche.moninter.domain.bilanconso

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Single

class ProductsByScoreUseCase(
        val repository: BilanConsoReportsRepository,
        val userProfile: UserProfile,
        val scoreLevelsRepository: ScoreLevelsRepository,
        val storesManager: UserStoresManager
) {

    private fun getAccountId() = userProfile.getAuthProfile()?.accountId ?: ""

    fun getProductsForScoreByMonths(scoreKey: String, previousMonths: Int): Single<List<Product>> {
        return storesManager.getStoreOrError().flatMap { store ->
            scoreLevelsRepository.getScoreLevels().flatMap { listScore ->
                repository.getProductsByScoreAndMonths(
                        getAccountId(),
                        store.id,
                        listScore,
                        scoreKey,
                        previousMonths)

            }

        }
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
    }

    fun getProductsForScoreByYear(scoreKey: String, year: Int): Single<List<Product>> {
        return storesManager.getStoreOrError().flatMap { store ->
            scoreLevelsRepository.getScoreLevels().flatMap { listScore ->
                repository.getProductsByScoreAndYear(
                        getAccountId(),
                        store.id,
                        listScore,
                        scoreKey,
                        year)
            }

        }
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
    }

    fun getWarningMessageDisplayState(): Boolean {
        return repository.getWarningMessageDisplayState()

    }

    fun setWarningMessageDisplayState(seen: Boolean) {
        repository.setWarningMessageDisplayState(seen)
    }
}
