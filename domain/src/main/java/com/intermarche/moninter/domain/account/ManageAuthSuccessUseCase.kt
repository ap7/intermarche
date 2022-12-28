package com.intermarche.moninter.domain.account

import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.utils.runSuspendCatching
import kotlinx.android.parcel.Parcelize
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ManageAuthSuccessUseCase(
    private val userLocalStoreRepository: UserLocalStoreRepository,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    suspend fun execute(account: Account): Action {
        return withContext(backgroundDispatcher) {
            if (account.type == Account.ProfileType.INCOMPLETE) {
                val minimalAccountInfo = MinimalAccountInfo(
                    email = account.email,
                    firstName = account.firstName,
                    lastName = account.lastName
                )
                val userHasLocalPdv = runSuspendCatching {
                    userLocalStoreRepository.hasLocalStore()
                }.getOrDefault(false)
                if (userHasLocalPdv) {
                    Action.ShouldCompleteAccount(minimalAccountInfo)
                } else Action.ShouldChooseStore(minimalAccountInfo)
            } else Action.FinishWithSuccess
        }
    }

    sealed class Action {
        data class ShouldChooseStore(val minimalAccountInfo: MinimalAccountInfo) : Action()
        data class ShouldCompleteAccount(val minimalAccountInfo: MinimalAccountInfo) : Action()
        object FinishWithSuccess : Action()
    }

    @Keep
    @Parcelize
    data class MinimalAccountInfo(
        val email: String?,
        val firstName: String?,
        val lastName: String?
    ) : Parcelable
}
