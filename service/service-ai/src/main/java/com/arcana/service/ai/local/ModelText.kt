package com.arcana.service.ai.local

import androidx.annotation.StringRes
import com.arcana.service.ai.R

@StringRes
fun ModelSpec.titleRes(): Int? = when (id) {
    ModelCatalog.QUICK.id -> R.string.model_quick_title
    ModelCatalog.BALANCED.id -> R.string.model_balanced_title
    ModelCatalog.THOROUGH.id -> R.string.model_thorough_title
    ModelCatalog.OLD_SMALL.id -> R.string.model_old_small_title
    ModelCatalog.OLD_MEDIUM.id -> R.string.model_old_medium_title
    else -> null
}

@StringRes
fun ModelSpec.summaryRes(): Int? = when (id) {
    ModelCatalog.QUICK.id -> R.string.model_quick_summary
    ModelCatalog.BALANCED.id -> R.string.model_balanced_summary
    ModelCatalog.THOROUGH.id -> R.string.model_thorough_summary
    ModelCatalog.OLD_SMALL.id -> R.string.model_old_small_summary
    ModelCatalog.OLD_MEDIUM.id -> R.string.model_old_medium_summary
    ModelCatalog.IMPORTED_ID -> R.string.model_imported_summary
    else -> null
}

@StringRes
fun ModelSpec.creditRes(): Int? = when (id) {
    ModelCatalog.QUICK.id -> R.string.model_quick_credit
    ModelCatalog.BALANCED.id -> R.string.model_balanced_credit
    ModelCatalog.THOROUGH.id -> R.string.model_thorough_credit
    ModelCatalog.OLD_SMALL.id -> R.string.model_old_small_credit
    ModelCatalog.OLD_MEDIUM.id -> R.string.model_old_medium_credit
    ModelCatalog.IMPORTED_ID -> R.string.model_imported_credit
    else -> null
}
