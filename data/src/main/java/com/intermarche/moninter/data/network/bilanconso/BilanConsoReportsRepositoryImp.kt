package com.intermarche.moninter.data.network.bilanconso

import com.intermarche.moninter.data.local.bilanconso.ProductsByScoreDao
import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.domain.bilanconso.BilanConsoReports
import com.intermarche.moninter.domain.bilanconso.BilanConsoReportsRepository
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ScoreLevel
import io.reactivex.Single

class BilanConsoReportsRepositoryImp(
    private val bilanConsoApi: BilanConsoApi,
    private val dao: ProductsByScoreDao,
) : BilanConsoReportsRepository {

    override fun getReportsByMonths(
        accountId: String,
        previousMonths: Int,
    ): Single<BilanConsoReports> {
        return bilanConsoApi.getReports(accountId, previousMonths, null)
            .map { reportJson ->
                reportJson.toDomain()
            }
    }

    override fun getReportsByYear(accountId: String, year: Int): Single<BilanConsoReports> {
        return bilanConsoApi.getReports(accountId, null, year)
            .map { reportJson ->
                reportJson.toDomain()
            }
    }

    override fun getProductsByScoreAndMonths(
        accountId: String,
        pdvId: String,
        scoreLevels: List<ScoreLevel>,
        scoreKey: String,
        previousMonths: Int,
    ): Single<List<Product>> {
        return bilanConsoApi.getProductsByScore(
            accountId = accountId,
            pdvId = pdvId,
            scoreKey = scoreKey,
            previousMonths = previousMonths,
            year = null,
        )
            .flatMap { products ->
                Single.just(
                    products.map {
                        it.toProduct(scoreLevels)
                    },
                )
            }
    }

    override fun getProductsByScoreAndYear(
        accountId: String,
        pdvId: String,
        scoreLevels: List<ScoreLevel>,
        scoreKey: String,
        year: Int,
    ): Single<List<Product>> {
        return bilanConsoApi.getProductsByScore(
            accountId = accountId,
            pdvId = pdvId,
            scoreKey = scoreKey,
            previousMonths = null,
            year = year,
        )
            .flatMap { products ->
                Single.just(
                    products.map {
                        it.toProduct(scoreLevels)
                    },
                )
            }
    }

    override fun getWarningMessageDisplayState(): Boolean {
        return dao.getExplanationState()
    }

    override fun setWarningMessageDisplayState(seen: Boolean) {
        dao.saveExplanationState(seen)
    }
}
