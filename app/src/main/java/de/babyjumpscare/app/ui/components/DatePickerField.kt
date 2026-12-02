package de.babyjumpscare.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import de.babyjumpscare.app.ui.germanLong
import de.babyjumpscare.app.ui.theme.Line
import de.babyjumpscare.app.ui.theme.Muted
import de.babyjumpscare.app.ui.theme.SurfaceHigh
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Antippbares Datumsfeld mit Material-3-Datumsdialog.
 *
 * Die Umrechnung zwischen dem UTC-Millisekundenwert des Picker-Dialogs und
 * [LocalDate] läuft bewusst über [ZoneOffset.UTC]. Dadurch verschiebt die
 * lokale Zeitzone oder die Sommerzeit das gewählte Datum nicht um einen Tag.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    label: String,
    date: LocalDate?,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    minDate: LocalDate? = null,
    maxDate: LocalDate? = null,
    enabled: Boolean = true,
) {
    var showPicker by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = Muted,
        )
        Surface(
            onClick = { if (enabled) showPicker = true },
            enabled = enabled,
            shape = RoundedCornerShape(14.dp),
            color = SurfaceHigh.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, Line),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = date?.germanLong() ?: "Datum wählen",
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (date == null) Muted else MaterialTheme.colorScheme.onSurface,
                )
                Icon(
                    imageVector = Icons.Filled.DateRange,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }

    if (showPicker) {
        val fallback = date ?: maxDate ?: LocalDate.now()
        val selectable = remember(minDate, maxDate) {
            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    val candidate = utcTimeMillis.toUtcDate()
                    return (minDate == null || !candidate.isBefore(minDate)) &&
                        (maxDate == null || !candidate.isAfter(maxDate))
                }

                override fun isSelectableYear(year: Int): Boolean {
                    val earliest = minDate?.year ?: Int.MIN_VALUE
                    val latest = maxDate?.year ?: Int.MAX_VALUE
                    return year in earliest..latest
                }
            }
        }
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = fallback.toUtcMillis(),
            selectableDates = selectable,
        )

        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            onDateSelected(millis.toUtcDate())
                        }
                        showPicker = false
                    },
                ) {
                    Text("Übernehmen")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text("Abbrechen")
                }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

private fun LocalDate.toUtcMillis(): Long =
    atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun Long.toUtcDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()
