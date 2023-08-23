package com.intermarche.moninter.ui.account.consomieux.bilanconso

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.analytics.SCREEN_REPORTS_DETAILS_ERROR
import com.intermarche.moninter.analytics.SCREEN_REPORTS_DETAILS_PRODUCTS
import com.intermarche.moninter.analytics.SCREEN_REPORTS_DETAILS_PRODUCTS_0
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.bilanconso.BilanConsoReportEntry
import com.intermarche.moninter.domain.bilanconso.ProductsByScoreUseCase
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.account.consomieux.BilanConsoDateSelected
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.toHistoryCellModel
import com.intermarche.moninter.utils.countryLocale
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import java.util.Calendar

class BilanConsoProductByScoreViewModelFactory(
    private val useCase: ProductsByScoreUseCase,
    private val resources: AndroidResources,
    private val userSession: UserSession,
    private val tagContext: TagContext,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return BilanConsoProductByScoreViewModel(
            useCase,
            resources,
            userSession,
            tagContext,
            quantityUpdateUseCase,
        ) as T
    }
}

class BilanConsoProductByScoreViewModel(
    private val useCase: ProductsByScoreUseCase,
    private val resources: AndroidResources,
    private val userSession: UserSession,
    tagContext: TagContext,
    quantityUpdateUseCase: QuantityUpdateUseCase,
) : QuantityUpdateViewModel(quantityUpdateUseCase, tagContext) {

    private val compositeDisposable = CompositeDisposable()

    val listCellProductsByScore = MutableLiveData<List<CellProductModel>?>()
    val loading = MutableLiveData(true)
    val displayHeader = MutableLiveData(!useCase.getWarningMessageDisplayState())
    val trackingScreen: MutableLiveData<String> = MutableLiveData()

    val error = MutableLiveData<Throwable?>()

    fun getProductsByScore(
        scoreLevel: ScoreLevel,
        date: BilanConsoDateSelected,
        reportEntry: BilanConsoReportEntry?,
    ) {
        val listProductsRequest = when (date) {
            BilanConsoDateSelected.CURRENT_MONTH,
            BilanConsoDateSelected.LAST_THREE_MONTHS,
            -> {
                val months = if (date == BilanConsoDateSelected.CURRENT_MONTH) 1 else 3
                useCase.getProductsForScoreByMonths(scoreLevel.key ?: "", months)
            }
            BilanConsoDateSelected.CURRENT_YEAR,
            BilanConsoDateSelected.LAST_YEAR,
            -> {
                var year = Calendar.getInstance().get(Calendar.YEAR)
                if (date == BilanConsoDateSelected.LAST_YEAR) year--
                useCase.getProductsForScoreByYear(scoreLevel.key ?: "", year)
            }
        }

        compositeDisposable += listProductsRequest.doOnSubscribe { loading.value = true }
            .doFinally { loading.value = false }
            .subscribe({ listProducts ->
                listCellProductsByScore.value = listProducts.map { detail ->
                    detail.toHistoryCellModel(
                        findQuantityFromReport(reportEntry, detail.idProduit),
                        countryLocale,
                        resources,
                    )
                }
                val trackingValue = if (listProducts.isEmpty()) {
                    SCREEN_REPORTS_DETAILS_PRODUCTS_0
                } else {
                    SCREEN_REPORTS_DETAILS_PRODUCTS
                }
                trackingScreen.postValue(trackingValue)
            }, {
                listCellProductsByScore.value = null
                error.value = it
                trackingScreen.postValue(SCREEN_REPORTS_DETAILS_ERROR)
            })
    }

    private fun findQuantityFromReport(reportEntry: BilanConsoReportEntry?, ean: String): Int {
        return reportEntry?.products?.firstOrNull {
            it.productId == ean
        }?.quantity ?: 0
    }

    fun isUserSignedIn() = userSession.isSignedIn()

    fun updateExplanationState() {
        useCase.setWarningMessageDisplayState(true)
        displayHeader.value = false
    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }
}
