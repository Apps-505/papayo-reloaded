package com.leclaude.papayooreloaded.di

import com.leclaude.papayooreloaded.MainViewModel
import com.leclaude.papayooreloaded.feature.backup.EndOfGameBackupViewModel
import com.leclaude.papayooreloaded.feature.editgame.EditGameViewModel
import com.leclaude.papayooreloaded.feature.game.GameViewModel
import com.leclaude.papayooreloaded.feature.history.HistoryViewModel
import com.leclaude.papayooreloaded.feature.home.BackupViewModel
import com.leclaude.papayooreloaded.feature.home.HomeViewModel
import com.leclaude.papayooreloaded.feature.newgame.NewGameViewModel
import com.leclaude.papayooreloaded.feature.players.PlayersViewModel
import com.leclaude.papayooreloaded.feature.round.RoundEntryViewModel
import com.leclaude.papayooreloaded.feature.round.RoundStartViewModel
import com.leclaude.papayooreloaded.feature.stats.PlayerStatsViewModel
import com.leclaude.papayooreloaded.ui.format.DateNamesProvider
import com.leclaude.papayooreloaded.ui.format.ResourceDateNames
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** ViewModels des écrans ; le `SavedStateHandle` (arguments de navigation) est fourni par Koin. */
val viewModelModule = module {
    single<DateNamesProvider> { ResourceDateNames() }
    viewModelOf(::MainViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::BackupViewModel)
    viewModelOf(::NewGameViewModel)
    viewModelOf(::GameViewModel)
    viewModelOf(::RoundStartViewModel)
    viewModelOf(::RoundEntryViewModel)
    viewModelOf(::HistoryViewModel)
    viewModelOf(::PlayersViewModel)
    viewModelOf(::PlayerStatsViewModel)
    viewModelOf(::EditGameViewModel)
    viewModelOf(::EndOfGameBackupViewModel)
}
