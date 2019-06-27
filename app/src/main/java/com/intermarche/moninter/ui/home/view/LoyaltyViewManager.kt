package com.intermarche.moninter.ui.home.view

import android.content.Context
import android.graphics.Typeface
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.CANCELED
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.NO_LOYALTY
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.OK
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.show

class LoyaltyViewManager(private val loyaltyView: View,
                         private val noLoyaltyView: View,
                         private val onClickListener: () -> Unit) {

    private val loyaltyTitleView by loyaltyView.bindView<TextView>(R.id.home_loyalty_title)
    private val loyaltyDescView by loyaltyView.bindView<TextView>(R.id.home_loyalty_desc)
    private val loyaltyStatusView by loyaltyView.bindView<TextView>(R.id.home_loyalty_status)

    private val noLoyaltyTitleView by noLoyaltyView.bindView<TextView>(R.id.home_no_loyalty_title)
    private val noLoyaltyDescView by noLoyaltyView.bindView<TextView>(R.id.home_no_loyalty_desc)

    private var context: Context = loyaltyView.context

    fun bindLoyalty(firstName: String?, shouldShowName: Boolean, loyaltyState: LoyaltyState?) {
        if (loyaltyState != null) {

            when (loyaltyState.status) {
                OK -> bindLoyaltyView(firstName, shouldShowName, loyaltyState)
                NO_LOYALTY, CANCELED -> bindNoLoyaltyView(firstName, shouldShowName)
                else -> hideLoyaltyViews()
            }
        } else {
            hideLoyaltyViews()
        }
    }

    private fun bindLoyaltyView(firstName: String?, shouldShowName: Boolean, loyaltyState: LoyaltyState) {
        loyaltyView.show(false)
        noLoyaltyView.go(false)

        val visitsInProgress = loyaltyState.infos!!.visitsInProgress
        if (shouldShowName && firstName != null) {
            loyaltyTitleView.text = context.getString(R.string.home_loyltiy_title)
            when (visitsInProgress) {
                0, 1, 2 -> {
                    loyaltyDescView.apply {
                        val desc = SpannableString(context.resources.getQuantityString(R.plurals.home_loyalty_desc_remaining_visits, remainingVisits(visitsInProgress), remainingVisits(visitsInProgress)))
                        desc.setSpan(ForegroundColorSpan(context.getColorCompat(R.color.home_loyalty)), 9, 18, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
                        desc.setSpan(StyleSpan(Typeface.BOLD), 9, 18, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
                        text = desc
                    }
                    loyaltyStatusView.text = context.getString(R.string.home_loyalty_percentage_format, 5)
                }
                3 -> {
                    loyaltyDescView.apply {
                        val desc = SpannableString(context.getString(R.string.home_loyalty_desc_remaining_one_visit))
                        desc.setSpan(ForegroundColorSpan(context.getColorCompat(R.color.home_loyalty)), 15, 31, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
                        desc.setSpan(StyleSpan(Typeface.BOLD), 15, 31, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
                        text = desc
                    }
                    loyaltyStatusView.text = context.getString(R.string.home_loyalty_percentage_format, 10)
                }
                else -> {
                    loyaltyTitleView.text = context.getString(R.string.home_loyalty_title_completed_with_name, firstName)
                    loyaltyDescView.apply {
                        val desc = SpannableString(context.getString(R.string.home_loyalty_desc_completed))
                        desc.setSpan(ForegroundColorSpan(context.getColorCompat(R.color.home_loyalty)), 0, desc.length, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
                        desc.setSpan(StyleSpan(Typeface.BOLD), 0, desc.length, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
                        text = desc
                    }
                    loyaltyStatusView.text = context.getString(R.string.home_loyalty_percentage_format, 10)
                }
            }
        } else {
            when (visitsInProgress) {
                0, 1, 2 -> {
                    loyaltyTitleView.text = context.resources.getString(R.string.home_loyalty_title, remainingVisits(visitsInProgress))
                    loyaltyDescView.apply {
                        text = context.getString(R.string.home_loyalty_desc)
                    }
                    loyaltyStatusView.text = context.getString(R.string.home_loyalty_percentage_format, 5)
                }
                3 -> {
                    loyaltyTitleView.text = context.getString(R.string.home_loyalty_title_bravo)
                    loyaltyDescView.apply {
                        val desc = SpannableString(context.getString(R.string.home_loyalty_desc_remaining_one_visit))
                        desc.setSpan(ForegroundColorSpan(context.getColorCompat(R.color.home_loyalty)), 15, 31, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
                        desc.setSpan(StyleSpan(Typeface.BOLD), 15, 31, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
                        text = desc

                    }
                    loyaltyStatusView.text = context.getString(R.string.home_loyalty_percentage_format, 10)
                }
                else -> {
                    loyaltyTitleView.text = context.getString(R.string.home_loyalty_title_bravo)
                    loyaltyDescView.apply {
                        val desc = SpannableString(context.getString(R.string.home_loyalty_desc_completed))
                        desc.setSpan(ForegroundColorSpan(context.getColorCompat(R.color.home_loyalty)), 0, desc.length, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
                        desc.setSpan(StyleSpan(Typeface.BOLD), 0, desc.length, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
                        text = desc
                    }
                    loyaltyStatusView.text = context.getString(R.string.home_loyalty_percentage_format, 10)
                }
            }
        }
        loyaltyView.setOnClickListener { onClickListener() }
    }


    private fun bindNoLoyaltyView(firstName: String?, shouldShowName: Boolean) {
        loyaltyView.go(false)
        noLoyaltyView.show(false)
        if (!shouldShowName) {
            noLoyaltyTitleView.go(false)
            val desc = SpannableString(context.getString(R.string.home_no_loyalty_desc))
            desc.setSpan(StyleSpan(Typeface.BOLD), 0, 45, 0)
            desc.setSpan(StyleSpan(Typeface.NORMAL), 45, desc.length, 0)
            noLoyaltyDescView.text = desc
        } else {
            noLoyaltyTitleView.text = context.getString(R.string.home_hello_title, firstName)
            noLoyaltyDescView.text = context.getString(R.string.home_no_loyalty_desc)
        }
        noLoyaltyView.setOnClickListener { onClickListener() }
    }

    private fun hideLoyaltyViews() {
        noLoyaltyView.go(false)
        loyaltyView.go(false)
    }

    private fun remainingVisits(visitsInProgress: Int) = VISIT_COUNT_BEFORE_BONUS - visitsInProgress
}

private const val VISIT_COUNT_BEFORE_BONUS = 3