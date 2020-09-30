package com.intermarche.moninter.ui.tagdebug

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ActivityTagDebugBinding
import com.intermarche.moninter.databinding.ActivityTagDebugDetailBinding
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import java.util.ArrayList
import javax.inject.Inject

class TagDebugDetailActivity : BaseActivity(layoutId = R.layout.activity_tag_debug_detail) {

    companion object {
        const val TAG_LIST_DETAIL_TITLE = "tag-list-detail-title"
        const val TAG_LIST_DETAIL = "tag-list-detail"

        fun createIntent(context: Context, tagList: List<String>, title: String): Intent {
            return context.intentFor<TagDebugDetailActivity>().apply {
                putStringArrayListExtra(TAG_LIST_DETAIL, ArrayList<String>().apply { addAll(tagList) })
                putExtra(TAG_LIST_DETAIL_TITLE, title)
            }
        }
    }

    @Inject
    lateinit var viewModelFactory: TagDebugDetailViewModelFactory

    lateinit var viewModel: TagDebugDetailViewModel

    private val bindings by bind<ActivityTagDebugDetailBinding>(R.id.activity_tag_debug_detail)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        viewModel = getViewModel {
            viewModelFactory.supply()
        }

        bindings.model = viewModel

        intent.getStringArrayListExtra(TAG_LIST_DETAIL)?.let {
            viewModel.updateList(it)
        } ?: finish()

        intent.getStringExtra(TAG_LIST_DETAIL_TITLE)?.let {
            toolbar?.title = it
            setSupportActionBar(toolbar)
        }

    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

}