package com.intermarche.moninter.ui.checkout.recap

import androidx.lifecycle.ViewModel
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.address.BillingAddress
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.domain.checkout.TotalCommandUseCase
import com.intermarche.moninter.system.event.LiveEvent
import com.intermarche.moninter.ui.checkout.delivery.CheckoutFooterUiState
import io.reactivex.disposables.CompositeDisposable
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

abstract class RecapBaseViewModel(
    protected val totalCommandUseCase: TotalCommandUseCase,
    protected val backgroundDispatcher: CoroutineDispatcher,
) : ViewModel() {
    protected val stateMutable = MutableStateFlow(
        CheckoutFooterUiState(
            actionLabelRes = R.string.common_continue,
            onClick = {
                saveRecap()
                actionNext.pushEvent(Unit)
            },
        ),
    )
    val state: StateFlow<CheckoutFooterUiState> = stateMutable

    val disposable = CompositeDisposable()

    // Actions
    // action next's value: if true : keep current activity alive else finish it.
    var actionNext = LiveEvent<Unit>()
    var actionEditShippingAddress = LiveEvent<UserAddress?>()
    var actionEditBillingAddress = LiveEvent<BillingAddress?>()

    protected fun setValid(isValid: Boolean) {
        stateMutable.update { it.copy(enabled = isValid) }
    }

    protected fun setLoading(isLoading: Boolean) {
        stateMutable.update { it.copy(isLoading = isLoading) }
    }

    suspend fun doOnStart() = withContext(backgroundDispatcher) {
        totalCommandUseCase.totalCommand.collect { totalCommand ->
            stateMutable.update { it.copyTotalCommand(totalCommand) }
        }
    }

    abstract fun saveRecap()

    override fun onCleared() {
        super.onCleared()
        disposable.clear()
    }
}
