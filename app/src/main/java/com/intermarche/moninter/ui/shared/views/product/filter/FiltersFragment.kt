package com.intermarche.moninter.ui.shared.views.product.filter

import android.content.Context
import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class FiltersFragment(
    private val viewModelFactory: FiltersViewModelFactory
) : DialogFragment() {

    @Inject
    lateinit var tagManager: TagManager

    @Inject
    lateinit var tagContext: TagContext

    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
    }

    companion object {
        const val FRAGMENT_TAG = "filters"
        fun show(viewModelFactory: FiltersViewModelFactory, fragmentManager: FragmentManager) {
            val fragment = FiltersFragment(viewModelFactory)
            fragment.show(fragmentManager, FRAGMENT_TAG)
        }
    }

    private val viewModel by viewModels<FiltersViewModel> { viewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.AppTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setContent {
                FiltersScreen(viewModel)
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.singleEvent.observe(this) {
            when (it) {
                FiltersViewModel.SingleEvent.Close -> {
                    dismiss()
                    onCloseFilterFragment()
                }
                FiltersViewModel.SingleEvent.TagSendFilterButtonPressed ->
                    tagManager.sendFilterButtonPressed()
                is FiltersViewModel.SingleEvent.FilterInfoEvent -> {
                    activity?.apply {
                        showAlertDialog {
                            setTitle(it.filterInfo.titleInfo)
                            setMessage(it.filterInfo.descriptionText)
                            setPositiveButton(R.string.close_dialog) { _, _ ->
                            }
                        }
                    }
                }
            }
        }
        viewModel.submitAction(FiltersViewModel.Action.Init)
    }

    private fun onCloseFilterFragment() {
        (activity as? FiltersFragmentListener)?.onDismiss()
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        onCloseFilterFragment()
    }
}

interface FiltersFragmentListener {
    fun onDismiss()
}
