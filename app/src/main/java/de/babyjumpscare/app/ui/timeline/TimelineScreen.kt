package de.babyjumpscare.app.ui.timeline

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.babyjumpscare.app.domain.model.DailyCheckIn
import de.babyjumpscare.app.domain.model.ObservationSign
import de.babyjumpscare.app.domain.prediction.LeapPrediction
import de.babyjumpscare.app.domain.prediction.LeapStatus
import de.babyjumpscare.app.ui.AppUiState
import de.babyjumpscare.app.ui.ageText
import de.babyjumpscare.app.ui.components.LegendDot
import de.babyjumpscare.app.ui.components.PhotoFile
import de.babyjumpscare.app.ui.components.ScreenHeader
import de.babyjumpscare.app.ui.components.SectionTitle
import de.babyjumpscare.app.ui.components.StatusChip
import de.babyjumpscare.app.ui.components.color
import de.babyjumpscare.app.ui.countdownText
import de.babyjumpscare.app.ui.germanLong
import de.babyjumpscare.app.ui.germanRange
import de.babyjumpscare.app.ui.shiftText
import de.babyjumpscare.app.ui.theme.Lilac
import de.babyjumpscare.app.ui.theme.Line
import de.babyjumpscare.app.ui.theme.Mint
import de.babyjumpscare.app.ui.theme.Muted
import de.babyjumpscare.app.ui.theme.Surface
import de.babyjumpscare.app.ui.theme.SurfaceHigh
import java.io.File
import java.time.LocalDate

/**
 * Vertikaler Zeitstrahl aller Sprünge.
 *
 * Oben steht der heutige Stand mit direktem Check-in-Zugang. Darunter folgen
 * die Sprünge chronologisch; der aktuelle ist aufgeklappt, alle anderen lassen
 * sich antippen. Standard- und angepasstes Fenster bleiben immer sichtbar,
 * damit die Verschiebung nachvollziehbar ist.
 */
@Composable
fun TimelineScreen(
    state: AppUiState,
    todayPhoto: File?,
    onOpenCheckIn: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val overview = state.overview ?: return
    val todayCheckIn = state.checkInsByDate[state.today]

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.Top,
    ) {
        item {
            ScreenHeader(
                title = state.profile?.babyName?.let { "Hallo, $it" } ?: "Hallo",
                subtitle = "${ageText(overview)} · ${state.today.germanLong()}",
                modifier = Modifier.padding(bottom = 16.dp),
            )
        }

        item {
            TodayCard(
                prediction = overview.activeLeap ?: overview.nextLeap,
                isActive = overview.activeLeap != null,
                todayCheckIn = todayCheckIn,
                todayPhoto = todayPhoto,
                today = state.today,
                onOpenCheckIn = onOpenCheckIn,
                modifier = Modifier.padding(bottom = 16.dp),
            )
        }

        item {
            SectionTitle(
                text = "Deine Sprünge",
                modifier = Modifier.padding(top = 8.dp, bottom = 14.dp),
            )
        }

        itemsIndexed(
            items = overview.predictions,
            key = { _, prediction -> prediction.leap.id },
        ) { index, prediction ->
            LeapTimelineRow(
                prediction = prediction,
                isFirst = index == 0,
                isLast = index == overview.predictions.lastIndex,
            )
        }

        item {
            Column(
                modifier = Modifier.padding(top = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    LegendDot(Mint, "Aktiv")
                    LegendDot(Lilac, "Bevorstehend")
                    LegendDot(Muted, "Vorbei")
                }
                Text(
                    text = "Die Zeitfenster sind eine Orientierung und keine " +
                        "medizinische Diagnose. Jedes Kind entwickelt sich in " +
                        "seinem eigenen Tempo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
        }
    }
}

@Composable
private fun TodayCard(
    prediction: LeapPrediction?,
    isActive: Boolean,
    todayCheckIn: DailyCheckIn?,
    todayPhoto: File?,
    today: LocalDate,
    onOpenCheckIn: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (isActive) Mint.copy(alpha = 0.45f) else Line,
        ),
        shape = RoundedCornerShape(22.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            when {
                prediction != null && isActive -> {
                    StatusChip(LeapStatus.ACTIVE)
                    Text(
                        text = prediction.leap.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Angepasstes Fenster: ${prediction.adjustedWindow.germanRange()}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Mint,
                    )
                    ProbabilityRow(prediction)
                }

                prediction != null -> {
                    StatusChip(LeapStatus.UPCOMING)
                    Text(
                        text = countdownText(prediction, today),
                        style = MaterialTheme.typography.labelLarge,
                        color = Lilac,
                    )
                    Text(
                        text = prediction.leap.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Erwartet: ${prediction.adjustedWindow.germanRange()}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Muted,
                    )
                }

                else -> {
                    Text(
                        text = "Alle Sprünge sind vorbei",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Der Katalog begleitet das erste Lebensjahr. " +
                            "Deine bisherigen Beobachtungen bleiben gespeichert.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Muted,
                    )
                }
            }

            HorizontalDivider(color = Line)

            if (todayPhoto != null) {
                PhotoFile(
                    file = todayPhoto,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(14.dp)),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (todayCheckIn == null) {
                            "Noch kein Eintrag für heute"
                        } else {
                            "Heute erfasst: ${todayCheckIn.signs.size} von " +
                                "${ObservationSign.entries.size} Anzeichen"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                    )
                    if (todayCheckIn != null) {
                        Text(
                            text = "Tagesintensität " +
                                "${(todayCheckIn.intensity * 100).toInt()} %",
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                        )
                    }
                }
                FilledTonalButton(
                    onClick = { onOpenCheckIn(today) },
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(
                        imageVector = if (todayCheckIn == null) {
                            Icons.Filled.Check
                        } else {
                            Icons.Filled.Edit
                        },
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.size(6.dp))
                    Text(if (todayCheckIn == null) "Eintragen" else "Bearbeiten")
                }
            }
        }
    }
}

@Composable
private fun ProbabilityRow(prediction: LeapPrediction) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Passung",
                style = MaterialTheme.typography.labelMedium,
                color = Muted,
            )
            Text(
                text = "${prediction.probabilityPercent} %",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = Mint,
            )
        }
        LinearProgressIndicator(
            progress = { prediction.probabilityPercent / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
            color = Mint,
            trackColor = SurfaceHigh,
        )
        Text(
            text = "${prediction.observedDays} beobachtete Tage · " +
                "${prediction.highIntensityDays} hohe Tage",
            style = MaterialTheme.typography.labelSmall,
            color = Muted,
        )
    }
}

@Composable
private fun LeapTimelineRow(
    prediction: LeapPrediction,
    isFirst: Boolean,
    isLast: Boolean,
) {
    val color = prediction.status.color()
    var expanded by rememberSaveable(prediction.leap.id) {
        mutableStateOf(prediction.status == LeapStatus.ACTIVE)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
    ) {
        Column(
            modifier = Modifier
                .width(30.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .weight(1f)
                    .background(if (isFirst) Color.Transparent else Line),
            )
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(color),
                )
            }
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .weight(1f)
                    .background(if (isLast) Color.Transparent else Line),
            )
        }

        Spacer(Modifier.width(8.dp))

        Card(
            onClick = { expanded = !expanded },
            colors = CardDefaults.cardColors(containerColor = Surface),
            border = BorderStroke(
                width = 1.dp,
                color = if (expanded) color.copy(alpha = 0.45f) else Line,
            ),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .weight(1f)
                .padding(top = 2.dp, bottom = 16.dp),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusChip(prediction.status)
                    Text(
                        text = "Woche ${prediction.leap.standardStartWeek}–" +
                            "${prediction.leap.standardEndWeek}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                    )
                }
                Text(
                    text = prediction.leap.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = prediction.adjustedWindow.germanRange(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (prediction.status == LeapStatus.ACTIVE) Mint else Muted,
                )
                if (prediction.hasAdjustment) {
                    Text(
                        text = "Standard: ${prediction.standardWindow.germanRange()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                }

                if (expanded) {
                    HorizontalDivider(
                        color = Line,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                    Text(
                        text = prediction.leap.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Typische Anzeichen",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    prediction.leap.typicalSigns.forEach { sign ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("•", color = color)
                            Text(
                                text = sign,
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted,
                            )
                        }
                    }
                    Text(
                        text = prediction.shiftText(),
                        style = MaterialTheme.typography.bodySmall,
                        color = color,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LinearProgressIndicator(
                            progress = { prediction.probabilityPercent / 100f },
                            modifier = Modifier
                                .width(64.dp)
                                .height(5.dp),
                            color = color,
                            trackColor = SurfaceHigh,
                        )
                        Text(
                            text = "${prediction.probabilityPercent} % Passung",
                            style = MaterialTheme.typography.labelSmall,
                            color = Muted,
                        )
                    }
                    Icon(
                        imageVector = if (expanded) {
                            Icons.Filled.KeyboardArrowUp
                        } else {
                            Icons.Filled.KeyboardArrowDown
                        },
                        contentDescription = if (expanded) "Einklappen" else "Details anzeigen",
                        tint = Muted,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}
