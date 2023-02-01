package com.intermarche.moninter.domain.account

import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.utils.runSuspendCatching
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.parcelize.Parcelize

class ManageAuthSuccessUseCase(
    private val userLocalStoreRepository: UserLocalStoreRepository,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    suspend fun execute(account: Account): Action {
        return withContext(backgroundDispatcher) {
            val userHasLocalPdv = runSuspendCatching {
                userLocalStoreRepository.hasLocalStore()
            }.getOrDefault(false)
            val isAccountIncomplete = account.type == Account.ProfileType.INCOMPLETE
            if (isAccountIncomplete) {
                if (userHasLocalPdv) {
                    Action.ShouldCompleteAccount
                } else Action.ShouldChooseStore(isAccountIncomplete = true)
            } else if (!userHasLocalPdv) Action.ShouldChooseStore(isAccountIncomplete = false)
            else Action.FinishWithSuccess
        }
    }

    sealed class Action {
        data class ShouldChooseStore(val isAccountIncomplete: Boolean) : Action()
        object ShouldCompleteAccount : Action()
        object FinishWithSuccess : Action()
    }
}

@Keep
@Parcelize
data class MinimalAccountInfo(
    val email: String?,
    val firstName: String?,
    val lastName: String?
) : Parcelable
