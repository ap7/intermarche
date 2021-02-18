package com.intermarche.moninter.ui.account.management

import android.view.View
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.event.LiveEvent

class AccountConnectedViewModel(
        userProfile: UserProfile,
        private val tagManager: TagManager
) : ViewModel() {

    val isStickersMenuVisible: Boolean = FeatureFlippingConfig.isFullInvestiEnabled()
            && userProfile.hasLoyaltyCard()

    val nextActivity = LiveEvent<NextActivityType>()

    fun onClickStickers(view: View) {
        view.context.let {
            tagManager.tagEvent(
                context = it,
                appellant = it.getString(R.string.interaction_stickers_enter_rubric),
                eventLabel = it.getString(R.string.event_label_access))
        }
        nextActivity.pushEvent(NextActivityType.STICKERS)
    }


    enum class NextActivityType {
        STICKERS;
    }
}

class AccountConnectedViewModelFactory(
        private val userProfile: UserProfile,
        private val tagManager: TagManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>) = AccountConnectedViewModel(userProfile, tagManager) as T
}
