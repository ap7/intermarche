package com.intermarche.moninter.ui.stickers

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.StickersShareActivityBinding
import com.intermarche.moninter.domain.stickers.StickersOperation
import com.intermarche.moninter.system.event.EventObserver
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.BaseBarCodeScannerActivity
import com.intermarche.moninter.ui.account.loyalty.SimpleBarCodeScannerActivity
import com.intermarche.moninter.ui.shared.views.getDrawableRightOnTouchListener
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class ShareStickersActivity : BaseActivity(R.layout.stickers_share_activity) {

    companion object {
        const val ARG_RESULT_MESSAGE = "result_message"
        private const val REQUEST_CODE_SCAN = 1001
        private const val ARG_OPERATION = "x-operation"
        fun createIntent(source: Activity, operation: StickersOperation) =
            source.intentFor<ShareStickersActivity>().apply {
                putExtra(ARG_OPERATION, operation)
            }
    }

    private lateinit var binding: StickersShareActivityBinding

    @Inject
    lateinit var viewModelFactory: ShareStickersViewModelFactoryBuilder
    private val viewModel: ShareStickersViewModel by viewModels {
        viewModelFactory.build(intent.getParcelableExtra(ARG_OPERATION))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        binding = StickersShareActivityBinding.bind(findViewById(R.id.root))
        initToolbar()
        displayUpAsBack(true)
        supportActionBar?.setHomeAsUpIndicator(R.drawable.ic_close)

        binding.lifecycleOwner = this
        binding.model = viewModel

        binding.recipientFidEdittext.apply {
            setOnTouchListener(getDrawableRightOnTouchListener(::startBarcodeScanner))
        }

        viewModel.actionFinishSuccess.observe(
            this,
            EventObserver { (stringRes, arg) ->
                tagManager.tagEvent(
                    this,
                    getString(R.string.interaction_stickers_share_done),
                    getString(R.string.event_label_succes)
                )
                val intent = Intent()
                intent.putExtra(ARG_RESULT_MESSAGE, getString(stringRes, arg))
                setResult(RESULT_OK, intent)
                finish()
            }
        )

        viewModel.actionFinishError.observe(
            this,
            EventObserver { stringRes ->
                val intent = Intent()
                intent.putExtra(ARG_RESULT_MESSAGE, getString(stringRes))
                setResult(RESULT_CANCELED, intent)
                finish()
            }
        )

        viewModel.error.observe(
            this,
            EventObserver { (stringRes, arg) ->
                if (stringRes == R.string.stickers_share_error_quantity_exceeded) {
                    tagManager.tagEvent(
                        this,
                        getString(R.string.interaction_stickers_share_done),
                        getString(R.string.event_label_fail)
                    )
                }
                displaySnackbar(getString(stringRes, arg))
            }
        )
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            REQUEST_CODE_SCAN ->
                if (resultCode == RESULT_OK &&
                    data?.hasExtra(BaseBarCodeScannerActivity.EXTRA_BARCODE) == true
                ) {
                    viewModel.recipientCardNumber.value =
                        data.getStringExtra(BaseBarCodeScannerActivity.EXTRA_BARCODE)
                }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.getItemId()) {
            android.R.id.home -> {
                hideKeyboard(null)
                onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun startBarcodeScanner() {
        goTo(
            SimpleBarCodeScannerActivity.createIntent(
                this,
                getString(R.string.stickers_share_scan_recipient_card)
            ),
            REQUEST_CODE_SCAN
        )
    }
}
