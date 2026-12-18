package com.arcana.core.ui.util

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.arcana.core.domain.model.Arcana
import com.arcana.core.domain.model.Element
import com.arcana.core.domain.model.Rank
import com.arcana.core.domain.model.ReadingKind
import com.arcana.core.domain.model.SpreadDifficulty
import com.arcana.core.domain.model.Suit
import com.arcana.core.ui.R

@StringRes
fun Suit.labelRes(): Int = when (this) {
    Suit.WANDS -> R.string.suit_wands
    Suit.CUPS -> R.string.suit_cups
    Suit.SWORDS -> R.string.suit_swords
    Suit.PENTACLES -> R.string.suit_pentacles
}

@StringRes
fun Element.labelRes(): Int = when (this) {
    Element.FIRE -> R.string.element_fire
    Element.WATER -> R.string.element_water
    Element.AIR -> R.string.element_air
    Element.EARTH -> R.string.element_earth
    Element.SPIRIT -> R.string.element_spirit
}

@StringRes
fun Rank.labelRes(): Int = when (this) {
    Rank.ACE -> R.string.rank_ace
    Rank.TWO -> R.string.rank_two
    Rank.THREE -> R.string.rank_three
    Rank.FOUR -> R.string.rank_four
    Rank.FIVE -> R.string.rank_five
    Rank.SIX -> R.string.rank_six
    Rank.SEVEN -> R.string.rank_seven
    Rank.EIGHT -> R.string.rank_eight
    Rank.NINE -> R.string.rank_nine
    Rank.TEN -> R.string.rank_ten
    Rank.PAGE -> R.string.rank_page
    Rank.KNIGHT -> R.string.rank_knight
    Rank.QUEEN -> R.string.rank_queen
    Rank.KING -> R.string.rank_king
}

@StringRes
fun SpreadDifficulty.labelRes(): Int = when (this) {
    SpreadDifficulty.BEGINNER -> R.string.difficulty_beginner
    SpreadDifficulty.INTERMEDIATE -> R.string.difficulty_intermediate
    SpreadDifficulty.ADVANCED -> R.string.difficulty_advanced
}

@StringRes
fun ReadingKind.labelRes(): Int = when (this) {
    ReadingKind.DIGITAL -> R.string.reading_kind_digital
    ReadingKind.PHYSICAL -> R.string.reading_kind_physical
}

@Composable
fun Arcana.label(): String = when (this) {
    is Arcana.Major -> displayLabel
    is Arcana.Minor -> stringResource(
        R.string.arcana_minor_label,
        stringResource(rank.labelRes()),
        stringResource(suit.labelRes()),
    )
}

@Composable
fun cardCountText(n: Int): String = pluralStringResource(R.plurals.card_count, n, n)
