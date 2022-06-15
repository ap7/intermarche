package com.intermarche.moninter.ui.checkout.shipping

import android.view.View
import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.bagmanagement.OwnBagsChoiceUseCase
import com.intermarche.moninter.system.event.EmptyLiveEvent
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsMainViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class OwnBagsDialogViewModel(
    private val parentViewModel: DeliveryMethodsMainViewModel,
    private val bagUserChoiceUseCase: OwnBagsChoiceUseCase,
    private val tagManager: TagManager,
    private val viewModelScope: CoroutineScope,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    val actionDismiss = EmptyLiveEvent()
    val rememberChoice = MutableLiveData<Boolean>(false)

    fun onClickPositive(view: View?) {
        setOwnBags(true)
    }
    fun onClickNegative(view: View?) {
        setOwnBags(false)
    }

    private fun setOwnBags(userOwnBags: Boolean) = viewModelScope.launch {
        withContext(backgroundDispatcher) {
            tagManager.tagUseOwnBags(userOwnBags)
            bagUserChoiceUseCase.setUseOwnBags(userOwnBags, rememberChoice.value ?: false)
        }
        parentViewModel.goToNextScreen()
        actionDismiss.pushEvent()
    }
}
