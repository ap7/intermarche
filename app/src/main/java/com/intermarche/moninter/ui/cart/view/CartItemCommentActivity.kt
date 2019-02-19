package com.intermarche.moninter.ui.cart.view

import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity

class CartItemCommentActivity : BaseActivity(R.layout.activity_cart_item_comment) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        toolbar?.setNavigationOnClickListener { finish() }
    }
}
