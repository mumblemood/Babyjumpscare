package de.babyjumpscare.app.ui.checkin

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.babyjumpscare.app.domain.model.DailyCheckIn
import de.babyjumpscare.app.domain.model.ObservationSign
import de.babyjumpscare.app.ui.components.PhotoFile
import de.babyjumpscare.app.ui.components.PhotoUri
import de.babyjumpscare.app.ui.germanLong
import de.babyjumpscare.app.ui.theme.Danger
import de.babyjumpscare.app.ui.theme.Line
import de.babyjumpscare.app.ui.theme.Mint
import de.babyjumpscare.app.ui.theme.Muted
import de.babyjumpscare.app.ui.theme.Surface
import de.babyjumpscare.app.ui.theme.SurfaceHigh
import java.io.File
import java.time.LocalDate

/**
 * Tages-Check-in als Bottom Sheet.
 *
 * Ein leerer Eintrag ist ausdrücklich erlaubt: Er dokumentiert einen ruhigen
 * Tag und fließt in die Datenabdeckung ein. Vorhandene Einträge werden beim
 * Öffnen vorausgefüllt und können ersetzt oder gelöscht werden.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckInSheet(
    date: LocalDate,
    existing: DailyCheckIn?,
    existingPhoto: File?,
    onDismiss: () -> Unit,
    onSave: (DailyCheckIn, Uri?, Boolean, onSaved: () -> Unit) -> Unit,
    onDelete: (LocalDate, onDeleted: () -> Unit) -> Unit,
) {
    var selected by rememberSaveable(date, stateSaver = observationSignSetSaver) {
        mutableStateOf(existing?.signs ?: emptySet())
    }
    var note by rememberSaveable(date) {
        mutableStateOf(existing?.note.orEmpty())
    }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var pickedPhotoText by rememberSaveable(date) { mutableStateOf<String?>(null) }
    var removePhoto by rememberSaveable(date) { mutableStateOf(false) }
    val pickedPhoto = pickedPhotoText?.let(Uri::parse)
    val hasPhoto = pickedPhoto != null || (existingPhoto != null && !removePhoto)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val intensity = selected.size.toDouble() / ObservationSign.entries.size

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            pickedPhotoText = uri.toString()
            removePhoto = false
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = date.germanLong(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = if (existing == null) {
                    "Neuer Tages-Check-in"
                } else {
                    "Vorhandenen Eintrag bearbeiten"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = Muted,
            )

            Surface(
                color = SurfaceHigh.copy(alpha = 0.5f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Line),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Was trifft heute zu?",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "${selected.size} von ${ObservationSign.entries.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Muted,
                        )
                    }
                    ObservationSign.entries.forEach { sign ->
                        SignRow(
                            sign = sign,
                            checked = sign in selected,
                            onCheckedChange = { checked ->
                                selected = if (checked) selected + sign else selected - sign
                            },
                        )
                    }
                    LinearProgressIndicator(
                        progress = { intensity.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                        color = Mint,
                        trackColor = Surface,
                    )
                    Text(
                        text = "Tagesintensität ${(intensity * 100).toInt()} %",
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                    )
                }
            }

            Text(
                text = "Auch ein Tag ohne angehakte Anzeichen ist wertvoll: " +
                    "Er zählt als ruhiger Tag in die Berechnung.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )

            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(5_000) },
                label = { Text("Notiz (optional)") },
                placeholder = { Text("Was ist dir heute aufgefallen?") },
                minLines = 3,
                maxLines = 6,
                supportingText = {
                    Text("${note.length} / 5000 Zeichen")
                },
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                text = "Foto des Tages",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            val previewModifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(16.dp))
            when {
                pickedPhoto != null -> PhotoUri(
                    uri = pickedPhoto,
                    modifier = previewModifier,
                )

                existingPhoto != null && !removePhoto -> PhotoFile(
                    file = existingPhoto,
                    modifier = previewModifier,
                )

                else -> Surface(
                    color = SurfaceHigh.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Line),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = "Noch kein Foto",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Muted,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly,
                            ),
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.size(6.dp))
                    Text(if (hasPhoto) "Foto ändern" else "Foto hinzufügen")
                }
                if (hasPhoto) {
                    TextButton(
                        onClick = {
                            pickedPhotoText = null
                            removePhoto = true
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = null,
                            tint = Danger,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.size(6.dp))
                        Text("Entfernen", color = Danger)
                    }
                }
            }
            Text(
                text = "Das Foto wird als lokale Kopie im privaten App-Speicher " +
                    "abgelegt. Es verlässt das Gerät nicht und kann optional in " +
                    "eine Sicherung aufgenommen werden.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )

            Button(
                onClick = {
                    onSave(
                        DailyCheckIn(
                            date = date,
                            signs = selected,
                            note = note.trim(),
                        ),
                        pickedPhoto,
                        removePhoto,
                    ) { onDismiss() }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(Icons.Filled.Check, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text(
                    text = "Check-in speichern",
                    fontWeight = FontWeight.SemiBold,
                )
            }

            if (existing != null) {
                TextButton(
                    onClick = { confirmDelete = true },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = null,
                        tint = Danger,
                    )
                    Spacer(Modifier.size(8.dp))
                    Text("Eintrag löschen", color = Danger)
                }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Eintrag löschen?") },
            text = {
                Text(
                    "Der Check-in vom ${date.germanLong()} wird dauerhaft entfernt, " +
                        "inklusive eines vorhandenen Fotos. Die Vorhersage wird " +
                        "danach neu berechnet.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDelete(date) { onDismiss() }
                    },
                ) {
                    Text("Löschen", color = Danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text("Abbrechen")
                }
            },
        )
    }
}

@Composable
private fun SignRow(
    sign: ObservationSign,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                role = Role.Checkbox,
                onValueChange = onCheckedChange,
            )
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = null,
        )
        Column(modifier = Modifier.padding(start = 6.dp)) {
            Text(
                text = sign.label,
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = sign.hint(),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
        }
    }
}

private fun ObservationSign.hint(): String = when (this) {
    ObservationSign.CLINGINESS -> "Sucht mehr Körperkontakt"
    ObservationSign.SLEEP -> "Schläft unruhiger oder wacht häufiger auf"
    ObservationSign.APPETITE -> "Trinkt mehr oder weniger als sonst"
    ObservationSign.FUSSINESS -> "Schneller gereizt oder quengelig"
    ObservationSign.NEW_SKILLS -> "Beobachtet viel oder probiert Neues"
}

/** Speichert Anzeichen über ihre stabilen IDs über Rotationen hinweg. */
private val observationSignSetSaver = listSaver<Set<ObservationSign>, String>(
    save = { signs -> signs.map { it.id } },
    restore = { ids -> ids.mapNotNull(ObservationSign::fromId).toSet() },
)
