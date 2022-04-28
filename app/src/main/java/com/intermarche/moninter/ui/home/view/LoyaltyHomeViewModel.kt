package com.intermarche.moninter.ui.home.view

import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.getCurrentMonthLabel
import com.intermarche.moninter.app.MonInterApplication.Companion.getQuantityStringI18N
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.domain.home.KeyHomeItems
import com.intermarche.moninter.domain.home.KeyHomeItems.LOYALTY
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.CANCELED
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.NOT_CONNECTED
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.NO_LOYALTY
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.OK
import com.intermarche.moninter.ui.home.HomeItemViewModel

class LoyaltyHomeViewModel(
    override val layout: Int = R.layout.home_loyalty_layout,
    override val variable: Int = BR.model,
    override val keyCustomisation: KeyHomeItems = LOYALTY
) : HomeItemViewModel {
    val hasLoyalty: ObservableBoolean = ObservableBoolean(false)
    val hideLoyalty: ObservableBoolean = ObservableBoolean(true)

    val remainingVisitsCount: ObservableField<Int?> = ObservableField()
    val loyaltyStatusLegacy: ObservableField<String> = ObservableField()
    val loyaltyTitle: ObservableField<String> = ObservableField()
    val loyaltyDescription: ObservableField<String> = ObservableField()
    private val _onLoyaltyClicked: MutableLiveData<Unit> = MutableLiveData()
    val onLoyaltyClicked: LiveData<Unit> = _onLoyaltyClicked
    val hideStatus: ObservableBoolean = ObservableBoolean(true)

    companion object {
        const val DEFAULT_VALUE_NUMBER_VISIT_TO_BONUS = 4
    }

    fun onClick() {
        _onLoyaltyClicked.value = Unit
    }

    private fun getLoyaltyMessageByVisitRemainingOptimFid(remainingVisit: Int): String {
        return when (remainingVisit) {
            0 -> {
                getStringI18N(R.string.home_loyalty_desc_bravo_optim_fid)
            }
            1 -> {
                getStringI18N(R.string.home_loyalty_desc_remaining_one_visit_optim_fid)
            }
            else -> {
                getStringI18N(
                    R.string.home_loyalty_desc_remaining_more_then_one_visit_optim_fid,
                    remainingVisit.toString()
                )
            }
        }
    }

    var numberVisitToBonus = DEFAULT_VALUE_NUMBER_VISIT_TO_BONUS

    private fun remainingVisits(visitsInProgress: Int): Int {
        val remaining = numberVisitToBonus - visitsInProgress
        return if (remaining < 0) 0 else remaining
    }

    fun handleLoyaltyStateOptimFidOn(loyaltyState: LoyaltyState?) {
        if (loyaltyState == null) {
            hasLoyalty.set(false)
            hideLoyalty.set(true)
        } else {
            hideStatus.set(true)
            when (loyaltyState.status) {
                OK -> {
                    loyaltyState.infos?.visitsInProgress?.let {
                        hasLoyalty.set(true)
                        hideLoyalty.set(false)
                        loyaltyTitle.set(
                            getStringI18N(
                                R.string.home_loyltiy_title_optim_fid,
                                getCurrentMonthLabel().lowercase()
                            )
                        )
                        loyaltyDescription.set(
                            getLoyaltyMessageByVisitRemainingOptimFid(
                                remainingVisits(it)
                            )
                        )
                    } ?: kotlin.run {
                        hideLoyalty.set(true)
                    }
                }
                NO_LOYALTY, CANCELED, NOT_CONNECTED -> {
                    hideLoyalty.set(false)
                    hasLoyalty.set(false)
                }
                else -> {
                    hideLoyalty.set(true)
                }
            }
        }
    }

    fun handleLoyaltyStateLegacy(
        loyaltyState: LoyaltyState?,
        firstName: String?,
        shouldShowName: Boolean
    ) {
        if (loyaltyState == null) {
            hasLoyalty.set(false)
            hideLoyalty.set(true)
        } else {
            hideStatus.set(false)

            when (loyaltyState.status) {
                OK -> {
                    hasLoyalty.set(true)
                    hideLoyalty.set(false)
                    val visitsInProgress = loyaltyState.infos?.visitsInProgress
                    if (shouldShowName && firstName != null) {
                        when (visitsInProgress) {
                            0, 1, 2 -> {
                                loyaltyTitle.set(getStringI18N(R.string.home_loyltiy_title))
                                loyaltyDescription.set(
                                    getQuantityStringI18N(
                                        R.plurals.home_loyalty_desc_remaining_visits,
                                        remainingVisits(visitsInProgress),
                                        remainingVisits(visitsInProgress)
                                    )
                                )
                                loyaltyStatusLegacy.set(
                                    getStringI18N(
                                        R.string.home_loyalty_percentage_format,
                                        5
                                    )
                                )
                            }
                            3 -> {
                                loyaltyDescription.set(getStringI18N(R.string.home_loyalty_desc_remaining_one_visit))
                                loyaltyTitle.set(getStringI18N(R.string.home_loyltiy_title))
                                loyaltyStatusLegacy.set(
                                    getStringI18N(
                                        R.string.home_loyalty_percentage_format,
                                        10
                                    )
                                )
                            }
                            else -> {
                                loyaltyTitle.set(
                                    getStringI18N(
                                        R.string.home_loyalty_title_completed_with_name,
                                        firstName
                                    )
                                )
                                loyaltyDescription.set(getStringI18N(R.string.home_loyalty_desc_completed))
                                loyaltyStatusLegacy.set(
                                    getStringI18N(
                                        R.string.home_loyalty_percentage_format,
                                        10
                                    )
                                )
                            }
                        }
                    } else {
                        when (visitsInProgress) {
                            0, 1, 2 -> {
                                loyaltyTitle.set(
                                    getStringI18N(
                                        R.string.home_loyalty_title,
                                        remainingVisits(visitsInProgress)
                                    )
                                )
                                loyaltyDescription.set(getStringI18N(R.string.home_loyalty_desc))
                                loyaltyStatusLegacy.set(
                                    getStringI18N(
                                        R.string.home_loyalty_percentage_format,
                                        5
                                    )
                                )
                            }
                            3 -> {
                                loyaltyTitle.set(getStringI18N(R.string.home_loyalty_title_bravo))
                                loyaltyDescription.set(getStringI18N(R.string.home_loyalty_desc_remaining_one_visit))
                                loyaltyStatusLegacy.set(
                                    getStringI18N(
                                        R.string.home_loyalty_percentage_format,
                                        10
                                    )
                                )
                            }
                            else -> {
                                loyaltyTitle.set(getStringI18N(R.string.home_loyalty_title_bravo))
                                loyaltyDescription.set(getStringI18N(R.string.home_loyalty_desc_completed))
                                loyaltyStatusLegacy.set(
                                    getStringI18N(
                                        R.string.home_loyalty_percentage_format,
                                        10
                                    )
                                )
                            }
                        }
                    }
                }
                NO_LOYALTY, CANCELED, NOT_CONNECTED -> {
                    hideLoyalty.set(false)
                    hasLoyalty.set(false)
                }
                else -> {
                    hideLoyalty.set(true)
                }
            }
        }
    }
}
