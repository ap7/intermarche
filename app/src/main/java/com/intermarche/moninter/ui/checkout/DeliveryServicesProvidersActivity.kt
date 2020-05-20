package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.os.Bundle
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ActivityDeliverySevicesProvidersActivtiyBinding
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProvider
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProviderMetaData
import com.intermarche.moninter.domain.store.delivery.Fee.Type.LOCATION
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.checkout.DeliveryMethodsActivity.Companion
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class DeliveryServicesProvidersActivity : CheckoutFlowActivity(R.layout.activity_delivery_sevices_providers_activtiy) {
    companion object {
        fun createIntent(source: Context) = source.intentFor<DeliveryServicesProvidersActivity>()
    }

    @Inject override lateinit var viewModel: CheckoutViewModel

    private lateinit var deliveryServicesProvidersViewModel: DeliveryServicesProvidersViewModel
    override fun injectAndInit(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
    }

    override var id: Int? = null
    override var screenNamesList: List<String>? = null

    private val biniding by bind<ActivityDeliverySevicesProvidersActivtiyBinding>(R.id.service_provider_root_view)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        deliveryServicesProvidersViewModel = ViewModelProviders.of(this).get(DeliveryServicesProvidersViewModel::class.java)
        biniding.model=deliveryServicesProvidersViewModel
        deliveryServicesProvidersViewModel.setItems(deliveryServiceProviderMetaDataList = viewModel.getDeliveryServicesProvidersMetaDatas(), serviceProviderList = viewModel.getDeliveryServiceProvidersOfSlotPicked(),locationFee = viewModel.getLocationFeeAmount(),volumeFee = viewModel.getVolumeFeeAmount())
        deliveryServicesProvidersViewModel.onDeliveryServiceProviderPicked.observe(this, Observer<String> {
            viewModel.setDeliveryServiceProviderPicked(it)
            goTo(CheckoutRecapActivity.createIntent(this,false), DeliveryMethodsActivity.INSTRUCTIONS_REQUEST_CODE)

        })
    }
    override fun onSupportNavigateUp(): Boolean {
         return finish().let { true }
    }


}
