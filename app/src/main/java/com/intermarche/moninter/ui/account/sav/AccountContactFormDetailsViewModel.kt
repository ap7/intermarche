package com.intermarche.moninter.ui.account.sav

import androidx.databinding.Observable
import androidx.databinding.Observable.OnPropertyChangedCallback
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.LifecycleObserver
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.sav.ContactFormType
import com.intermarche.moninter.domain.sav.Demand
import com.intermarche.moninter.domain.sav.SavContactFormClient
import com.intermarche.moninter.domain.sav.SavContactFormInformations
import com.intermarche.moninter.domain.sav.SavContactFormRequest
import com.intermarche.moninter.domain.sav.SavContactFormThemeType
import com.intermarche.moninter.domain.sav.SavRepository
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.utils.LocationSource
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.PlacesViewModel
import com.intermarche.moninter.ui.store.GooglePlaceSearch
import com.intermarche.moninter.ui.store.PlaceSearch
import com.intermarche.moninter.utils.DateFormatter
import io.reactivex.Completable
import org.threeten.bp.LocalDate
import java.io.InputStream
import com.intermarche.moninter.utils.capitalize

class AccountContactFormDetailsViewModelFactory(private val savRepository: SavRepository,
                                                private val localStoreRepository: UserLocalStoreRepository,
                                                private val userProfile: UserProfile,
                                                private val googlePlaceSearch: GooglePlaceSearch,
                                                private val locationSource: LocationSource) {
    fun supply(contactFormTypesList: List<ContactFormType>, theme: SavContactFormThemeType) = AccountContactFormDetailsViewModel(savRepository, localStoreRepository, userProfile, googlePlaceSearch, locationSource, contactFormTypesList, theme)
}

class AccountContactFormDetailsViewModel(private val savRepository: SavRepository,
                                         localStoreRepository: UserLocalStoreRepository,
                                         private val userProfile: UserProfile,
                                         placeSearch: PlaceSearch,
                                         locationSource: LocationSource,
                                         private val contactFormTypesList: List<ContactFormType>,
                                         private val theme: SavContactFormThemeType) : PlacesViewModel(placeSearch, locationSource), LifecycleObserver {

    companion object {
        private const val CAPTCHA = "captchaResponse"
    }

    val formType = ObservableField<ContactFormType>()
    val demandType = ObservableField<Demand>()
    var demandValues = ObservableField<List<Pair<Demand, String?>>?>()
    var firstname = ObservableString(userProfile.getAccount()?.firstName ?: "")
    var lastname = ObservableString(userProfile.getAccount()?.lastName ?: "")
    var email = ObservableString(userProfile.getAccount()?.email ?: "")
    var phone = ObservableString(userProfile.getAccount()?.cellPhone ?: userProfile.getAccount()?.phone ?: "")
    var city = ObservableString(localStoreRepository.getLocalStore()?.address?.townLabel ?: "")
    var orderNumber = ObservableString("")
    var fidNumber = ObservableString(userProfile.getAccount()?.loyaltyCard?.cardNumber ?: "")
    var operationName = ObservableString("")
    var productName = ObservableString("")
    var productBarcode = ObservableString("")
    var productBatchNumber = ObservableString("")
    var productExpirationDate = ObservableField<LocalDate>()
    var reason = ObservableString("")
    var fileInputStream = ObservableField<InputStream>()
    var filename = ObservableString("")

    var isFormTypeFilled = ObservableBoolean(false)
    var isDemandFilled = ObservableBoolean(false)
    var isLoggedIn = ObservableBoolean(userProfile.getAccount() != null)

    var uploadFileSectionViewModel = ObservableField<UploadFileSectionViewModel>()

    val isThemeTypeOrderNumber = theme == SavContactFormThemeType.BasktClick || theme == SavContactFormThemeType.Gift
    val isThemeTypeFID = theme == SavContactFormThemeType.Loyalty
    val isThemeTypeOperation = theme == SavContactFormThemeType.Promo
    val isThemeTypeProduct = theme == SavContactFormThemeType.Store || theme == SavContactFormThemeType.Conso

    var getPlacesAutoComplete = true

    fun getContactFormTypeValues(): List<Pair<ContactFormType, String?>> {
        if (contactFormTypesList.size == 1) {
            formType.set(contactFormTypesList.first())
        }
        return contactFormTypesList.map { it to it.name?.capitalize() }
    }

    init {
        formType.addOnPropertyChangedCallback(object : Observable.OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                val demandList = formType.get()?.demandList
                demandValues.set(demandList?.map { it to it.name?.capitalize() })
                if (demandList?.size == 1) {
                    demandType.set(demandList.first())
                }
                isFormTypeFilled.set(formType.get() != null)
            }
        })

        demandType.addOnPropertyChangedCallback(object : Observable.OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                if (!isDemandFilled.get()) {
                    isDemandFilled.set(demandType.get() != null)
                }
            }
        })

        city.addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                if (!getPlacesAutoComplete) {
                    getPlacesAutoComplete = true
                } else {
                    newAutoCompleteQuery(city.get())
                }
            }
        })
    }

    fun sendSavForm(themeName: String?): Completable {
        return savRepository.uploadContactForm(
                SavContactFormRequest(
                        CAPTCHA,
                        themeName,
                        formType.get()?.name,
                        demandType.get()?.name,
                        reason.get(),
                        SavContactFormClient(
                                lastname.get(),
                                firstname.get(),
                                email.get(),
                                phone.get().checkNotEmpty()
                        ),
                        SavContactFormInformations(
                                city.get().checkNotEmpty(),
                                operationName.get().checkNotEmpty(),
                                orderNumber.get().checkNotEmpty(),
                                fidNumber.get().checkNotEmpty(),
                                productName.get().checkNotEmpty(),
                                productBarcode.get().checkNotEmpty(),
                                productBatchNumber.get().checkNotEmpty(),
                                productExpirationDate.get()?.let { DateFormatter.format(it) }.checkNotEmpty()
                        )
                ),
                fileInputStream.get(),
                filename.get())
    }

    override fun newAutoCompleteQuery(text: String): Boolean {
        city.set(text)
        return super.newAutoCompleteQuery(text)
    }

    fun setSecondAddressText(cityText: String) {
        getPlacesAutoComplete = false
        city.set(cityText)

    }

    private fun String?.checkNotEmpty(): String? {
        return if (this?.isBlank() == true) null else this
    }
}
