package com.intermarche.moninter.domain.offers

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.domain.store.user.UserStoresManager
import kotlinx.coroutines.rx2.await
import timber.log.Timber

class CustomOffersUseCase(
    private val repo: CustomOffersRepository,
    private val userProfile: UserProfile,
    private val storesManager: UserStoresManager,
    private val scoreLevelsRepository: ScoreLevelsRepository
) {

    suspend fun getCustomOffers(
        userId: String,
        cardId: String,
        page: Long = 0
    ): Result<CustomOfferResponse> {
        return repo.getCustomOffers(userId, cardId, page, false)
    }

    suspend fun getCustomFavOffers(
        userId: String,
        cardId: String,
        page: Long
    ): Result<CustomOfferResponse> {
        return repo.getCustomOffers(userId, cardId, page, true)
    }

    suspend fun getAccountID(): String? {
        return userProfile.getAuthProfile()?.accountId
    }

    suspend fun isOnlineStore(): Boolean {
        return try {
            storesManager.getStoreOrError().await().eCommerceIsAvailable()
        } catch (exception: StoreStatusException) {
            Timber.e(exception)
            false
        }
    }

    suspend fun getCustomOfferProducts(offerId: String): Result<List<Product>> {
        return try {
            val scores = scoreLevelsRepository.getScoreLevels().await() ?: emptyList()
            repo.getCustomOfferProducts(
                getAccountID() ?: "",
                offerId,
                storesManager.getStoreOrError().await().id,
                scores
            )
        } catch (exception: StoreStatusException) {
            Result.failure(exception)
        }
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
