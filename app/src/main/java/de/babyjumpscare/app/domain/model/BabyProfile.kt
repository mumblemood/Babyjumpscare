package de.babyjumpscare.app.domain.model

import java.time.Instant
import java.time.LocalDate

/**
 * Die Stammdaten des Kindes.
 *
 * Es gibt bewusst nur ein Profil pro Installation: Die App begleitet ein Kind
 * durch seine Sprünge. [babyName] ist optional, damit die Einrichtung ohne
 * Pflichtangabe außer dem Geburtsdatum möglich bleibt.
 */
data class BabyProfile(
    val birthDate: LocalDate,
    val babyName: String? = null,
    val updatedAt: Instant = Instant.EPOCH,
)
