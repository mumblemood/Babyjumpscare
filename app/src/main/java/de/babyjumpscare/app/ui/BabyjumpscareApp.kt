package de.babyjumpscare.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import de.babyjumpscare.app.AppContainer
import de.babyjumpscare.app.ui.calendar.CalendarScreen
import de.babyjumpscare.app.ui.checkin.CheckInSheet
import de.babyjumpscare.app.ui.onboarding.OnboardingScreen
import de.babyjumpscare.app.ui.settings.SettingsScreen
import de.babyjumpscare.app.ui.theme.Mint
import de.babyjumpscare.app.ui.theme.Muted
import de.babyjumpscare.app.ui.theme.Night
import de.babyjumpscare.app.ui.theme.Surface
import de.babyjumpscare.app.ui.timeline.TimelineScreen
import java.time.LocalDate

private enum class AppTab(
    val label: String,
    val icon: ImageVector,
) {
    TIMELINE("Zeitstrahl", Icons.AutoMirrored.Filled.List),
    CALENDAR("Kalender", Icons.Filled.DateRange),
    SETTINGS("Mehr", Icons.Filled.Settings),
}

/**
 * Wurzel der Oberfläche.
 *
 * Solange kein Profil gespeichert ist, läuft die Einrichtung. Danach wechselt
 * die App in das Hauptgerüst mit Zeitstrahl, Kalender und Einstellungen. Der
 * Tages-Check-in liegt als Bottom Sheet über allen drei Ansichten.
 */
@Composable
fun BabyjumpscareApp(container: AppContainer) {
    val viewModel: AppViewModel = viewModel(factory = AppViewModel.factory(container))
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(
                message = message.text,
                duration = if (message.isError) {
                    SnackbarDuration.Long
                } else {
                    SnackbarDuration.Short
                },
            )
        }
    }

    if (state.isLoading) {
        LoadingScreen()
        return
    }

    if (!state.hasProfile) {
        Scaffold(
            containerColor = Night,
            snackbarHost = { SnackbarHost(snackbarHostState) },
        ) { padding ->
            OnboardingScreen(
                today = state.today,
                onSave = viewModel::saveProfile,
                modifier = Modifier.padding(padding),
            )
        }
        return
    }

    MainScreen(
        state = state,
        viewModel = viewModel,
        snackbarHostState = snackbarHostState,
        container = container,
    )
}

@Composable
private fun MainScreen(
    state: AppUiState,
    viewModel: AppViewModel,
    snackbarHostState: SnackbarHostState,
    container: AppContainer,
) {
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var checkInDateText by rememberSaveable { mutableStateOf<String?>(null) }
    val checkInDate = checkInDateText?.let(LocalDate::parse)
    val tabs = AppTab.entries

    Scaffold(
        containerColor = Night,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(containerColor = Surface) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = null,
                            )
                        },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (tabs[selectedTabIndex]) {
                AppTab.TIMELINE -> TimelineScreen(
                    state = state,
                    todayPhoto = state.checkInsByDate[state.today]
                        ?.photoFileName
                        ?.let(container.photoStore::file),
                    onOpenCheckIn = { checkInDateText = it.toString() },
                )

                AppTab.CALENDAR -> CalendarScreen(
                    state = state,
                    onOpenCheckIn = { checkInDateText = it.toString() },
                )

                AppTab.SETTINGS -> SettingsScreen(
                    state = state,
                    onSaveProfile = viewModel::saveProfile,
                    onExport = { uri, includePhotos ->
                        viewModel.exportBackup(
                            storage = container.backupStorage(uri),
                            includePhotos = includePhotos,
                        )
                    },
                    onImport = { uri -> viewModel.importBackup(container.backupStorage(uri)) },
                    onReset = { viewModel.resetAll() },
                )
            }
        }
    }

    val date = checkInDate
    if (date != null) {
        CheckInSheet(
            date = date,
            existing = state.checkInsByDate[date],
            existingPhoto = state.checkInsByDate[date]
                ?.photoFileName
                ?.let(container.photoStore::file),
            onDismiss = { checkInDateText = null },
            onSave = viewModel::saveCheckIn,
            onDelete = viewModel::deleteCheckIn,
        )
    }
}

@Composable
private fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CircularProgressIndicator(
                color = Mint,
                modifier = Modifier.size(36.dp),
            )
            Text(
                text = "Baby Leap Tracker",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Muted,
                modifier = Modifier.padding(top = 16.dp),
            )
        }
    }
}
