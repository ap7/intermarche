package com.intermarche.moninter.ui.store.status

import android.os.Bundle
import android.support.v4.app.DialogFragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType.DRIVE
import kotlinx.android.synthetic.main.store_status_goto_locator_dialog.*

class GotoStoreLocatorDialogFragment : DialogFragment() {
    companion object {
        fun newInstance() = GotoStoreLocatorDialogFragment()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.store_status_goto_locator_dialog, container, false)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isCancelable = false
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        goto_store_locator.setOnClickListener {
            gotoStoreLocator()
        }
    }

    private fun gotoStoreLocator() {
        startActivity(StoreLocatorActivity.createIntent(context, DRIVE))
        dismiss()
    }
}