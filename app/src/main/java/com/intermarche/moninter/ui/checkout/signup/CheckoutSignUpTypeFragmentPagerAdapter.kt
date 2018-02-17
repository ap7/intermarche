package com.intermarche.moninter.ui.checkout.signup

import android.content.Context
import android.support.v4.app.Fragment
import android.support.v4.app.FragmentManager
import android.support.v4.app.FragmentPagerAdapter
import com.intermarche.moninter.R

class CheckoutSignUpTypeFragmentPagerAdapter(private val context: Context, fm: FragmentManager) : FragmentPagerAdapter(fm) {

    private val forms = intArrayOf(R.string.signup_identity_form_part_title, R.string.signup_identity_form_pro_title)

    override fun getItem(position: Int): Fragment {
        return when (forms[position]) {
            R.string.signup_identity_form_pro_title -> CheckoutSignUpTypeProFragment.newInstance()
            R.string.signup_identity_form_part_title -> CheckoutSignUpTypePartFragment.newInstance()
            else -> throw IllegalStateException()
        }
    }

    override fun getCount() = forms.size

    override fun getPageTitle(position: Int) = context.getString(forms[position])!!
}