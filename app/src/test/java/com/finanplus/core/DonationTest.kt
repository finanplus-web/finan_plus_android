// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core

import com.finanplus.core.bill.Pix
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Pix de doação (DOACAO.md): código válido, sem valor fixo, com a chave certa. */
class DonationTest {
    @Test fun codigoValidoSemValor() {
        val info = assertNotNull(Pix.parse(Donation.pixCode))
        assertNull(info.amount)
        assertFalse(info.dynamic)
        assertEquals(Donation.NAME, info.name)
        assertEquals(Donation.CITY, info.city)
        assertTrue(Donation.pixCode.contains(Donation.PIX_KEY))
        assertFalse(Donation.pixCode.contains("5405"))
    }

    @Test fun mesmoCodigoDaVersaoWeb() {
        // conferido também em tests/donation.test.mjs do Finan+ web
        assertEquals(
            "00020126580014br.gov.bcb.pix0136a8b51a52-a28e-4bba-91e7-c972555892175204000053039865802BR5910Finan Plus6006Brasil62070503***63041130",
            Donation.pixCode,
        )
    }

    @Test fun tiraAcentosDoNomeECidade() {
        val info = assertNotNull(Pix.parse(Donation.pixCode("chave", "João Ção", "São Paulo")))
        assertEquals("Joao Cao", info.name)
        assertEquals("Sao Paulo", info.city)
    }
}
