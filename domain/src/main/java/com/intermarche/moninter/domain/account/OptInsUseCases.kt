package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.Account.OptOuts
import com.intermarche.moninter.domain.account.Account.Optins
import io.reactivex.Completable
import io.reactivex.Single
import timber.log.Timber

class GetOptInsUseCase(
    private val accountService: AccountService,
    private val newsletterService: NewsletterService,
    private val onlinePreferences: OnlinePreferences
) {

    fun get(force: Boolean = false): Single<OptinStatus> {

        // Prepare "get account optins" from local data or remote WS, depending on context
        val account = onlinePreferences.getAccount()

        val getAccountOptinsOptous = when {
            // Account is absent from disk or user requested explicit force
            force || account == null -> {
                val authProfile = onlinePreferences.getAuthProfile()
                    ?: return Single.error(IllegalStateException("Auth profile should be present at that point"))
                accountService.fetchAccount(authProfile.accountId)
            }

            // Account is present on disk and force is not requested
            else -> Single.just(account)
        }.map {
            val optins = it.optins ?: Optins(
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null
            )
            val optouts = it.optOuts ?: OptOuts(null, null, null)
            Pair(optins, optouts)
        }

        // Prepare get newsletter
        val getNewsletter = newsletterService.getNewsletterOptions(force)

        // Zip both calls and map to OptinStatus
        return getAccountOptinsOptous
            .flatMap { accountOptinsOptouts ->
                getNewsletter.onErrorResumeNext {
                    Timber.w(it)
                    when {
                        accountOptinsOptouts.first.email != true -> Single.just(
                            NewsletterOptions(
                                null,
                                null,
                                null,
                                null
                            )
                        )
                        else -> Single.error(it)
                    }
                }.map {
                    OptinStatus(
                        accountOptins = accountOptinsOptouts.first,
                        accountOptOuts = accountOptinsOptouts.second,
                        newsletterOptions = it
                    )
                }
            }
    }
}

class UpdateOptInsUseCase(
    private val accountService: AccountService,
    private val newsletterService: NewsletterService,
    private val onlinePreferences: OnlinePreferences
) {

    fun set(status: OptinStatus): Completable {
        val account = onlinePreferences.getAccount()
            ?: return Completable.error(IllegalStateException("An account should exist at that point !"))

        if (hasSmsIssue(status, account)) {
            return Completable.error(NoMobilePhoneNumberException())
        }

        val accountCompletable =
            if (status.accountOptins != account.optins || status.accountOptOuts != account.optOuts) {
                val authProfile = onlinePreferences.getAuthProfile()
                    ?: return Completable.error(IllegalStateException("Auth Profile should exist at that point !"))

                accountService.updateAccount(
                    authProfile.accountId,
                    AccountRequestBuilder.createAccountRequest {
                        optins {
                            email = status.accountOptins.email
                            mail = status.accountOptins.mail
                            shareDetails = status.accountOptins.shareDetails
                            sms = status.accountOptins.sms
                            groupement = status.accountOptins.groupement
                            emailPartner = status.accountOptins.emailPartner
                            smsPartner = status.accountOptins.smsPartner
                            emailItm = status.accountOptins.emailItm
                            smsItm = status.accountOptins.smsItm
                        }
                        optouts {
                            communication = status.accountOptOuts.communications
                            navigation = status.accountOptOuts.navigation
                            cibling = status.accountOptOuts.cibling
                        }
                    }
                )
            } else {
                Completable.complete()
            }

        val newsletterCompletable = if (status.accountOptins.email == true) {
            newsletterService.updateNewsletterIfNecessary(status.newsletterOptions)
        } else {
            Completable.complete()
        }

        return accountCompletable
            .andThen(newsletterCompletable)
    }

    private fun hasSmsIssue(status: OptinStatus, account: Account): Boolean = when {
        status.accountOptins.sms == account.optins?.sms -> false // SMS optin did not move => another channel missed the rule
        status.accountOptins.sms == true && !account.hasMobilePhone() -> true // SMS optin just was set to true, and no mobile phone
        else -> false
    }
}

class NoMobilePhoneNumberException :
    Exception("User's phone number is missing or is not a mobile phone number")

data class OptinStatus(
    val accountOptins: Optins,
    val accountOptOuts: OptOuts,
    val newsletterOptions: NewsletterOptions
)
