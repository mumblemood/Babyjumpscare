package de.babyjumpscare.app.data.local

import de.babyjumpscare.app.domain.model.BabyProfile
import de.babyjumpscare.app.domain.model.DailyCheckIn
import java.time.Instant
import java.time.LocalDate

/** Übersetzt zwischen Room-Zeilen und den zeitzonenfreien Domänenmodellen. */

internal fun BabyProfileEntity.toDomain(): BabyProfile =
    BabyProfile(
        birthDate = LocalDate.parse(birthDate),
        babyName = babyName?.takeIf { it.isNotBlank() },
        updatedAt = Instant.ofEpochMilli(updatedAt),
    )

internal fun BabyProfile.toEntity(id: Int = BabyProfileEntity.SINGLETON_ID): BabyProfileEntity =
    BabyProfileEntity(
        id = id,
        babyName = babyName?.trim()?.takeIf { it.isNotEmpty() },
        birthDate = birthDate.toString(),
        updatedAt = updatedAt.toEpochMilli(),
    )

internal fun CheckInEntity.toDomain(): DailyCheckIn =
    DailyCheckIn(
        date = LocalDate.parse(date),
        signs = signs,
        note = note,
        photoFileName = photoFileName,
    )

internal fun DailyCheckIn.toEntity(updatedAt: Instant): CheckInEntity =
    CheckInEntity(
        date = date.toString(),
        signs = signs,
        note = note,
        updatedAt = updatedAt.toEpochMilli(),
        photoFileName = photoFileName,
    )
