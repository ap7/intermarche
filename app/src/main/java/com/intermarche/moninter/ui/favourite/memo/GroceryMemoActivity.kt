package com.intermarche.moninter.ui.favourite.memo

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.ItemTouchHelper
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ActivityGroceryMemoBinding
import com.intermarche.moninter.domain.favourite.memo.MemoItem
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableShoppingCartToolbarActivity
import com.intermarche.moninter.ui.favourite.memo.MemoInputActivity.Companion.MEMO_KEY
import com.intermarche.moninter.ui.favourite.memo.MemoInputActivity.Companion.MEMO_QUERY_KEY
import com.intermarche.moninter.ui.favourite.ocr.OCRActivity
import com.intermarche.moninter.ui.utils.SwipeLeftRightCallbacks
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class GroceryMemoActivity : NavigableShoppingCartToolbarActivity(
    layoutId = R.layout.activity_grocery_memo,
    type = Type.QUICK_SHOPPING
) {
    companion object {
        fun createIntent(source: Context) = source.intentFor<GroceryMemoActivity>()
    }

    @Inject
    lateinit var viewModelViewModelFactory: GroceryMemoViewModelViewModelFactory
    val viewModel by viewModels<GroceryMemoViewModel> { viewModelViewModelFactory }
    override val bindings: ActivityGroceryMemoBinding by bind(R.id.grocery_memo_root)

    /**
     * Help to swipe to the left or the right to edit or delete memo item.
     */
    private val itemTouchHelper by lazy {
        ItemTouchHelper(
            SwipeLeftRightCallbacks(
                context = this,
                leftImageRes = R.drawable.ic_trash_white,
                rightImageRes = R.drawable.ic_edit,
                onLeftSwipe = { viewModel.dispatchUserIntent(UserIntent.DeleteMemo(it)) },
                onRightSwipe = { viewModel.dispatchUserIntent(UserIntent.RenameMemoRequest(it)) }
            )
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this@GroceryMemoActivity)
        bindings.lifecycleOwner = this
        initToolbar()
        showTitle(true)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        bindings.model = viewModel
        viewModel.dispatchUserIntent(UserIntent.LoadMemo)
        viewModel.event.observe(
            this,
            Observer {
                it.action(this)
            }
        )
        itemTouchHelper.attachToRecyclerView(bindings.items)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == MemoInputActivity.REQUEST_MEMO_INPUT) {
            if (resultCode == RESULT_OK) {
                data?.getParcelableExtra<MemoItem>(MEMO_KEY)?.let {
                    viewModel.dispatchUserIntent(UserIntent.RenameMemo(it))
                } ?: kotlin.run {
                    data?.getStringExtra(MEMO_QUERY_KEY)?.let {
                        viewModel.dispatchUserIntent(UserIntent.InsertNewMemo(it))
                    }
                }
            }
            itemTouchHelper.attachToRecyclerView(null)
            itemTouchHelper.attachToRecyclerView(bindings.items)
        } else if (requestCode == OCRActivity.REQUEST_OCR && resultCode == RESULT_OK) {
            viewModel.dispatchUserIntent(UserIntent.LoadMemo)
        }
    }
}
