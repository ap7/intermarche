package com.intermarche.moninter.domain.store.prospectus

import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.utils.runSuspendCatching
import io.reactivex.Single

class ProspectusProviderUseCase(
    private val prospectusRepository: ProspectusRepository,
    private val userLocalStoreRepository: UserLocalStoreRepository,
) {

    suspend fun getProspectusSummaryList(
        forceLoad: Boolean = false,
        isIpaperEnabled: Boolean = false,
    ): Result<List<ProspectusSummary>> {
        return if (isIpaperEnabled) {
            prospectusRepository.getProspectusIpaperSummaryList(forceLoad)
        } else {
            runSuspendCatching {
                val storeId =
                    userLocalStoreRepository.getLocalStore()?.id ?: throw StoreStatusException(
                        UserShouldChoose,
                    )

                prospectusRepository.getProspectusSummaryListByStore(storeId, forceLoad).getOrThrow()
            }
        }
    }

    fun getProspectusProductsAndFilters(
        storeId: String,
        prospectusId: Long,
        forceLoad: Boolean = false,
        query: String? = null,
        universes: List<Int> = emptyList(),
        brands: List<String> = emptyList(),
    ): Single<ProspectusProducts> {
        return prospectusRepository.getProspectusProductsAndFilters(
            prospectusId,
            forceLoad,
            query,
            universes,
            brands,
            storeId = storeId,
        )
    }
}
