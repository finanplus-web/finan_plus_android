// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core

import com.finanplus.core.bill.Pix

/**
 * Apoiar o Finan+ (DOACAO.md): Pix copia e cola para o autor, sem valor fixo (quem doa escolhe no banco).
 * O código é montado aqui, sem internet: chave aleatória (não expõe CPF), nome e cidade só de exibição
 * (o banco mostra o titular de verdade antes de confirmar).
 */
object Donation {
    const val PIX_KEY = "a8b51a52-a28e-4bba-91e7-c97255589217"
    const val NAME = "Finan Plus"
    const val CITY = "Brasil"

    /** BR Code estático (padrão EMV do Banco Central), sem o campo 54 de valor. */
    val pixCode: String by lazy { pixCode(PIX_KEY, NAME, CITY) }

    fun pixCode(key: String, name: String, city: String): String {
        fun f(id: String, v: String) = id + v.length.toString().padStart(2, '0') + v
        val account = f("00", "br.gov.bcb.pix") + f("01", key)
        val body = f("00", "01") + f("26", account) + f("52", "0000") + f("53", "986") + f("58", "BR") +
            f("59", ascii(name).take(25)) + f("60", ascii(city).take(15)) + f("62", f("05", "***")) + "6304"
        return body + Pix.crc16(body)
    }

    /** O BR Code só aceita ASCII: tira acentos e símbolos (ex.: "São Paulo" → "Sao Paulo"). */
    private fun ascii(s: String) = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "").replace(Regex("[^A-Za-z0-9 .-]"), "").trim()
}
