package com.intermarche.moninter.ui.account.loyalty

import android.content.Context
import android.support.constraint.ConstraintLayout
import android.util.AttributeSet
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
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