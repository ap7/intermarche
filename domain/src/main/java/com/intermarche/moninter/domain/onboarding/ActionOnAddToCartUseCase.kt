package com.intermarche.moninter.domain.onboarding

import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.UserShoppingCartRepository
import com.intermarche.moninter.domain.remoteParams.RemoteParamsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapNotNull

class ActionOnAddToCartUseCase(
    private val shoppingCartRepository: UserShoppingCartRepository,
    private val onboardingRepository: OnboardingRepository,
    private val userSession: UserSession,
    private val remoteParamsRepository: RemoteParamsRepository,
) {

    val displayAction: Flow<ActionOnAddToCart> =
        shoppingCartRepository.addToCartEvent.mapNotNull { (_, quantity) ->
            when {
                showCompleteAccount() -> ActionOnAddToCart.PushUserToCompleteAccount
                showConnect(quantity) -> ActionOnAddToCart.PushUserToConnect
                else -> null
            }
        }

    private fun showCompleteAccount(): Boolean {
        return if (!onboardingRepository.isAccountCompletionShown.get() &&
            userSession.isSignedIn() &&
            userSession.isAccountMinimal()
        ) {
            onboardingRepository.isAccountCompletionShown.set(true)
            true
        } else {
            false
        }
    }

    private suspend fun showConnect(quantity: Int): Boolean = quantity > 0 &&
        !userSession.isSignedIn() &&
        shoppingCartRepository.getTotalItems() >= remoteParamsRepository.getAddToCartCountToAlert()
}

sealed class ActionOnAddToCart {
    object PushUserToConnect : ActionOnAddToCart()
    object PushUserToCompleteAccount : ActionOnAddToCart()
}
