// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core

import java.time.LocalDate
import java.time.YearMonth

/** Todos os valores em dinheiro são Long em centavos: nada de ponto flutuante. */
typealias Cents = Long

enum class Kind(val json: String) {
    INCOME("income"), EXPENSE("expense");
    companion object { fun of(s: Any?): Kind? = entries.firstOrNull { it.json == s } }
}

enum class ThemeId(val json: String, val label: String) {
    AUTO("auto", "Sistema"),
    LIGHT("light", "Claro"),
    OLED("oledGray", "OLED Cinza"),
    // temas pastel: cada um em versão clara e OLED (preto puro), lado a lado no seletor
    LAVANDA("lavanda", "Lavanda"),
    LAVANDA_OLED("lavandaOled", "Lavanda OLED"),
    SALVIA("salvia", "Sálvia"),
    SALVIA_OLED("salviaOled", "Sálvia OLED"),
    PESSEGO("pessego", "Pêssego"),
    PESSEGO_OLED("pessegoOled", "Pêssego OLED"),
    CEU("ceu", "Céu e manteiga"),
    CEU_OLED("ceuOled", "Céu e manteiga OLED");
    companion object {
        // "dark" (versões antigas) vira OLED Cinza; o Material You ("materialBlue") saiu e vira Claro,
        // o tema mais parecido (sem isso cairia em Sistema e poderia ficar escuro de repente).
        // Gruvbox, Gruvbox OLED, Tokyo Night e Nord saíram: todos eram escuros, então viram OLED Cinza.
        fun of(s: Any?): ThemeId = when (s) {
            "dark", "gruvbox", "gruvboxOled", "tokyo", "nord" -> OLED
            "materialBlue" -> LIGHT
            else -> entries.firstOrNull { it.json == s } ?: AUTO
        }
    }
}

data class Tx(
    val id: String,
    val kind: Kind,
    val value: Cents,
    val date: LocalDate,
    val desc: String,
    val category: String,
    val paid: Boolean,
    val accountId: String,
    /** compra feita no cartão (entra na fatura). Valor negativo = estorno no cartão (ESTORNOS.md) */
    val cardId: String = "",
    /** pagamento da fatura deste cartão (debita a conta, não é despesa nova) */
    val cardPayment: String = "",
    val recurringId: String = "",
    val groupId: String = "",
    val parcelN: Int = 0,
    val parcelTotal: Int = 0,
    /** Data prevista preservada quando um lançamento pendente é realizado em outro dia. */
    val scheduledDate: LocalDate? = null,
    /** Reserva para meta: dinheiro que saiu da conta para esta meta (despesa) ou voltou dela (receita).
     *  Mexe no saldo da conta, mas não é gasto nem ganho: fica fora de despesas, limites e assistente. */
    val goalId: String = "",
    /** Transferência entre contas: os dois lados (saída da origem e entrada no destino) têm o mesmo [transferId].
     *  Mexe no saldo de cada conta, mas não é gasto nem ganho: o patrimônio total não muda (TRANSFERENCIAS.md). */
    val transferId: String = "",
    /** Anotação livre (criada no Finan+ web 1.7.0): só texto, fora de qualquer cálculo. O app guarda e devolve
     *  no backup e no Acesso pela rede, para a anotação não se perder ao passar pelo celular. */
    val note: String = "",
    /**
     * Fatura escolhida à mão para uma compra no cartão (FATURA-DA-COMPRA.md). null = automática, pela data e pelo
     * dia de fechamento. Serve para quando o banco fecha em outro dia, no meio do dia ou lança a compra com atraso.
     * Num pagamento de fatura ([cardPayment]), é a fatura paga (ADIANTAR-FATURA.md); null = a mais antiga em aberto.
     */
    val invoice: java.time.YearMonth? = null,
) {
    /** Receita ou despesa de verdade (fica de fora: pagamento de fatura, reserva para meta e transferência) */
    val isFlow get() = cardPayment.isEmpty() && goalId.isEmpty() && transferId.isEmpty()
    val isCard get() = cardId.isNotEmpty()
    val isGoal get() = goalId.isNotEmpty()
    val isTransfer get() = transferId.isNotEmpty()
    /** Estorno no cartão: crédito na fatura (valor negativo numa despesa do cartão). Abate a fatura e o gasto da categoria. */
    val isRefund get() = cardId.isNotEmpty() && kind == Kind.EXPENSE && value < 0

    companion object {
        /** igual ao NOTE_MAX do Finan+ web */
        const val NOTE_MAX = 1000

        /** Anotação limpa, como no web (cleanNote): quebras do Windows viram \n, sem espaços nas pontas, até NOTE_MAX caracteres. */
        fun cleanNote(v: Any?): String {
            val s = (v as? String ?: return "").replace(Regex("\r\n?"), "\n").trim()
            val cps = s.codePoints().limit(NOTE_MAX.toLong()).toArray()
            return String(cps, 0, cps.size).trimEnd()
        }
    }
}

/**
 * [inTotal]: a conta conta no Saldo atual e no Previsto do Início (padrão). Desligado, ela fica isolada desses totais
 * (reserva, investimento, vale-refeição…), mas continua em Meu dinheiro com o próprio saldo (SALDO-ISOLADO.md).
 */
data class Account(val id: String, val name: String, val initial: Cents, val inTotal: Boolean = true)

data class Card(val id: String, val name: String, val limit: Cents, val close: Int, val due: Int)

data class Goal(
    val id: String,
    val name: String,
    val target: Cents,
    val saved: Cents,
    val deadline: LocalDate?,
    val monthly: Cents,
    /** conta de onde sai o valor de cada mês (vazio = a do último depósito ou a primeira) */
    val account: String = "",
    /** guardada por fora (cofrinho, outro banco): marcar um mês não mexe no saldo */
    val outside: Boolean = false,
    /** o que foi guardado sem sair de uma conta, por mês */
    val marks: Map<YearMonth, Cents> = emptyMap(),
    /** meses resolvidos com menos do que o combinado: pulados ou guardados em parte */
    val closed: Set<YearMonth> = emptySet(),
)

/**
 * Simulação "E se eu economizar…" ou "Quanto tempo para comprar…" ([buy]) salva para rever. Não mexe em nada:
 * começar com [start], guardar [per] por [months] meses e chegar em [target].
 */
data class Simulation(
    val id: String, val name: String, val start: Cents, val per: Cents, val months: Int, val target: Cents, val created: LocalDate, val buy: Boolean = false,
)

data class Recurring(
    val id: String,
    val kind: Kind,
    val desc: String,
    val value: Cents,
    val category: String,
    val accountId: String,
    val cardId: String,
    /** 1..31, limitado ao último dia de cada mês */
    val day: Int,
    val active: Boolean,
    val start: LocalDate?,
    val last: YearMonth?,
)

data class Categories(val expense: List<String>, val income: List<String>) {
    fun of(k: Kind) = if (k == Kind.EXPENSE) expense else income
    fun with(k: Kind, list: List<String>) = if (k == Kind.EXPENSE) copy(expense = list) else copy(income = list)
}

/** Estado completo do app. É o que vai para o backup JSON (compatível com o Finan+ PWA). */
data class AppState(
    val txs: List<Tx> = emptyList(),
    val goals: List<Goal> = emptyList(),
    val accounts: List<Account> = listOf(Account(MAIN_ACCOUNT, "Conta principal", 0)),
    val cards: List<Card> = emptyList(),
    val recurring: List<Recurring> = emptyList(),
    val cats: Categories = Categories(DEFAULT_EXPENSE, DEFAULT_INCOME),
    /** categoria de despesa → limite mensal */
    val limits: Map<String, Cents> = emptyMap(),
    val privacy: Boolean = false,
    /** minutos em segundo plano até bloquear; 0 = desativado */
    val autoLock: Int = 0,
    val theme: ThemeId = ThemeId.AUTO,
    /** despesas compartilhadas (core/Shared.kt): quem pagou, quem divide e quem já devolveu */
    val shared: List<SharedExpense> = emptyList(),
    /** recursos ocultos pelo usuário (core/Features.kt, RECURSOS.md): só esconde da tela, não apaga nada */
    val hiddenFeatures: Set<String> = emptySet(),
    /** simulações salvas (SIMULADOR.md) */
    val sims: List<Simulation> = emptyList(),
    /** Cume: fase, divisão do mês e o que a pessoa escolheu (CUME.md) */
    val cume: CumePlan = CumePlan(),
) {
    fun account(id: String) = accounts.firstOrNull { it.id == id }
    fun card(id: String) = cards.firstOrNull { it.id == id }

    /** Garante que valores e somas permaneçam exatos em Long e no Number do PWA. */
    fun hasSafeMoneyTotals(): Boolean {
        val cap = java.math.BigInteger("9007199254740991") // Number.MAX_SAFE_INTEGER, em centavos
        val max = java.math.BigInteger.valueOf(Money.MAX_ABS)
        var total = java.math.BigInteger.ZERO
        fun add(value: Cents): Boolean {
            val n = java.math.BigInteger.valueOf(value).abs()
            if (n > max) return false
            total = total.add(n)
            return total <= cap
        }
        return txs.all { add(it.value) } && accounts.all { add(it.initial) } && cards.all { add(it.limit) } &&
            goals.all { add(it.target) && add(it.saved) && add(it.monthly) } && sims.all { add(it.target) && add(it.per) && add(it.start) } &&
            recurring.all { add(it.value) } && limits.values.all(::add)
    }

    /** Mensagem de erro se [next] cria itens além de [Limits] (null = dentro do limite). Só conta quando a
     *  coleção cresce: quem já tinha mais itens antes do limite existir continua editando normalmente. */
    fun growthError(next: AppState): String? {
        fun grew(a: Int, b: Int, max: Int) = b > max && b > a
        return when {
            grew(txs.size, next.txs.size, Limits.TRANSACTIONS) -> "Limite de ${Limits.TRANSACTIONS} lançamentos atingido."
            grew(accounts.size, next.accounts.size, Limits.ACCOUNTS) -> "Limite de ${Limits.ACCOUNTS} contas atingido."
            grew(cards.size, next.cards.size, Limits.CARDS) -> "Limite de ${Limits.CARDS} cartões atingido."
            grew(recurring.size, next.recurring.size, Limits.RECURRING) -> "Limite de ${Limits.RECURRING} recorrências atingido."
            grew(goals.size, next.goals.size, Limits.GOALS) -> "Limite de ${Limits.GOALS} metas atingido."
            grew(shared.size, next.shared.size, Limits.SHARED) -> "Limite de ${Limits.SHARED} despesas compartilhadas atingido."
            grew(sims.size, next.sims.size, Limits.SIMS) -> "Limite de ${Limits.SIMS} simulações salvas atingido."
            Kind.entries.any { grew(cats.of(it).size, next.cats.of(it).size, Limits.CATEGORIES_PER_KIND) } ->
                "Limite de ${Limits.CATEGORIES_PER_KIND} categorias atingido."
            else -> null
        }
    }

    /** Quantidades máximas aceitas num backup externo; o app também não deixa criar além delas,
     *  para que todo backup gerado por ele possa ser restaurado. */
    object Limits {
        const val TRANSACTIONS = 50_000
        const val ACCOUNTS = 100
        const val CARDS = 100
        const val RECURRING = 1_000
        const val GOALS = 1_000
        const val SHARED = 1_000
        const val SIMS = 200
        const val CATEGORIES_PER_KIND = 500
    }

    companion object {
        const val MAIN_ACCOUNT = "main"
        val DEFAULT_EXPENSE = listOf("Alimentação", "Transporte", "Moradia", "Saúde", "Lazer", "Educação", "Dívidas", "Outros")
        val DEFAULT_INCOME = listOf("Salário", "Extra", "Investimentos", "Outros")
        val AUTOLOCK_OPTIONS = listOf(0, 1, 5, 15, 30)
        const val CARD_PAYMENT_CAT = "Pagamento de fatura"
        /** categoria dos lançamentos de reserva para meta (não aparece na lista de categorias) */
        const val GOAL_CAT = "Metas"
        /** categoria dos dois lados de uma transferência entre contas (não aparece na lista de categorias) */
        const val TRANSFER_CAT = "Transferência"
    }
}

object Ids {
    private val rnd = java.security.SecureRandom()
    private var seq = 0L
    @Synchronized
    fun new(): String = java.lang.Long.toString(System.currentTimeMillis(), 36) +
        java.lang.Long.toString(seq++, 36) + java.lang.Long.toString((rnd.nextInt(1 shl 20)).toLong(), 36)
}
