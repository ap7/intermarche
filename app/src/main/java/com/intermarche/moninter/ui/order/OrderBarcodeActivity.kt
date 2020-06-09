package com.intermarche.moninter.ui.order

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.views.BarcodeView
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.setLocalBrightness

class OrderBarcodeActivity : AppCompatActivity() {

    companion object {
        private const val EXTRA_ORDER_NUMBER = "EXTRA_ORDER_NUMBER"
        fun createIntent(context: Context, orderNumber: String): Intent =
                context.intentFor<OrderBarcodeActivity>().apply {
                    putExtra(EXTRA_ORDER_NUMBER, orderNumber)
                }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.order_number_dialog_fullscreen)

        val orderNumber = intent.getStringExtra(EXTRA_ORDER_NUMBER)

        findViewById<BarcodeView>(R.id.order_detail_barcode).code = orderNumber
        findViewById<TextView>(R.id.order_detail_code).wording = orderNumber
        findViewById<View>(R.id.close_button).setOnClickListener { finish() }
    }

    override fun onStart() {
        super.onStart()
        setLocalBrightness(1f)
    }
}
