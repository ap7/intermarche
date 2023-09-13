package com.intermarche.moninter.ui.checkout.signup

import android.content.Context
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseFragmentPagerAdapter
import com.intermarche.moninter.ui.account.signup.legacy.SignUpTypePartFragment
import com.intermarche.moninter.ui.account.signup.legacy.SignUpTypeProFragment

class CheckoutSignUpTypeFragmentPagerAdapter(private val context: Context, fm: FragmentManager) :
    BaseFragmentPagerAdapter(fm) {

    private val forms = intArrayOf(
        R.string.signup_identity_form_part_title,
        R.string.signup_identity_form_pro_title,
    )

    override fun getItem(position: Int): Fragment {
        return when (forms[position]) {
            R.string.signup_identity_form_pro_title -> SignUpTypeProFragment.newInstance()
            R.string.signup_identity_form_part_title -> SignUpTypePartFragment.newInstance()
            else -> throw IllegalStateException()
        }
    }

    override fun getCount() = forms.size

    override fun getPageTitle(position: Int) = context.getString(forms[position])
}
