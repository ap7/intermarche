package com.intermarche.moninter.data.product.endcap

import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.domain.endcap.EndCapRepository
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import io.reactivex.Single

class EndCapRepositoryImpl(
    private val api: EndCapApi,
    private val scoreLevelsRepository: ScoreLevelsRepository,
) : EndCapRepository {
    override fun getEndCapProducts(
        storeId: String,
        familyId: Int,
        eans: List<String>,
    ): Single<List<Product>> {
        return scoreLevelsRepository.getScoreLevels()
            .onErrorReturn { emptyList() }
            .flatMap { listScoreLevel ->
                val requestJson = EndCapRequestJson(familyId, eans)
                api.fetchEndCapProducts(storeId, requestJson).map { endcapResponseList ->
                    endcapResponseList.map { endCapResponse ->
                        val title = endCapResponse.title.orEmpty()
                        endCapResponse.blockProduct.toProduct(
                            scoreLevel = listScoreLevel,
                            endCapTitle = title,
                        )
                    }
                }
            }
    }
}
