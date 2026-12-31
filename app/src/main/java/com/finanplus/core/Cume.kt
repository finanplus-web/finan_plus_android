// Finan+ — Copyright (C) 2026 bezkyn
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core

import java.time.LocalDate
import java.time.YearMonth

/**
 * O que a pessoa escolheu no Cume (CUME.md). [on] = recurso ligado em Ajustes › Recursos do app (começa desligado).
 * [rate] = rendimento ao ano acima da inflação, em centésimos de % (400 = 4%). [income] e [invest] = números digitados
 * no lugar da média (null = usa os lançamentos). [parts] = em qual parte entra cada categoria, conta ou meta.
 * [alloc] = quanto a pessoa alocou em cada parte, mês a mês: é só um plano, não mexe no saldo.
 */
data class CumePlan(
    val on: Boolean = false,
    val rate: Int? = null,
    val income: Cents? = null,
    val invest: Cents? = null,
    val level: Cume.Level = Cume.Level.STARTER,
    val custom: List<Int> = Cume.CUSTOM,
    val parts: Map<String, Cume.Part> = emptyMap(),
    val alloc: Map<YearMonth, Map<Cume.Part, Cents>> = emptyMap(),
)

/**
 * Cume: em que altura da montanha está o seu dinheiro e como dividir o mês. Só faz contas, não mexe em nada.
 * Método inspirado no livro "Fator de Enriquecimento", de Paulo Vieira (Editora Gente, 2016). Regras em CUME.md.
 */
object Cume {
    enum class Part(val id: String, val title: String, val hint: String) {
        SELF("mim", "Pagar a si mesmo", "Separe antes de pagar qualquer conta"),
        GIVE("doar", "Doar", "Igreja, família ou quem precisa"),
        BILLS("contas", "Pagar as contas", "Tudo o que mantém a casa"),
        INVEST("investir", "Investir", "Dinheiro que só sai para outro investimento"),
        DREAMS("sonhos", "Sonhos", "Viagem, curso, festa: as suas metas"),
        FREE("livre", "Livre", "Gaste, doe ou invista sem culpa");
        companion object { fun of(v: Any?): Part? = entries.firstOrNull { it.id == v } }
    }

    /** Porcentagens na ordem de [Part]. */
    enum class Level(val id: String, val title: String, val pct: List<Int>) {
        STARTER("iniciante", "Iniciante", listOf(5, 10, 60, 10, 10, 5)),
        LEARNER("discipulo", "Discípulo", listOf(3, 15, 50, 17, 10, 5)),
        CANDIDATE("candidato", "Candidato a rico", listOf(2, 15, 45, 33, 5, 0)),
        RICH("rico", "Rico", listOf(0, 15, 35, 50, 0, 0)),
        CUSTOM("meu", "Sob medida", emptyList());
        companion object { fun of(v: Any?): Level = entries.firstOrNull { it.id == v } ?: STARTER }
    }
    val CUSTOM = listOf(5, 5, 75, 5, 5, 5)

    /** [from] = pontos em que a fase começa; [say] = o que dizer para quem está nela. */
    data class Phase(val name: String, val from: Int, val say: String)
    val PHASES = listOf(
        Phase("Perdido", 0, "Um dos números está em zero, e zero zera a conta toda."),
        Phase("Sobrevivente", 0, "Você já começou. Agora é aumentar aos poucos."),
        Phase("Não serei rico", 1, "O dinheiro já cresce, só que devagar."),
        Phase("Zona de conforto", 5, "Uma parte vai bem e segura as outras."),
        Phase("Começando a jornada", 15, "Investir já é um hábito. Repita todo mês."),
        Phase("Na jornada", 30, "Bom ritmo. Cuidado para não gastar mais só porque sobra."),
        Phase("Focado", 60, "Você vive bem abaixo do que ganha."),
        Phase("Milionário", 100, "Ritmo de quem junta milhões. Desconfie de ganho rápido."),
        Phase("Multimilionário", 240, "Muito investimento, todo mês."),
        Phase("Megamilionário", 500, "Pouca gente chega. O difícil é ficar."),
        Phase("Ultramilionário", 1000, "Ritmo de grande empresário."),
        Phase("Bilionário", 5000, "O topo da montanha."),
    )

    /** Situação de hoje. [months] = meses que entraram na média (0 = só o que foi digitado). */
    data class Now(val income: Cents, val invest: Cents, val rate: Int, val months: Int) {
        /** renda × quanto investe × quanto rende, na escala do livro: R$ 10 mil, 10% e 1% valem 1 ponto cada */
        val factor: Double get() = invest.toDouble() * rate / 1e7
        val phase: Int get() = if (factor <= 0.0) 0 else maxOf(1, PHASES.indexOfLast { it.from <= factor })
        val next: Phase? get() = PHASES.getOrNull(phase + 1)
        /** 0..1 dentro da fase */
        val inPhase: Float get() {
            val n = next ?: return 1f
            val a = PHASES[phase].from
            return if (phase == 0 || n.from <= a) 0f else ((factor - a) / (n.from - a)).toFloat().coerceIn(0f, 1f)
        }
        /** 0..1 na trilha inteira */
        val height: Float get() = ((phase + inPhase) / (PHASES.size - 1)).coerceIn(0f, 1f)
        /** quanto investir por mês para começar a próxima fase, em reais inteiros (null = falta o rendimento ou é o topo) */
        val needed: Cents? get() {
            val n = next ?: return null
            if (rate <= 0 || n.from == 0) return null
            return (Math.ceil(n.from * 1e7 / rate / 100 - 1e-9).toLong()) * 100
        }
    }

    fun catKey(c: String) = "cat:$c"
    fun accKey(id: String) = "conta:$id"
    fun goalKey(id: String) = "meta:$id"

    /** Parte sugerida pelo nome da categoria, até a pessoa escolher outra. */
    fun suggested(category: String): Part {
        val c = com.finanplus.core.assist.Text.fold(category)
        return when {
            "doac" in c || "dizimo" in c || "oferta" in c || "caridade" in c -> Part.GIVE
            "invest" in c || "aplicac" in c || "previdencia" in c -> Part.INVEST
            c in setOf("reserva", "poupanca") -> Part.SELF
            c in setOf("viagem", "viagens") -> Part.DREAMS
            c in setOf("lazer", "diversao", "entretenimento", "presentes", "presente") -> Part.FREE
            else -> Part.BILLS
        }
    }
    fun partOfCategory(s: AppState, c: String): Part = s.cume.parts[catKey(c)] ?: suggested(c)
    fun partOfGoal(s: AppState, id: String): Part = s.cume.parts[goalKey(id)] ?: Part.DREAMS
    /** Conta que recebe dinheiro guardado (corretora, poupança). null = conta comum, a transferência não conta. */
    fun partOfAccount(s: AppState, id: String): Part? = s.cume.parts[accKey(id)]

    /** Soma os lançamentos de [list] em cada parte: despesas pela categoria, metas e transferências para contas marcadas. */
    private fun byPart(s: AppState, list: List<Tx>): MutableMap<Part, Cents> {
        val out = LinkedHashMap<Part, Cents>(); Part.entries.forEach { out[it] = 0L }
        for (t in list) {
            val v = if (t.kind == Kind.EXPENSE) t.value else -t.value
            when {
                t.isGoal -> out.plus(partOfGoal(s, t.goalId), v)
                t.isTransfer -> out.plus(partOfAccount(s, t.accountId), -v)
                // o que sai de uma conta marcada já contou quando entrou nela
                t.isFlow && t.kind == Kind.EXPENSE && (t.isCard || partOfAccount(s, t.accountId) == null) -> out.plus(partOfCategory(s, t.category), v)
            }
        }
        return out
    }
    private fun MutableMap<Part, Cents>.plus(p: Part?, v: Cents) { if (p != null) this[p] = (this[p] ?: 0L) + v }

    /** Quanto foi para cada parte no mês, só com o realizado (base da média). */
    fun done(s: AppState, ym: YearMonth): Map<Part, Cents> {
        val out = byPart(s, s.txs.filter { it.paid && it.date.ym() == ym })
        for (g in s.goals) g.marks[ym]?.let { out.plus(partOfGoal(s, g.id), it) }
        return out.mapValues { maxOf(0L, it.value) }
    }

    fun now(s: AppState, today: LocalDate): Now {
        val base = Simulator.base(s, today)
        val months = (1..Simulator.BASE_MONTHS).map { today.ym().minusMonths(it.toLong()) }
            .filter { ym -> Finance.monthFlow(s, ym).let { it.income > 0 || it.expense > 0 } }
        val avg = if (months.isEmpty()) 0L else months.sumOf { done(s, it).getValue(Part.INVEST) } / months.size
        val income = s.cume.income ?: base.income
        val invest = s.cume.invest ?: avg
        // investir mais do que ganhou (usou dinheiro guardado) não vira ritmo de todo mês
        return Now(income, if (income > 0) minOf(invest, income) else 0L, s.cume.rate ?: 0, base.months)
    }

    fun pct(plan: CumePlan): List<Int> = if (plan.level == Level.CUSTOM) plan.custom else plan.level.pct

    /**
     * Uma parte no mês. [target] = o que o cálculo pede; [done] = já saiu; [ahead] = previsto que ainda vai sair;
     * [alloc] = o que a pessoa alocou (null = nada).
     */
    data class Slice(val part: Part, val pct: Int, val target: Cents, val done: Cents, val ahead: Cents, val alloc: Cents?) {
        val committed: Cents get() = done + ahead
        /** o que a parte ocupa no mês: o alocado, ou o que já saiu e vai sair, se passar dele */
        val set: Cents get() = maxOf(committed, alloc ?: 0L)
        /** alocado que ainda não tem lançamento */
        val reserved: Cents get() = set - committed
        /** só as contas têm teto; nas outras partes, passar é bom */
        val over: Cents get() = if (part == Part.BILLS) maxOf(0L, set - target) else 0L
    }

    /** O mês inteiro. [estimated] = não há entrada lançada nem prevista, e a renda é a digitada ou a de um mês típico. */
    data class Month(val ym: YearMonth, val received: Cents, val toReceive: Cents, val estimated: Boolean, val slices: List<Slice>) {
        val income: Cents get() = received + toReceive
        val done: Cents get() = slices.sumOf { it.done }
        val ahead: Cents get() = slices.sumOf { it.ahead }
        /** entradas menos tudo o que já saiu e vai sair (negativo = o mês não fecha) */
        val free: Cents get() = income - done - ahead
        /** o que ainda não tem destino, contando o alocado */
        val left: Cents get() = income - slices.sumOf { it.set }
    }

    /**
     * Tudo o que entra e sai em [ym] (o mês de [today] ou um futuro): pago, pendente, parcelas e recorrências previstas.
     * No mês atual entram também as pendências atrasadas, como em [Totals]. Compra no cartão conta na data da compra, pela
     * categoria; o pagamento da fatura não conta de novo. As metas entram com o que falta guardar no mês.
     */
    fun month(s: AppState, ym: YearMonth, today: LocalDate): Month {
        val current = ym == today.ym(); val end = ym.atEndOfMonth()
        val real = { t: Tx -> t.paid && !t.date.isAfter(today) }
        val all = s.txs.filter { t -> t.date.ym() == ym || (current && !t.paid && !t.isCard && t.date.isBefore(ym.atDay(1))) } +
            Projection.between(s, ym.atDay(1), end, today)
        val (past, next) = all.partition { real(it) && it.date.ym() == ym }
        val done = byPart(s, past); val ahead = byPart(s, next)
        for (g in s.goals) {
            g.marks[ym]?.let { done.plus(partOfGoal(s, g.id), it) }
            ahead.plus(partOfGoal(s, g.id), goalAhead(s, g, ym, today))
        }
        fun income(l: List<Tx>) = l.filter { it.kind == Kind.INCOME && it.isFlow }.sumOf { it.value }
        val got = income(past); val coming = income(next)
        val none = got + coming <= 0
        val expected = if (none) s.cume.income ?: Simulator.base(s, today).income else coming
        val total = if (none) expected else got + coming
        val alloc = s.cume.alloc[ym].orEmpty()
        return Month(ym, if (none) 0L else got, expected, none && expected > 0, Part.entries.zip(pct(s.cume)) { p, n ->
            Slice(p, n, Math.round(total * n / 100.0), maxOf(0L, done.getValue(p)), maxOf(0L, ahead.getValue(p)), alloc[p])
        })
    }

    /** Quanto a meta ainda pede em [ym], parando quando ela fica completa (mesma regra de [Totals.goalsPlanned]). */
    private fun goalAhead(s: AppState, g: Goal, ym: YearMonth, today: LocalDate): Cents {
        var left = maxOf(0L, g.target - g.saved)
        if (g.monthly <= 0) return 0L
        var m = today.ym()
        while (left > 0) {
            val take = minOf(if (m == today.ym()) GoalMonths.want(s, g, today) else g.monthly, left)
            if (m >= ym) return take
            left -= take; m = m.plusMonths(1)
        }
        return 0L
    }

    /**
     * Alocação pelo cálculo: cada parte recebe o que falta para o seu valor. Se o que está livre não cobre tudo, é dividido
     * na mesma proporção, sem passar do que existe. null = não há nada livre para alocar.
     */
    fun suggest(m: Month): Map<Part, Cents>? {
        val free = m.free
        if (free <= 0) return null
        val lack = m.slices.associate { it.part to maxOf(0L, it.target - it.committed) }
        val total = lack.values.sum()
        if (total <= 0) return null
        val give = lack.mapValues { (_, v) -> if (total <= free) v else java.math.BigInteger.valueOf(v).multiply(java.math.BigInteger.valueOf(free)).divide(java.math.BigInteger.valueOf(total)).toLong() }.toMutableMap()
        // os centavos da divisão ficam com a parte que mais precisa
        if (total > free) lack.maxByOrNull { it.value }!!.key.let { give[it] = give.getValue(it) + free - give.values.sum() }
        return m.slices.associate { it.part to it.committed + give.getValue(it.part) }
    }

    /** Troca a alocação de um mês; vazia = tira o mês do plano. */
    fun allocate(plan: CumePlan, ym: YearMonth, alloc: Map<Part, Cents>): CumePlan =
        plan.copy(alloc = if (alloc.isEmpty()) plan.alloc - ym else plan.alloc + (ym to alloc))

    /** Investindo [perMonth] por [years] anos, em dinheiro de hoje ([rate] já sem a inflação). */
    fun after(perMonth: Cents, rate: Int, years: Int): Cents {
        val n = years * 12; val i = Math.pow(1 + rate / 10000.0, 1 / 12.0) - 1
        val v = if (i <= 0.0) perMonth.toDouble() * n else perMonth * ((Math.pow(1 + i, n.toDouble()) - 1) / i)
        return Math.round(minOf(v, Money.MAX_ABS.toDouble()))
    }

    /** Desconta a inflação da taxa cheia. Os dois em centésimos de %. Perder para a inflação = 0. */
    fun real(full: Int, inflation: Int): Int = maxOf(0, Math.round(((1 + full / 10000.0) / (1 + inflation / 10000.0) - 1) * 10000).toInt())

    /** "4,5" ou "4,5%" → 450. null = não é um número de 0 a 100. */
    fun parseRate(t: String): Int? = t.trim().removeSuffix("%").trim().replace(',', '.').toDoubleOrNull()?.takeIf { it in 0.0..100.0 }?.let { Math.round(it * 100).toInt() }
    fun rateText(r: Int): String = java.math.BigDecimal(r).movePointLeft(2).stripTrailingZeros().toPlainString().replace('.', ',')

    /** Pontos para mostrar: uma casa até 10, sem nunca arredondar para cima da fase. [up] = para o que falta. */
    fun points(v: Double, up: Boolean = false): String =
        java.math.BigDecimal(if (up) v - 1e-9 else v + 1e-9).setScale(if (v < 10) 1 else 0, if (up) java.math.RoundingMode.UP else java.math.RoundingMode.DOWN)
            .stripTrailingZeros().toPlainString().replace('.', ',')
}
