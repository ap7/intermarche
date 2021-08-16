package com.intermarche.moninter.domain.remoteconfig.OnboardingTemplates

import com.intermarche.moninter.domain.BuildConfig
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter

object Data {


    val page1 = OnboardingTemplates.PageTemplate(
        id = "page 1",
        title ="Bienvenue chez Intermarché",
        image = "https://cdn.intermarche.com/faq/onBoardingMagasin.png",
        description = "Courses en magasin, Drive, Livraison à domicile... Découvrez le magasin le plus proche de chez vous qui correspond à votre façon de faire les courses.",
        gaScreenName = "onboarding_bienvenue",
        isDelayedDisplay = false,
        rank = 1,
        firstCta = OnboardingTemplates.PageButton(label = "Lire la suite", deeplink = null),
        secondCta = OnboardingTemplates.PageButton(label = "Passer", deeplink = null))

    val page2 = page1.copy(id = "page 2", rank = 2)

    val page3 = page1.copy(id = "page 3", rank = 1)
    val page4 = page1.copy(id = "page 4", rank = 2)

    val page5 = page1.copy(
        id = "page 5",
        rank = 3,
        isDelayedDisplay = true,
    displayRules = OnboardingTemplates.DisplayRuleDate(LocalDateTime.parse("2021-08-11T10:00:00")))

    val page6 = page1.copy(
        id = "page 6",
        rank = 4,
        isDelayedDisplay = true,
        displayRules = OnboardingTemplates.DisplayRuleFeatureFlipping(ffKey = "test_ff_op-vignette")
    )

    fun buildOnboardingTemplates(
        installPages: List<OnboardingTemplates.PageTemplate> = listOf(page1, page2),
        updatePages: List<OnboardingTemplates.PageTemplate> = listOf(page3, page4, page5, page6)
    ) = OnboardingTemplates(
        installTemplates = OnboardingTemplates.OnboardingPages(
            templates = installPages),
        updateTemplates = OnboardingTemplates.OnboardingPages(
            targetVersion = "7.2.0",
            templates = updatePages))
}