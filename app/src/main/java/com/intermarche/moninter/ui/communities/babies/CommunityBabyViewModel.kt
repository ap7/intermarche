package com.intermarche.moninter.ui.communities.babies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.community.CommunityBaby
import com.intermarche.moninter.domain.community.CommunityFamilyChild
import com.intermarche.moninter.domain.community.CommunityFamilyUseCase
import com.intermarche.moninter.domain.community.CommunityStatusType
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.ui.communities.CommunityBaseViewModel
import com.intermarche.moninter.ui.communities.families.attachment.SubscriptionEvent
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.DateFormatter.communityDateFormatter
import com.intermarche.moninter.utils.toEpochMilli
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.threeten.bp.LocalDate
import timber.log.Timber

class CommunityBabyViewModelFactory(
    private val now: Now,
    private val useCase: CommunityFamilyUseCase,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CommunityBabyViewModel(now, useCase) as T
    }
}

@Suppress("TooManyFunctions")
class CommunityBabyViewModel(
    private val now: Now,
    private val useCase: CommunityFamilyUseCase,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : CommunityBaseViewModel(useCase) {

    companion object {
        const val PREGNANCY_DURATION = 9L
        const val BABY_MIN_AGE_DAYS = 0L
        const val BABY_MAX_AGE_YEARS = 2L
    }

    private val _singleEvent = MutableSharedFlow<SubscriptionEvent>()
    val singleEvent: SharedFlow<SubscriptionEvent> = _singleEvent

    private val maxDateBabyBorn: LocalDate = now.localDate().minusDays(BABY_MIN_AGE_DAYS)
    private val maxDateBabyPregnancy: LocalDate = now.localDate().plusMonths(PREGNANCY_DURATION)

    private val _editingBaby = MutableStateFlow(CommunityBabyDetailsUiState())
    val editingBaby: StateFlow<CommunityBabyDetailsUiState> = _editingBaby

    private var birthDate: LocalDate? = null

    fun updateBabyInfos(baby: CommunityFamilyChild) {
        viewModelScope.launch(backgroundDispatcher) {
            val date = baby.birthDate ?: baby.dueDate
            date?.let {
                birthDate = DateFormatter.parse(date, communityDateFormatter)
                birthDate?.let { localDate ->
                    _editingBaby.update {
                        it.copy(
                            ongoingPregnancy = baby.birthDate == null,
                            babyName = baby.firstName,
                            babyBirthDate = DateFormatter.format(localDate),
                            update = true,
                            allowEdition = baby.birthDate == null,
                        )
                    }
                }
            }
        }
    }

    fun updatePregnancy() {
        _editingBaby.update {
            it.copy(
                ongoingPregnancy = !it.ongoingPregnancy,
                nameError = false,
                dateErrorMessage = birthDateErrorExplanation(!it.ongoingPregnancy),
            )
        }
    }

    fun updateName(value: String) {
        _editingBaby.update {
            it.copy(
                babyName = value,
                nameError = value.isBlank() && !it.ongoingPregnancy,
            )
        }
    }

    fun updateBabyConditionsVisibility() {
        _editingBaby.update { it.copy(conditionsExtended = !it.conditionsExtended) }
    }

    fun updateBirthDate(year: Int, monthOfYear: Int, dayOfMonth: Int) {
        val newDate = LocalDate.of(year, monthOfYear + 1, dayOfMonth)
        val birthDateReadable = DateFormatter.format(newDate)
        birthDate = newDate
        _editingBaby.update {
            it.copy(
                babyBirthDate = birthDateReadable,
                dateErrorMessage = null,
            )
        }
    }

    fun getHintDateForDialog(): LocalDate {
        birthDate?.let {
            return it
        } ?: kotlin.run {
            return if (_editingBaby.value.ongoingPregnancy) {
                maxDateBabyPregnancy
            } else {
                maxDateBabyBorn
            }
        }
    }

    fun getMaxDateAllowed(): Long {
        return if (_editingBaby.value.ongoingPregnancy) {
            maxDateBabyPregnancy.toEpochMilli()
        } else {
            maxDateBabyBorn.toEpochMilli()
        }
    }

    fun getMinDateAllowed(): Long {
        return if (_editingBaby.value.ongoingPregnancy) {
            now.localDate().plusDays(BABY_MIN_AGE_DAYS).toEpochMilli()
        } else {
            now.localDate().minusYears(BABY_MAX_AGE_YEARS).toEpochMilli()
        }
    }

    fun validBaby(type: CommunityStatusType) {
        viewModelScope.launch(backgroundDispatcher) {
            val baby = _editingBaby.value
            val dateFormatted = birthDate?.format(DateFormatter.communityDateFormatter) ?: ""
            val response = useCase.adhereToBaby(
                CommunityBaby(
                    firstName = baby.babyName,
                    dueDate = if (baby.ongoingPregnancy) dateFormatted else "",
                    birthDate = if (!baby.ongoingPregnancy) dateFormatted else "",
                ),
                type,
            )
            _singleEvent.emit(
                if (response.isSuccess) {
                    SubscriptionEvent.SubscriptionSuccess
                } else {
                    SubscriptionEvent.SubscriptionFailure(
                        R.string.community_family_attachment_upload_error_generic,
                    )
                },
            )
            Timber.d(response.toString())
        }
    }

    fun hasErrors(): Boolean {
        val child = _editingBaby.value
        return if (birthDateErrorExplanation(child.ongoingPregnancy) != null ||
            (child.babyName.isBlank() && !child.ongoingPregnancy)
        ) {
            _editingBaby.update {
                it.copy(
                    nameError = it.babyName.isBlank() && !it.ongoingPregnancy,
                    dateErrorMessage = birthDateErrorExplanation(child.ongoingPregnancy),
                )
            }
            true
        } else {
            false
        }
    }

    private fun birthDateErrorExplanation(pregnancy: Boolean): Int? {
        val nowDate = now.localDate()
        var errorId: Int? = null
        birthDate?.let { childBirthDate ->
            errorId = if (pregnancy &&
                (
                    childBirthDate.isBefore(nowDate.plusDays(BABY_MIN_AGE_DAYS)) ||
                        childBirthDate.isAfter(nowDate.plusMonths(PREGNANCY_DURATION))
                    )
            ) {
                R.string.communities_baby_error_pregnancy
            } else if (!pregnancy &&
                (
                    childBirthDate.isAfter(nowDate) ||
                        childBirthDate.isBefore(nowDate.minusYears(BABY_MAX_AGE_YEARS))
                    )
            ) {
                R.string.communities_baby_error_birth
            } else {
                null
            }
        } ?: kotlin.run {
            errorId = R.string.community_baby_error
        }
        return errorId
    }
}

data class CommunityBabyDetailsUiState(
    val ongoingPregnancy: Boolean = false,
    val babyName: String = "",
    val nameError: Boolean = false,
    val babyBirthDate: String = "",
    val dateErrorMessage: Int? = null,
    val update: Boolean = false,
    val conditionsExtended: Boolean = false,
    val allowEdition: Boolean = true,
)
