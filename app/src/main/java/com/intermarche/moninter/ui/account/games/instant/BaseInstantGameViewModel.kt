package com.intermarche.moninter.ui.account.games.instant

import android.graphics.Color.parseColor
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.games.GamesUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

open class BaseInstantGameViewModel(
    val useCase: GamesUseCase,
    @BackgroundDispatcher
    protected val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _instantGameCampaign = MutableStateFlow(InstantGameThemeUiState())
    val instantGameCampaign: StateFlow<InstantGameThemeUiState> = _instantGameCampaign

    protected val singleMsgEvent = MutableSharedFlow<Int>()
    val msgEvent: SharedFlow<Int> = singleMsgEvent

    fun getCampaignTheme() {
        viewModelScope.launch(backgroundDispatcher) {
            val campaign = useCase.getCampaign()
            if (campaign.isSuccess) {
                campaign.getOrNull()?.let { gameCampaign ->
                    _instantGameCampaign.update {
                        InstantGameThemeUiState(
                            backgroundUrl = gameCampaign.backgroundImage,
                            logoUrl = gameCampaign.logo,
                            colorCode = Color(parseColor(gameCampaign.colorCodeHex)),
                            prefix = gameCampaign.prefix,
                            description = gameCampaign.description,
                            suffix = gameCampaign.suffix,
                            dateFormatted = gameCampaign.offerValidityDates
                        )
                    }
                }
            } else {
                singleMsgEvent.emit(R.string.error_operation_failed)
            }
        }
    }
}

data class InstantGameThemeUiState(
    val backgroundUrl: String? = null,
    val logoUrl: String? = null,
    val colorCode: Color = Color.Transparent,
    val prefix: String? = null,
    val description: String? = null,
    val suffix: String? = null,
    val dateFormatted: String = "",
)
