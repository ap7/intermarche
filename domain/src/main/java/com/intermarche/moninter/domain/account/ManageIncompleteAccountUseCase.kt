package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.utils.runSuspendCatching
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ManageIncompleteAccountUseCase(
    private val onlinePreferences: OnlinePreferences,
    private val userLocalStoreRepository: UserLocalStoreRepository,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {

    suspend fun execute(): Action = withContext(backgroundDispatcher) {
        val userHasLocalStore = runSuspendCatching {
            userLocalStoreRepository.hasLocalStore()
        }.getOrDefault(false)
        val account = runSuspendCatching {
            onlinePreferences.getAccount()
        }.getOrNull()
        if (account?.isAccountIncomplete() == true) {
            if (!userHasLocalStore) {
                Action.ShouldChooseStore
            } else {
                Action.ShouldShowAccountIncompleteForm
            }
        } else {
            Action.Finish
        }
    }

    sealed class Action {
        object ShouldShowAccountIncompleteForm : Action()
        object ShouldChooseStore : Action()
        object Finish : Action()
    }
}
