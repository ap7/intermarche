package com.intermarche.moninter.ui.account.management.profile

import androidx.lifecycle.ViewModel
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.domain.account.UpdateProfileInteractor
import io.reactivex.Completable
import org.threeten.bp.LocalDate

class AccountProfileViewModelFactory(private val updateProfileInteractor: UpdateProfileInteractor,
                                     private val userProfile: UserProfile,
                                     private val genders: List<Gender>) {
    fun supply() = AccountProfileViewModel(updateProfileInteractor, userProfile, genders)
}

class AccountProfileViewModel(private val updateProfileInteractor: UpdateProfileInteractor,
                              val userProfile: UserProfile,
                              val genders: List<Gender>) : ViewModel() {

    val form = userProfile.getAccount().let { account ->
        FormModel(isProfessionnal = account?.isPro ?: false,
                  gender = account?.gender,
                  lastName = account?.lastName,
                  firstName = account?.firstName,
                  phone = account?.phone,
                  cellPhone = account?.cellPhone,
                  birthDate = account?.birthDate,
                  companyName = account?.corporation?.companyName,
                  companyId = account?.corporation?.siren,
                  country = account?.address?.country)
    }

    fun updateAccount(removeLoyaltyOnConflict: Boolean = false): Completable {
        return updateProfileInteractor.doUpdate(
                gender = form.gender ?: return missingField("gender"),
                firstName = form.firstName ?: return missingField("firstName"),
                lastName = form.lastName ?: return missingField("lastName"),
                phone = form.phone,
                cellPhone = form.cellPhone,
                birthDate = form.birthDate ?: if (!form.isProfessionnal) return missingField("birthDate") else null,
                companyName = form.companyName,
                siren = form.companyId,
                removeLoyaltyOnConflict = removeLoyaltyOnConflict
        )
    }

    private fun missingField(field: String) = Completable.error(IllegalStateException("Missing field $field !"))

    data class FormModel(var isProfessionnal: Boolean,
                         var gender: Gender? = null,
                         var firstName: String? = null,
                         var lastName: String? = null,
                         var phone: String? = null,
                         var cellPhone: String? = null,
                         var birthDate: LocalDate? = null,
                         var companyName: String? = null,
                         var companyId: String? = null,
                         var country: Account.Country? = null)
}