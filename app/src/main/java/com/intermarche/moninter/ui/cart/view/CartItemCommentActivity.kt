package com.intermarche.moninter.ui.cart.view

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import kotlinx.android.synthetic.main.activity_cart_item_comment.*
import javax.inject.Inject

class CartItemCommentActivity : BaseActivity(R.layout.activity_cart_item_comment), TextWatcher {

    companion object {
        const val MAX_LENGTH = 128
        const val CART_ITEM = "cart_item"
        fun createIntent(source: Context, cartItem: ShoppingCart.Item) = source.intentFor<CartItemCommentActivity>().apply {
            putExtra(CART_ITEM, cartItem)
        }
    }

    @Inject lateinit var viewModel: ShoppingCartViewModel
    private var isErrorShowing = false
    private var isModificationMode = false
    private var isCommentChanged = false
    private var initialComment = ""

    var cartItem: ShoppingCart.Item? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        cartItem = intent?.getParcelableExtra(CART_ITEM)
        initToolbar()
        displayUpAsBack(true)
        init()
    }


    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    override fun onBackPressed() {
        if (isCommentChanged) {
            showAlertDialog {
                setTitle(getString(R.string.dialog_modification_title))
                setMessage(getString(R.string.dialog_modification_message))
                setCancelable(true)
                setNegativeButton(getString(R.string.no)) { dialog, _ ->
                    dialog.dismiss()
                    finish()
                }
                setPositiveButton(getString(R.string.yes)) { dialogInterface, _ ->
                    dialogInterface.dismiss()
                    launchAddOrUpdateComment()
                }
            }
        } else {
            super.onBackPressed()
        }
    }

    private fun init() {
        commentField.addTextChangedListener(this)
        setLengthCommentIndicator(0)
        cartItem?.let {
            initialComment = it.comment ?: ""
            isModificationMode = initialComment.isNotEmpty()
            commentField.setText(initialComment, TextView.BufferType.EDITABLE)
        }
        validate.setOnClickListener {
            launchAddOrUpdateComment()
        }
    }

    override fun afterTextChanged(s: Editable?) {
    }


    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
    }

    fun launchAddOrUpdateComment() {
        cartItem?.let {
            viewModel.addOrUpdateComment(it.product, commentField.text.toString())
        }
        finish()
    }

    override fun onTextChanged(comment: CharSequence?, start: Int, before: Int, count: Int) {
        comment?.let {
            setLengthCommentIndicator(it.length)
            length_message.text = getString(R.string.length_comment, it.length.toString(), MAX_LENGTH.toString())
            if (initialComment == it.toString()) {
                isCommentChanged = false
                enableValidateButton(false)
            } else {
                isCommentChanged = true
                enableValidateButton(true)
                when (it.length) {
                    in 1 until MAX_LENGTH -> {
                        enableValidateButton(true)
                        if (isErrorShowing)
                            dismissError()
                    }
                    MAX_LENGTH -> showError()
                }
            }
        }

    }

    private fun showError() {
        error_length.show(true)
        length_message.setTextColor(ContextCompat.getColor(this, R.color.text_warning))
        isErrorShowing = true
    }

    private fun dismissError() {
        error_length.hide(true)
        length_message.setTextColor(ContextCompat.getColor(this, R.color.black))
        isErrorShowing = false
    }

    private fun setLengthCommentIndicator(length: Int) {
        length_message.text = getString(R.string.length_comment, length.toString(), MAX_LENGTH.toString())
    }

    private fun enableValidateButton(enable: Boolean) {
        validate.isEnabled = enable
        validate.alpha = if (enable) 1f else 0.5f
    }

    /* ******************* */
    /*        Menu         */
    /* ******************* */

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.comment_item_menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        menu.findItem(R.id.empty_comment)?.isVisible = isModificationMode
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem) = when (item.itemId) {
        R.id.empty_comment -> {

            showAlertDialog {
                setTitle(getString(R.string.dialog_delete_comment_title))
                setIcon(R.drawable.bg_dialog_delete_comment)
                setMessage(getString(R.string.dialog_delete_comment_message))
                setCancelable(true)
                setNegativeButton(getString(R.string.no)) { dialog, _ ->
                    dialog.dismiss()
                }
                setPositiveButton(getString(R.string.yes)) { dialogInterface, _ ->
                    dialogInterface.dismiss()
                    commentField.text.clear()
                    launchAddOrUpdateComment()
                }
            }

            true
        }
        else -> super.onOptionsItemSelected(item)
    }


}
