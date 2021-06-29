package com.intermarche.moninter.ui.recap

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ActivityRecapDeliveryDetailsBinding
import com.intermarche.moninter.system.event.EventObserver
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.checkout.CheckoutFlowActivity
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
import com.intermarche.moninter.ui.checkout.shipping.CheckoutRecapShippingFragment
import com.intermarche.moninter.ui.checkout.shipping.CheckoutRecapShippingFragment.Companion.SHOULD_LAUNCH_STEP_ONE_REQUEST_CODE
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject


class RecapDeliveryDetailsActivity : CheckoutFlowActivity(R.layout.activity_recap_delivery_details) {

    override var id: Int? = null
    override var screenNamesList: List<String>? = null

    //No need for this model
    @Inject
    override lateinit var viewModel: CheckoutViewModel

    @Inject lateinit var viewModelFactory: RecapDeliveryViewModelFactory
    lateinit var recapDeliveryViewModel: RecapDeliveryViewModel

    private val bindings by bind<ActivityRecapDeliveryDetailsBinding>(R.id.recap_delivery_details_activity)

    companion object {
        fun createIntent(source: Context) = source.intentFor<RecapDeliveryDetailsActivity>()
    }

    override fun injectAndInit(savedInstanceState: Bundle?) {

        injector.checkoutComponent().inject(this)

        displayUpAsBack(true)
        toolbar?.setNavigationOnClickListener { handleBack() }

        recapDeliveryViewModel = getViewModel {
            viewModelFactory.supply()
        }

        bindings.model = recapDeliveryViewModel
        bindings.lifecycleOwner = this

        setupActions()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (resultCode == SHOULD_LAUNCH_STEP_ONE_REQUEST_CODE) {
            setResult(SHOULD_LAUNCH_STEP_ONE_REQUEST_CODE)
            finish()
        } else {
            super.onActivityResult(requestCode, resultCode, data)
        }
    }

    private fun setupActions() {
        recapDeliveryViewModel.actionNext.observe(this, EventObserver {
            onNext()
            if (!it) {
                finish()
            }
        })
    }

    fun onNext() {
        goTo(RecapAddressActivity.createIntent(this), 1)
    }

}