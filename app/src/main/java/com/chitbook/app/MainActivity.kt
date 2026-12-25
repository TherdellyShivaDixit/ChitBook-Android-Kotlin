package com.chitbook.app

import android.os.Bundle
import android.widget.Toast
import java.io.IOException
import kotlinx.coroutines.CancellationException
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chitbook.app.ui.i18n.AppLanguage
import com.chitbook.app.ui.i18n.EnglishStrings
import com.chitbook.app.ui.i18n.LocalAppLanguage
import com.chitbook.app.ui.i18n.LocalAppStrings
import com.chitbook.app.ui.i18n.TeluguStrings
import com.chitbook.app.ui.screens.AddChitScreen
import com.chitbook.app.ui.screens.ChitCollectionScreen
import com.chitbook.app.ui.screens.HomeScreen
import com.chitbook.app.ui.screens.PayoutLedgerScreen
import com.chitbook.app.ui.theme.ChitBookTheme
import com.chitbook.app.viewmodel.ChitViewModel
import kotlinx.coroutines.launch

sealed interface AppScreen {
    data object Home : AppScreen
    data object AddChit : AppScreen
    data class Collection(val chitId: Long) : AppScreen
    data class Ledger(val chitId: Long) : AppScreen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChitBookApp()
        }
    }
}

@Composable
fun ChitBookApp(vm: ChitViewModel = viewModel()) {
    val language by vm.language.collectAsStateWithLifecycle()
    val strings = if (language == AppLanguage.TE) TeluguStrings else EnglishStrings
    val summaries by vm.homeSummaries.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Home) }

    // Backup JSON launcher
    val createBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = vm.exportBackupJson()
                    val output = context.contentResolver.openOutputStream(uri)
                        ?: throw IOException("Unable to open the backup destination")
                    output.use { it.write(json.toByteArray(Charsets.UTF_8)) }
                    Toast.makeText(context, strings.backupSuccess, Toast.LENGTH_SHORT).show()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Toast.makeText(context, strings.backupFailed, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    // Restore JSON launcher
    val restoreBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = context.contentResolver.openInputStream(uri)
                        ?.bufferedReader()
                        ?.use { it.readText() }
                        ?: throw IOException("Unable to read the selected backup")
                    require(json.isNotBlank()) { "The selected backup is empty" }
                    vm.restoreBackupJson(json)
                    Toast.makeText(context, strings.restoreSuccess, Toast.LENGTH_SHORT).show()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Toast.makeText(context, strings.restoreFailed, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    ChitBookTheme {
        CompositionLocalProvider(
            LocalAppLanguage provides language,
            LocalAppStrings provides strings
        ) {
            when (val screen = currentScreen) {
                is AppScreen.Home -> {
                    HomeScreen(
                        summaries = summaries,
                        onToggleLanguage = { vm.toggleLanguage() },
                        onOpenChit = { chitId -> currentScreen = AppScreen.Collection(chitId) },
                        onAddChit = { currentScreen = AppScreen.AddChit },
                        onBackup = { createBackupLauncher.launch("ChitBook_Backup.json") },
                        onRestore = { restoreBackupLauncher.launch(arrayOf("application/json", "*/*")) }
                    )
                }

                is AppScreen.AddChit -> {
                    BackHandler { currentScreen = AppScreen.Home }
                    AddChitScreen(
                        onBack = { currentScreen = AppScreen.Home },
                        onToggleLanguage = { vm.toggleLanguage() },
                        onCreateChit = { name, totalMembers, totalMonths, baseAmt, postAmt, isOngoing, startMonth, agentTook, drafts ->
                            vm.createChit(
                                name = name,
                                totalMembers = totalMembers,
                                totalMonths = totalMonths,
                                baseAmount = baseAmt,
                                postWinAmount = postAmt,
                                isOngoing = isOngoing,
                                startingMonth = startMonth,
                                agentAlreadyTookBeforeApp = agentTook,
                                memberDrafts = drafts,
                                onCreated = { newId ->
                                    currentScreen = AppScreen.Collection(newId)
                                }
                            )
                        }
                    )
                }

                is AppScreen.Collection -> {
                    BackHandler { currentScreen = AppScreen.Home }
                    val chit by vm.observeChit(screen.chitId).collectAsStateWithLifecycle(initialValue = null)
                    val members by vm.observeMembers(screen.chitId).collectAsStateWithLifecycle(initialValue = emptyList())
                    val payments by vm.observePayments(screen.chitId).collectAsStateWithLifecycle(initialValue = emptyList())

                    chit?.let { activeChit ->
                        ChitCollectionScreen(
                            chit = activeChit,
                            members = members,
                            allPayments = payments,
                            onBack = { currentScreen = AppScreen.Home },
                            onToggleLanguage = { vm.toggleLanguage() },
                            onChangeMonth = { newMonth -> vm.updateCurrentMonth(activeChit, newMonth) },
                            onOpenLedger = { currentScreen = AppScreen.Ledger(activeChit.id) },
                            onRecordPayment = { memberId, amt, dateMillis, mode, custom ->
                                vm.recordPayment(
                                    chitId = activeChit.id,
                                    memberId = memberId,
                                    monthNumber = activeChit.currentMonth,
                                    amount = amt,
                                    dateMillis = dateMillis,
                                    mode = mode,
                                    customMode = custom
                                )
                            },
                            onRemovePayment = { memberId ->
                                vm.removePayment(activeChit.id, memberId, activeChit.currentMonth)
                            },
                            onDeleteChit = {
                                vm.deleteChit(activeChit) {
                                    currentScreen = AppScreen.Home
                                }
                            }
                        )
                    }
                }

                is AppScreen.Ledger -> {
                    BackHandler { currentScreen = AppScreen.Collection(screen.chitId) }
                    val chit by vm.observeChit(screen.chitId).collectAsStateWithLifecycle(initialValue = null)
                    val members by vm.observeMembers(screen.chitId).collectAsStateWithLifecycle(initialValue = emptyList())
                    val payouts by vm.observePayouts(screen.chitId).collectAsStateWithLifecycle(initialValue = emptyList())

                    chit?.let { activeChit ->
                        PayoutLedgerScreen(
                            chit = activeChit,
                            members = members,
                            payouts = payouts,
                            onBack = { currentScreen = AppScreen.Collection(activeChit.id) },
                            onToggleLanguage = { vm.toggleLanguage() },
                            onSelectWinner = { month, isAgent, member, pool ->
                                vm.selectWinnerForMonth(activeChit, month, isAgent, member, pool)
                            }
                        )
                    }
                }
            }
        }
    }
}
