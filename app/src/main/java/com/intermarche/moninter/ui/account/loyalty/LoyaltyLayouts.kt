package com.intermarche.moninter.ui.account.loyalty

import android.content.Context
import android.support.constraint.ConstraintLayout
import android.util.AttributeSet
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.loyalty.LoyaltyViewModel.LoyaltyInfoModel.Balance
import com.intermarche.moninter.ui.account.loyalty.LoyaltyViewModel.LoyaltyInfoModel.Bonus
import com.intermarche.moninter.ui.account.loyalty.LoyaltyViewModel.LoyaltyInfoModel.Visits
import com.intermarche.moninter.utils.bindView

class LoyaltyBonusLayout(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {
    private val imageView by bindView<ImageView>(R.id.loyalty_bonus_imageview)
    private val titleView by bindView<TextView>(R.id.loyalty_bonus_title)
    private val descriptionView by bindView<TextView>(R.id.loyalty_bonus_desc)

    fun bind(bonus: Bonus) {
        titleView.text = bonus.bonusTitle
        descriptionView.text = bonus.bonusDescription
        imageView.setImageResource(bonus.bonusIcon)
    }
}


class LoyaltyVisitsLayout(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {
    private val imageView by bindView<ImageView>(R.id.loyalty_visits_imageview)
    private val titleView by bindView<TextView>(R.id.loyalty_visits_title)
    private val descriptionView by bindView<TextView>(R.id.loyalty_visits_desc)

    fun bind(visits: Visits) {
        titleView.text = visits.visitsTitle
        descriptionView.text = visits.visitsDescription
        imageView.setImageResource(visits.visitsIcon)
    }
}

class LoyaltyBalanceLayout(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {
    private val balanceView by bindView<TextView>(R.id.loyalty_balance_value)
    private val timeStampView by bindView<TextView>(R.id.loyalty_balance_timestamp)
    private val reminderTitleView by bindView<TextView>(R.id.loyalty_reminder_title)
    private val reminderContentsView by bindView<TextView>(R.id.loyalty_reminder_contents)

    fun bind(balance: Balance) {
        balanceView.text = balance.value
        timeStampView.text = balance.timeStamp
        reminderTitleView.visibility = if (balance.resetSentence == null) View.GONE else View.VISIBLE
        reminderContentsView.visibility = if (balance.resetSentence == null) View.GONE else View.VISIBLE
        reminderContentsView.text = balance.resetSentence
    }
}

class LoyaltyAdvantagesLayout(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {

    fun setOnShowAdvantagesListener(listener: () -> Unit) {
        setOnClickListener { listener() }
    }
}
