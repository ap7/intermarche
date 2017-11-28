package com.intermarche.moninter.ui.product.families.view

import android.os.Bundle
import android.support.v4.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R

class ProductFamilyFragment : Fragment() {

    companion object {
        fun newInstance() = ProductFamilyFragment()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.product_families_list, container, false)
    }
}
