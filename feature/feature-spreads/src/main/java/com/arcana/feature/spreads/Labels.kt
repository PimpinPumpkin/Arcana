package com.arcana.feature.spreads

import androidx.annotation.StringRes
import com.arcana.service.ai.InterpretationTone

@StringRes
fun InterpretationTone.labelRes(): Int = when (this) {
    InterpretationTone.GROUNDED -> R.string.tone_grounded
    InterpretationTone.POETIC -> R.string.tone_poetic
    InterpretationTone.PRACTICAL -> R.string.tone_practical
    InterpretationTone.THERAPEUTIC -> R.string.tone_therapeutic
}
