package com.arcana.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.arcana.core.data.util.AppLanguage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageScreen(
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var currentTag by remember { mutableStateOf(AppLanguage.get(context)) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.language_screen_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.settings_back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    stringResource(R.string.language_screen_intro),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item {
                ChoiceRow(
                    title = stringResource(R.string.settings_language_system),
                    hint = stringResource(R.string.settings_language_system_hint),
                    selected = currentTag == AppLanguage.SYSTEM,
                    onSelect = {
                        if (currentTag != AppLanguage.SYSTEM) {
                            currentTag = AppLanguage.SYSTEM
                            AppLanguage.set(context, AppLanguage.SYSTEM)
                        }
                    },
                )
            }
            item {
                ChoiceRow(
                    title = stringResource(R.string.settings_language_en),
                    hint = stringResource(R.string.settings_language_en_hint),
                    selected = currentTag == AppLanguage.ENGLISH,
                    onSelect = {
                        if (currentTag != AppLanguage.ENGLISH) {
                            currentTag = AppLanguage.ENGLISH
                            AppLanguage.set(context, AppLanguage.ENGLISH)
                        }
                    },
                )
            }
            item {
                ChoiceRow(
                    title = stringResource(R.string.settings_language_zh),
                    hint = stringResource(R.string.settings_language_zh_hint),
                    selected = currentTag == AppLanguage.SIMPLIFIED_CHINESE,
                    onSelect = {
                        if (currentTag != AppLanguage.SIMPLIFIED_CHINESE) {
                            currentTag = AppLanguage.SIMPLIFIED_CHINESE
                            AppLanguage.set(context, AppLanguage.SIMPLIFIED_CHINESE)
                        }
                    },
                )
            }
        }
    }
}
