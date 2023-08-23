package com.intermarche.moninter.ui.favourite.memo

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.MemoInputActivityBinding
import com.intermarche.moninter.domain.favourite.memo.MemoItem
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.molecule.AppBarSearchViewInteractiveExpanded
import com.intermarche.moninter.ui.designsystem.molecule.SearchUiConfig
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class MemoInputActivity :
    BaseActivity(layoutId = R.layout.memo_input_activity) {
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
        initToolbarContent(
            initialQuery = memoItem?.value.orEmpty(),
            onQueryTextChange = {
                viewModel.dispatchUserIntent(MemoInputViewModel.UserIntent.AutoComlepteRequest(it))
            },
            onQuerySubmit = ::handleUserSubmitNewQuery,
        )
        viewModel.event.observe(
            this,
            Observer {
                when (it) {
                    is MemoInputViewModel.UserEvent.ClickAutoComlepteItem -> handleUserSubmitNewQuery(
                        it.text,
                    )
                }
            },
        )
    }

    override fun onSupportNavigateUp(): Boolean {
        setResult(RESULT_CANCELED)
        finish()
        return true
    }

    @OptIn(ExperimentalComposeUiApi::class)
    private fun initToolbarContent(
        initialQuery: String,
        onQueryTextChange: (String) -> Unit = {},
        onQuerySubmit: (String) -> Unit = {},
    ) {
        binding.toolbarComposeContent.setContent {
            MonInterTheme {
                val keyboardController = LocalSoftwareKeyboardController.current
                var currentInputValue by remember { mutableStateOf(initialQuery) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(SearchUiConfig.TOP_APPBAR_HEIGHT_SIZE)
                        .background(ItmColors.white),
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // here interactive Search
                        val onQuerySubmitAction: (String) -> Unit = {
                            if (it.isNotBlank()) {
                                onQuerySubmit(currentInputValue)
                            }
                            keyboardController?.hide()
                        }
                        AppBarSearchViewInteractiveExpanded(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 4.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                            searchText = currentInputValue,
                            placeholderText = stringResource(id = R.string.memo_query_hint),
                            keyboardOptions = KeyboardOptions.Default.copy(
                                imeAction = ImeAction.Search,
                            ),
                            keyboardActions = KeyboardActions(onSearch = {
                                onQuerySubmitAction(currentInputValue)
                            }),
                            onSearchTextChanged = {
                                onQueryTextChange.invoke(it)
                                currentInputValue = it
                            },
                            onQuerySubmit = onQuerySubmitAction,
                        )
                    }
                }
            }
        }
    }

    private fun handleUserSubmitNewQuery(query: String?) {
        query?.let { safeQuery ->
            setResult(
                RESULT_OK,
                Intent().apply {
                    memoItem?.let {
                        putExtra(MEMO_KEY, it.copy(value = safeQuery))
                    } ?: kotlin.run {
                        putExtra(MEMO_QUERY_KEY, safeQuery)
                    }
                },
            )
            finish()
        }
    }
}
