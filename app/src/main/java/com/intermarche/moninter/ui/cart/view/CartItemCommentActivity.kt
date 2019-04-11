package com.intermarche.moninter.ui.cart.view

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.widget.EditText
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.BaseEditTextActivity
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel
import com.intermarche.moninter.ui.cart.view.CartItemCommentActivity.Companion
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import kotlinx.android.synthetic.main.activity_cart_item_comment.*
import kotlinx.android.synthetic.main.layout_editext_field.*
import javax.inject.Inject
import com.intermarche.moninter.utils.setMaxLength


class CartItemCommentActivity : BaseEditTextActivity(R.layout.activity_cart_item_comment) {
    override fun actionBack() {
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
                actionValidate()
            }
        }
    }

    override val hint: Int
        get() = R.string.hint_editext_comment

    override val maxLength: Int
        get() = 128

    companion object {
        const val CART_ITEM = "cart_item"
        fun createIntent(source: Context, cartItem: ShoppingCart.Item) = source.intentFor<CartItemCommentActivity>().apply {
            putExtra(CART_ITEM, cartItem)
        }
    }

    override fun init() {
        super.init()
        cartItem?.let {
            initialComment = it.comment ?: ""
            isModificationMode = initialComment.isNotEmpty()
            commentField.setText(initialComment, TextView.BufferType.EDITABLE)
        }
    }

    @Inject lateinit var viewModel: ShoppingCartViewModel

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


    override fun actionValidate() {
        cartItem?.let {
            viewModel.addOrUpdateComment(it.product, commentField.text.toString())
        }
        finish()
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
                    actionValidate()
                }
            }

            true
        }
        else -> super.onOptionsItemSelected(item)
    }


}

