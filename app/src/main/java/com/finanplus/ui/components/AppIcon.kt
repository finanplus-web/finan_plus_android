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
 * [filled] é a versão Fill (aba ativa da barra inferior e destaques) e [duo] a Duotone (ícones dentro de quadrados, ver [IconTile]).
 * Os desenhos estão em res/drawable/ph_*.xml (Phosphor Icons, licença MIT, compatível com a GPL-3.0).
 */
enum class Ico(@DrawableRes val res: Int, @DrawableRes val filled: Int = 0, @DrawableRes val duo: Int = 0) {
    HOME(R.drawable.ph_house, filled = R.drawable.ph_house_fill, duo = R.drawable.ph_house_duotone),
    MOVES(R.drawable.ph_arrows_left_right, filled = R.drawable.ph_arrows_left_right_fill, duo = R.drawable.ph_arrows_left_right_duotone),
    REPORTS(R.drawable.ph_chart_pie_slice, filled = R.drawable.ph_chart_pie_slice_fill, duo = R.drawable.ph_chart_pie_slice_duotone),
    SETTINGS(R.drawable.ph_gear_six, filled = R.drawable.ph_gear_six_fill, duo = R.drawable.ph_gear_six_duotone),
    ADD(R.drawable.ph_plus, filled = R.drawable.ph_plus_fill, duo = R.drawable.ph_plus_duotone),
    REMOVE(R.drawable.ph_minus, filled = R.drawable.ph_minus_fill, duo = R.drawable.ph_minus_duotone),
    GOAL(R.drawable.ph_flag, filled = R.drawable.ph_flag_fill, duo = R.drawable.ph_flag_duotone),
    CHECK(R.drawable.ph_check, filled = R.drawable.ph_check_fill, duo = R.drawable.ph_check_duotone),
    CARD(R.drawable.ph_credit_card, filled = R.drawable.ph_credit_card_fill, duo = R.drawable.ph_credit_card_duotone),
    INFO(R.drawable.ph_info, filled = R.drawable.ph_info_fill, duo = R.drawable.ph_info_duotone),
    /** Apoiar o Finan+ (DOACAO.md): mão com coração, para não confundir com a categoria Saúde. */
    DONATE(R.drawable.ph_hand_heart, filled = R.drawable.ph_hand_heart_fill, duo = R.drawable.ph_hand_heart_duotone),
    EDIT(R.drawable.ph_pencil_simple, filled = R.drawable.ph_pencil_simple_fill, duo = R.drawable.ph_pencil_simple_duotone),
    GAMES(R.drawable.ph_game_controller, filled = R.drawable.ph_game_controller_fill, duo = R.drawable.ph_game_controller_duotone),
    TREND(R.drawable.ph_trend_up, filled = R.drawable.ph_trend_up_fill, duo = R.drawable.ph_trend_up_duotone),
    EXPAND(R.drawable.ph_caret_down, filled = 0, duo = R.drawable.ph_caret_down_duotone),
    // tabela de ícones do redesign (REDESIGN-COERENCIA.md): um conceito, um ícone
    PALETTE(R.drawable.ph_palette, filled = R.drawable.ph_palette_fill, duo = R.drawable.ph_palette_duotone),
    BELL(R.drawable.ph_bell, filled = R.drawable.ph_bell_fill, duo = R.drawable.ph_bell_duotone),
    CALC(R.drawable.ph_calculator, filled = R.drawable.ph_calculator_fill, duo = R.drawable.ph_calculator_duotone),
    WIFI(R.drawable.ph_wifi_high, filled = R.drawable.ph_wifi_high_fill, duo = R.drawable.ph_wifi_high_duotone),
    DATABASE(R.drawable.ph_database, filled = R.drawable.ph_database_fill, duo = R.drawable.ph_database_duotone),
    SCIENCE(R.drawable.ph_flask, filled = R.drawable.ph_flask_fill, duo = R.drawable.ph_flask_duotone),
    DEBT(R.drawable.ph_invoice, filled = R.drawable.ph_invoice_fill, duo = R.drawable.ph_invoice_duotone),
    TAG(R.drawable.ph_tag, filled = R.drawable.ph_tag_fill, duo = R.drawable.ph_tag_duotone),
    SPEED(R.drawable.ph_gauge, filled = R.drawable.ph_gauge_fill, duo = R.drawable.ph_gauge_duotone),
    DRAG(R.drawable.ph_dots_six_vertical, filled = R.drawable.ph_dots_six_vertical_fill, duo = R.drawable.ph_dots_six_vertical_duotone),
    ARCHIVE(R.drawable.ph_archive, filled = R.drawable.ph_archive_fill, duo = R.drawable.ph_archive_duotone),
    LOCK(R.drawable.ph_lock_simple, filled = R.drawable.ph_lock_simple_fill, duo = R.drawable.ph_lock_simple_duotone),
    ASSIST(R.drawable.ph_sparkle, filled = R.drawable.ph_sparkle_fill, duo = R.drawable.ph_sparkle_duotone),
    FINGERPRINT(R.drawable.ph_fingerprint_simple, filled = R.drawable.ph_fingerprint_simple_fill, duo = R.drawable.ph_fingerprint_simple_duotone),
    UP(R.drawable.ph_arrow_up, filled = R.drawable.ph_arrow_up_fill, duo = R.drawable.ph_arrow_up_duotone),
    DOWN(R.drawable.ph_arrow_down, filled = R.drawable.ph_arrow_down_fill, duo = R.drawable.ph_arrow_down_duotone),
    BACKSPACE(R.drawable.ph_backspace, filled = R.drawable.ph_backspace_fill, duo = R.drawable.ph_backspace_duotone),
    DROPDOWN(R.drawable.ph_caret_down, filled = 0, duo = R.drawable.ph_caret_down_duotone),
    WARNING(R.drawable.ph_warning, filled = R.drawable.ph_warning_fill, duo = R.drawable.ph_warning_duotone),
    SHIELD(R.drawable.ph_shield, filled = R.drawable.ph_shield_fill, duo = R.drawable.ph_shield_duotone),
    CALENDAR(R.drawable.ph_calendar_dots, filled = R.drawable.ph_calendar_dots_fill, duo = R.drawable.ph_calendar_dots_duotone),
    LIST(R.drawable.ph_list_bullets, filled = R.drawable.ph_list_bullets_fill, duo = R.drawable.ph_list_bullets_duotone),
    PREV(R.drawable.ph_caret_left, filled = 0, duo = R.drawable.ph_caret_left_duotone),
    NEXT(R.drawable.ph_caret_right, filled = 0, duo = R.drawable.ph_caret_right_duotone),
    SEARCH(R.drawable.ph_magnifying_glass, filled = R.drawable.ph_magnifying_glass_fill, duo = R.drawable.ph_magnifying_glass_duotone),
    CLOSE(R.drawable.ph_x, filled = R.drawable.ph_x_fill, duo = R.drawable.ph_x_duotone),
    RECEIPT(R.drawable.ph_receipt, filled = R.drawable.ph_receipt_fill, duo = R.drawable.ph_receipt_duotone),
    TUNE(R.drawable.ph_sliders_horizontal, filled = R.drawable.ph_sliders_horizontal_fill, duo = R.drawable.ph_sliders_horizontal_duotone),
    WALLET(R.drawable.ph_wallet, filled = R.drawable.ph_wallet_fill, duo = R.drawable.ph_wallet_duotone),
    FORECAST(R.drawable.ph_chart_bar, filled = R.drawable.ph_chart_bar_fill, duo = R.drawable.ph_chart_bar_duotone),
    // Receita / Falta receber e Despesa / Falta pagar: setas no círculo (preenchem melhor o quadrado que a seta solta)
    INCOME(R.drawable.ph_arrow_circle_up, filled = R.drawable.ph_arrow_circle_up_fill, duo = R.drawable.ph_arrow_circle_up_duotone),
    EXPENSE(R.drawable.ph_arrow_circle_down, filled = R.drawable.ph_arrow_circle_down_fill, duo = R.drawable.ph_arrow_circle_down_duotone),
    LIMIT(R.drawable.ph_target, filled = R.drawable.ph_target_fill, duo = R.drawable.ph_target_duotone),
    GROUP(R.drawable.ph_users_three, filled = R.drawable.ph_users_three_fill, duo = R.drawable.ph_users_three_duotone),
    SHARE(R.drawable.ph_share_network, filled = R.drawable.ph_share_network_fill, duo = R.drawable.ph_share_network_duotone),
    ATTACH(R.drawable.ph_paperclip, filled = R.drawable.ph_paperclip_fill, duo = R.drawable.ph_paperclip_duotone),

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
    FOOD(R.drawable.ph_shopping_cart, filled = R.drawable.ph_shopping_cart_fill, duo = R.drawable.ph_shopping_cart_duotone),
    RESTAURANT(R.drawable.ph_fork_knife, filled = R.drawable.ph_fork_knife_fill, duo = R.drawable.ph_fork_knife_duotone),
    TRANSPORT(R.drawable.ph_car, filled = R.drawable.ph_car_fill, duo = R.drawable.ph_car_duotone),
    FUEL(R.drawable.ph_gas_pump, filled = R.drawable.ph_gas_pump_fill, duo = R.drawable.ph_gas_pump_duotone),
    HEALTH(R.drawable.ph_heart, filled = R.drawable.ph_heart_fill, duo = R.drawable.ph_heart_duotone),
    FITNESS(R.drawable.ph_barbell, filled = R.drawable.ph_barbell_fill, duo = R.drawable.ph_barbell_duotone),
    LEISURE(R.drawable.ph_film_slate, filled = R.drawable.ph_film_slate_fill, duo = R.drawable.ph_film_slate_duotone),
    SUBSCRIPTIONS(R.drawable.ph_monitor_play, filled = R.drawable.ph_monitor_play_fill, duo = R.drawable.ph_monitor_play_duotone),
    EDUCATION(R.drawable.ph_graduation_cap, filled = R.drawable.ph_graduation_cap_fill, duo = R.drawable.ph_graduation_cap_duotone),
    OTHER(R.drawable.ph_dots_three, filled = R.drawable.ph_dots_three_fill, duo = R.drawable.ph_dots_three_duotone),
    SALARY(R.drawable.ph_money, filled = R.drawable.ph_money_fill, duo = R.drawable.ph_money_duotone),
    EXTRA(R.drawable.ph_coins, filled = R.drawable.ph_coins_fill, duo = R.drawable.ph_coins_duotone),
    INVEST(R.drawable.ph_piggy_bank, filled = R.drawable.ph_piggy_bank_fill, duo = R.drawable.ph_piggy_bank_duotone),
    PETS(R.drawable.ph_paw_print, filled = R.drawable.ph_paw_print_fill, duo = R.drawable.ph_paw_print_duotone),
    CLOTHES(R.drawable.ph_t_shirt, filled = R.drawable.ph_t_shirt_fill, duo = R.drawable.ph_t_shirt_duotone),
    SHOPPING(R.drawable.ph_shopping_bag, filled = R.drawable.ph_shopping_bag_fill, duo = R.drawable.ph_shopping_bag_duotone),
    BEAUTY(R.drawable.ph_flower_lotus, filled = R.drawable.ph_flower_lotus_fill, duo = R.drawable.ph_flower_lotus_duotone),
    TAXES(R.drawable.ph_receipt, filled = R.drawable.ph_receipt_fill, duo = R.drawable.ph_receipt_duotone),
    GIFTS(R.drawable.ph_gift, filled = R.drawable.ph_gift_fill, duo = R.drawable.ph_gift_duotone),
    BANK(R.drawable.ph_bank, filled = R.drawable.ph_bank_fill, duo = R.drawable.ph_bank_duotone),
    WORK(R.drawable.ph_briefcase, filled = R.drawable.ph_briefcase_fill, duo = R.drawable.ph_briefcase_duotone),
    REPEAT(R.drawable.ph_repeat, filled = R.drawable.ph_repeat_fill, duo = R.drawable.ph_repeat_duotone),
    /** transferência entre contas */
    TRANSFER(R.drawable.ph_swap, filled = R.drawable.ph_swap_fill, duo = R.drawable.ph_swap_duotone),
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
    duotone: Boolean = false,
) {
    val sem = if (description == null) Modifier.clearAndSetSemantics { } else Modifier.clearAndSetSemantics { contentDescription = description }
    Icon(
        painterResource(when { filled && icon.filled != 0 -> icon.filled; duotone && icon.duo != 0 -> icon.duo; else -> icon.res }),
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
