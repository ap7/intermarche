package com.intermarche.moninter.data.util

import com.google.common.truth.Truth
import com.intermarche.moninter.toSlugify
import org.junit.Test

class SlugifyKtTest {

    @Test
    fun toSlugify() {
        Truth.assertThat("état de test".toSlugify()).isEqualTo("etat_de_test")
        Truth.assertThat("Çeci-est àé de test".toSlugify()).isEqualTo("ceciest_ae_de_test")
        Truth.assertThat("LES chiffre à garder 1 2 3 4 5".toSlugify())
            .isEqualTo("les_chiffre_a_garder_1_2_3_4_5")
        Truth.assertThat("add_to_cart".toSlugify()).isEqualTo("add_to_cart")
        Truth.assertThat("add  to_cart".toSlugify()).isEqualTo("add_to_cart")
    }
}
