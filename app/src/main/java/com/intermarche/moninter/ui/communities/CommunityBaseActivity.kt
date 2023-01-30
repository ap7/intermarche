package com.intermarche.moninter.ui.communities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_COMMUNITIES_BABY_UNSUB
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_COMMUNITIES_BUDGET_UNSUB
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_COMMUNITIES_FAM_UNSUB
import com.intermarche.moninter.domain.community.CommunityFamilyUseCase.Companion.COMMUNITY_TYPE_BABY
import com.intermarche.moninter.domain.community.CommunityFamilyUseCase.Companion.COMMUNITY_TYPE_BUDGET
import com.intermarche.moninter.domain.community.CommunityFamilyUseCase.Companion.COMMUNITY_TYPE_FAMILY
import com.intermarche.moninter.domain.community.CommunityStatus
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.MIME_ACCEPTED_GIF
import com.intermarche.moninter.utils.MIME_ACCEPTED_JPEG
import com.intermarche.moninter.utils.MIME_ACCEPTED_JPG
import com.intermarche.moninter.utils.MIME_ACCEPTED_PDF
import com.intermarche.moninter.utils.MIME_ACCEPTED_PNG
import com.intermarche.moninter.utils.TYPE_ACCEPTED_ALL
import com.intermarche.moninter.utils.chooseAndOpenDocument

abstract class CommunityBaseActivity :
    NavigableActivity(R.layout.generic_activity_nocart_compose, Type.ACCOUNT) {

    companion object {
        const val INTENT_KEY_CHILDREN = "intent_children"
        const val KEY_TYPE_SUBSCRIPTION = "KEY_TYPE_SUBSCRIPTION"
        const val KEY_STATUS_SUBSCRIPTION = "KEY_STATUS_SUBSCRIPTION"
        const val COMMUNITIES_CANCELLATION_SUCCESS_CODE = 10
        const val COMMUNITIES_SUBSCRIPTION_SUCCESS_CODE = 20
        const val COMMUNITIES_INTERACTION_FAMILY = "familles_nombreuses"
        const val COMMUNITIES_INTERACTION_BABY = "bebes"
        const val COMMUNITIES_INTERACTION_BUDGET = "petits_budgets"
    }

    abstract fun getBaseCommunityViewModel(): CommunityBaseViewModel

    open fun getCancelCommunityType() = COMMUNITY_TYPE_FAMILY
    open fun getTrackingCommunityType() = COMMUNITIES_INTERACTION_FAMILY

    private val getFilesResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.data?.let {
                    getBaseCommunityViewModel().addAttachment(
                        it,
                        contentResolver.query(it, null, null, null, null, null),
                        contentResolver.openInputStream(it)
                    )
                }
            }
        }

    private var status: CommunityStatus = CommunityStatus.INCONNU

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        status = (intent.getSerializableExtra(KEY_STATUS_SUBSCRIPTION) as CommunityStatus?)
            ?: CommunityStatus.INCONNU
        invalidateOptionsMenu()
        getBaseCommunityViewModel().communityCancelation.observe(this) {
            setResult(RESULT_OK, Intent().apply { putExtra(KEY_TYPE_SUBSCRIPTION, it.second) })
            finish()
        }
    }

    fun updateStatus(newStatus: CommunityStatus) {
        status = newStatus
        invalidateOptionsMenu()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        if (status == CommunityStatus.VALIDE || status == CommunityStatus.ARRIVE_A_EXPIRATION) {
            menuInflater.inflate(R.menu.community_unsubscribe_menu, menu)
        }
        return super.onCreateOptionsMenu(menu)
    }

    private fun showCancelationDialog() {
        dialog?.dismiss()
        dialog = showAlertDialog {
            val communityType = getCancelCommunityType()
            val wording = when (communityType) {
                COMMUNITY_TYPE_BABY -> R.string.community_status_unsubscribe_title_baby
                COMMUNITY_TYPE_BUDGET -> R.string.community_status_unsubscribe_title_budget
                else -> R.string.community_status_unsubscribe_title_family
            }
            setTitle(wording)
            setMessage(R.string.community_status_unsubscribe_message)
            setPositiveButton(R.string.community_status_unsubscribe_text) { dialog, _ ->
                getBaseCommunityViewModel().cancelCommunity(getCancelCommunityType())
                val trackingView = when (communityType) {
                    COMMUNITY_TYPE_BABY -> SCREEN_COMMUNITIES_BABY_UNSUB
                    COMMUNITY_TYPE_BUDGET -> SCREEN_COMMUNITIES_BUDGET_UNSUB
                    else -> SCREEN_COMMUNITIES_FAM_UNSUB
                }
                tagManager.tagScreenView(trackingView)
                tagManager.tagEvent(
                    getString(R.string.interaction_communities_unsubscribe_ok),
                    getTrackingCommunityType()
                )
                dialog.dismiss()
            }
            setNegativeButton(R.string.cancel) { dialog, _ ->
                tagManager.tagEvent(
                    getString(R.string.interaction_communities_unsubscribe_cancel),
                    getTrackingCommunityType()
                )
                dialog.dismiss()
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }
            R.id.account_menu_unsubscribe -> {
                showCancelationDialog()
                true
            }
            else -> {
                super.onOptionsItemSelected(item)
            }
        }
    }

    protected fun addAttachment() {
        tagManager.tagEvent(
            getString(R.string.interaction_communities_file),
            getTrackingCommunityType()
        )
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
