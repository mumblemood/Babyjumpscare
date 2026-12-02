package de.babyjumpscare.app.ui.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import de.babyjumpscare.app.domain.prediction.LeapPrediction
import de.babyjumpscare.app.ui.AppUiState
import de.babyjumpscare.app.ui.components.LegendDot
import de.babyjumpscare.app.ui.components.ScreenHeader
import de.babyjumpscare.app.ui.components.SectionTitle
import de.babyjumpscare.app.ui.components.StatusChip
import de.babyjumpscare.app.ui.germanRange
import de.babyjumpscare.app.ui.theme.Lilac
import de.babyjumpscare.app.ui.theme.Line
import de.babyjumpscare.app.ui.theme.Mint
import de.babyjumpscare.app.ui.theme.Muted
import de.babyjumpscare.app.ui.theme.Rose
import de.babyjumpscare.app.ui.theme.Surface as SurfaceColor
import de.babyjumpscare.app.ui.theme.SurfaceHigh
import java.time.LocalDate
import java.time.YearMonth

/**
 * Monatskalender mit Sprungphasen, Check-in-Markierungen und direktem Einstieg
 * in den Tages-Check-in.
 *
 * Tage vor der Geburt und in der Zukunft sind nicht antippbar, weil das
 * Repository dort keine Check-ins zulässt. Vergangene Monate bleiben sichtbar,
 * damit die eigene Historie nachvollziehbar ist.
 */
@Composable
fun CalendarScreen(
    state: AppUiState,
    onOpenCheckIn: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val overview = state.overview ?: return
    var monthText by rememberSaveable {
        mutableStateOf(YearMonth.from(state.today).toString())
    }
    val calendar = remember(monthText) {
        CalendarMonth(YearMonth.parse(monthText))
    }
    val checkInDates = remember(state.checkIns) {
        state.checkIns.map { it.date }.toSet()
    }
    val leapsInMonth = overview.predictions.filter { prediction ->
        !prediction.adjustedWindow.start.isAfter(calendar.lastDay) &&
            !prediction.adjustedWindow.endInclusive.isBefore(calendar.firstDay)
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            ScreenHeader(
                title = "Kalender",
                subtitle = "Tippe auf einen Tag, um Beobachtungen einzutragen.",
            )
        }

        item {
            MonthCard(
                calendar = calendar,
                birthDate = overview.birthDate,
                today = state.today,
                checkInDates = checkInDates,
                predictions = overview.predictions,
                onPrevious = { monthText = calendar.previous().month.toString() },
                onNext = { monthText = calendar.next().month.toString() },
                onDayClick = onOpenCheckIn,
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LegendDot(Lilac, "Sprungphase")
                LegendDot(Rose, "Check-in")
                LegendDot(Mint, "Heute")
            }
        }

        item {
            SectionTitle(
                text = "Sprungphasen im ${calendar.title}",
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        if (leapsInMonth.isEmpty()) {
            item {
                Text(
                    text = "In diesem Monat liegt keine berechnete Sprungphase.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Muted,
                )
            }
        } else {
            items(leapsInMonth.size, key = { leapsInMonth[it].leap.id }) { index ->
                MonthLeapRow(leapsInMonth[index])
            }
        }
    }
}

@Composable
private fun MonthCard(
    calendar: CalendarMonth,
    birthDate: LocalDate,
    today: LocalDate,
    checkInDates: Set<LocalDate>,
    predictions: List<LeapPrediction>,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onDayClick: (LocalDate) -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = BorderStroke(1.dp, Line),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onPrevious) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Vorheriger Monat",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Text(
                    text = calendar.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onNext) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Nächster Monat",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                CalendarMonth.weekdayLabels.forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            for (week in 0 until calendar.weekCount) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (weekday in 0 until 7) {
                        val date = calendar.cells[week * 7 + weekday]
                        if (date == null) {
                            Spacer(
                                Modifier
                                    .weight(1f)
                                    .aspectRatio(1f),
                            )
                        } else {
                            DayCell(
                                date = date,
                                today = today,
                                hasCheckIn = date in checkInDates,
                                leapDay = predictions.any { it.adjustedWindow.contains(date) },
                                canEdit = !date.isBefore(birthDate) && !date.isAfter(today),
                                onClick = { onDayClick(date) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.DayCell(
    date: LocalDate,
    today: LocalDate,
    hasCheckIn: Boolean,
    leapDay: Boolean,
    canEdit: Boolean,
    onClick: () -> Unit,
) {
    val isToday = date == today
    val background = when {
        leapDay -> Lilac.copy(alpha = 0.16f)
        hasCheckIn -> SurfaceHigh
        else -> Color.Transparent
    }
    val textColor = when {
        !canEdit && !isToday -> Muted.copy(alpha = 0.45f)
        isToday -> Mint
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        onClick = onClick,
        enabled = canEdit,
        shape = RoundedCornerShape(10.dp),
        color = background,
        contentColor = textColor,
        border = if (isToday) BorderStroke(1.5.dp, Mint) else null,
        modifier = Modifier
            .weight(1f)
            .aspectRatio(1f)
            .padding(2.dp),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                )
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(
                            if (hasCheckIn) Rose else Color.Transparent,
                        ),
                )
            }
        }
    }
}

@Composable
private fun MonthLeapRow(prediction: LeapPrediction) {
    Surface(
        color = SurfaceHigh.copy(alpha = 0.45f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Line),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = prediction.leap.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                StatusChip(prediction.status)
            }
            Text(
                text = prediction.adjustedWindow.germanRange(),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
        }
    }
}
