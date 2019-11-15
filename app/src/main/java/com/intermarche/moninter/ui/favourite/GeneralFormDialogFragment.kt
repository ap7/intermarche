package com.intermarche.moninter.ui.favourite

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.favourite.GeneralFormDialogFragment.PopupContext.CREATE_LIST
import com.intermarche.moninter.ui.favourite.GeneralFormDialogFragment.PopupContext.RENAME_LIST
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class GeneralFormDialogFragment : DialogFragment() {

    @Inject lateinit var favouriteListCreationDialogViewModelFactory: FavouriteListCreationDialogViewModelFactory
    lateinit var bindings: com.intermarche.moninter.databinding.GeneralLayoutDialogFragmentBinding
    lateinit var popupContext: PopupContext


    companion object {
        fun newInstance(fragmentManager: FragmentManager, popupContext: PopupContext) = GeneralFormDialogFragment().apply {
            this.popupContext = popupContext
        }.show(fragmentManager, this::class.java.simpleName)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        bindings = DataBindingUtil.inflate(inflater, R.layout.general_layout_dialog_fragment, container, false)
        return bindings.root
    }

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        injector.appComponent().inject(this)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindings.model = when (popupContext) {
            CREATE_LIST -> getViewModel { favouriteListCreationDialogViewModelFactory.supply() }
            RENAME_LIST -> getViewModel { favouriteListCreationDialogViewModelFactory.supply() }
        }
    }

    enum class PopupContext {
        RENAME_LIST,
        CREATE_LIST
    }
}