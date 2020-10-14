package com.intermarche.moninter.ui.tagdebug

import android.os.Bundle
import androidx.databinding.BindingAdapter
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.viewpager.widget.ViewPager
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagDebug
import com.intermarche.moninter.databinding.ActivityTagDebugBinding
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import kotlinx.android.synthetic.main.activity_tag_debug.*
import javax.inject.Inject

class TagDebugActivity : BaseActivity(layoutId = R.layout.activity_tag_debug) {

    @Inject lateinit var tagDebugViewModelFactory: TagDebugViewModelFactory

    private val bindings by bind<ActivityTagDebugBinding>(R.id.tag_debug_activity)

    lateinit var viewModel: TagDebugViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        viewModel = getViewModel {
            tagDebugViewModelFactory.supply()
        }

        bindings.viewModel = viewModel

        viewModel.selectedDebugger.observe(this, Observer {
            it?.let {
                toolbar?.setTitle(it)
            } ?: run { toolbar?.setTitle(R.string.analytics_debug_title) }
        })

        toolbar?.setTitle(R.string.analytics_debug_title)
        setSupportActionBar(toolbar)
        analyticsDebugTab.setupWithViewPager(analyticsDebugPager)
    }

    override fun onBackPressed() {
        if (viewModel.isDebuggerSelected.get()) {
            viewModel.deSelectDebugger()
        } else {
            super.onBackPressed()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

}


@BindingAdapter("bindDebugPager")
fun bindTagDebugPager(viewPager: ViewPager, tags: List<TagDebug<out Any>>) {
    viewPager.adapter = TagDebugPagerAdapter(viewPager.context, tags)
}