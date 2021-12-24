package com.intermarche.moninter.ui.account.loyalty

import android.content.Context
import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.ServiceUnavailableException
import com.intermarche.moninter.domain.loyalty.LoyaltyException
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class LoyaltyLinkingActivityTest {

    private lateinit var context: Context

    @Before
    fun before() {
        context = RuntimeEnvironment.application
    }

    @Test
    fun should_map_bad_matching_exception() {
        Truth.assertThat(LoyaltyException(LoyaltyException.Type.BAD_MATCHING).toMessage(context))
            .isEqualTo("Les informations concernant le titulaire et le numéro de carte ne correspondent pas. Vérifiez attentivement ou contactez le service client.")
    }

    @Test
    fun should_map_canceled_exception() {
        Truth.assertThat(LoyaltyException(LoyaltyException.Type.CANCELED).toMessage(context))
            .isEqualTo("Votre carte de fidélité est résiliée. Pour plus d'informations, rendez-vous à l'accueil de votre magasin.")
    }

    @Test
    fun should_map_bad_card_number_exception() {
        Truth.assertThat(LoyaltyException(LoyaltyException.Type.UNKNOWN_CARD).toMessage(context))
            .isEqualTo("Veuillez saisir les 19 chiffres de votre carte de fidélité, associée à un compte particulier, créée en ligne ou dans un magasin Intermarché en France.")
    }

    @Test
    fun should_map_service_unavailable_exception() {
        Truth.assertThat(ServiceUnavailableException().toMessage(context))
            .isEqualTo("Cette opération est momentanément indisponible. Veuillez réessayer ultérieurement.")
    }

    @Test
    fun should_map_generic_exception() {
        Truth.assertThat(Exception().toMessage(context))
            .isEqualTo("La vérification de la carte a échoué")
    }
}
