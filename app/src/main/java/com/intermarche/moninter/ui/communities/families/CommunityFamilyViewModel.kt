package com.intermarche.moninter.ui.communities.families

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.utils.DateFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import org.threeten.bp.LocalDate

class CommunityFamilyViewModelFactory(
    private val now: Now
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CommunityFamilyViewModel(now) as T
    }
}

class CommunityFamilyViewModel(private val now: Now) : ViewModel() {

    val maxDatePicker: LocalDate = now.localDate().minusDays(1)

    private val _communityFamily = MutableStateFlow(
        CommunityFamilyUIState(
            arrayListOf(
                CommunityFamilyChildren.UnknownChildrenUiState(getOrdinalNameID(0)),
                CommunityFamilyChildren.UnknownChildrenUiState(getOrdinalNameID(1)),
                CommunityFamilyChildren.UnknownChildrenUiState(getOrdinalNameID(2))
            )
        )
    )
    val communityFamily: StateFlow<CommunityFamilyUIState> = _communityFamily

    private val _editingChild = MutableStateFlow<CommunityChildUiState?>(null)
    val editingChild: StateFlow<CommunityChildUiState?> = _editingChild

    private var currentPos = -1
    private var birthDate: LocalDate? = null

    fun editChild(position: Int) {
        _communityFamily.value.children[position].let { child ->
            currentPos = position
            val ordinalName = getOrdinalNameID(position)
            val data = when (child) {
                is CommunityFamilyChildren.CommunityFamilyChildrenUIState -> {
                    birthDate = child.birthdate
                    CommunityChildUiState(
                        ordinalName,
                        firstName = child.firstName,
                        name = child.lastName,
                        birthDate = child.readableBirthdate
                    )
                }
                is CommunityFamilyChildren.UnknownChildrenUiState -> {
                    CommunityChildUiState(ordinalName)
                }
            }
            _editingChild.value = data
        }
    }

    private fun getOrdinalNameID(position: Int): Int {
        return when (position) {
            1 -> R.string.community_family_child_second
            2 -> R.string.community_family_child_third
            else -> R.string.community_family_child_first
        }
    }

    fun resetEditing() {
        _editingChild.value = null
    }

    fun isEditingChild() = _editingChild.value != null

    fun updateFirstName(value: String) {
        _editingChild.update {
            it?.copy(
                firstName = value,
                firstNameError = value.isBlank()
            )
        }
    }

    fun updateName(value: String) {
        _editingChild.update {
            it?.copy(
                name = value,
                nameError = value.isBlank()
            )
        }
    }

    fun updateBirthDate(year: Int, monthOfYear: Int, dayOfMonth: Int) {
        val newDate = LocalDate.of(year, monthOfYear + 1, dayOfMonth)
        val birthDateReadable = DateFormatter.format(newDate)
        birthDate = newDate
        _editingChild.update {
            it?.copy(
                birthDate = birthDateReadable,
                birthDateError = false
            )
        }
    }

    fun validChildEdit() {
        _editingChild.value?.let {
            if (it.name.isNotBlank() && it.firstName.isNotBlank() && it.birthDate.isNotBlank()) {
                val mutableChildren = _communityFamily.value.children.toMutableList()
                mutableChildren[currentPos] =
                    CommunityFamilyChildren.CommunityFamilyChildrenUIState(
                        it.firstName, it.name, birthDate, it.birthDate
                    )
                _communityFamily.update { uiState ->
                    uiState.copy(children = mutableChildren)
                }
                resetEditing()
            } else {
                _editingChild.update { state ->
                    state?.copy(
                        nameError = it.name.isBlank(),
                        firstNameError = it.firstName.isBlank(),
                        birthDateError = it.birthDate.isBlank()
                    )
                }
            }
        }
    }
}

data class CommunityFamilyUIState(
    val children: List<CommunityFamilyChildren>
)

sealed class CommunityFamilyChildren {
    data class UnknownChildrenUiState(
        val labelID: Int
    ) : CommunityFamilyChildren()

    data class CommunityFamilyChildrenUIState(
        val firstName: String,
        val lastName: String,
        val birthdate: LocalDate?,
        val readableBirthdate: String,
    ) : CommunityFamilyChildren()
}

data class CommunityChildUiState(
    val readableNameID: Int,
    var name: String = "",
    var nameError: Boolean = false,
    var firstName: String = "",
    var firstNameError: Boolean = false,
    var birthDate: String = "",
    var birthDateError: Boolean = false,
)
