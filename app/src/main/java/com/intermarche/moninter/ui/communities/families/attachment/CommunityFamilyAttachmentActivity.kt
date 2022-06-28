package com.intermarche.moninter.ui.communities.families.attachment

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.lifecycleScope
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.community.CommunityFamilyChild
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyTosActivity
import com.intermarche.moninter.ui.communities.CommunitiesActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class CommunityFamilyAttachmentActivity :
    NavigableActivity(R.layout.generic_activity_nocart_compose, Type.ACCOUNT) {

    companion object {
        const val MIME_ACCEPTED_JPG = "image/jpg"
        const val MIME_ACCEPTED_JPEG = "image/jpeg"
        const val MIME_ACCEPTED_GIF = "image/gif"
        const val MIME_ACCEPTED_PNG = "image/png"
        const val MIME_ACCEPTED_PDF = "application/pdf"
        const val TYPE_ACCEPTED_ALL = "*/*"
        const val REQUEST_CODE_FILE = 42
        const val INTENT_KEY_CHILDREN = "intent_children"

        fun createIntent(source: Context, children: List<CommunityFamilyChild>) =
            source.intentFor<CommunityFamilyAttachmentActivity>().apply {
                putParcelableArrayListExtra(INTENT_KEY_CHILDREN, ArrayList(children))
            }
    }

    @Inject
    lateinit var viewModelFactory: CommunityFamilyAttachmentViewModelFactory
    private val viewModel by viewModels<CommunityFamilyAttachmentViewModel> { viewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            MonInterTheme {
                CommunityFamilyAttachmentActivity(viewModel, listenerAction)
            }
        }
        viewModel.storeChildren(
            intent.getParcelableArrayListExtra<CommunityFamilyChild>(
                INTENT_KEY_CHILDREN
            )
        )

        lifecycleScope.launchWhenStarted {
            viewModel.singleEvent.collect {
                if (it is SubscriptionEvent.SubscriptionFailure) {
                    displaySnackbar(it.errorMessage)
                } else {
                    goTo(CommunitiesActivity.createIntent(this@CommunityFamilyAttachmentActivity))
                }
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return if (item.itemId == android.R.id.home) {
            onBackPressed()
            true
        } else super.onOptionsItemSelected(item)
    }

    private val listenerAction: (action: CommunityFamilyAttachmentAction) -> Unit = {
        when (it) {
            CommunityFamilyAttachmentAction.AddAttachment -> {
                addAttachment()
            }
            is CommunityFamilyAttachmentAction.DeleteAttachment -> {
                viewModel.deleteAttachment(it.pos)
            }
            is CommunityFamilyAttachmentAction.SeeAttachment -> {
                openFile(viewModel.getAttachment(it.pos))
            }
            CommunityFamilyAttachmentAction.ValidateAttachments -> {
                viewModel.validateSubscription()
            }
            CommunityFamilyAttachmentAction.DownloadExample -> {
            }
            CommunityFamilyAttachmentAction.SeeCGU -> {
                goTo(LoyaltyTosActivity.createIntent(this, true))
            }
        }
    }

    private fun addAttachment() {
        val mimeTypes =
            arrayOf(
                MIME_ACCEPTED_JPG, MIME_ACCEPTED_GIF, MIME_ACCEPTED_JPEG,
                MIME_ACCEPTED_PNG, MIME_ACCEPTED_PDF
            )
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = TYPE_ACCEPTED_ALL
            putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes)
        }
        startActivityForResult(intent, REQUEST_CODE_FILE)
    }

    private fun openFile(uri: Uri) {
        val mime = contentResolver.getType(uri)
        val intent = Intent()
        intent.action = Intent.ACTION_VIEW
        intent.setDataAndType(uri, mime)
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        startActivity(intent)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, resultData: Intent?) {
        if (requestCode == REQUEST_CODE_FILE) {
            resultData?.data?.let { uri ->
                viewModel.addAttachment(
                    uri,
                    contentResolver.query(uri, null, null, null, null, null),
                    contentResolver.openInputStream(uri)
                )
            }
        }
    }
}

sealed class CommunityFamilyAttachmentAction {
    object AddAttachment : CommunityFamilyAttachmentAction()
    object ValidateAttachments : CommunityFamilyAttachmentAction()
    object DownloadExample : CommunityFamilyAttachmentAction()
    object SeeCGU : CommunityFamilyAttachmentAction()
    class DeleteAttachment(val pos: Int) : CommunityFamilyAttachmentAction()
    class SeeAttachment(val pos: Int) : CommunityFamilyAttachmentAction()
}
