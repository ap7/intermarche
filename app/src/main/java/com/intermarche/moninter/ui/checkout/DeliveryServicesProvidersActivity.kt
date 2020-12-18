package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.trackers.google.CHECKOUT_STEP.PARTNER_CHOICE
import com.intermarche.moninter.databinding.ActivityDeliverySevicesProvidersActivtiyBinding
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.checkout.shipping.CheckoutRecapShippingFragment
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class DeliveryServicesProvidersActivity : CheckoutFlowActivity(R.layout.activity_delivery_sevices_providers_activtiy) {
    override var id: Int? = null
    override var screenNamesList: List<String>? = listOf(DeliveryServicesProvidersActivity::class.java.simpleName)

    companion object {
        fun createIntent(source: Context) = source.intentFor<DeliveryServicesProvidersActivity>()
    }

    @Inject override lateinit var viewModel: CheckoutViewModel

    private lateinit var deliveryServicesProvidersViewModel: DeliveryServicesProvidersViewModel
    override fun injectAndInit(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
    }

    private val biniding by bind<ActivityDeliverySevicesProvidersActivtiyBinding>(R.id.service_provider_root_view)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        deliveryServicesProvidersViewModel = ViewModelProviders.of(this).get(DeliveryServicesProvidersViewModel::class.java)
        biniding.model = deliveryServicesProvidersViewModel
        deliveryServicesProvidersViewModel.setItems(deliveryServiceProviderMetaDataList = viewModel.getDeliveryServicesProvidersMetaDatas(), serviceProviderList = viewModel.getDeliveryServiceProvidersOfSlotPicked(), locationFee = viewModel.getLocationFeeAmount(), volumeFee = viewModel.getVolumeFeeAmount(), shippingExtraCostViewModel = viewModel.getShippingExtraCostViewModel())
        deliveryServicesProvidersViewModel.onDeliveryServiceProviderPicked.observe(this, Observer<String> { chosenPartnerId ->
            viewModel.setDeliveryServiceProviderPicked(chosenPartnerId)
            tagManager.tagEvent(this, appellant = getString(R.string.interaction_choose_partner_click), eventLabel = viewModel.getDeliveryServicesProvidersMetaDatas().firstOrNull { it.idServiceProvider == chosenPartnerId }?.label)
            goTo(CheckoutRecapActivity.createIntent(this, false), DeliveryMethodsActivity.INSTRUCTIONS_REQUEST_CODE)
        })
    }

    override fun onSupportNavigateUp(): Boolean {
        return finish().let { true }
    }

    override fun onResume() {
        tagContext.updateCheckoutStep(PARTNER_CHOICE)
        super.onResume()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (resultCode == CheckoutRecapShippingFragment.SHOULD_LAUNCH_STEP_ONE_REQUEST_CODE) {
            setResult(CheckoutRecapShippingFragment.SHOULD_LAUNCH_STEP_ONE_REQUEST_CODE)
            finish()
        } else {
            super.onActivityResult(requestCode, resultCode, data)
        }
    }

}
