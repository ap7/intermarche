package com.intermarche.moninter.domain.onboarding

import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.utils.runSuspendCatching
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class IsFreshVisitorUseCase(
    private val userSession: UserSession,
    private val userLocalStoreRepository: UserLocalStoreRepository,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {

    suspend fun execute(): Boolean {
        return withContext(backgroundDispatcher) {
            runSuspendCatching {
                !userSession.isSignedIn() && !userLocalStoreRepository.hasLocalStore()
            }.getOrDefault(true)
        }
    }
}
