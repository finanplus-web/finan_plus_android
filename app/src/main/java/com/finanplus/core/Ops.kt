// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core

import java.time.LocalDate

/** Resultado de uma operação: novo estado ou mensagem para o usuário. */
sealed class Outcome {
    data class Ok(val state: AppState) : Outcome()
    data class Err(val title: String, val message: String) : Outcome()
}

private fun err(msg: String, title: String = "Revise os dados") = Outcome.Err(title, msg)
private fun ok(s: AppState): Outcome = if (s.hasSafeMoneyTotals()) Outcome.Ok(s)
else err("O total dos valores excede o limite seguro. Reduza algum valor antes de salvar.", "Limite financeiro excedido")
/** Como [ok], conferindo também se a alteração cria itens além de [AppState.Limits]. */
private fun ok(before: AppState, next: AppState): Outcome =
    before.growthError(next)?.let { err("$it Exclua itens antigos antes de criar novos.", "Limite atingido") } ?: ok(next)
private fun sameName(a: String, b: String) = a.lowercase() == b.lowercase()

enum class RepsMode { TOTAL, EACH }

data class TxDraft(
    val kind: Kind,
    val desc: String,
    val value: String,
    val category: String,
    val date: LocalDate?,
    val paid: Boolean,
    val accountId: String,
    /** vazio = conta/dinheiro */
    val cardId: String = "",
    val reps: Int = 1,
    val repsMode: RepsMode = RepsMode.TOTAL,
    val recurring: Boolean = false,
    /** estorno no cartão (ESTORNOS.md): só despesa no cartão, sem parcelas nem repetição; gravado com valor negativo */
    val refund: Boolean = false,
    /** anotação livre (ANOTACOES.md); null = não mexer na anotação que o lançamento já tem */
    val note: String? = null,
    /**
     * Fatura escolhida à mão para a compra no cartão (FATURA-DA-COMPRA.md), valendo só com [invoiceSet].
     * null com [invoiceSet] = automática pela data. Sem [invoiceSet], um lançamento editado mantém a escolha que tinha.
     * Numa compra parcelada nova, vale para a primeira parcela e as outras seguem uma por mês.
     * Num pagamento de fatura, é a fatura paga (null = a mais antiga em aberto).
     */
    val invoice: java.time.YearMonth? = null,
    val invoiceSet: Boolean = false,
)

/** Meses de [a] até [b] (negativo se [b] vem antes). */
internal fun monthsBetween(a: java.time.YearMonth, b: java.time.YearMonth): Long = (b.year * 12L + b.monthValue) - (a.year * 12L + a.monthValue)

/** Data efetiva se realizado; data prevista se pendente. */
private fun transactionDates(old: Tx?, requested: LocalDate, paid: Boolean, card: Boolean, today: LocalDate): Pair<LocalDate, LocalDate?> {
    if (card) return requested to null
    if (!paid) return (if (old?.paid == true) old.scheduledDate ?: requested else requested) to null
    if (old != null) {
        if (!old.paid) return today to old.date.takeIf { it != today }
        return requested to old.scheduledDate
    }
    if (requested.isAfter(today)) return today to requested
    return requested to null
}

/** Todas as alterações de dados passam por aqui, com as mesmas validações do PWA. */
object Ops {
    /** Novos lançamentos ficam pendentes por padrão fora da data de hoje. */
    fun defaultPaid(date: LocalDate?, today: LocalDate): Boolean = date == today

    // ---------------- lançamentos ----------------
    fun saveTx(s: AppState, editId: String?, d: TxDraft, today: LocalDate = LocalDate.now()): Outcome {
        val value = Money.parse(d.value)
        val card = d.kind == Kind.EXPENSE && d.cardId.isNotEmpty()
        if (value == null || value <= 0) return err("Informe um valor maior que zero. Ex.: 59,90", "Valor inválido")
        val date = d.date ?: return err("Informe uma data válida.", "Data inválida")
        if (card && s.card(d.cardId) == null) return err("Cadastre um cartão em Meu dinheiro antes de lançar no cartão.", "Sem cartão")
        if (d.refund && !card) return err("O estorno é um valor devolvido na fatura: escolha o cartão em \"Pagar com\".", "Estorno no cartão")
        if (d.refund && (d.reps > 1 || d.recurring)) return err("Estorno não tem parcelas nem repetição. Lance cada estorno no dia em que ele apareceu na fatura.", "Estorno no cartão")
        // estorno: valor negativo na fatura (abate as compras do cartão e o gasto da categoria)
        val signed = if (d.refund) -value else value
        val accountId = if (s.account(d.accountId) != null) d.accountId else s.accounts[0].id
        val category = d.category.ifBlank { s.cats.of(d.kind)[0] }
        // Descrição é opcional no formulário rápido; usar a categoria como rótulo preserva a legibilidade da lista.
        val desc = d.desc.trim().take(TX_DESC_MAX).ifBlank { category }
        val cardId = if (card) d.cardId else ""
        val paid = card || d.paid

        if (editId != null) {
            val t = s.txs.firstOrNull { it.id == editId } ?: return err("Lançamento não encontrado.")
            if (t.isGoal) return err("Este lançamento é de uma meta. Para mudar o valor, guarde ou retire pela meta; ou exclua o lançamento.", "Lançamento de meta")
            if (t.isTransfer) return err("Este lançamento é uma transferência entre contas. Edite pela própria transferência.", "Transferência")
            val upd = if (t.cardPayment.isNotEmpty()) {
                t.copy(desc = desc, value = value, category = category, date = date, accountId = accountId, paid = true, note = d.note?.let(Tx::cleanNote) ?: t.note,
                    invoice = if (d.invoiceSet) d.invoice else t.invoice)
            } else {
                val (entryDate, scheduledDate) = transactionDates(t, date, paid, card, today)
                val cardObj = if (card) s.card(cardId) else null
                // fatura (FATURA-DA-COMPRA.md): a escolhida agora; sem escolha, a que já tinha (no mesmo cartão)
                val invoice = cardObj?.let { c ->
                    val auto = Finance.invoiceYm(c, entryDate)
                    val want = if (d.invoiceSet) d.invoice else if (t.cardId == cardId) t.invoice else null
                    want?.takeIf { it != auto }
                }
                t.copy(kind = d.kind, desc = desc, value = signed, category = category, date = entryDate, paid = paid,
                    accountId = accountId, cardId = cardId, scheduledDate = scheduledDate, note = d.note?.let(Tx::cleanNote) ?: t.note,
                    invoice = invoice)
            }
            // parcela movida de fatura pela tela do lançamento: as parcelas seguintes da compra vão junto
            val shift = if (d.invoiceSet && t.isCard && upd.cardId == t.cardId && t.groupId.isNotEmpty()) s.card(t.cardId)?.let { c ->
                monthsBetween(Finance.invoiceYm(c, t.date), Finance.txInvoiceYm(c, t)).let { old ->
                    monthsBetween(Finance.invoiceYm(c, upd.date), Finance.txInvoiceYm(c, upd)) - old
                }
            } ?: 0L else 0L
            val later = if (shift != 0L) laterInGroup(s, t).map { it.id }.toHashSet() else emptySet()
            return ok(s.copy(txs = s.txs.map { when { it.id == editId -> upd; it.id in later -> shiftInvoice(s, it, shift); else -> it } }))
        }

        val n = d.reps.coerceIn(1, 60)
        if (n > 1 && d.recurring) return err("Escolha parcelas ou repetição mensal, não os dois.", "Revise o lançamento")
        val (entryDate, scheduledDate) = transactionDates(null, date, paid, card, today)
        val cardObj = if (card) s.card(cardId) else null
        // fatura escolhida (FATURA-DA-COMPRA.md): quantos meses depois (ou antes) da automática
        val invoiceShift = if (cardObj != null && d.invoiceSet && d.invoice != null) monthsBetween(Finance.invoiceYm(cardObj, entryDate), d.invoice) else 0L
        fun invoiceFor(day: LocalDate) = if (cardObj == null || invoiceShift == 0L) null else Finance.invoiceYm(cardObj, day).plusMonths(invoiceShift)
        val base = Tx(Ids.new(), d.kind, signed, entryDate, desc, category, paid, accountId, cardId, scheduledDate = scheduledDate, note = Tx.cleanNote(d.note), invoice = invoiceFor(entryDate))
        val added = if (n > 1) {
            val values = if (d.repsMode == RepsMode.EACH) List(n) { value } else Finance.splitInstallments(value, n)
            if (values.any { it <= 0 }) return err("O valor é pequeno demais para tantas parcelas.", "Valor inválido")
            val group = Ids.new()
            values.mapIndexed { i, v ->
                val installmentPaid = card || (i == 0 && d.paid)
                base.copy(
                    id = Ids.new(), value = v,
                    date = if (i == 0) entryDate else date.plusMonthsClamped(i.toLong()),
                    invoice = invoiceFor(if (i == 0) entryDate else date.plusMonthsClamped(i.toLong())),
                    paid = installmentPaid,
                    scheduledDate = if (i == 0 && installmentPaid) scheduledDate else null,
                    desc = parcelDesc(desc, i + 1, n), groupId = group, parcelN = i + 1, parcelTotal = n,
                )
            }
        } else listOf(base)
        var rec = s.recurring
        // a recorrência guarda até 120 caracteres (o limite lido de volta do arquivo); sem cortar aqui, o fim se perdia na próxima abertura
        if (d.recurring) rec = rec + Recurring(Ids.new(), d.kind, desc.take(REC_DESC_MAX).trimEnd(), value, category, accountId, cardId, date.dayOfMonth, true, date, date.ym())
        return ok(s, s.copy(txs = s.txs + added, recurring = rec))
    }

    const val TX_DESC_MAX = 200
    /** prefixo das parcelas antecipadas (ANTECIPAR.md) */
    const val ANTICIPATED = "Antecipada · "
    const val REC_DESC_MAX = 120

    /** "Notebook (3/10)": corta a descrição antes do sufixo para o total caber em [TX_DESC_MAX] (senão o sufixo sumia ao reler). */
    fun parcelDesc(desc: String, n: Int, total: Int): String {
        val suffix = " ($n/$total)"
        return desc.take(TX_DESC_MAX - suffix.length).trimEnd() + suffix
    }

    /** Parcelas seguintes do mesmo grupo (para perguntar se exclui junto). */
    fun laterParcels(s: AppState, id: String): List<Tx> {
        val t = s.txs.firstOrNull { it.id == id } ?: return emptyList()
        if (t.groupId.isEmpty()) return emptyList()
        return s.txs.filter { it.groupId == t.groupId && it.id != t.id && !it.date.isBefore(t.date) }
    }

    // ---------------- fatura da compra (FATURA-DA-COMPRA.md) ----------------

    /** Parcelas seguintes da mesma compra no mesmo cartão (pelo número da parcela; sem número, pela data). */
    private fun laterInGroup(s: AppState, t: Tx): List<Tx> = if (t.groupId.isEmpty()) emptyList() else s.txs.filter {
        it.id != t.id && it.groupId == t.groupId && it.cardId == t.cardId &&
            (if (t.parcelN > 0 && it.parcelN > 0) it.parcelN > t.parcelN else it.date.isAfter(t.date))
    }

    /** A compra vai [months] faturas para frente (ou para trás, se negativo). Volta a automática quando coincide. */
    private fun shiftInvoice(s: AppState, t: Tx, months: Long): Tx {
        val c = s.card(t.cardId) ?: return t
        val target = Finance.txInvoiceYm(c, t).plusMonths(months)
        return t.copy(invoice = target.takeIf { it != Finance.invoiceYm(c, t.date) })
    }

    /**
     * Mover uma compra do cartão para a fatura anterior ([months] = −1) ou para a seguinte (+1). Numa compra parcelada,
     * as parcelas seguintes vão junto. A data da compra não muda: só a fatura em que ela entra.
     */
    fun moveInvoice(s: AppState, id: String, months: Int): Outcome {
        val t = s.txs.firstOrNull { it.id == id } ?: return err("Lançamento não encontrado.")
        if (!t.isCard || t.kind != Kind.EXPENSE) return err("Só compras no cartão têm fatura.", "Mover de fatura")
        if (s.card(t.cardId) == null) return err("O cartão desta compra não existe mais.", "Mover de fatura")
        if (months == 0 || kotlin.math.abs(months) > 24) return err("Escolha a fatura anterior ou a seguinte.", "Mover de fatura")
        val ids = (laterInGroup(s, t) + t).map { it.id }.toHashSet()
        return ok(s.copy(txs = s.txs.map { if (it.id in ids) shiftInvoice(s, it, months.toLong()) else it }))
    }

    // ---------------- antecipar parcelas (ANTECIPAR.md) ----------------
    /**
     * Parcelas da mesma compra no cartão que ainda vão cair em faturas futuras (depois da fatura aberta hoje),
     * na ordem das parcelas. Vazio se [id] não é uma parcela de compra no cartão.
     */
    fun futureParcels(s: AppState, id: String, today: LocalDate = LocalDate.now()): List<Tx> {
        val t = s.txs.firstOrNull { it.id == id } ?: return emptyList()
        if (t.groupId.isEmpty() || !t.isCard || t.value <= 0) return emptyList()
        val card = s.card(t.cardId) ?: return emptyList()
        val open = Finance.invoiceYm(card, today)
        return s.txs.filter { it.groupId == t.groupId && it.cardId == t.cardId && it.value > 0 && Finance.txInvoiceYm(card, it).isAfter(open) }
            .sortedWith(compareBy<Tx>({ it.date }, { it.parcelN }))
    }

    /**
     * Antecipar as últimas [count] parcelas futuras de uma compra no cartão: como no app do banco, elas vão para a
     * fatura aberta (data de hoje), e o [discount] informado (opcional) entra como estorno no mesmo cartão, na mesma
     * categoria. As parcelas antecipadas são sempre as últimas: o parcelamento acaba antes.
     * [payNow]: o valor (parcelas − desconto) sai hoje da conta [accountId] como pagamento da fatura, e o limite do
     * cartão volta na hora. Desligado, ele fica na fatura aberta para pagar no vencimento, como os outros gastos.
     */
    fun anticipateParcels(
        s: AppState, id: String, count: Int, discount: String, today: LocalDate = LocalDate.now(),
        payNow: Boolean = false, accountId: String = "",
    ): Outcome {
        val future = futureParcels(s, id, today)
        if (future.isEmpty()) return err("Esta compra não tem parcelas em faturas futuras para antecipar.", "Antecipar parcelas")
        if (count !in 1..future.size) return err("Escolha de 1 a ${future.size} parcelas.", "Antecipar parcelas")
        val chosen = future.takeLast(count)
        val sum = chosen.sumOf { it.value }
        val off = if (discount.isBlank()) 0L else Money.parse(discount) ?: return err("Informe o desconto em reais. Ex.: 12,34", "Desconto inválido")
        if (off < 0) return err("O desconto não pode ser negativo.", "Desconto inválido")
        if (off >= sum) return err("O desconto precisa ser menor que o valor das parcelas antecipadas (${Money.format(sum)}).", "Desconto inválido")
        val ids = chosen.map { it.id }.toHashSet()
        // "Antecipada · Notebook (10/10)": o sufixo da parcela continua no fim (Debts.baseName e o agrupamento dependem dele)
        val moved = s.txs.map {
            if (it.id !in ids) it
            else it.copy(date = today, scheduledDate = null, invoice = null, desc = if (it.desc.startsWith(ANTICIPATED)) it.desc else (ANTICIPATED + it.desc).take(TX_DESC_MAX))
        }
        val first = chosen.first()
        val name = Debts.baseName(first.desc)
        val refund = if (off > 0) listOf(Tx(
            Ids.new(), Kind.EXPENSE, -off, today,
            ("Desconto da antecipação · $name").take(TX_DESC_MAX).trimEnd(),
            first.category, true, first.accountId, first.cardId,
        )) else emptyList()
        val payment = if (payNow) {
            val acc = s.account(accountId)?.id ?: first.accountId.takeIf { s.account(it) != null } ?: s.accounts[0].id
            listOf(Tx(
                Ids.new(), Kind.EXPENSE, sum - off, today,
                ("Antecipação · $name").take(TX_DESC_MAX).trimEnd(),
                AppState.CARD_PAYMENT_CAT, true, acc, cardPayment = first.cardId,
                // paga as parcelas que acabaram de entrar na fatura aberta, e não uma fatura anterior
                invoice = s.card(first.cardId)?.let { Finance.invoiceYm(it, today) },
            ))
        } else emptyList()
        return ok(s, s.copy(txs = moved + refund + payment))
    }

    fun deleteTx(s: AppState, id: String, withLater: Boolean): AppState {
        val ids = HashSet<String>().apply { add(id); if (withLater) laterParcels(s, id).forEach { add(it.id) } }
        // transferência: os dois lados saem juntos (um lado sozinho mexeria no saldo de uma conta só)
        s.txs.firstOrNull { it.id == id }?.takeIf { it.isTransfer }?.let { t -> s.txs.filter { it.transferId == t.transferId }.forEach { ids.add(it.id) } }
        // excluir uma reserva para meta desfaz o valor na meta (guardado volta a diminuir; retirada volta a somar)
        var goals = s.goals
        s.txs.filter { it.id in ids && it.isGoal }.forEach { t ->
            goals = goals.map { g ->
                if (g.id != t.goalId) g
                else g.copy(saved = (if (t.kind == Kind.EXPENSE) g.saved - t.value else g.saved + t.value).coerceAtLeast(0L), closed = g.closed - t.date.ym())
            }
        }
        return s.copy(txs = s.txs.filterNot { it.id in ids }, goals = goals)
    }

    /** Pago/pendente. Compra no cartão e pagamento de fatura não alternam: desmarcar um pagamento de fatura
     *  reabria a fatura e deixava o pagamento pendente, descontando o mesmo valor duas vezes. */
    fun canTogglePaid(t: Tx) = !t.isCard && t.isFlow && !t.isProjected

    fun togglePaid(s: AppState, id: String, today: LocalDate = LocalDate.now()): AppState =
        s.copy(txs = s.txs.map { t ->
            if (t.id != id || !canTogglePaid(t)) t
            else if (t.paid) t.copy(paid = false, date = t.scheduledDate ?: t.date, scheduledDate = null)
            else t.copy(paid = true, scheduledDate = t.date.takeIf { it != today }, date = today)
        })

    // ---------------- transferências entre contas ----------------
    /**
     * Cria ou edita ([transferId]) uma transferência: sai de [fromId] e entra em [toId], com o mesmo valor e data,
     * sempre realizada (transferência futura não existe: o saldo mudaria antes da hora). Não conta como receita
     * nem despesa (TRANSFERENCIAS.md).
     */
    fun saveTransfer(
        s: AppState, transferId: String?, fromId: String, toId: String, value: String, date: LocalDate?, desc: String,
        today: LocalDate = LocalDate.now(),
    ): Outcome {
        if (s.accounts.size < 2) return err("Cadastre outra conta em Meu dinheiro para transferir entre elas.", "Uma conta só")
        val v = Money.parse(value)
        if (v == null || v <= 0) return err("Informe um valor maior que zero. Ex.: 250,00", "Valor inválido")
        val d = date ?: return err("Informe uma data válida.", "Data inválida")
        if (d.isAfter(today)) return err("A transferência entra no saldo na hora. Lance no dia em que ela acontecer.", "Data no futuro")
        if (s.account(fromId) == null || s.account(toId) == null) return err("Escolha a conta de origem e a de destino.", "Conta não encontrada")
        if (fromId == toId) return err("A conta de origem e a de destino precisam ser diferentes.", "Mesma conta")
        val text = Transfers.desc(desc)
        if (transferId != null) {
            val l = Transfers.legs(s, transferId) ?: return err("Transferência não encontrada.")
            val out = l.out.copy(value = v, date = d, desc = text, accountId = fromId)
            val into = l.into.copy(value = v, date = d, desc = text, accountId = toId)
            return ok(s.copy(txs = s.txs.map { when (it.id) { out.id -> out; into.id -> into; else -> it } }))
        }
        val tid = Ids.new()
        fun leg(kind: Kind, acc: String) = Tx(Ids.new(), kind, v, d, text, AppState.TRANSFER_CAT, true, acc, transferId = tid)
        return ok(s, s.copy(txs = s.txs + leg(Kind.EXPENSE, fromId) + leg(Kind.INCOME, toId)))
    }

    // ---------------- metas ----------------
    /**
     * [move]: quanto guardar (positivo) ou retirar (negativo) agora. Com [fromAccount], o valor sai da conta
     * [accountId] (ou volta para ela) num lançamento de reserva para meta, que não conta como despesa nem receita.
     * Sem [fromAccount], só o valor guardado na meta muda (como antes da 1.7.0).
     */
    fun saveGoal(
        s: AppState, id: String?, name: String, target: String, move: String, deadline: LocalDate?, monthly: String,
        fromAccount: Boolean = false, accountId: String = "", today: LocalDate = LocalDate.now(), outside: Boolean? = null,
    ): Outcome {
        val n = name.trim().take(60)
        val t = Money.parse(target)
        val m = if (monthly.isBlank()) 0L else Money.parse(monthly)
        if (n.isEmpty()) return err("Informe o nome da meta.")
        if (t == null || t <= 0) return err("Informe um valor de meta maior que zero. Ex.: 1500,50")
        if (m == null || m < 0) return err("Contribuição mensal inválida.")
        val mv = if (move.isBlank()) 0L else Money.parse(move) ?: return err("Valor a guardar inválido.")
        // [outside] null = quem chama não escolheu onde a meta é guardada: fica como está
        val keep = accountId.takeIf { outside == false && s.account(it) != null } ?: ""
        if (id == null) {
            if (mv < 0) return err("Valor a guardar inválido.")
            if (mv > t) return err("O valor para começar é maior do que a meta.")
            val g = Goal(Ids.new(), n, t, 0, deadline, m, keep, outside == true)
            val created = s.copy(goals = s.goals + g)
            if (mv == 0L) return ok(s, created)
            return when (val o = GoalMonths.save(created, g.id, today.ym(), mv, today)) { is Outcome.Ok -> ok(s, o.state); is Outcome.Err -> o }
        }
        val old = s.goals.firstOrNull { it.id == id } ?: return err("Meta não encontrada.")
        val saved = try { Math.addExact(old.saved, mv).coerceAtLeast(0L) }
        catch (_: ArithmeticException) { return err("O valor guardado excede o limite seguro.", "Limite financeiro excedido") }
        // o que mudou de fato (uma retirada maior que o guardado para no zero)
        val moved = saved - old.saved
        // guardado sem sair da conta: fica anotado no mês, para a tela da meta saber que ele foi feito
        val marks = if (fromAccount || moved == 0L) old.marks
        else maxOf(0L, (old.marks[today.ym()] ?: 0L) + moved).let { v -> if (v == 0L) old.marks - today.ym() else old.marks + (today.ym() to v) }
        val goals = s.goals.map { if (it.id == id) it.copy(name = n, target = t, deadline = deadline, monthly = m, saved = saved, marks = marks,
            outside = outside ?: it.outside, account = if (outside == null) it.account else keep.ifEmpty { it.account }) else it }
        if (!fromAccount || moved == 0L) return ok(s.copy(goals = goals))
        val acc = if (s.account(accountId) != null) accountId else s.accounts[0].id
        val tx = goalTx(n, id, moved, acc, today)
        return ok(s, s.copy(goals = goals, txs = s.txs + tx))
    }

    /** Lançamento de reserva: [moved] > 0 sai da conta para a meta; < 0 volta da meta para a conta. */
    internal fun goalTx(goalName: String, goalId: String, moved: Cents, accountId: String, date: LocalDate, prefix: String? = null): Tx {
        val label = prefix ?: if (moved > 0) "Meta" else "Retirada da meta"
        return Tx(
            Ids.new(), if (moved > 0) Kind.EXPENSE else Kind.INCOME, Math.abs(moved), date,
            "$label › $goalName".take(TX_DESC_MAX), AppState.GOAL_CAT, true, accountId, goalId = goalId,
        )
    }

    /** Quanto desta meta saiu das contas pelo Finan+ e ainda não voltou (o que volta ao excluir a meta). */
    fun goalFromAccounts(s: AppState, id: String): Cents {
        val g = s.goals.firstOrNull { it.id == id } ?: return 0L
        val net = s.txs.filter { it.goalId == id }.sumOf { if (it.kind == Kind.EXPENSE) it.value else -it.value }
        return net.coerceIn(0L, g.saved)
    }

    /** Exclui a meta. O que saiu das contas para ela volta para a conta do último depósito (lançamento
     *  "Meta excluída › nome"); os lançamentos antigos ficam no histórico. */
    fun deleteGoal(s: AppState, id: String, today: LocalDate = LocalDate.now()): AppState {
        val g = s.goals.firstOrNull { it.id == id } ?: return s
        val back = goalFromAccounts(s, id)
        val rest = s.copy(goals = s.goals.filterNot { it.id == id })
        if (back <= 0L) return rest
        val acc = s.txs.filter { it.goalId == id && it.kind == Kind.EXPENSE }.maxByOrNull { it.date }?.accountId
            ?.takeIf { s.account(it) != null } ?: s.accounts[0].id
        return rest.copy(txs = rest.txs + goalTx(g.name, id, -back, acc, today, prefix = "Meta excluída"))
    }

    // ---------------- simulações salvas ----------------
    /** Salva uma simulação para rever ([id] = atualizar uma já salva). Não mexe em saldo, metas nem lançamentos. */
    fun saveSimulation(s: AppState, id: String?, name: String, start: Cents, per: Cents, months: Int, target: Cents, buy: Boolean, today: LocalDate): Outcome {
        if (per <= 0 || months !in 1..600 || target <= 0 || start < 0) return err("Complete a simulação antes de salvar.")
        val n = name.trim().take(40).ifEmpty { simulationName(per, buy) }
        val sim = Simulation(id ?: Ids.new(), n, start, per, months, target, today, buy)
        return ok(s, s.copy(sims = if (s.sims.any { it.id == sim.id }) s.sims.map { if (it.id == sim.id) sim else it } else listOf(sim) + s.sims))
    }

    fun simulationName(per: Cents, buy: Boolean) = if (buy) "Compra" else "Guardar ${Money.format(per)} por mês"

    fun deleteSimulation(s: AppState, id: String): AppState = s.copy(sims = s.sims.filterNot { it.id == id })

    // ---------------- contas ----------------
    fun saveAccount(s: AppState, id: String?, name: String, initial: String, inTotal: Boolean = true): Outcome {
        val n = name.trim().take(40)
        val ini = if (initial.isBlank()) 0L else Money.parse(initial)
        if (n.isEmpty()) return err("Informe o nome da conta.")
        if (ini == null) return err("Saldo inicial inválido. Ex.: 1.250,00 ou -300")
        // pelo menos uma conta precisa contar no Saldo atual do Início (SALDO-ISOLADO.md)
        if (!inTotal && s.accounts.none { it.id != id && it.inTotal })
            return err("Deixe pelo menos uma conta contando no Saldo atual.", "Saldo atual")
        if (id == null) return ok(s, s.copy(accounts = s.accounts + Account(Ids.new(), n, ini, inTotal)))
        return ok(s.copy(accounts = s.accounts.map { if (it.id == id) it.copy(name = n, initial = ini, inTotal = inTotal) else it }))
    }

    fun deleteAccount(s: AppState, id: String): Outcome {
        if (s.accounts.size <= 1) return err("Mantenha pelo menos uma conta.", "Conta necessária")
        if (s.txs.any { it.accountId == id && !it.isCard }) return err("Mova ou exclua os lançamentos desta conta antes.", "Conta em uso")
        if (s.recurring.any { it.accountId == id && it.cardId.isEmpty() }) return err("Há recorrências usando esta conta. Edite ou exclua essas recorrências antes.", "Conta em uso")
        val rest = s.accounts.filterNot { it.id == id }
        val first = rest[0].id
        return ok(s.copy(
            accounts = rest,
            txs = s.txs.map { if (it.accountId == id) it.copy(accountId = first) else it },
            recurring = s.recurring.map { if (it.accountId == id) it.copy(accountId = first) else it },
            goals = s.goals.map { if (it.account == id) it.copy(account = "") else it },
        ))
    }

    // ---------------- cartões ----------------
    fun saveCard(s: AppState, id: String?, name: String, limit: String, close: String, due: String): Outcome {
        val n = name.trim().take(40)
        val lim = if (limit.isBlank()) 0L else Money.parse(limit)
        val c = close.trim().toIntOrNull(); val d = due.trim().toIntOrNull()
        if (n.isEmpty()) return err("Informe o nome do cartão.")
        if (lim == null || lim < 0) return err("Limite inválido.")
        if (c == null || d == null || c !in 1..31 || d !in 1..31) return err("Os dias de fechamento e vencimento devem estar entre 1 e 31.")
        if (id == null) return ok(s, s.copy(cards = s.cards + Card(Ids.new(), n, lim, c, d)))
        return ok(s.copy(cards = s.cards.map { if (it.id == id) it.copy(name = n, limit = lim, close = c, due = d) else it }))
    }

    fun deleteCard(s: AppState, id: String): Outcome {
        if (s.txs.any { it.cardId == id || it.cardPayment == id }) return err("Este cartão tem compras ou pagamentos registrados. Exclua esses lançamentos antes de excluir o cartão.", "Cartão em uso")
        if (s.recurring.any { it.cardId == id }) return err("Há recorrências usando este cartão. Edite ou exclua essas recorrências antes.", "Cartão em uso")
        return ok(s.copy(cards = s.cards.filterNot { it.id == id }))
    }

    /** [invoice]: a fatura paga, que pode ser uma futura (ADIANTAR-FATURA.md); null = a mais antiga em aberto. */
    fun payInvoice(s: AppState, cardId: String, value: String, accountId: String, date: LocalDate?, invoice: java.time.YearMonth? = null): Outcome {
        val c = s.card(cardId) ?: return err("Cartão não encontrado.")
        val v = Money.parse(value)
        if (v == null || v <= 0) return err("Informe um valor maior que zero.")
        if (date == null) return err("Informe uma data válida.")
        val acc = if (s.account(accountId) != null) accountId else s.accounts[0].id
        return ok(s, s.copy(txs = s.txs + Tx(Ids.new(), Kind.EXPENSE, v, date, "Pagamento fatura ${c.name}", AppState.CARD_PAYMENT_CAT, true, acc, cardPayment = c.id, invoice = invoice)))
    }

    // ---------------- recorrências ----------------
    fun saveRecurring(
        s: AppState, id: String?, kind: Kind, desc: String, value: String, day: String, category: String,
        accountId: String, cardId: String, active: Boolean, start: LocalDate?, today: LocalDate,
    ): Outcome {
        val ds = desc.trim().take(REC_DESC_MAX); val v = Money.parse(value); val dd = day.trim().toIntOrNull()
        if (ds.isEmpty()) return err("Informe uma descrição.")
        if (v == null || v <= 0) return err("Informe um valor maior que zero.")
        if (dd == null || dd !in 1..31) return err("O dia deve estar entre 1 e 31.")
        val acc = if (s.account(accountId) != null) accountId else s.accounts[0].id
        val card = if (kind == Kind.EXPENSE && s.card(cardId) != null) cardId else ""
        val cat = category.ifBlank { s.cats.of(kind)[0] }
        val next = if (id == null) {
            if (start == null) return err("Informe a data de início.")
            s.copy(recurring = s.recurring + Recurring(Ids.new(), kind, ds, v, cat, acc, card, dd, true, start, null))
        } else s.copy(recurring = s.recurring.map {
            if (it.id != id) it
            else it.copy(kind = kind, desc = ds, value = v, day = dd, category = cat, accountId = acc, cardId = card, active = active,
                last = if (!it.active && active) resumedLast(it.last, today) else it.last)
        })
        return ok(s, Finance.generateRecurring(next, today).first)
    }

    /** Ao reativar uma recorrência pausada, os meses parados não geram lançamento: retoma a partir do mês atual.
     *  (Antes, reativar em outubro uma recorrência pausada em março criava 7 lançamentos pendentes de uma vez.) */
    fun resumedLast(last: java.time.YearMonth?, today: LocalDate): java.time.YearMonth {
        val prev = today.ym().minusMonths(1)
        return if (last != null && last.isAfter(prev)) last else prev
    }

    fun deleteRecurring(s: AppState, id: String) = s.copy(recurring = s.recurring.filterNot { it.id == id })

    // ---------------- limites ----------------
    fun saveLimit(s: AppState, old: String?, category: String, value: String): Outcome {
        val v = Money.parse(value)
        if (category.isBlank()) return err("Escolha uma categoria.")
        if (v == null || v <= 0) return err("Informe um valor maior que zero.")
        val m = LinkedHashMap(s.limits)
        if (old != null && old != category) m.remove(old)
        m[category] = v
        return ok(s.copy(limits = m))
    }

    fun deleteLimit(s: AppState, category: String) = s.copy(limits = s.limits - category)

    // ---------------- categorias ----------------
    /**
     * Nomes que a migração de categorias (TxForm.migrate) tiraria da lista de despesas logo depois de salvar:
     * a categoria "sumia" sem aviso. Agora o app explica na hora. null = nome permitido.
     */
    fun reservedCategoryName(kind: Kind, name: String): Outcome.Err? {
        if (kind != Kind.EXPENSE) return null
        if (Debts.isDebtCategory(name) && !sameName(name.trim(), Debts.CATEGORY))
            return Outcome.Err("Nome reservado", "Use a categoria ${Debts.CATEGORY} para empréstimos e financiamentos.")
        if (TxForm.isPaymentLike(name))
            return Outcome.Err("Nome reservado", "Cartão e limite especial agora são formas de pagamento. Escolha o cartão em “Pagar com” na hora do lançamento.")
        return null
    }

    fun addCategory(s: AppState, kind: Kind, name: String): Outcome {
        val n = name.trim().take(40)
        if (n.isEmpty()) return err("Digite o nome da categoria.", "Nome vazio")
        reservedCategoryName(kind, n)?.let { return it }
        if (s.cats.of(kind).any { sameName(it, n) }) return err("Essa categoria já existe.", "Categoria duplicada")
        return ok(s, s.copy(cats = s.cats.with(kind, s.cats.of(kind) + n)))
    }

    fun renameCategory(s: AppState, kind: Kind, old: String, name: String): Outcome {
        val n = name.trim().take(40)
        if (n.isEmpty()) return err("Informe um nome.", "Nome vazio")
        if (n == old) return ok(s)
        reservedCategoryName(kind, n)?.let { return it }
        if (s.cats.of(kind).any { it != old && sameName(it, n) }) return err("Essa categoria já existe.", "Categoria duplicada")
        val limits = if (kind == Kind.EXPENSE && old in s.limits) LinkedHashMap(s.limits).apply { put(n, remove(old)!!) } else s.limits
        return ok(s.copy(
            cats = s.cats.with(kind, s.cats.of(kind).map { if (it == old) n else it }),
            txs = s.txs.map { if (it.kind == kind && it.category == old) it.copy(category = n) else it },
            recurring = s.recurring.map { if (it.kind == kind && it.category == old) it.copy(category = n) else it },
            limits = limits,
            cume = if (kind != Kind.EXPENSE) s.cume else s.cume.copy(parts = s.cume.parts.mapKeys { (k, _) -> if (k == Cume.catKey(old)) Cume.catKey(n) else k }),
        ))
    }

    /** Verifica se pode excluir; retorna a mensagem de confirmação (ou erro). */
    fun checkDeleteCategory(s: AppState, kind: Kind, name: String): Outcome {
        if (s.cats.of(kind).size <= 1) return err("Mantenha pelo menos uma categoria de ${if (kind == Kind.EXPENSE) "despesa" else "receita"}.", "Categoria necessária")
        if (s.recurring.any { it.kind == kind && it.category == name }) return err("Esta categoria está sendo usada por uma recorrência. Altere ou exclua a recorrência primeiro.", "Categoria em uso")
        return ok(s)
    }

    fun deleteCategory(s: AppState, kind: Kind, name: String) = s.copy(
        cats = s.cats.with(kind, s.cats.of(kind).filterNot { it == name }),
        limits = if (kind == Kind.EXPENSE) s.limits - name else s.limits,
    )

    fun categoryUseCount(s: AppState, kind: Kind, name: String) = s.txs.count { it.kind == kind && it.category == name }
}
