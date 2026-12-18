package com.arcana.feature.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arcana.core.domain.model.DeckArt
import com.arcana.core.ui.components.Tag

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageDecksScreen(
    onBack: () -> Unit,
    onEditDeck: (deckId: String) -> Unit,
    viewModel: ManageDecksViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var importDialogOpen by remember { mutableStateOf(false) }
    var helpOpen by remember { mutableStateOf(false) }

    val zipImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri -> if (uri != null) viewModel.importZip(uri) }

    val zipExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip"),
    ) { uri ->
        if (uri != null) viewModel.completeExport(uri) else viewModel.cancelExport()
    }
    // When the VM enters pendingExport state, kick off the SAF picker.
    LaunchedEffect(state.pendingExport?.id) {
        val deck = state.pendingExport ?: return@LaunchedEffect
        zipExportLauncher.launch(viewModel.suggestedExportName(deck))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.manage_decks_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.settings_back))
                    }
                },
                actions = {
                    IconButton(onClick = { helpOpen = true }) {
                        Icon(Icons.Outlined.Info, contentDescription = stringResource(R.string.manage_decks_about_desc))
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Card(
                    onClick = { importDialogOpen = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    ),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Default.Add, contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                        Column(modifier = Modifier.padding(start = 12.dp)) {
                            Text(
                                stringResource(R.string.manage_decks_import_folder_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                            Text(
                                stringResource(R.string.manage_decks_import_folder_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
                            )
                        }
                    }
                }
            }
            item {
                Card(
                    onClick = { zipImportLauncher.launch(arrayOf("application/zip", "application/x-zip-compressed", "*/*")) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    ),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Default.Unarchive, contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Column(modifier = Modifier.padding(start = 12.dp)) {
                            Text(
                                stringResource(R.string.manage_decks_import_zip_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Text(
                                stringResource(R.string.manage_decks_import_zip_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                            )
                        }
                    }
                }
            }
            items(state.decks, key = { it.id }) { deck ->
                DeckRow(
                    deck = deck,
                    selected = state.activeDeckId == deck.id,
                    onSelect = { viewModel.setActive(deck.id) },
                    onEdit = if (!deck.isBundled) { -> onEditDeck(deck.id) } else null,
                    onDelete = if (!deck.isBundled) { -> viewModel.requestDelete(deck) } else null,
                    onExportZip = if (!deck.isBundled) { -> viewModel.beginExport(deck) } else null,
                )
            }
        }

        if (importDialogOpen) {
            ImportDeckDialog(
                isImporting = state.isImporting,
                onDismiss = { importDialogOpen = false },
                onImport = { uri, name, artist, description ->
                    viewModel.importDeck(uri, name, artist, description)
                },
            )
        }

        state.importResult?.let { result ->
            AlertDialog(
                onDismissRequest = {
                    viewModel.dismissImportResult()
                    importDialogOpen = false
                },
                title = { Text(stringResource(R.string.manage_decks_imported_title, state.decks.firstOrNull { it.id == result.deckId }?.name ?: "deck")) },
                text = {
                    Column {
                        Text(
                            stringResource(R.string.manage_decks_matched, result.matched, result.total),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        if (result.missingRefs.isNotEmpty()) {
                            Text(
                                stringResource(R.string.manage_decks_missing_note),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.dismissImportResult()
                        importDialogOpen = false
                        onEditDeck(result.deckId)
                    }) { Text(stringResource(R.string.manage_decks_edit_deck_button)) }
                },
                dismissButton = {
                    TextButton(onClick = {
                        viewModel.dismissImportResult()
                        importDialogOpen = false
                    }) { Text(stringResource(R.string.settings_action_done)) }
                },
            )
        }

        state.importError?.let { msg ->
            AlertDialog(
                onDismissRequest = viewModel::dismissImportResult,
                title = { Text(stringResource(R.string.settings_import_failed)) },
                text = { Text(msg) },
                confirmButton = {
                    TextButton(onClick = viewModel::dismissImportResult) { Text(stringResource(R.string.settings_action_ok)) }
                },
            )
        }

        state.pendingDelete?.let { deck ->
            AlertDialog(
                onDismissRequest = viewModel::cancelDelete,
                title = { Text(stringResource(R.string.manage_decks_delete_title, deck.name)) },
                text = {
                    Text(stringResource(R.string.manage_decks_delete_message))
                },
                confirmButton = {
                    TextButton(onClick = viewModel::confirmDelete) { Text(stringResource(R.string.settings_action_delete)) }
                },
                dismissButton = {
                    TextButton(onClick = viewModel::cancelDelete) { Text(stringResource(R.string.settings_action_cancel)) }
                },
            )
        }

        state.exportSuccess?.let { msg ->
            AlertDialog(
                onDismissRequest = viewModel::dismissExportSuccess,
                title = { Text(stringResource(R.string.manage_decks_exported_title)) },
                text = { Text(stringResource(R.string.manage_decks_exported_message, msg)) },
                confirmButton = {
                    TextButton(onClick = viewModel::dismissExportSuccess) { Text(stringResource(R.string.settings_action_done)) }
                },
            )
        }

        if (helpOpen) {
            HelpDialog(onDismiss = { helpOpen = false })
        }
    }
}

@Composable
private fun DeckRow(
    deck: DeckArt,
    selected: Boolean,
    onSelect: () -> Unit,
    onEdit: (() -> Unit)?,
    onDelete: (() -> Unit)?,
    onExportZip: (() -> Unit)?,
) {
    Card(
        onClick = onSelect,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(deck.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    "${deck.artist}${deck.year?.let { " · $it" } ?: ""}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Tag(if (deck.isBundled) stringResource(R.string.manage_decks_tag_bundled) else stringResource(R.string.manage_decks_tag_custom))
                }
            }
            if (onExportZip != null) {
                IconButton(onClick = onExportZip) {
                    Icon(Icons.Default.FileDownload, contentDescription = stringResource(R.string.manage_decks_export_desc))
                }
            }
            if (onEdit != null) {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.manage_decks_edit_desc))
                }
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.manage_decks_delete_desc))
                }
            }
            RadioButton(selected = selected, onClick = onSelect)
        }
    }
}

@Composable
private fun ImportDeckDialog(
    isImporting: Boolean,
    onDismiss: () -> Unit,
    onImport: (folderUri: android.net.Uri, name: String, artist: String, description: String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var pickedUri by remember { mutableStateOf<android.net.Uri?>(null) }

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri -> pickedUri = uri }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.manage_decks_import_dialog_title)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    stringResource(R.string.manage_decks_import_dialog_message),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.manage_decks_deck_name_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = artist,
                    onValueChange = { artist = it },
                    label = { Text(stringResource(R.string.manage_decks_artist_label)) },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(stringResource(R.string.manage_decks_description_label)) },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    minLines = 2,
                )
                OutlinedButton(
                    onClick = { folderPicker.launch(null) },
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                ) {
                    Text(pickedUri?.lastPathSegment?.let { stringResource(R.string.manage_decks_folder_picked, it.takeLast(30)) } ?: stringResource(R.string.manage_decks_pick_folder))
                }
                if (isImporting) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 12.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.5.dp,
                        )
                        Text(
                            stringResource(R.string.manage_decks_importing),
                            modifier = Modifier.padding(start = 10.dp),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isImporting && pickedUri != null && name.isNotBlank(),
                onClick = {
                    val uri = pickedUri ?: return@TextButton
                    onImport(uri, name.trim(), artist.trim(), description.trim())
                },
            ) { Text(stringResource(R.string.manage_decks_import_button)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isImporting) { Text(stringResource(R.string.settings_action_cancel)) }
        },
    )
}

@Composable
private fun HelpDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.manage_decks_help_title)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                HelpHeading(stringResource(R.string.manage_decks_help_import_heading))
                HelpText(
                    stringResource(R.string.manage_decks_help_import_body),
                )
                HelpHeading(stringResource(R.string.manage_decks_help_single_heading))
                HelpText(stringResource(R.string.manage_decks_help_single_body))
                HelpHeading(stringResource(R.string.manage_decks_help_sharing_heading))
                HelpText(
                    stringResource(R.string.manage_decks_help_sharing_body),
                )
                Text(
                    stringResource(R.string.manage_decks_help_footnote),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.manage_decks_help_got_it)) }
        },
    )
}

@Composable
private fun HelpHeading(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun HelpText(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
    )
}
