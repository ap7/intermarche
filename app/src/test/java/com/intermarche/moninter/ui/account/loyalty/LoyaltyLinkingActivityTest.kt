package com.intermarche.moninter.ui.account.loyalty

import android.content.Context
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.data.network.ServiceUnavailableException
import com.intermarche.moninter.domain.loyalty.LoyaltyException
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class LoyaltyLinkingActivityTest {

    private lateinit var context: Context

    @Before
    fun before() {
        context = RuntimeEnvironment.application
    }

    @Test
    fun should_map_bad_matching_exception() {
        Truth.assertThat(LoyaltyException(LoyaltyException.Type.BAD_MATCHING).toMessage(context)).isEqualTo("Seul le titulaire de la Carte Intermarché peut utiliser ce N° pour créer un compte. Si vous êtes bien le titulaire, veuillez corriger les informations renseignées (Nom, Prénom ou date de naissance) ou contacter le service client.")
    }

    @Test
    fun should_map_canceled_exception() {
        Truth.assertThat(LoyaltyException(LoyaltyException.Type.CANCELED).toMessage(context)).isEqualTo("Votre N° de Carte Intermarché est résilié. Veuillez-vous adresser à l'accueil de votre magasin.")
    }

    @Test
    fun should_map_bad_card_number_exception() {
        Truth.assertThat(LoyaltyException(LoyaltyException.Type.UNKNOWN_CARD).toMessage(context)).isEqualTo("Veuillez saisir les 19 chiffres d'une Carte Intermarché, associée à un compte de particulier, créée en ligne ou dans un magasin Intermarché France.")
    }

    @Test
    fun should_map_service_unavailable_exception() {
        Truth.assertThat(ServiceUnavailableException().toMessage(context)).isEqualTo("Cette opération est momentanément indisponible. Veuillez réessayer ultérieurement.")
    }

    @Test
    fun should_map_generic_exception() {
        Truth.assertThat(Exception().toMessage(context)).isEqualTo("La vérification de la carte a échoué")
    }
}
