package com.intermarche.moninter.ui.account.sav

import android.content.Context
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountSavContactFormThemesLayoutBinding
import com.intermarche.moninter.domain.sav.ContactFormTheme
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.toJavaArrayList
import javax.inject.Inject

class AccountContactFormThemesActivity :
    NavigableActivity(R.layout.account_sav_contact_form_themes_layout, Type.ACCOUNT) {
    companion object {
        const val UNDER_CONTACT_FORM_THEMES_EXTRAS_KEY = "UNDER_CONTACT_FORM_THEMES_EXTRAS_KEY"
        fun createIntent(source: Context) = source.intentFor<AccountContactFormThemesActivity>()

        fun createIntent(source: Context, underThemesList: List<ContactFormTheme>) =
            source.intentFor<AccountContactFormThemesActivity>().apply {
                putParcelableArrayListExtra(
                    UNDER_CONTACT_FORM_THEMES_EXTRAS_KEY,
                    underThemesList.toJavaArrayList()
                )
            }
    }

    private var underThemesListExtra: ArrayList<ContactFormTheme>? = null

    @Inject
    lateinit var factory: AccountSavContactFormThemesViewModelFactory

    lateinit var viewModel: AccountSavContactFormThemesViewModel

    private val binding by bind<AccountSavContactFormThemesLayoutBinding>(R.id.account_sav_contact_form_layout)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar?.setNavigationOnClickListener { onBackPressed() }
        underThemesListExtra =
            this.intent.getParcelableArrayListExtra(UNDER_CONTACT_FORM_THEMES_EXTRAS_KEY)
        viewModel = getViewModel {
            factory.supply(underThemesList = underThemesListExtra, onSavContactFormThemeClick = {
                tagManager.tagEvent(
                    this,
                    getString(R.string.interaction_help_select_theme),
                    it.name
                )
                it.url?.let { url ->
                    openCustomTab(url)
                } ?: kotlin.run {
                    it.underThemesList?.let { underThemesList ->
                        goTo(createIntent(this, underThemesList))
                    } ?: it.contactTypeList?.let { contactFormTypeList ->
                        goTo(
                            AccountContactFormDetailsActivity.createIntent(
                                this,
                                contactFormTypeList,
                                it.name,
                                it.pictogramName
                            )
                        )
                    }
                }
            })
        }
        binding.model = viewModel
    }
}
