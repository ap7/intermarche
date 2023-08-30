package com.intermarche.moninter.ui.tagdebug

import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager.widget.PagerAdapter
import com.intermarche.moninter.core.analytics.TagDebug
import com.intermarche.moninter.ui.tagdebug.TagDebugModel.TagDebugClickListener
import com.intermarche.moninter.ui.utils.databinding.autobind

class TagDebugPagerAdapter(val context: Context, val debuggers: List<TagDebug<out Any>>) :
    PagerAdapter() {

    override fun instantiateItem(container: ViewGroup, position: Int): Any {
        return RecyclerView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )
            autobind(
                this,
                debuggers[position].getTags()
                    .sortedByDescending {
                        it.first
                    }
                    .map {
                        TagDebugModel(
                            it,
                            object : TagDebugClickListener {
                                override fun onClick(tagValue: Pair<String, List<String>>) {
                                    context.startActivity(
                                        TagDebugDetailActivity.createIntent(
                                            context,
                                            tagValue.second,
                                            tagValue.first,
                                        ),
                                    )
                                }
                            },
                        )
                    },
                null, null, null, null, null, null, null, null, null,
            )
        }.also {
            container.addView(it)
        }
    }

    override fun getCount(): Int {
        return debuggers.size
    }

    override fun isViewFromObject(view: View, `object`: Any): Boolean {
        return view == `object`
    }

    override fun getPageTitle(position: Int): CharSequence? {
        return "${debuggers[position].debugger} (${debuggers[position].getTags().size})"
    }

    override fun destroyItem(container: ViewGroup, position: Int, view: Any) {
        if (view is View) {
            container.removeView(view)
        }
    }
}
