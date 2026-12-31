// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.finanplus.R
import com.finanplus.core.AppState
import com.finanplus.core.assist.Text as AssistText
import com.finanplus.ui.theme.Fin

/**
 * Ícones do app: Phosphor Icons (peso Regular), em tamanhos contidos (18–22dp).
 * [filled] é a versão Fill: aba ativa da barra inferior, círculos ([IconTile]) e títulos dos blocos.
 * Os desenhos estão em res/drawable/ph_*.xml (Phosphor Icons, licença MIT, compatível com a GPL-3.0).
 */
enum class Ico(@DrawableRes val res: Int, @DrawableRes val filled: Int = 0) {
    HOME(R.drawable.ph_house, filled = R.drawable.ph_house_fill),
    MOVES(R.drawable.ph_arrows_left_right, filled = R.drawable.ph_arrows_left_right_fill),
    REPORTS(R.drawable.ph_chart_pie_slice, filled = R.drawable.ph_chart_pie_slice_fill),
    SETTINGS(R.drawable.ph_gear_six, filled = R.drawable.ph_gear_six_fill),
    ADD(R.drawable.ph_plus, filled = R.drawable.ph_plus_fill),
    REMOVE(R.drawable.ph_minus, filled = R.drawable.ph_minus_fill),
    GOAL(R.drawable.ph_flag, filled = R.drawable.ph_flag_fill),
    /** Cume (CUME.md) */
    PEAK(R.drawable.ph_mountains, filled = R.drawable.ph_mountains_fill),
    CHECK(R.drawable.ph_check, filled = R.drawable.ph_check_fill),
    CARD(R.drawable.ph_credit_card, filled = R.drawable.ph_credit_card_fill),
    INFO(R.drawable.ph_info, filled = R.drawable.ph_info_fill),
    /** Apoiar o Finan+ (DOACAO.md): mão com coração, para não confundir com a categoria Saúde. */
    DONATE(R.drawable.ph_hand_heart, filled = R.drawable.ph_hand_heart_fill),
    EDIT(R.drawable.ph_pencil_simple, filled = R.drawable.ph_pencil_simple_fill),
    GAMES(R.drawable.ph_game_controller, filled = R.drawable.ph_game_controller_fill),
    TREND(R.drawable.ph_trend_up, filled = R.drawable.ph_trend_up_fill),
    EXPAND(R.drawable.ph_caret_down, filled = 0),
    // tabela de ícones do redesign (REDESIGN-COERENCIA.md): um conceito, um ícone
    PALETTE(R.drawable.ph_palette, filled = R.drawable.ph_palette_fill),
    BELL(R.drawable.ph_bell, filled = R.drawable.ph_bell_fill),
    CALC(R.drawable.ph_calculator, filled = R.drawable.ph_calculator_fill),
    WIFI(R.drawable.ph_wifi_high, filled = R.drawable.ph_wifi_high_fill),
    DATABASE(R.drawable.ph_database, filled = R.drawable.ph_database_fill),
    SCIENCE(R.drawable.ph_flask, filled = R.drawable.ph_flask_fill),
    DEBT(R.drawable.ph_invoice, filled = R.drawable.ph_invoice_fill),
    TAG(R.drawable.ph_tag, filled = R.drawable.ph_tag_fill),
    SPEED(R.drawable.ph_gauge, filled = R.drawable.ph_gauge_fill),
    DRAG(R.drawable.ph_dots_six_vertical, filled = R.drawable.ph_dots_six_vertical_fill),
    ARCHIVE(R.drawable.ph_archive, filled = R.drawable.ph_archive_fill),
    LOCK(R.drawable.ph_lock_simple, filled = R.drawable.ph_lock_simple_fill),
    ASSIST(R.drawable.ph_sparkle, filled = R.drawable.ph_sparkle_fill),
    FINGERPRINT(R.drawable.ph_fingerprint_simple, filled = R.drawable.ph_fingerprint_simple_fill),
    UP(R.drawable.ph_arrow_up, filled = R.drawable.ph_arrow_up_fill),
    DOWN(R.drawable.ph_arrow_down, filled = R.drawable.ph_arrow_down_fill),
    BACKSPACE(R.drawable.ph_backspace, filled = R.drawable.ph_backspace_fill),
    DROPDOWN(R.drawable.ph_caret_down, filled = 0),
    WARNING(R.drawable.ph_warning, filled = R.drawable.ph_warning_fill),
    SHIELD(R.drawable.ph_shield, filled = R.drawable.ph_shield_fill),
    CALENDAR(R.drawable.ph_calendar_dots, filled = R.drawable.ph_calendar_dots_fill),
    LIST(R.drawable.ph_list_bullets, filled = R.drawable.ph_list_bullets_fill),
    PREV(R.drawable.ph_caret_left, filled = 0),
    NEXT(R.drawable.ph_caret_right, filled = 0),
    SEARCH(R.drawable.ph_magnifying_glass, filled = R.drawable.ph_magnifying_glass_fill),
    CLOSE(R.drawable.ph_x, filled = R.drawable.ph_x_fill),
    RECEIPT(R.drawable.ph_receipt, filled = R.drawable.ph_receipt_fill),
    TUNE(R.drawable.ph_sliders_horizontal, filled = R.drawable.ph_sliders_horizontal_fill),
    WALLET(R.drawable.ph_wallet, filled = R.drawable.ph_wallet_fill),
    FORECAST(R.drawable.ph_chart_bar, filled = R.drawable.ph_chart_bar_fill),
    // Receita / Falta receber e Despesa / Falta pagar: setas no círculo (preenchem melhor o quadrado que a seta solta)
    INCOME(R.drawable.ph_arrow_circle_up, filled = R.drawable.ph_arrow_circle_up_fill),
    EXPENSE(R.drawable.ph_arrow_circle_down, filled = R.drawable.ph_arrow_circle_down_fill),
    LIMIT(R.drawable.ph_target, filled = R.drawable.ph_target_fill),
    GROUP(R.drawable.ph_users_three, filled = R.drawable.ph_users_three_fill),
    SHARE(R.drawable.ph_share_network, filled = R.drawable.ph_share_network_fill),
    ATTACH(R.drawable.ph_paperclip, filled = R.drawable.ph_paperclip_fill),

    // visual "Hoje em um relance"
    EYE(R.drawable.ph_eye, filled = R.drawable.ph_eye_fill),
    EYE_OFF(R.drawable.ph_eye_slash, filled = R.drawable.ph_eye_slash_fill),
    CHECK_CIRCLE(R.drawable.ph_check_circle, filled = R.drawable.ph_check_circle_fill),
    BARCODE(R.drawable.ph_barcode, filled = R.drawable.ph_barcode_fill),
    PDF(R.drawable.ph_file_pdf, filled = R.drawable.ph_file_pdf_fill),
    TRASH(R.drawable.ph_trash, filled = R.drawable.ph_trash_fill),
    SEND(R.drawable.ph_paper_plane_tilt, filled = R.drawable.ph_paper_plane_tilt_fill),
    UNDO(R.drawable.ph_arrow_u_up_left, filled = R.drawable.ph_arrow_u_up_left_fill),
    IMAGE(R.drawable.ph_image, filled = R.drawable.ph_image_fill),
    LAPTOP(R.drawable.ph_laptop, filled = R.drawable.ph_laptop_fill),
    RESTORE(R.drawable.ph_clock_counter_clockwise, filled = R.drawable.ph_clock_counter_clockwise_fill),
    TABLE(R.drawable.ph_table, filled = R.drawable.ph_table_fill),
    SAVE(R.drawable.ph_floppy_disk, filled = R.drawable.ph_floppy_disk_fill),
    USER(R.drawable.ph_user, filled = R.drawable.ph_user_fill),
    ROBOT(R.drawable.ph_robot, filled = R.drawable.ph_robot_fill),
    SCALES(R.drawable.ph_scales, filled = R.drawable.ph_scales_fill),
    PLAY(R.drawable.ph_play_circle, filled = R.drawable.ph_play_circle_fill),
    TEXT(R.drawable.ph_text_aa, filled = R.drawable.ph_text_aa_fill),
    CERTIFICATE(R.drawable.ph_certificate, filled = R.drawable.ph_certificate_fill),
    STACK(R.drawable.ph_stack, filled = R.drawable.ph_stack_fill),
    PIX(R.drawable.ph_pix_logo, filled = R.drawable.ph_pix_logo_fill),
    COPY(R.drawable.ph_copy, filled = R.drawable.ph_copy_fill),

    // categorias
    FOOD(R.drawable.ph_shopping_cart, filled = R.drawable.ph_shopping_cart_fill),
    RESTAURANT(R.drawable.ph_fork_knife, filled = R.drawable.ph_fork_knife_fill),
    TRANSPORT(R.drawable.ph_car, filled = R.drawable.ph_car_fill),
    FUEL(R.drawable.ph_gas_pump, filled = R.drawable.ph_gas_pump_fill),
    HEALTH(R.drawable.ph_heart, filled = R.drawable.ph_heart_fill),
    FITNESS(R.drawable.ph_barbell, filled = R.drawable.ph_barbell_fill),
    LEISURE(R.drawable.ph_film_slate, filled = R.drawable.ph_film_slate_fill),
    SUBSCRIPTIONS(R.drawable.ph_monitor_play, filled = R.drawable.ph_monitor_play_fill),
    EDUCATION(R.drawable.ph_graduation_cap, filled = R.drawable.ph_graduation_cap_fill),
    OTHER(R.drawable.ph_dots_three, filled = R.drawable.ph_dots_three_fill),
    SALARY(R.drawable.ph_money, filled = R.drawable.ph_money_fill),
    EXTRA(R.drawable.ph_coins, filled = R.drawable.ph_coins_fill),
    INVEST(R.drawable.ph_piggy_bank, filled = R.drawable.ph_piggy_bank_fill),
    PETS(R.drawable.ph_paw_print, filled = R.drawable.ph_paw_print_fill),
    CLOTHES(R.drawable.ph_t_shirt, filled = R.drawable.ph_t_shirt_fill),
    SHOPPING(R.drawable.ph_shopping_bag, filled = R.drawable.ph_shopping_bag_fill),
    BEAUTY(R.drawable.ph_flower_lotus, filled = R.drawable.ph_flower_lotus_fill),
    TAXES(R.drawable.ph_receipt, filled = R.drawable.ph_receipt_fill),
    GIFTS(R.drawable.ph_gift, filled = R.drawable.ph_gift_fill),
    BANK(R.drawable.ph_bank, filled = R.drawable.ph_bank_fill),
    WORK(R.drawable.ph_briefcase, filled = R.drawable.ph_briefcase_fill),
    REPEAT(R.drawable.ph_repeat, filled = R.drawable.ph_repeat_fill),
    /** transferência entre contas */
    TRANSFER(R.drawable.ph_swap, filled = R.drawable.ph_swap_fill),
}

/** Ícone com a cor do tema. Com [description] nulo o ícone é decorativo (o texto ao lado já descreve). */
@Composable
fun AppIcon(
    icon: Ico,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    filled: Boolean = false,
    description: String? = null,
) {
    val sem = if (description == null) Modifier.clearAndSetSemantics { } else Modifier.clearAndSetSemantics { contentDescription = description }
    Icon(
        painterResource(when { filled && icon.filled != 0 -> icon.filled; else -> icon.res }),
        contentDescription = null, tint = tint,
        modifier = modifier.size(size).then(sem),
    )
}

/**
 * Ícone da categoria. Reconhece os nomes padrão e variações comuns,
 * sem diferenciar acento e maiúscula. Categorias desconhecidas: null (o app mostra a inicial).
 */
fun categoryIcon(category: String): Ico? {
    val c = AssistText.fold(category)
    return when {
        category == AppState.CARD_PAYMENT_CAT -> Ico.CARD
        category == AppState.GOAL_CAT -> Ico.GOAL
        category == AppState.TRANSFER_CAT -> Ico.TRANSFER
        c in setOf("alimentacao", "mercado", "supermercado", "comida", "feira") -> Ico.FOOD
        c in setOf("restaurante", "delivery", "lanche", "lanches") -> Ico.RESTAURANT
        c in setOf("transporte", "carro", "uber", "mobilidade") -> Ico.TRANSPORT
        c in setOf("combustivel", "gasolina", "posto") -> Ico.FUEL
        c in setOf("moradia", "casa", "aluguel", "contas") -> Ico.HOME
        c in setOf("saude", "farmacia", "medico") -> Ico.HEALTH
        c in setOf("academia", "esporte", "esportes") -> Ico.FITNESS
        c in setOf("lazer", "diversao", "entretenimento", "viagem") -> Ico.LEISURE
        c in setOf("assinaturas", "assinatura", "streaming") -> Ico.SUBSCRIPTIONS
        c in setOf("educacao", "estudos", "escola", "faculdade", "cursos") -> Ico.EDUCATION
        c in setOf("outros", "outro", "diversos") -> Ico.OTHER
        c in setOf("salario", "pagamento", "pro labore") -> Ico.SALARY
        c in setOf("extra", "extras", "renda extra", "freela", "bonus") -> Ico.EXTRA
        c in setOf("investimentos", "investimento", "poupanca", "rendimentos", "reserva") -> Ico.INVEST
        c in setOf("pets", "pet", "animais") -> Ico.PETS
        c in setOf("vestuario", "roupas", "roupa") -> Ico.CLOTHES
        c in setOf("compras", "shopping") -> Ico.SHOPPING
        c in setOf("beleza", "cuidados pessoais", "estetica") -> Ico.BEAUTY
        c in setOf("impostos", "taxas", "tarifas", "impostos e taxas") -> Ico.TAXES
        c in setOf("presentes", "doacoes", "presente", "doacao") -> Ico.GIFTS
        c in setOf("emprestimo", "emprestimos", "financiamento", "banco", "dividas") -> Ico.BANK
        c in setOf("trabalho", "adiantamento quinzenal", "adiantamento", "comissao") -> Ico.WORK
        // nomes compostos ou criados pela pessoa ("Cartão Itaú", "Empréstimo Caixa", "Meta viagem")
        "cartao" in c || "fatura" in c -> Ico.CARD
        "emprestimo" in c || "financiamento" in c -> Ico.BANK
        "salario" in c -> Ico.SALARY
        c.startsWith("meta") -> Ico.GOAL
        else -> null
    }
}

/**
 * Cor da categoria: a mesma em todo o app, para achar cada uma mais rápido. Categoria criada pela pessoa
 * recebe sempre a mesma cor, escolhida pelo nome.
 */
fun categoryTone(category: String): Tone = when (categoryIcon(category)) {
    Ico.GOAL -> Tone.GOAL
    Ico.CARD, Ico.EDUCATION, Ico.BEAUTY, Ico.PETS -> Tone.CARD
    Ico.TRANSPORT, Ico.FUEL, Ico.RESTAURANT, Ico.WORK, Ico.CLOTHES -> Tone.GOAL
    Ico.HEALTH, Ico.GIFTS, Ico.BANK, Ico.TAXES -> Tone.NEGATIVE
    Ico.LEISURE, Ico.SUBSCRIPTIONS, Ico.SALARY, Ico.INVEST, Ico.FITNESS -> Tone.POSITIVE
    Ico.HOME, Ico.FOOD, Ico.SHOPPING, Ico.EXTRA, Ico.TRANSFER -> Tone.PRIMARY
    Ico.OTHER -> Tone.NEUTRAL
    else -> listOf(Tone.PRIMARY, Tone.POSITIVE, Tone.GOAL, Tone.CARD, Tone.NEGATIVE)[Math.floorMod(AssistText.fold(category).hashCode(), 5)]
}

/** Tom do ícone de um item nas listas (Início e Lançamentos): a cor diz o tipo, não a categoria. */
enum class Tone { NEGATIVE, POSITIVE, PRIMARY, NEUTRAL, GOAL, CARD }

@Composable
fun Tone.color(): Color = Fin.c.let { p -> when (this) { Tone.NEGATIVE -> p.red; Tone.POSITIVE -> p.green; Tone.PRIMARY -> p.accent; Tone.NEUTRAL -> p.muted; Tone.GOAL -> p.goal; Tone.CARD -> p.card } }

/** Tom de um lançamento nas listas: o da categoria; meta em âmbar, transferência em azul e o que é só previsto, neutro. */
fun txTone(category: String, goal: Boolean, neutral: Boolean = false): Tone = when {
    neutral -> Tone.NEUTRAL
    goal -> Tone.GOAL
    else -> categoryTone(category)
}

/** Fundo suave de cada tom, para o círculo do ícone e para o canto dos blocos. */
@Composable
fun Tone.wash(): Color = Fin.c.let { p -> when (this) { Tone.NEGATIVE -> p.washRed; Tone.POSITIVE -> p.washGreen; Tone.PRIMARY -> p.washBlue; Tone.NEUTRAL -> p.washGray; Tone.GOAL -> p.washGoal; Tone.CARD -> p.washCard } }

/** Círculo com fundo suave e o ícone da categoria preenchido, na cor forte do [tone]. */
@Composable
fun CategoryTile(category: String, tone: Tone, size: Dp = 38.dp, icon: Ico? = null) =
    IconTile(icon ?: categoryIcon(category) ?: Ico.OTHER, tone.color(), tone.wash(), size = size)

/** Ícone de categoria solto (sem o quadrado): o da categoria ou, se desconhecida, o genérico (sem letras). */
@Composable
fun CategoryGlyph(category: String, tint: Color) = AppIcon(categoryIcon(category) ?: Ico.OTHER, tint, size = 20.dp)
