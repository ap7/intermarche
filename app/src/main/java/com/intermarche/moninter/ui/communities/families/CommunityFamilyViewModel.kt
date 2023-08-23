package com.intermarche.moninter.ui.communities.families

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.community.CommunityFamilyChild
import com.intermarche.moninter.domain.community.CommunityFamilyUseCase
import com.intermarche.moninter.domain.community.CommunityStatusType
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.ui.communities.CommunityBaseViewModel
import com.intermarche.moninter.ui.communities.families.CommunityFamilyViewModel.Companion.MIN_CHILDREN_NECESSARY
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.DateFormatter.communityDateFormatter
import com.intermarche.moninter.utils.DateFormatter.format
import com.intermarche.moninter.utils.DateFormatter.parse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import org.threeten.bp.LocalDate
import java.util.ArrayList

class CommunityFamilyViewModelFactory(
    private val now: Now,
    private val useCase: CommunityFamilyUseCase,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CommunityFamilyViewModel(now, useCase) as T
    }
}

@Suppress("TooManyFunctions")
class CommunityFamilyViewModel(
    private val now: Now,
    useCase: CommunityFamilyUseCase,
) : CommunityBaseViewModel(useCase) {

    companion object {
        const val MIN_CHILDREN_NECESSARY = 3
        const val MAX_CHILDREN_ALLOWED = 10
        const val MAX_AGE_ALLOWED = 18L
    }

    val maxDatePicker: LocalDate = now.localDate()

    private val _communityFamily = MutableStateFlow(
        CommunityFamilyUIState(
            arrayListOf<CommunityFamilyChildren>().apply {
                for (i in 0 until MIN_CHILDREN_NECESSARY) {
                    add(
                        CommunityFamilyChildren.UnknownChildrenUiState(
                            ChildrenData.getValueFromIndex(i),
                            ChildrenData.isOptionalChild(i),
                        ),
                    )
                }
            },
        ),
    )
    val communityFamily: StateFlow<CommunityFamilyUIState> = _communityFamily

    private val _editingChild = MutableStateFlow<CommunityChildUiState?>(null)
    val editingChild: StateFlow<CommunityChildUiState?> = _editingChild

    private var currentPos = -1
    private var birthDate: LocalDate? = null

    fun editChild(position: Int) {
        _communityFamily.value.children[position].let { child ->
            if (!child.editable) return
            currentPos = position
            val ordinalName = ChildrenData.getValueFromIndex(position)
            val data = when (child) {
                is CommunityFamilyChildren.CommunityFamilyChildrenUIState -> {
                    birthDate = child.birthdate
                    CommunityChildUiState(
                        ordinalName,
                        ChildrenData.isOptionalChild(position),
                        firstName = child.firstName,
                        name = child.lastName,
                        birthDate = child.readableBirthdate,
                    )
                }
                is CommunityFamilyChildren.UnknownChildrenUiState -> {
                    CommunityChildUiState(ordinalName, ChildrenData.isOptionalChild(position))
                }
            }
            _editingChild.value = data
        }
    }

    fun deleteChild(index: Int) {
        _communityFamily.value.children.toMutableList().apply {
            removeAt(index)
            _communityFamily.update { it.copy(children = this) }
        }
    }

    fun resetEditing() {
        _editingChild.value = null
    }

    fun addChild() {
        if (_communityFamily.value.children.size < MAX_CHILDREN_ALLOWED) {
            _editingChild.value = CommunityChildUiState(R.string.community_family_child_other, true)
            currentPos = -1
        }
    }

    fun setEditModeIfNeeded(type: CommunityStatusType, listChild: ArrayList<CommunityFamilyChild>) {
        if (type != CommunityStatusType.REGISTRATION) {
            val childrenUIState = listChild.mapIndexed { index, communityFamilyChild ->
                val date = parse(communityFamilyChild.birthDate ?: "", communityDateFormatter)
                CommunityFamilyChildren.CommunityFamilyChildrenUIState(
                    communityFamilyChild.firstName,
                    communityFamilyChild.lastName,
                    date,
                    format(date),
                    index >= MIN_CHILDREN_NECESSARY,
                    canEdit = false,
                )
            }
            _communityFamily.update {
                it.copy(
                    children = childrenUIState,
                )
            }
        }
    }

    fun isEditingChild() = _editingChild.value != null

    fun updateFirstName(value: String) {
        _editingChild.update {
            it?.copy(
                firstName = value,
                firstNameError = value.isBlank(),
            )
        }
    }

    fun updateName(value: String) {
        _editingChild.update {
            it?.copy(
                name = value,
                nameError = value.isBlank(),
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
                birthDateError = false,
            )
        }
    }

    fun getHintDateForDialog(): LocalDate {
        val birthDate = if (currentPos > -1) {
            val childEdited = _communityFamily.value.children[currentPos]
            if (childEdited is CommunityFamilyChildren.CommunityFamilyChildrenUIState) {
                childEdited.birthdate
            } else {
                null
            }
        } else {
            null
        }
        return birthDate ?: maxDatePicker
    }

    fun validChildEdit() {
        _editingChild.value?.let {
            if (it.name.isNotBlank() && it.firstName.isNotBlank() && it.birthDate.isNotBlank()) {
                val mutableChildren = _communityFamily.value.children.toMutableList()
                val updatedChildren = CommunityFamilyChildren.CommunityFamilyChildrenUIState(
                    it.firstName,
                    it.name,
                    birthDate,
                    it.birthDate,
                    currentPos == -1 || currentPos >= MIN_CHILDREN_NECESSARY,
                )
                if (currentPos == -1) {
                    mutableChildren.add(updatedChildren)
                } else {
                    mutableChildren[currentPos] = updatedChildren
                }
                _communityFamily.update { uiState ->
                    uiState.copy(
                        children = mutableChildren,
                        errorWording = null,
                    )
                }
                resetEditing()
            } else {
                _editingChild.update { state ->
                    state?.copy(
                        nameError = it.name.isBlank(),
                        firstNameError = it.firstName.isBlank(),
                        birthDateError = it.birthDate.isBlank(),
                    )
                }
            }
        }
    }

    fun hasErrors(): Boolean {
        val hasInvalidChildrenData = if (_communityFamily.value.children
                .filterIsInstance<CommunityFamilyChildren.CommunityFamilyChildrenUIState>()
                .size < MIN_CHILDREN_NECESSARY
        ) {
            _communityFamily.update {
                it.copy(errorWording = R.string.community_family_not_enough_children)
            }
            true
        } else {
            val minorChildren =
                _communityFamily.value.children
                    .filterIsInstance<CommunityFamilyChildren.CommunityFamilyChildrenUIState>()
                    .any {
                        it.birthdate?.plusYears(MAX_AGE_ALLOWED)?.isAfter(now.localDate())
                            ?: false
                    }
            if (!minorChildren) {
                _communityFamily.update {
                    it.copy(errorWording = R.string.community_family_no_minor)
                }
                true
            } else {
                false
            }
        }
        return hasInvalidChildrenData
    }

    fun getDataForAttachment(): List<CommunityFamilyChild> {
        return _communityFamily.value.children
            .filterIsInstance<CommunityFamilyChildren.CommunityFamilyChildrenUIState>()
            .filter { it.canEdit }
            .map {
                CommunityFamilyChild(
                    it.firstName,
                    it.lastName,
                    it.birthdate?.format(communityDateFormatter) ?: "",
                )
            }
    }
}

data class CommunityFamilyUIState(
    val children: List<CommunityFamilyChildren>,
    val errorWording: Int? = null,
)

sealed class CommunityFamilyChildren(val optional: Boolean = false, val editable: Boolean = true) {
    data class UnknownChildrenUiState(
        val labelID: Int,
        val optionalChild: Boolean = false,
    ) : CommunityFamilyChildren(optionalChild)

    data class CommunityFamilyChildrenUIState(
        val firstName: String,
        val lastName: String,
        val birthdate: LocalDate?,
        val readableBirthdate: String,
        val optionalChild: Boolean = false,
        val canEdit: Boolean = true,
    ) : CommunityFamilyChildren(optionalChild, canEdit)
}

data class CommunityChildUiState(
    val readableNameID: Int,
    val optionalChild: Boolean = false,
    var name: String = "",
    var nameError: Boolean = false,
    var firstName: String = "",
    var firstNameError: Boolean = false,
    var birthDate: String = "",
    var birthDateError: Boolean = false,
)

enum class ChildrenData(val stringId: Int) {
    FIRST(R.string.community_family_child_first),
    SECOND(R.string.community_family_child_second),
    THIRD(R.string.community_family_child_third),
    ;

    companion object {
        fun getValueFromIndex(index: Int): Int {
            return if (index < MIN_CHILDREN_NECESSARY && index < values().size) {
                values()[index].stringId
            } else {
                R.string.community_family_child_other
            }
        }

        fun isOptionalChild(index: Int) = index >= MIN_CHILDREN_NECESSARY
    }
}
