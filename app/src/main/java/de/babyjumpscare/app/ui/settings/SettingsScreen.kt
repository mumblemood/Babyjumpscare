package de.babyjumpscare.app.ui.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.babyjumpscare.app.BuildConfig
import de.babyjumpscare.app.domain.model.BabyProfile
import de.babyjumpscare.app.ui.AppUiState
import de.babyjumpscare.app.ui.ageText
import de.babyjumpscare.app.ui.components.DatePickerField
import de.babyjumpscare.app.ui.components.ScreenHeader
import de.babyjumpscare.app.ui.components.SectionTitle
import de.babyjumpscare.app.ui.germanLong
import de.babyjumpscare.app.ui.theme.Danger
import de.babyjumpscare.app.ui.theme.Line
import de.babyjumpscare.app.ui.theme.Mint
import de.babyjumpscare.app.ui.theme.Muted
import de.babyjumpscare.app.ui.theme.Surface as SurfaceColor
import java.time.LocalDate

/**
 * Profil, lokale Sicherung, Datenschutz und App-Informationen.
 *
 * Export und Import laufen über das Android Storage Access Framework. Die App
 * braucht dadurch keine Speicherberechtigung und schreibt nur in die Datei, die
 * der Nutzer ausdrücklich auswählt.
 */
@Composable
fun SettingsScreen(
    state: AppUiState,
    onSaveProfile: (LocalDate, String?, onSaved: () -> Unit) -> Unit,
    onExport: (Uri, Boolean) -> Unit,
    onImport: (Uri) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val profile = state.profile ?: return
    var showProfileDialog by rememberSaveable { mutableStateOf(false) }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }
    var showExportDialog by rememberSaveable { mutableStateOf(false) }

    val createJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri: Uri? ->
        if (uri != null) onExport(uri, false)
    }
    val createZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip"),
    ) { uri: Uri? ->
        if (uri != null) onExport(uri, true)
    }
    val openBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) onImport(uri)
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            ScreenHeader(
                title = "Mehr",
                subtitle = "Profil, Sicherung und Datenschutz",
            )
        }

        item {
            SettingsCard(title = "Profil") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.babyName ?: "Ohne Namen",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Geboren am ${profile.birthDate.germanLong()}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Muted,
                        )
                        state.overview?.let { overview ->
                            Text(
                                text = "Aktuell ${ageText(overview)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Mint,
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { showProfileDialog = true },
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.size(6.dp))
                        Text("Ändern")
                    }
                }
                Text(
                    text = "Wird das Geburtsdatum nach hinten korrigiert, entfernt " +
                        "die App Check-ins und Fotos, die vor dem neuen Datum liegen.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
        }

        item {
            SettingsCard(title = "Lokale Sicherung") {
                Text(
                    text = "Die Sicherung enthält Profil und alle Check-ins. Fotos " +
                        "können wahlweise mit in eine ZIP-Datei gepackt werden. " +
                        "Alles bleibt auf dem von dir gewählten Speicherort; die " +
                        "App lädt nichts hoch.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Muted,
                )
                Button(
                    onClick = { showExportDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.size(6.dp))
                    Text("Sicherung exportieren")
                }
                OutlinedButton(
                    onClick = {
                        openBackupLauncher.launch(
                            arrayOf(
                                "application/json",
                                "application/zip",
                                "text/plain",
                                "application/octet-stream",
                            ),
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.size(6.dp))
                    Text("Sicherung importieren")
                }
                Text(
                    text = "Beim Import wird die komplette Datei geprüft, bevor " +
                        "lokale Daten und Fotos ersetzt werden. JSON- und " +
                        "ZIP-Sicherungen werden erkannt.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
        }

        item {
            SettingsCard(title = "Datenschutz") {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = Mint,
                        modifier = Modifier.size(22.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "100 % lokal und offline",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Die App hat keine Internetberechtigung. Es gibt " +
                                "kein Konto, keine Cloud-Synchronisierung, keine Werbung " +
                                "und keine Analyse. Auch die automatische Android-" +
                                "Cloud-Sicherung ist deaktiviert. Tagesfotos bleiben " +
                                "als lokale Kopie im privaten App-Speicher.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                        )
                    }
                }
            }
        }

        item {
            SettingsCard(title = "Über die App") {
                Text(
                    text = "Baby Leap Tracker",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Version ${BuildConfig.VERSION_NAME} " +
                        "(Build ${BuildConfig.VERSION_CODE})",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
                Text(
                    text = "Open Source unter der MIT-Lizenz. Die Zeitfenster sind " +
                        "eine Orientierung und keine medizinische Diagnose.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
        }

        item {
            SectionTitle(text = "Daten", modifier = Modifier.padding(top = 4.dp))
        }

        item {
            Surface(
                color = SurfaceColor,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Danger.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Alle lokalen Daten löschen",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Danger,
                    )
                    Text(
                        text = "Entfernt Profil, alle Check-ins und alle Tagesfotos " +
                            "von diesem Gerät. Bereits exportierte Sicherungen " +
                            "bleiben erhalten.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                    OutlinedButton(
                        onClick = { showResetDialog = true },
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = null,
                            tint = Danger,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.size(6.dp))
                        Text("Alles löschen", color = Danger)
                    }
                }
            }
        }
    }

    if (showProfileDialog) {
        ProfileDialog(
            profile = profile,
            today = state.today,
            onDismiss = { showProfileDialog = false },
            onSave = { birthDate, name ->
                onSaveProfile(birthDate, name) { showProfileDialog = false }
            },
        )
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Sicherung exportieren") },
            text = {
                Text(
                    "Mit Fotos entsteht eine ZIP-Datei, die zusätzlich alle " +
                        "Tagesfotos enthält. Ohne Fotos entsteht eine kleinere, " +
                        "lesbare JSON-Datei.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExportDialog = false
                        createZipLauncher.launch(
                            "baby-leap-tracker-${state.today}.zip",
                        )
                    },
                ) {
                    Text("Mit Fotos (ZIP)")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showExportDialog = false
                        createJsonLauncher.launch(
                            "baby-leap-tracker-${state.today}.json",
                        )
                    },
                ) {
                    Text("Ohne Fotos (JSON)")
                }
            },
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Alle Daten löschen?") },
            text = {
                Text(
                    "Profil, alle Check-ins und alle Tagesfotos werden dauerhaft " +
                        "von diesem Gerät entfernt. Eine zuvor exportierte Sicherung " +
                        "bleibt bestehen.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onReset()
                    },
                ) {
                    Text("Löschen", color = Danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Abbrechen")
                }
            },
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = BorderStroke(1.dp, Line),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            content()
        }
    }
}

@Composable
private fun ProfileDialog(
    profile: BabyProfile,
    today: LocalDate,
    onDismiss: () -> Unit,
    onSave: (LocalDate, String?) -> Unit,
) {
    var name by rememberSaveable(profile) { mutableStateOf(profile.babyName.orEmpty()) }
    var birthDateText by rememberSaveable(profile) {
        mutableStateOf(profile.birthDate.toString())
    }
    val birthDate = LocalDate.parse(birthDateText)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Profil bearbeiten") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(80) },
                    label = { Text("Name des Babys (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                DatePickerField(
                    label = "Geburtsdatum",
                    date = birthDate,
                    maxDate = today,
                    onDateSelected = { birthDateText = it.toString() },
                )
                Text(
                    text = "Check-ins vor dem Geburtsdatum werden beim Speichern " +
                        "entfernt.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(birthDate, name.trim().takeIf { it.isNotEmpty() })
                },
            ) {
                Text("Speichern")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Abbrechen")
            }
        },
    )
}
