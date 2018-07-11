package com.intermarche.moninter.ui.store.status

import android.content.Context
import android.databinding.DataBindingUtil
import android.os.Bundle
import android.support.v4.app.DialogFragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.StoreStatusChooseBetweenBinding
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ui.store.status.ChooseBetweenStoresDialogViewModel.Listener
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class ChooseBetweenStoresDialogFragment : DialogFragment(), Listener {

    companion object {
        private const val ARG_STORES = "ARG_STORES"

        fun newInstance(vararg stores: Store) = ChooseBetweenStoresDialogFragment().apply {
            arguments = Bundle().apply {
                putParcelableArray(ARG_STORES, stores)
            }
        }
    }

    @Inject lateinit var factory: ChooseBetweenStoresDialogViewModelFactory
    private lateinit var viewModel: ChooseBetweenStoresDialogViewModel
    private lateinit var binding: StoreStatusChooseBetweenBinding

    /* ****************************************
     * Lifecycle
     * ****************************************/

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.store_status_choose_between, container, false)
        return binding.root
    }

    override fun onAttach(context: Context?) {
        super.onAttach(context)

        injector.appComponent().inject(this)

        val stores: Array<Store> = arguments.getParcelableArray(ARG_STORES) as Array<Store>
        viewModel = getViewModel { factory.supply(stores) }
        binding.model = viewModel
    }

    override fun onStart() {
        super.onStart()
        viewModel.listener = this
    }

    override fun onStop() {
        super.onStop()
        viewModel.listener = null
    }

    /* ****************************************
     * Handling viewModel callbacks
     * ****************************************/

    override fun onStoreChosen() {
        dismiss()
    }

}

