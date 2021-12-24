package com.intermarche.moninter.ui.favourite.memo.search

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.intermarche.moninter.ui.BaseFragmentPagerAdapter

class MemoSearchAdapter(private val memos: List<String>, fragmentManager: FragmentManager) :
    BaseFragmentPagerAdapter(fragmentManager) {

    override fun getCount(): Int {
        return memos.size
    }

    override fun getItem(position: Int): Fragment {
        return MemoSearchFragment.newInstance(memos[position])
    }

    override fun getPageTitle(position: Int): CharSequence {
        return memos[position]
    }
}
