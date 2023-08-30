package com.intermarche.moninter.ui.stickers

import android.view.View
import androidx.databinding.library.baseAdapters.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.R.drawable
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.stickers.StickersOperation
import com.intermarche.moninter.domain.stickers.StickersOperation.Status.BURN_ONLY
import com.intermarche.moninter.domain.stickers.StickersOperation.Status.EARN
import com.intermarche.moninter.domain.stickers.StickersOperation.Status.END_OF_EARN
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class StickersItemViewModel(
    private val model: StickersOperation,
    private val parentViewModel: StickersViewModel,
    private val tagManager: TagManager,
) : AutobindedViewModel {

    // /////////////////////////////////////////////////////
    // Exposed fields
    // /////////////////////////////////////////////////////
    override val layout: Int = R.layout.stickers_item
    override val variable: Int = BR.model

    val title = model.title
    val shortName = model.shortName
    val periodStart: String = model.startDate
    val periodEnd: String = model.earnEndDate
    val logoUrl = model.logoUrl

    val count: String = model.balance.toString()
    val countLabelRes = if (model.balance <= 1) {
        R.string.stickers_item_counter_label_one
    } else {
        R.string.stickers_item_counter_label
    }

    val digital = model.type == StickersOperation.Type.DIGITAL
    val hasAssociatedProducts = !model.associatedStoreId.isNullOrBlank()

    val countDownIconRes = when (model.status) {
        EARN -> drawable.ic_time_remaining_ok
        END_OF_EARN -> drawable.ic_time_remaining_warning
        BURN_ONLY -> drawable.ic_time_remaining_error
    }

    private val countDownDaysValue: Int = when (model.status) {
        EARN, END_OF_EARN -> model.earnCountDown
        BURN_ONLY -> model.burnCountDown
    }

    val countDownDays: String = countDownDaysValue.toString()

    val countDownLabelRes = when (model.status) {
        EARN, END_OF_EARN -> if (countDownDaysValue <= 1) {
            R.string.stickers_item_countdown_earn_one
        } else {
            R.string.stickers_item_countdown_earn
        }
        BURN_ONLY -> if (countDownDaysValue <= 1) {
            R.string.stickers_item_countdown_burn_one
        } else {
            R.string.stickers_item_countdown_burn
        }
    }

    val isModalityActive = model.modalityUrl != null
    val isShopActive = model.associatedStoreId != null

    val isShareActive = model.balance > 0

    fun onClickDetails(view: View?) {
        view?.context?.let {
            tagManager.tagEvent(
                it.getString(R.string.interaction_stickers_open_details),
                model.shortName,
            )
        }
        parentViewModel.openUrl(model.landingUrl)
    }

    fun onClickShop(view: View?) {
        view?.context?.let {
            tagManager.tagEvent(
                it.getString(R.string.interaction_stickers_open_shop),
                model.shortName,
            )
        }
        if (isShopActive) {
            model.associatedStoreId?.let { parentViewModel.goToShop(it) }
        }
    }

    fun onClickShare(view: View?) {
        view?.context?.let {
            tagManager.tagEvent(
                it.getString(R.string.interaction_stickers_open_share),
                model.shortName,
            )
        }
        if (isShareActive) {
            parentViewModel.goToShare(model)
        } else {
            parentViewModel.toast.pushEvent(R.string.stickers_item_share_no_stickers)
        }
    }

    fun onClickModalities(view: View?) {
        view?.context?.let {
            tagManager.tagEvent(
                it.getString(R.string.interaction_stickers_open_modalities),
                model.shortName,
            )
        }
        if (isModalityActive) {
            model.modalityUrl?.let { parentViewModel.openUrl(it) }
        }
    }
}
