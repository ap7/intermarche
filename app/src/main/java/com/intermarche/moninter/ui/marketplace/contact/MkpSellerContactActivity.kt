package com.intermarche.moninter.ui.marketplace.contact

import android.content.Context
import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.navigation.fragment.NavHostFragment
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor

class MkpSellerContactActivity : BaseActivity(R.layout.mkp_seller_contact_activity) {

    companion object {
        private const val ORDER_ID_KEY = "orderId"
        private const val SELLER_ID_KEY = "sellerId"
        fun createIntent(source: Context, orderId: String, sellerId: String) =
            source.intentFor<MkpSellerContactActivity>().apply {
                putExtras(
                    bundleOf(
                        ORDER_ID_KEY to orderId,
                        SELLER_ID_KEY to sellerId
                    )
                )
            }
    }

    private val navHostFragment: NavHostFragment by lazy {
        supportFragmentManager.findFragmentById(R.id.navHostFragment) as NavHostFragment
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        navHostFragment.navController
            .setGraph(R.navigation.order_mkp_seller_contact_nav_graph, intent.extras)

        toolbar?.setNavigationOnClickListener {
            onBackPressed()
        }
    }
}
