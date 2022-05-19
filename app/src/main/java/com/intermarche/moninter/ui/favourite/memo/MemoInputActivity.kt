package com.intermarche.moninter.ui.favourite.memo

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.MemoInputActivityBinding
import com.intermarche.moninter.domain.favourite.memo.MemoItem
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class MemoInputActivity :
    NavigableActivity(layoutId = R.layout.memo_input_activity, type = Type.QUICK_SHOPPING) {
    val binding by bind<MemoInputActivityBinding>(R.id.memo_input_activity)

    @Inject
    lateinit var memoInputViewModelFactory: MemoInputViewModelFactory
    val viewModel: MemoInputViewModel by viewModels { memoInputViewModelFactory }

    companion object {
        fun createIntent(source: Context, memoItem: MemoItem?) =
            source.intentFor<MemoInputActivity>().apply {
                memoItem?.let {
                    putExtra(MEMO_KEY, it)
                }
            }

        const val REQUEST_MEMO_INPUT = 1012
        const val MEMO_KEY = "memo_key"
        const val MEMO_QUERY_KEY = "memo_query_key"
    }

    var memoItem: MemoItem? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        injector.appComponent().inject(this)
        memoItem = intent.getParcelableExtra(MEMO_KEY)
        binding.lifecycleOwner = this
        binding.model = viewModel
        memoItem?.let {
            binding.searchToolbarSearchview.setQuery(it.value, false)
        }
        binding.searchToolbarSearchview.setOnQueryTextListener(object :
                SearchView.OnQueryTextListener {
                override fun onQueryTextSubmit(query: String?): Boolean {
                    query?.let { safeQuery ->
                        setResult(
                            RESULT_OK,
                            Intent().apply {
                                memoItem?.let {
                                    putExtra(MEMO_KEY, it.copy(value = safeQuery))
                                } ?: kotlin.run {
                                    putExtra(MEMO_QUERY_KEY, safeQuery)
                                }
                            }
                        )
                        finish()
                    }

                    return true
                }

                override fun onQueryTextChange(newText: String?): Boolean {
                    newText?.let {
                        viewModel.dispatchUserIntent(
                            MemoInputViewModel.UserIntent.AutoComlepteRequest(
                                newText
                            )
                        )
                    }
                    return true
                }
            })

        viewModel.event.observe(
            this,
            Observer {
                when (it) {
                    is MemoInputViewModel.UserEvent.ClickAutoComlepteItem -> binding.searchToolbarSearchview.setQuery(
                        it.text,
                        true
                    )
                }
            }
        )
    }

    override fun onSupportNavigateUp(): Boolean {
        setResult(RESULT_CANCELED)
        finish()
        return true
    }
}
