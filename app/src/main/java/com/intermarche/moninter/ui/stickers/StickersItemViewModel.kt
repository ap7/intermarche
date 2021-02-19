package com.intermarche.moninter.ui.stickers

import androidx.databinding.library.baseAdapters.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.R.drawable
import com.intermarche.moninter.domain.stickers.StickersOperation
import com.intermarche.moninter.domain.stickers.StickersOperation.Status.BURN_ONLY
import com.intermarche.moninter.domain.stickers.StickersOperation.Status.EARN
import com.intermarche.moninter.domain.stickers.StickersOperation.Status.END_OF_EARN
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class StickersItemViewModel(model: StickersOperation): AutobindedViewModel {

    ///////////////////////////////////////////////////////
    // Exposed fields
    ///////////////////////////////////////////////////////
    override val layout: Int = R.layout.stickers_item
    override val variable: Int = BR.model

    val title = model.title
    val periodStart: String = model.startDate
    val periodEnd: String = model.burnEndDate
    val logoUrl = model.logoUrl

    // Stub values until stickers balance is fetched.
    private val countValue: Int = 634
    val count: String = countValue.toString()
    val countLabelRes = if (countValue <= 1) R.string.stickers_item_counter_label_one
                        else R.string.stickers_item_counter_label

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

    val countDownLabelRes = when(model.status) {
        EARN, END_OF_EARN -> if (countDownDaysValue <= 1)
            R.string.stickers_item_countdown_earn_one
        else R.string.stickers_item_countdown_earn
        BURN_ONLY -> if (countDownDaysValue <= 1)
            R.string.stickers_item_countdown_burn_one
        else R.string.stickers_item_countdown_burn
    }

}
