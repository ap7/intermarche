package com.intermarche.moninter.domain.advantages

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.UserStoresManager
import kotlinx.coroutines.rx2.await

class CustomOffersUseCase(
    private val repo: AdvantagesRepository,
    private val userProfile: UserProfile,
    private val storesManager: UserStoresManager,
    private val scoreLevelsRepository: ScoreLevelsRepository,
) {

    suspend fun getCustomOffers(
        userId: String,
        cardId: String,
        page: Long = 0,
    ): Result<CustomOfferResponse> {
        return repo.getCustomOffers(userId, cardId, page, false)
    }

    suspend fun getCustomFavOffers(
        userId: String,
        cardId: String,
        page: Long,
    ): Result<CustomOfferResponse> {
        return repo.getCustomOffers(userId, cardId, page, true)
    }

    suspend fun getAccountID(): String? {
        return userProfile.getAuthProfile()?.accountId
    }

    fun hasNavigationOptout(): Boolean {
        return !(userProfile.getAccount()?.optOuts?.communications ?: true)
    }

    suspend fun isOnlineStore(): Boolean = storesManager.getStoreOrError().map {
        it.eCommerceIsAvailable()
    }.onErrorReturnItem(false).await()

    suspend fun getCustomOfferProducts(offerId: String): Result<List<Product>> {
        val data = kotlin.runCatching {
            val scores =
                scoreLevelsRepository.getScoreLevels().onErrorReturnItem(emptyList()).await()
                    ?: emptyList()
            val store = storesManager.getStoreOrError().await()
            scores to store
        }
        return data.fold(onSuccess = {
            repo.getCustomOfferProducts(
                getAccountID() ?: "",
                offerId,
                it.second.id,
                it.first,
            )
        }, onFailure = {
            Result.failure(it)
        })
    }

    suspend fun handleFavoriteOffer(offer: CustomOffer): Result<Unit> {
        return getAccountID()?.let { accountId ->
            if (offer.favorite) {
                repo.unfavOffer(accountId, offer.offerId)
            } else {
                repo.favOffer(accountId, offer)
            }
        } ?: kotlin.run {
            Result.failure(Throwable("No account id found"))
        }
    }
}
