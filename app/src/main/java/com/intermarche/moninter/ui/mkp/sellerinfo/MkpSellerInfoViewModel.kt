package com.intermarche.moninter.ui.mkp.sellerinfo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.mkpsellerinfo.GetMkpSellerEvaluationsUseCase
import com.intermarche.moninter.domain.mkpsellerinfo.GetMkpSellerInfoUseCase
import com.intermarche.moninter.domain.mkpsellerinfo.MkpSellerEvaluationResult
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.ui.mkp.sellerinfo.MkpSellerInfoItemConst.NUMBER_OF_REVIEW_MAX
import com.intermarche.moninter.ui.mkp.selleroffer.toSellerOfferUiData
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MkpSellerInfoViewModel(
    private val sellerId: String,
    private val getMkpSellerInfoUseCase: GetMkpSellerInfoUseCase,
    private val getMkpSellerEvaluationsUseCase: GetMkpSellerEvaluationsUseCase,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val _state: MutableStateFlow<State<SellerInfoContent>> =
        MutableStateFlow(loading())
    val state: StateFlow<State<SellerInfoContent>> = _state

    init {
        getMkpSellerInfo(sellerId)
    }

    fun refreshScreen() {
        getMkpSellerInfo(sellerId)
    }

    private fun getMkpSellerInfo(sellerId: String) {
        viewModelScope.launch(backgroundDispatcher) {
            _state.value = loading()

            val infoJob = async {
                getMkpSellerInfoUseCase.getMkpSellerInfo(sellerId)
            }
            val evaluationsJob = async {
                getMkpSellerEvaluationsUseCase.getMkpSellerEvaluations(sellerId, 0).recover {
                    MkpSellerEvaluationResult(0, 0, emptyList())
                }
            }

            val infoJobResult = infoJob.await()
            val evaluationResult = evaluationsJob.await()
            if (infoJobResult.isSuccess && evaluationResult.isSuccess) {
                val evaluationList = evaluationResult.getOrThrow().evaluations.take(
                    NUMBER_OF_REVIEW_MAX,
                )
                val mkpSellerInfo = infoJobResult.getOrThrow()
                val tabs = buildTabsList(mkpSellerInfo, evaluationList)
                val header = mkpSellerInfo.toSellerOfferUiData()
                _state.value = State.Success(
                    SellerInfoContent(
                        listOfTabs = tabs,
                        headerUiData = header,
                        evaluationList = evaluationList,
                        mkpSellerInfo = mkpSellerInfo,
                        showFooter = FeatureFlippingConfig.isSellerOfferEnabled(),
                    ),
                )
            } else {
                val error = infoJobResult.exceptionOrNull() ?: evaluationResult.exceptionOrNull()
                _state.value = State.Error(error!!)
            }
        }
    }
}

@Suppress("UNCHECKED_CAST")
class MkpSellerInfoViewModelFactory @AssistedInject constructor(
    @Assisted private val sellerId: String,
    private val getMkpSellerInfoUseCase: GetMkpSellerInfoUseCase,
    private val getMkpSellerEvaluationsUseCase: GetMkpSellerEvaluationsUseCase,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MkpSellerInfoViewModel(
            sellerId = sellerId,
            getMkpSellerInfoUseCase = getMkpSellerInfoUseCase,
            getMkpSellerEvaluationsUseCase = getMkpSellerEvaluationsUseCase,
        ) as T
    }
}

@AssistedFactory
interface MkpSellerInfoViewModelFactoryProvider {
    fun create(sellerId: String): MkpSellerInfoViewModelFactory
}
