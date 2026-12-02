package de.babyjumpscare.app.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import de.babyjumpscare.app.ui.components.DatePickerField
import de.babyjumpscare.app.ui.theme.Lilac
import de.babyjumpscare.app.ui.theme.Line
import de.babyjumpscare.app.ui.theme.Mint
import de.babyjumpscare.app.ui.theme.Muted
import de.babyjumpscare.app.ui.theme.Surface
import de.babyjumpscare.app.ui.theme.SurfaceHigh
import java.time.LocalDate

/**
 * Einmalige Einrichtung: optionaler Name und Geburtsdatum.
 *
 * Mehr wird für den Start nicht verlangt. Das Datum lässt sich später in den
 * Einstellungen korrigieren; die App erklärt vorher, dass Check-ins davor
 * entfernt werden.
 */
@Composable
fun OnboardingScreen(
    today: LocalDate,
    onSave: (birthDate: LocalDate, babyName: String?, onSaved: () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var birthDateText by rememberSaveable { mutableStateOf<String?>(null) }
    var showDateError by rememberSaveable { mutableStateOf(false) }
    val birthDate = birthDateText?.let(LocalDate::parse)

    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Spacer(Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.linearGradient(listOf(Lilac, Mint)),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Face,
                    contentDescription = null,
                    tint = de.babyjumpscare.app.ui.theme.Night,
                    modifier = Modifier.size(40.dp),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Baby Leap Tracker",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Die Entwicklungssprünge deines Babys – ruhig, " +
                        "übersichtlich und vollständig auf deinem Gerät.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Muted,
                )
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = SurfaceHigh.copy(alpha = 0.55f),
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, Line),
                shape = RoundedCornerShape(20.dp),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    PrivacyPoint("Alles bleibt auf deinem Gerät")
                    PrivacyPoint("Kein Konto, keine Cloud, kein Internet")
                    PrivacyPoint("Jeder Check-in macht die Vorhersage genauer")
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = Surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, Line),
                shape = RoundedCornerShape(20.dp),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = "Einrichtung",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it.take(80) },
                        label = { Text("Name des Babys (optional)") },
                        placeholder = { Text("z. B. Merle") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    DatePickerField(
                        label = "Geburtsdatum",
                        date = birthDate,
                        maxDate = today,
                        onDateSelected = {
                            birthDateText = it.toString()
                            showDateError = false
                        },
                    )
                    if (showDateError) {
                        Text(
                            text = "Bitte wähle das Geburtsdatum aus.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    Text(
                        text = "Das Geburtsdatum lässt sich später jederzeit ändern.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                }
            }

            Button(
                onClick = {
                    if (birthDate == null) {
                        showDateError = true
                    } else {
                        onSave(birthDate, name.trim().takeIf { it.isNotEmpty() }) {}
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(
                    text = "Los geht's",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Text(
                text = "Die Zeitfenster sind eine Orientierung und keine " +
                    "medizinische Diagnose. Jedes Kind entwickelt sich in seinem " +
                    "eigenen Tempo.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun PrivacyPoint(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Spacer(
            Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(Mint),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
