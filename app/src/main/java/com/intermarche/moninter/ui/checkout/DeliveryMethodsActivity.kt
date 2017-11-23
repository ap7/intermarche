package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.os.Bundle
import android.support.design.widget.TabLayout.OnTabSelectedListener
import android.support.design.widget.TabLayout.Tab
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import javax.inject.Inject

class DeliveryMethodsActivity : CheckoutFlowActivity(R.layout.delivery_methods_activity), OnTabSelectedListener {

    companion object {
        val TAG: String = DeliveryMethodsActivity::class.java.canonicalName
        fun createIntent(source: Context) = source.intentFor<DeliveryMethodsActivity>()
    }

    @Inject override lateinit var viewModel: CheckoutViewModel

    private lateinit var layoutManager: DeliveryMethodsLayoutManager

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
        viewModel.shouldResetLoyaltyFlow = false
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        layoutManager = DeliveryMethodsLayoutManager(this,
                                                     { /*TODO action on footer*/ })
                .apply { initView(viewModel.deliveryMethodsList, viewModel.isSingleMode()) }

        footerView = layoutManager.footerView

    }

    override fun onSupportNavigateUp(): Boolean {
        injector.releaseCheckoutComponent()
        return super.onSupportNavigateUp()
    }

    override fun onResume() {
        super.onResume()
        layoutManager.addOnTabSelectedListener(this)
    }

    override fun onPause() {
        super.onPause()
        layoutManager.removeOnTabSelectedListener(this)
    }

    override fun onBackPressed() {
        injector.releaseCheckoutComponent()
        super.onBackPressed()
    }

    override fun onTabReselected(tab: Tab?) {
        //TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }

    override fun onTabUnselected(tab: Tab?) {
        //TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }

    override fun onTabSelected(tab: Tab?) {
        //TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }

}