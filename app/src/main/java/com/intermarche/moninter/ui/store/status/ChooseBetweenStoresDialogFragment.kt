package com.intermarche.moninter.ui.store.status

import android.content.Context
import android.os.Bundle
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.StoreStatusChooseBetweenBinding
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.store.status.ChooseBetweenStoresDialogViewModel.Listener
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class ChooseBetweenStoresDialogFragment : DialogFragment(), Listener {

    companion object {
        private const val ARG_STORES = "ARG_STORES"
        private const val SHOW_LOYALTY_CANNCELED = "show_loyalty_cannceled"

        fun newInstance(stores: List<Store>, shouldShowLoyaltyCanceled: Boolean = false) =
            ChooseBetweenStoresDialogFragment().apply {
                arguments = Bundle().apply {
                    putParcelableArray(ARG_STORES, stores.toTypedArray())
                    putBoolean(SHOW_LOYALTY_CANNCELED, shouldShowLoyaltyCanceled)
                }
                isCancelable = false
            }
    }

    @Inject
    lateinit var factory: ChooseBetweenStoresDialogViewModelFactory
    private lateinit var viewModel: ChooseBetweenStoresDialogViewModel
    private lateinit var binding: StoreStatusChooseBetweenBinding
    var shouldShowLoyaltyCanceled: Boolean = false

    /* ****************************************
     * Lifecycle
     * ****************************************/

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        val themedInflater = LayoutInflater.from(ContextThemeWrapper(context, R.style.AppTheme))
        binding = DataBindingUtil.inflate(
            themedInflater,
            R.layout.store_status_choose_between,
            container,
            false,
        )
        return binding.root
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)

        injector.appComponent().inject(this)

        requiredArguments {
            val stores: Array<Store> = getParcelableArray(ARG_STORES) as Array<Store>
            viewModel = getViewModel { factory.supply(stores) }
            shouldShowLoyaltyCanceled = getBoolean(SHOW_LOYALTY_CANNCELED, false)
        }
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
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
    override fun onStoreChosen(remoteStore: Store?) {
        val baseActivity = activity
        if (baseActivity is BaseActivity) {
            remoteStore?.let {
                Toast.makeText(
                    activity,
                    resources.getString(R.string.selected_store_information, it.fullStoreName),
                    Toast.LENGTH_LONG,
                ).show()
            }
            if (shouldShowLoyaltyCanceled) {
                baseActivity.showLoyaltyCardCanceled()
            }
            baseActivity.shouldAskForCartsMerging()
        }
        dismiss()
    }
}
