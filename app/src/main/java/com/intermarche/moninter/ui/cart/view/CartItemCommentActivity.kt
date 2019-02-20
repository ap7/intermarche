package com.intermarche.moninter.ui.cart.view

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel
import com.intermarche.moninter.ui.order.toCreationDateTimeLabel
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.show
import kotlinx.android.synthetic.main.activity_cart_item_comment.*
import javax.inject.Inject

class CartItemCommentActivity : BaseActivity(R.layout.activity_cart_item_comment), TextWatcher {

    companion object {
        const val MAX_LENGTH = 128
        const val CART_ITEM = "cart_item"
    }

    @Inject
    lateinit var viewModel: ShoppingCartViewModel
    private var isErrorShowing = false
    private var isModificationMode = false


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

    private fun init() {
        editText.addTextChangedListener(this)
        setLengthCommentIndcator(0)
        cartItem?.let {
            isModificationMode = it.comment.isNullOrEmpty()
            editText.setText(it.comment ?: "", TextView.BufferType.EDITABLE)
        }
        validate.setOnClickListener {
            cartItem?.let {
                viewModel.addOrUpdateComment(it.product, editText.text.toString())
                finish()
            }
        }
    }

    override fun afterTextChanged(s: Editable?) {
    }


    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
    }


    override fun onTextChanged(comment: CharSequence?, start: Int, before: Int, count: Int) {
        comment?.let {
            setLengthCommentIndcator(it.length)
            length_message.text = getString(R.string.length_comment, it.length.toString(), MAX_LENGTH.toString())
            when (it.length) {
                0 -> enableValidateButton(false)
                in 1 until MAX_LENGTH -> {
                    enableValidateButton(true)
                    if (isErrorShowing)
                        dismissError()
                }
                MAX_LENGTH -> showError()
            }
        }

    }

    private fun showError() {
        error_length.show(true)
        length_message.setTextColor(ContextCompat.getColor(this, R.color.text_warning))
        isErrorShowing = true
    }

    private fun dismissError() {
        error_length.go(true)
        length_message.setTextColor(ContextCompat.getColor(this, R.color.black))
        isErrorShowing = false
    }

    private fun setLengthCommentIndcator(length: Int) {
        length_message.text = getString(R.string.length_comment, length.toString(), MAX_LENGTH.toString())

    }

    private fun enableValidateButton(enable: Boolean) {
        validate.isEnabled = enable
        validate.alpha = if (enable) 1f else 0.5f
    }
}
