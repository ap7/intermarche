package com.intermarche.moninter.ui.account.loyalty

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.bindView

class LoyaltyDiscountPercentView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : ConstraintLayout(context, attrs, defStyleAttr) {

    init {
        View.inflate(context, R.layout.loyalty_discount_percent_view, this)
    }

    private val percentValueView: TextView by bindView(R.id.percent_value)

    var percentValue: Int = 0
        set(value) {
            field = value
            percentValueView.wording = value.toString()
            contentDescription =
                resources.getString(R.string.loyalty_discount_value_content_desc, value)
        }
}
