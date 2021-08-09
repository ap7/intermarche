package com.intermarche.moninter.ui.checkout.shipping

import android.view.View
import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.domain.bagmanagement.OwnBagsChoiceUseCase
import com.intermarche.moninter.system.event.EmptyLiveEvent
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsMainViewModel

class OwnBagsDialogViewModel(
    private val parentViewModel: DeliveryMethodsMainViewModel,
    private val bagUserChoiceUseCase: OwnBagsChoiceUseCase
) {
    val actionDismiss = EmptyLiveEvent()
    val rememberChoice = MutableLiveData<Boolean>(false)

    fun onClickPositive(view: View?) = setOwnBags(true)
    fun onClickNegative(view: View?) = setOwnBags(false)

    private fun setOwnBags(userOwnBags: Boolean) {
        bagUserChoiceUseCase.setUseOwnBags(userOwnBags, rememberChoice.value ?: false)
        parentViewModel.goToNextScreen()
        actionDismiss.pushEvent()
    }
}
