@file:Suppress("MaximumLineLength")

package com.intermarche.moninter.data.network.remoteconfig

import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.remoteconfig.onboardingtemplates.OnboardingTemplates
import com.intermarche.moninter.domain.utils.buildGson
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.REMOTE_ONBOARDING_TEMPLATES_KEY
import io.reactivex.Observable
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.LocalDateTime

@RunWith(MockitoJUnitRunner::class)
class RemoteOnboardingTemplatesImplTest {
    @Mock
    lateinit var remoteConfigContract: RemoteConfigContract
    val gson = buildGson()

    lateinit var repository: RemoteOnboardingTemplatesImpl

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        repository = RemoteOnboardingTemplatesImpl(remoteConfigContract)
    }

    @Test
    @Suppress("MaxLineLength", "LongMethod")
    fun should_parse_install_templates() {
        BDDMockito.given(remoteConfigContract.getRemoteConfigString(REMOTE_ONBOARDING_TEMPLATES_KEY))
            .willReturn(
                Observable.just(
                    """{
            "install": {
                "pages": [
                      {
                        "id": "page 2",
                        "title": "Bienvenue chez Intermarché",
                        "image": "https://cdn.intermarche.com/faq/onBoardingMagasin.png",
                        "description": "Courses en magasin, Drive, Livraison à domicile... Découvrez le magasin le plus proche de chez vous qui correspond à votre façon de faire les courses.",
                        "isDelayedDisplay": false,
                        "ga_key_ios": "screen_onboarding_welcome",
                        "ga_key_android": "onboarding_bienvenue",
                        "rank": 2,
                        "cta": {
                          "label": "Lire la suite",
                          "action": "monintermarche://intermarche.com/scan"

                        },
                        "second_cta": {
                          "label": "Passer"
                        }
                        },
                        {
                        "id": "page 1",
                        "title": "Bienvenue chez Intermarché",
                        "image": "https://cdn.intermarche.com/faq/onBoardingMagasin.png",
                        "description": "Courses en magasin, Drive, Livraison à domicile... Découvrez le magasin le plus proche de chez vous qui correspond à votre façon de faire les courses.",
                        "isDelayedDisplay": false,
                        "ga_key_ios": "screen_onboarding_welcome",
                        "ga_key_android": "onboarding_bienvenue",
                        "rank": 1,
                        "cta": {
                          "label": "Lire la suite"
                        },
                        "second_cta": {
                          "label": "Passer"
                        }
                      }]
            },
            "update": {
              "pages": []
              }
            }
                    """.trimIndent(),
                ),
            )

        // When
        val res = repository.fetchRemoteOnboardingTemplates().test()

        // Then
        res.assertComplete()
        res.assertValue(
            OnboardingTemplates(
                installTemplates = OnboardingTemplates.OnboardingPages(
                    templates = listOf(
                        basePage,
                        basePage.copy(
                            id = "page 2",
                            rank = 2,
                            firstCta = OnboardingTemplates.PageButton(
                                label = "Lire la suite",
                                deeplink = "monintermarche://intermarche.com/scan",
                            ),
                        ),
                    ),
                ),
                updateTemplates = OnboardingTemplates.OnboardingPages(
                    templates = emptyList(),
                ),
            ),
        )
    }

    @Test
    @Suppress("MaxLineLength", "LongMethod")
    fun should_parse_update_templates() {
        BDDMockito.given(remoteConfigContract.getRemoteConfigString(REMOTE_ONBOARDING_TEMPLATES_KEY))
            .willReturn(
                Observable.just(
                    """{
            "install": {
               "pages": []
            },
            "update": {
              "targetVersion": "7.1.0",
              "pages": [
                      {
                        "id": "page 3",
                        "title": "Bienvenue chez Intermarché",
                        "image": "https://cdn.intermarche.com/faq/onBoardingMagasin.png",
                        "description": "Courses en magasin, Drive, Livraison à domicile... Découvrez le magasin le plus proche de chez vous qui correspond à votre façon de faire les courses.",
                        "isDelayedDisplay": true,
                        "displayRules": {
                          "type": "date",
                          "value": "2021-08-11T10:00:00"
                        },
                        "ga_key_ios": "screen_onboarding_welcome",
                        "ga_key_android": "onboarding_bienvenue",
                        "rank": 3,
                        "cta": {
                          "label": "Lire la suite"
                        },
                        "second_cta": {
                          "label": "Passer"
                        }
                      },
                       {
                        "id": "page 4",
                        "title": "Bienvenue chez Intermarché",
                        "image": "https://cdn.intermarche.com/faq/onBoardingMagasin.png",
                        "description": "Courses en magasin, Drive, Livraison à domicile... Découvrez le magasin le plus proche de chez vous qui correspond à votre façon de faire les courses.",
                        "isDelayedDisplay": true,
                        "displayRules": {
                            "type": "FF",
                            "value": "test_ff_op-vignette"
                        },
                        "ga_key_ios": "screen_onboarding_welcome",
                        "ga_key_android": "onboarding_bienvenue",
                        "rank": 4,
                        "cta": {
                          "label": "Lire la suite"
                        },
                        "second_cta": {
                          "label": "Passer"
                        }
                      }
                 ]
              }
            }
                    """.trimIndent(),
                ),
            )

        // When
        val res = repository.fetchRemoteOnboardingTemplates().test()

        // Then
        res.assertComplete()
        res.assertValue(
            OnboardingTemplates(
                installTemplates = OnboardingTemplates.OnboardingPages(
                    templates = emptyList(),
                ),
                updateTemplates = OnboardingTemplates.OnboardingPages(
                    targetVersion = "7.1.0",
                    templates = listOf(
                        basePage.copy(
                            id = "page 3",
                            rank = 3,
                            isDelayedDisplay = true,
                            displayRules = OnboardingTemplates.DisplayRuleDate(
                                LocalDateTime.parse("2021-08-11T10:00:00"),
                            ),
                        ),
                        basePage.copy(
                            id = "page 4",
                            rank = 4,
                            isDelayedDisplay = true,
                            displayRules = OnboardingTemplates.DisplayRuleFeatureFlipping(ffKey = "test_ff_op-vignette"),
                        ),
                    ),
                ),
            ),
        )
    }

    @Suppress("MaxLineLength", "MaximumLineLength")
    val basePage = OnboardingTemplates.PageTemplate(
        id = "page 1",
        title = "Bienvenue chez Intermarché",
        image = "https://cdn.intermarche.com/faq/onBoardingMagasin.png",
        description = "Courses en magasin, Drive, Livraison à domicile... Découvrez le magasin le plus proche de chez vous qui correspond à votre façon de faire les courses.",
        gaScreenName = "onboarding_bienvenue",
        isDelayedDisplay = false,
        rank = 1,
        firstCta = OnboardingTemplates.PageButton(label = "Lire la suite", deeplink = null),
        secondCta = OnboardingTemplates.PageButton(label = "Passer", deeplink = null),
    )
}
