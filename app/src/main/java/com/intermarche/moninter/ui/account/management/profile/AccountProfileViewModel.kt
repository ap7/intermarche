package com.intermarche.moninter.ui.account.management.profile

import androidx.lifecycle.ViewModel
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.domain.account.UpdateProfileInteractor
import com.intermarche.moninter.isFrFlavor
import io.reactivex.Completable
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.threeten.bp.LocalDate

class AccountProfileViewModelFactory(
    private val updateProfileInteractor: UpdateProfileInteractor,
    private val userProfile: UserProfile,
    private val genders: List<Gender>,
) {
    fun supply() = AccountProfileViewModel(updateProfileInteractor, userProfile, genders)
}

class AccountProfileViewModel(
    private val updateProfileInteractor: UpdateProfileInteractor,
    val userProfile: UserProfile,
    val genders: List<Gender>,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    lateinit var form: FormModel

    suspend fun initForm() {
        withContext(backgroundDispatcher) {
            userProfile.getAccount().let { account ->
                form = FormModel(
                    isProfessionnal = account?.isPro ?: false,
                    gender = account?.gender,
                    lastName = account?.lastName,
                    firstName = account?.firstName,
                    phone = account?.phone,
                    cellPhone = account?.cellPhone,
                    birthDate = account?.birthDate,
                    companyName = account?.corporation?.companyName,
                    companyId = account?.corporation?.companyId,
                    country = account?.address?.country,
                    nif = account?.nif,
                    hasLoyaltyCard = account?.loyaltyCard != null,
                    isNifEnabled = if (account?.nif == null) {
                        true
                    } else {
                        !account.verifiedClient
                    },
                    isNifRequired = account?.isPro ?: false,
                )
            }
        }
    }

    fun updateAccount(removeLoyaltyOnConflict: Boolean = false): Completable {
        return updateProfileInteractor.doUpdate(
            lastName = form.lastName,
            firstName = form.firstName,
            gender = form.gender ?: return missingField("gender"),
            phone = form.phone,
            cellPhone = form.cellPhone,
            birthDate = form.birthDate
                ?: if (!form.isProfessionnal) return missingField("birthDate") else null,
            companyName = form.companyName,
            companyId = if (isFrFlavor()) form.companyId else null,
            removeLoyaltyOnConflict = removeLoyaltyOnConflict,
            nif = form.nif.takeIf { it?.isNotBlank() ?: false },
        )
    }

    private fun missingField(field: String) =
        Completable.error(IllegalStateException("Missing field $field !"))

    data class FormModel(
        var isProfessionnal: Boolean,
        var gender: Gender? = null,
        var firstName: String? = null,
        var lastName: String? = null,
        var phone: String? = null,
        var cellPhone: String? = null,
        var birthDate: LocalDate? = null,
        var companyName: String? = null,
        var companyId: String? = null,
        var country: Account.Country? = null,
        var nif: String? = null,
        val hasLoyaltyCard: Boolean? = false,
        val isNifEnabled: Boolean = true,
        val isNifRequired: Boolean = false,
    )
}
