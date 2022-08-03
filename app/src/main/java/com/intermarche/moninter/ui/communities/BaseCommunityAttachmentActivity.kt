package com.intermarche.moninter.ui.communities

import android.app.Activity
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.utils.MIME_ACCEPTED_GIF
import com.intermarche.moninter.utils.MIME_ACCEPTED_JPEG
import com.intermarche.moninter.utils.MIME_ACCEPTED_JPG
import com.intermarche.moninter.utils.MIME_ACCEPTED_PDF
import com.intermarche.moninter.utils.MIME_ACCEPTED_PNG
import com.intermarche.moninter.utils.TYPE_ACCEPTED_ALL
import com.intermarche.moninter.utils.chooseAndOpenDocument

abstract class BaseCommunityAttachmentActivity :
    NavigableActivity(R.layout.generic_activity_nocart_compose, Type.ACCOUNT) {

    companion object {
        const val INTENT_KEY_CHILDREN = "intent_children"
    }

    abstract fun getBaseCommunityAttachmentViewModel(): BaseCommunityAttachmentViewModel

    private val getFilesResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.data?.let {
                    getBaseCommunityAttachmentViewModel().addAttachment(
                        it,
                        contentResolver.query(it, null, null, null, null, null),
                        contentResolver.openInputStream(it)
                    )
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return if (item.itemId == android.R.id.home) {
            onBackPressed()
            true
        } else super.onOptionsItemSelected(item)
    }

    protected fun addAttachment() {
        chooseAndOpenDocument(
            getFilesResult,
            TYPE_ACCEPTED_ALL,
            arrayOf(
                MIME_ACCEPTED_JPG, MIME_ACCEPTED_GIF, MIME_ACCEPTED_JPEG,
                MIME_ACCEPTED_PNG, MIME_ACCEPTED_PDF
            )
        )
    }
}
