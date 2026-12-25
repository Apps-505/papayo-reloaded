package com.leclaude.papayooreloaded.feature.round

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.resources.Res
import com.leclaude.papayooreloaded.resources.back
import com.leclaude.papayooreloaded.resources.entry_edit_title
import com.leclaude.papayooreloaded.resources.entry_excess
import com.leclaude.papayooreloaded.resources.entry_mode_detail
import com.leclaude.papayooreloaded.resources.entry_mode_total
import com.leclaude.papayooreloaded.resources.entry_photo
import com.leclaude.papayooreloaded.resources.entry_remaining
import com.leclaude.papayooreloaded.resources.entry_title
import com.leclaude.papayooreloaded.resources.entry_validate
import com.leclaude.papayooreloaded.resources.ic_arrow_back
import com.leclaude.papayooreloaded.resources.ic_camera
import com.leclaude.papayooreloaded.ui.components.ChoiceRow
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun RoundEntryRoute(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RoundEntryViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.entry?.saved) {
        if (state.entry?.saved == true) onSaved()
    }
    RoundEntryScreen(
        state = state,
        actions = RoundEntryActions(
            onBack = onBack,
            onMode = viewModel::setMode,
            onTotal = viewModel::setTotal,
            onPapayooHolder = viewModel::setPapayooHolder,
            onPayooOneHolder = viewModel::setPayooOneHolder,
            onBet = viewModel::setBet,
            onDetailPlayer = viewModel::selectDetailPlayer,
            onTogglePayoo = viewModel::togglePayoo,
            onToggleDetailPapayoo = viewModel::toggleDetailPapayoo,
            onSave = viewModel::save,
        ),
        modifier = modifier,
    )
}

/** Fin de manche : saisie rapide (totaux) ou détaillée (cartes), résultat et validation. */
@Composable
fun RoundEntryScreen(state: RoundEntryUiState, actions: RoundEntryActions, modifier: Modifier = Modifier) {
    val entry = state.entry
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        if (entry == null) return@Scaffold
        LazyColumn(
            // Marge de la barre d'état hors de la liste : le compteur reste collé juste en dessous.
            modifier = Modifier.padding(top = innerPadding.calculateTopPadding()),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                bottom = innerPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "header") { EntryHeader(entry, actions.onBack) }
            item(key = "mode") { ModeRow(entry.form.mode, actions.onMode) }
            if (entry.form.bets != null && entry.variants.bet != null) {
                item(key = "bets") { BetsCard(entry, actions.onBet) }
            }
            stickyHeader(key = "remaining") { RemainingLine(entry) }
            when (entry.form.mode) {
                EntryMode.TOTAL -> {
                    item(key = "totals") { TotalsCard(entry, actions.onTotal) }
                    item(key = "holders") { HoldersCard(entry, actions) }
                }

                EntryMode.DETAIL -> {
                    item(key = "detail") { DetailCard(entry, actions) }
                    item(key = "results") { ResultsCard(entry) }
                }
            }
            if (entry.evaluation.errors.isNotEmpty()) item(key = "error") { ErrorLine(entry) }
            item(key = "save") {
                Button(
                    onClick = actions.onSave,
                    enabled = entry.evaluation.score != null && !entry.saving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                ) {
                    Text(stringResource(Res.string.entry_validate), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun EntryHeader(entry: RoundEntryUi, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(painterResource(Res.drawable.ic_arrow_back), contentDescription = stringResource(Res.string.back))
        }
        Text(
            text = stringResource(
                if (entry.editing) Res.string.entry_edit_title else Res.string.entry_title,
                entry.roundNumber,
            ),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Composable
private fun ModeRow(mode: EntryMode, onMode: (EntryMode) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ChoiceRow(
            options = listOf(
                EntryMode.TOTAL to stringResource(Res.string.entry_mode_total),
                EntryMode.DETAIL to stringResource(Res.string.entry_mode_detail),
            ),
            selected = mode,
            onSelect = onMode,
            modifier = Modifier.weight(1f),
        )
        // Saisie par photo des plis : prévue en V2.
        IconButton(onClick = {}, enabled = false) {
            Icon(painterResource(Res.drawable.ic_camera), contentDescription = stringResource(Res.string.entry_photo))
        }
    }
}

/** Points restant à attribuer, de 250 à 0 ; reste visible au-dessus des cases quand l'écran défile. */
@Composable
private fun RemainingLine(entry: RoundEntryUi) {
    val remaining = entry.evaluation.remaining
    val ok = entry.evaluation.score != null
    val colors = MaterialTheme.colorScheme
    Text(
        text = if (remaining < 0) {
            pluralStringResource(Res.plurals.entry_excess, -remaining, -remaining)
        } else {
            stringResource(Res.string.entry_remaining, remaining) + if (ok) " ✓" else ""
        },
        style = MaterialTheme.typography.titleMedium,
        color = when {
            remaining < 0 -> colors.error
            ok -> colors.primary
            else -> colors.onSurface
        },
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.background)
            .padding(vertical = 8.dp),
    )
}

/** Première erreur à corriger, s'il y en a une. */
@Composable
private fun ErrorLine(entry: RoundEntryUi) {
    val names = entry.seats.associate { it.id to it.name }
    val message = entry.evaluation.errors.firstNotNullOfOrNull { errorMessage(it, names) } ?: return
    Text(text = message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
}
