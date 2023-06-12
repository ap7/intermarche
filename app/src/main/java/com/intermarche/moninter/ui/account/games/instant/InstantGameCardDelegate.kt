package com.intermarche.moninter.ui.account.games.instant

import com.intermarche.moninter.domain.games.GameSession
import com.intermarche.moninter.utils.countryLocale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import org.threeten.bp.LocalDate
import org.threeten.bp.format.DateTimeFormatter

interface InstantGameCardDelegate {

    suspend fun updateSessions(sessions: List<GameSession>)
    suspend fun updateEndDate(endDate: String)
    suspend fun updateStateWithError()
    suspend fun updateStateWithLoading()

    fun getGameCardState(): StateFlow<InstantGameCardState>
}

class InstantGameCardDelegateImpl : InstantGameCardDelegate {

    private val _cardState = MutableStateFlow(InstantGameCardState())

    private val patternGameCampaign =
        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssZZZZZ", countryLocale)

    private val patternGameTicket =
        DateTimeFormatter.ofPattern("dd MMMM", countryLocale)

    override fun getGameCardState(): StateFlow<InstantGameCardState> = _cardState

    @Suppress("MagicNumber")
    override suspend fun updateSessions(sessions: List<GameSession>) {
        sessions.firstOrNull()?.let { session ->
            _cardState.update {
                it.copy(
                    gameSessions = sessions,
                    firstSession = session,
                    secondCardDisplayed = sessions.size >= 2,
                    thirdCardDisplayed = sessions.size >= 3,
                    chancesNumber = session.listChances.size,
                    error = false,
                    loading = false
                )
            }
        } ?: kotlin.run {
            _cardState.update {
                InstantGameCardState()
            }
        }
    }

    override suspend fun updateEndDate(endDate: String) {
        if (endDate.isNotBlank()) {
            val date = LocalDate.parse(endDate, patternGameCampaign)
            val newDate = date.format(patternGameTicket)
            _cardState.update {
                it.copy(dateLimit = newDate)
            }
        }
    }

    override suspend fun updateStateWithError() {
        _cardState.update { it.copy(error = true, loading = false) }
    }

    override suspend fun updateStateWithLoading() {
        _cardState.update { it.copy(loading = true) }
    }
}
