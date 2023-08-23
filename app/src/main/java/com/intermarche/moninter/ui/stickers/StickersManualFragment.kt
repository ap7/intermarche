package com.intermarche.moninter.ui.stickers

import android.os.Bundle
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.StickersManualFragmentBinding

class StickersManualFragment : DialogFragment() {
    private lateinit var binding: StickersManualFragmentBinding

    private val parentViewModel by activityViewModels<StickersViewModel>()
    private val viewModel by viewModels<StickersManualViewModel> { parentViewModel.childrenViewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.AppTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        val contextThemeWrapper =
            ContextThemeWrapper(activity, R.style.AppTheme)
        binding = StickersManualFragmentBinding.inflate(
            inflater.cloneInContext(contextThemeWrapper),
            container,
            false,
        )
        binding.model = viewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.root.findViewById<Toolbar>(R.id.toolbar).apply {
            setTitle(viewModel.title)
            setNavigationIcon(viewModel.actionIcon)
            setNavigationOnClickListener { viewModel.onClickClose() }
        }

        viewModel.actionDismiss.observe(viewLifecycleOwner, Observer { if (it) dismiss() })
    }
}
