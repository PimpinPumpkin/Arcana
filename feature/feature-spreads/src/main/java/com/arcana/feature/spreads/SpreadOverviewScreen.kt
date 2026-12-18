package com.arcana.feature.spreads

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arcana.core.domain.model.Position
import com.arcana.core.domain.model.Spread
import com.arcana.core.ui.components.SpreadBoard
import com.arcana.core.ui.components.Tag
import com.arcana.core.ui.util.cardCountText
import com.arcana.core.ui.util.labelRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpreadOverviewScreen(
    onBack: () -> Unit,
    onPullDigital: (spreadId: String) -> Unit,
    onLogPhysical: (spreadId: String) -> Unit,
    viewModel: SpreadOverviewViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val spread = state.spread
    val deck = state.deck

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(spread?.name ?: "") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.spreads_back))
                    }
                },
            )
        },
    ) { padding ->
        if (spread == null || deck == null) {
            Box(
                Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(if (state.isLoading) stringResource(R.string.spreads_loading_short) else stringResource(R.string.spreads_not_found))
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 96.dp),
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Text(spread.description, style = MaterialTheme.typography.bodyLarge)
                    Row(
                        modifier = Modifier.padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Tag(cardCountText(spread.cardCount))
                        Tag(stringResource(spread.difficulty.labelRes()))
                    }
                }
            }

            item {
                // Face down: this screen is about where the cards go.
                SpreadBoard(
                    spread = spread,
                    deck = deck,
                    drawnCards = null,
                    modifier = Modifier.padding(horizontal = 8.dp),
                    // Most of a screen, so a twelve-card layout is still readable, with the
                    // start of the guide below it in view.
                    maxHeight = LocalConfiguration.current.screenHeightDp.dp * 0.72f,
                    maxCardWidth = 150.dp,
                )
            }

            item {
                Text(
                    text = stringResource(R.string.spreads_how_to_lay_out),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }

            items(spread.positions, key = { it.index }) { pos ->
                PositionRow(pos)
            }

            item {
                Text(
                    text = stringResource(R.string.spreads_practice_tip),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
                Text(
                    text = practiceTipFor(spread),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { onLogPhysical(spread.id) },
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .fillMaxWidth(0.5f),
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(stringResource(R.string.spreads_action_log_physical))
                    }
                    Button(
                        onClick = { onPullDigital(spread.id) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(stringResource(R.string.spreads_action_pull_digital))
                    }
                }
            }
        }
    }
}

@Composable
private fun PositionRow(position: Position) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(MaterialTheme.colorScheme.primary, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = position.index.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Column(modifier = Modifier.padding(start = 12.dp)) {
            Text(position.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(
                position.meaning,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}


@Composable
private fun practiceTipFor(spread: Spread): String = when (spread.id) {
    "celtic_cross" -> stringResource(R.string.spreads_practice_tip_celtic_cross)
    "horseshoe" -> stringResource(R.string.spreads_practice_tip_horseshoe)
    "year_ahead" -> stringResource(R.string.spreads_practice_tip_year_ahead)
    "relationship_5" -> stringResource(R.string.spreads_practice_tip_relationship_5)
    "three_card_ppf", "three_card_sao", "three_card_mbs" -> stringResource(R.string.spreads_practice_tip_three_card)
    "one_card" -> stringResource(R.string.spreads_practice_tip_one_card)
    else -> stringResource(R.string.spreads_practice_tip_default)
}
