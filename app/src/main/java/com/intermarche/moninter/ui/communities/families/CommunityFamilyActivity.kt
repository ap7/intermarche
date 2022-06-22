package com.intermarche.moninter.ui.communities.families

import android.app.DatePickerDialog
import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.communities.families.attachment.CommunityFamilyAttachmentActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.showDatePicker
import com.intermarche.moninter.utils.toEpochMilli
import javax.inject.Inject

class CommunityFamilyActivity :
    NavigableActivity(R.layout.generic_activity_nocart_compose, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<CommunityFamilyActivity>()
    }

    @Inject
    lateinit var viewModelFactory: CommunityFamilyViewModelFactory
    private val viewModel by viewModels<CommunityFamilyViewModel> { viewModelFactory }

    private var datePickerDialog: DatePickerDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            MonInterTheme {
                CommunityFamilyScreen(viewModel, listenerAction)
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return if (item.itemId == android.R.id.home) {
            onBackPressed()
            true
        } else super.onOptionsItemSelected(item)
    }

    override fun onBackPressed() {
        if (viewModel.isEditingChild()) {
            viewModel.resetEditing()
        } else {
            super.onBackPressed()
        }
    }

    private val listenerAction: (action: CommunityFamilyAction) -> Unit = {
        when (it) {
            is CommunityFamilyAction.EditChild -> {
                viewModel.editChild(it.index)
            }
            is CommunityFamilyAction.DisplayDate -> {
                datePickerDialog = showDatePicker(
                    listener,
                    hintDate = viewModel.getHintDateForDialog(),
                    maxDate = viewModel.maxDatePicker.toEpochMilli()
                )
            }
            CommunityFamilyAction.ValidEditChild -> {
                viewModel.validChildEdit()
            }
            is CommunityFamilyAction.UpdateChildFirstname -> {
                viewModel.updateFirstName(it.value)
            }
            is CommunityFamilyAction.UpdateChildName -> {
                viewModel.updateName(it.value)
            }
            is CommunityFamilyAction.AddChild -> {
                viewModel.addChild()
            }
            CommunityFamilyAction.ValidChildren -> {
                if (!viewModel.hasErrors()) {
                    goTo(
                        CommunityFamilyAttachmentActivity
                            .createIntent(this, viewModel.getDataForAttachment())
                    )
                }
            }
            is CommunityFamilyAction.DeleteChild -> {
                viewModel.deleteChild(it.index)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        datePickerDialog?.dismiss()
        datePickerDialog = null
    }

    val listener = DatePickerDialog.OnDateSetListener { _, year, monthOfYear, dayOfMonth ->
        viewModel.updateBirthDate(year, monthOfYear, dayOfMonth)
    }
}

sealed class CommunityFamilyAction {
    object AddChild : CommunityFamilyAction()
    class EditChild(val index: Int) : CommunityFamilyAction()
    class DeleteChild(val index: Int) : CommunityFamilyAction()
    object ValidChildren : CommunityFamilyAction()
    class UpdateChildName(val value: String) : CommunityFamilyAction()
    class UpdateChildFirstname(val value: String) : CommunityFamilyAction()
    object DisplayDate : CommunityFamilyAction()
    object ValidEditChild : CommunityFamilyAction()
}
