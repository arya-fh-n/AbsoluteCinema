package com.arfdevs.absolutecinema.data.utils

import com.arfdevs.absolutecinema.data.helper.Cinema
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

fun Int?.orZero(): Int = this ?: 0

fun Double?.orZero(): Double = this ?: 0.0

fun Float?.orZero(): Float = this ?: 0f

fun Long?.orZero(): Long = this ?: 0L

fun Boolean?.orFalse(): Boolean = this ?: false

fun String?.orHyphen(): String = this ?: "-"

private val inputDate = DateTimeFormatter.ISO_LOCAL_DATE
private val displayDate = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH)

fun String?.toImageUrl(size: String): String? =
    this?.takeIf { it.isNotBlank() }?.let { "${Cinema.IMAGE_BASE}$size$it" }

fun String?.toAvatarUrl(): String? {
    val path = this?.takeIf { it.isNotBlank() } ?: return null
    return if (path.startsWith("/http")) path.removePrefix("/") else "${Cinema.IMAGE_BASE}${Cinema.AVATAR_SIZE}$path"
}

fun String?.toDisplayDate(): String? =
    this?.takeIf { it.isNotBlank() }?.let {
        runCatching {
            LocalDate.parse(it, inputDate)
                .format(displayDate)
        }.getOrNull()
    }

fun Int?.toRuntimeText(): String? {
    val minutes = this?.takeIf { it > 0 } ?: return null
    val h = minutes / 60
    val m = minutes % 60
    return when {
        h > 0 && m > 0 -> "${h}h ${m}m"
        h > 0 -> "${h}h"
        else -> "${m}m"
    }
}

fun String.toReviewDate(): String? =
    runCatching { OffsetDateTime.parse(this).format(displayDate) }.getOrNull()
