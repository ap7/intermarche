package com.intermarche.moninter.ui.communities.families

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.threeten.bp.LocalDate

class CommunityFamilyViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CommunityFamilyViewModel() as T
    }
}

class CommunityFamilyViewModel : ViewModel() {
    private val _communityFamily = MutableStateFlow(
        CommunityFamilyUIState(
            arrayListOf(
                CommunityFamilyChildren.UnknownChildrenUiState(R.string.community_family_child_first),
                CommunityFamilyChildren.UnknownChildrenUiState(R.string.community_family_child_second),
                CommunityFamilyChildren.UnknownChildrenUiState(R.string.community_family_child_third)
            )
        )
    )
    val communityFamily: StateFlow<CommunityFamilyUIState> = _communityFamily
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
