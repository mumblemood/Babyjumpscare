package de.babyjumpscare.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import de.babyjumpscare.app.AppContainer
import de.babyjumpscare.app.data.backup.BackupManager
import de.babyjumpscare.app.data.backup.BackupStorage
import de.babyjumpscare.app.data.repository.BabyLeapRepository
import de.babyjumpscare.app.domain.model.BabyProfile
import de.babyjumpscare.app.domain.model.DailyCheckIn
import de.babyjumpscare.app.domain.prediction.LeapOverview
import de.babyjumpscare.app.domain.prediction.LeapPredictionEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Clock
import java.time.LocalDate

/**
 * Gesamter, von der Oberfläche benötigter Zustand.
 *
 * Profil, Check-ins und Vorhersage werden aus denselben Room-Streams
 * abgeleitet. Änderungen an der Datenbank aktualisieren die Ansicht dadurch
 * ohne manuelles Neuladen.
 */
data class AppUiState(
    val isLoading: Boolean = true,
    val today: LocalDate = LocalDate.now(),
    val profile: BabyProfile? = null,
    val checkIns: List<DailyCheckIn> = emptyList(),
    val overview: LeapOverview? = null,
) {
    val hasProfile: Boolean
        get() = profile != null

    val checkInsByDate: Map<LocalDate, DailyCheckIn>
        get() = checkIns.associateBy { it.date }
}

/** Kurze Rückmeldung für die Snackbar am unteren Bildschirmrand. */
data class UiMessage(
    val text: String,
    val isError: Boolean = false,
)

/**
 * Einziger ViewModel der App.
 *
 * Die App ist bewusst klein und bleibt bei einer zentralen Zustandsquelle.
 * Aktionen laufen im [viewModelScope]; Erfolg oder Fehler werden als
 * [UiMessage] an die Oberfläche gemeldet.
 */
class AppViewModel(
    private val repository: BabyLeapRepository,
    private val backupManager: BackupManager,
    private val clock: Clock,
) : ViewModel() {

    private val engine = LeapPredictionEngine(clock = clock)

    val state: StateFlow<AppUiState> = combine(
        repository.profile,
        repository.checkIns,
    ) { profile, checkIns ->
        val today = LocalDate.now(clock)
        AppUiState(
            isLoading = false,
            today = today,
            profile = profile,
            checkIns = checkIns,
            overview = profile?.let { current ->
                engine.predictAll(
                    birthDate = current.birthDate,
                    checkIns = checkIns,
                    today = today,
                )
            },
        )
    }.flowOn(Dispatchers.Default).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppUiState(today = LocalDate.now(clock)),
    )

    private val _messages = MutableSharedFlow<UiMessage>(extraBufferCapacity = 8)
    val messages = _messages.asSharedFlow()

    /** Speichert die Einrichtung oder eine spätere Profiländerung. */
    fun saveProfile(
        birthDate: LocalDate,
        babyName: String?,
        onSaved: () -> Unit = {},
    ) {
        launchAction {
            repository.saveProfile(birthDate = birthDate, babyName = babyName)
            _messages.emit(UiMessage("Profil gespeichert."))
            onSaved()
        }
    }

    fun saveCheckIn(checkIn: DailyCheckIn, onSaved: () -> Unit = {}) {
        launchAction {
            repository.saveCheckIn(checkIn)
            _messages.emit(UiMessage("Check-in für ${checkIn.date.germanShort()} gespeichert."))
            onSaved()
        }
    }

    fun deleteCheckIn(date: LocalDate, onDeleted: () -> Unit = {}) {
        launchAction {
            repository.deleteCheckIn(date)
            _messages.emit(UiMessage("Check-in für ${date.germanShort()} entfernt."))
            onDeleted()
        }
    }

    fun exportBackup(storage: BackupStorage, onFinished: () -> Unit = {}) {
        launchAction {
            val info = withContext(Dispatchers.IO) {
                backupManager.exportTo(storage)
            }
            _messages.emit(
                UiMessage(
                    "Sicherung mit ${info.checkInCount} " +
                        "${if (info.checkInCount == 1) "Check-in" else "Check-ins"} gespeichert.",
                ),
            )
            onFinished()
        }
    }

    fun importBackup(storage: BackupStorage, onFinished: () -> Unit = {}) {
        launchAction {
            val info = withContext(Dispatchers.IO) {
                backupManager.importFrom(storage)
            }
            _messages.emit(
                UiMessage(
                    "Sicherung übernommen: ${info.checkInCount} " +
                        "${if (info.checkInCount == 1) "Check-in" else "Check-ins"}.",
                ),
            )
            onFinished()
        }
    }

    fun resetAll(onFinished: () -> Unit = {}) {
        launchAction {
            repository.clearAll()
            _messages.emit(UiMessage("Alle lokalen Daten wurden gelöscht."))
            onFinished()
        }
    }

    private fun launchAction(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (error: Exception) {
                _messages.emit(
                    UiMessage(
                        text = error.message ?: "Unbekannter Fehler.",
                        isError = true,
                    ),
                )
            }
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    AppViewModel(
                        repository = container.repository,
                        backupManager = container.backupManager,
                        clock = container.clock,
                    ) as T
            }
    }
}
