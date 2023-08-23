package com.intermarche.moninter.ui.favourite

import android.content.Context
import android.content.DialogInterface
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ui.favourite.ShoppingListEditTextDialogFragment.PopupContext.CREATE_LIST
import com.intermarche.moninter.ui.favourite.ShoppingListEditTextDialogFragment.PopupContext.RENAME_LIST
import com.intermarche.moninter.ui.favourite.ShoppingListEditTextDialogViewModel.ShoppingListCreationCallback
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class ShoppingListEditTextDialogFragment : DialogFragment(), ShoppingListCreationCallback {

    @Inject
    lateinit var favouriteListCreationDialogViewModelFactory: FavouriteListCreationDialogViewModelFactory

    @Inject
    lateinit var favouriteListRenamingDialogViewModelFactory: FavouriteListRenamingDialogViewModelFactory
    lateinit var bindings: com.intermarche.moninter.databinding.GeneralLayoutDialogFragmentBinding
    lateinit var popupContext: PopupContext
    lateinit var viewModel: ShoppingListEditTextDialogViewModel
    var product: Product? = null
    var listId: Int = 0

    companion object {
        fun newInstance(
            fragmentManager: FragmentManager,
            popupContext: PopupContext,
            product: Product? = null,
            listId: Int = 0,
        ) = ShoppingListEditTextDialogFragment().apply {
            this.popupContext = popupContext
            this.product = product
            this.listId = listId
        }.show(fragmentManager, this::class.java.simpleName)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        bindings = DataBindingUtil.inflate(
            inflater,
            R.layout.general_layout_dialog_fragment,
            container,
            false,
        )
        return bindings.root
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
        if (context is GeneralFormDialogFragmentListener) {
            listener = context
        }
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }

    override fun onResume() {
        super.onResume()
        dialog?.window?.apply {
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setGravity(Gravity.CENTER)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = when (popupContext) {
            CREATE_LIST -> getViewModel { favouriteListCreationDialogViewModelFactory.supply() }
            RENAME_LIST -> getViewModel { favouriteListRenamingDialogViewModelFactory.supply(listId = listId) }
        }
        bindings.model = viewModel
        viewModel.callback = this
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.callback = null
    }

    override fun closePopup() {
        dismiss()
        if (popupContext == RENAME_LIST) {
            listener?.notifyListAdapter()
        }
    }

    override fun launchChooseBetweenShoppingListsDialog() {
        product?.let { prod ->
            if (isAdded) {
                ChooseBetweenShoppingListsDialogFragment.newInstance(
                    product = prod,
                    fragmentManager = parentFragmentManager,
                )
            }
        } ?: listener?.onSuccessfulListOperation(popupContext)
    }

    override fun showSuccessfulRenamingSnackbar() {
        listener?.onSuccessfulListOperation(popupContext)
    }

    enum class PopupContext {
        RENAME_LIST,
        CREATE_LIST,
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        listener?.notifyListAdapter()
    }

    var listener: GeneralFormDialogFragmentListener? = null

    interface GeneralFormDialogFragmentListener {
        fun onSuccessfulListOperation(popupContext: PopupContext)
        fun notifyListAdapter()
    }
}
