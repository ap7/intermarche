package com.intermarche.moninter.ui.store.status

import android.os.Bundle
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.DialogFragment
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorActivityResultContract
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorLauncherParams
import com.intermarche.moninter.utils.goTo

class GotoStoreLocatorDialogFragment : DialogFragment() {
    companion object {
        fun newInstance() = GotoStoreLocatorDialogFragment()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        val contextThemeWrapper =
            ContextThemeWrapper(activity, R.style.AppTheme)
        return inflater.cloneInContext(contextThemeWrapper)
            .inflate(R.layout.store_status_goto_locator_dialog, container, false)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isCancelable = false
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        view?.findViewById<Button>(R.id.goto_store_locator)?.setOnClickListener {
            gotoStoreLocator()
        }
    }

    private fun gotoStoreLocator() {
        val context = context
        if (isAdded && context != null) {
            goTo(
                StoreLocatorActivityResultContract().createIntent(
                    context,
                    StoreLocatorLauncherParams(StoreType.DRIVE),
                ),
            )
        }
        dismiss()
    }
}
