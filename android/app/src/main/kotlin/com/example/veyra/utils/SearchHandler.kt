package com.example.veyra.utils

import com.example.veyra.model.Music
import java.text.Normalizer

private val accentRegex = Regex("\\p{Mn}+")
private val spaceRegex = Regex("\\s+")

fun filterResults(
    list: List<Music>,
    searchText: String
): List<Music> {
    val query = normalizeForSearch(searchText)

    if (query.isBlank()) return list

    return list.filter { music ->
        fuzzyContains(music.name, query) ||
        fuzzyContains(music.artist, query) ||
        fuzzyContains(music.album, query)
    }
}

private fun normalizeForSearch(value: String): String {
    return Normalizer.normalize(
        value,
        Normalizer.Form.NFD
    )
        .replace(accentRegex, "")
        .lowercase()
        .replace(spaceRegex, "")
        .trim()
}

private fun fuzzyContains(
    value: String?,
    query: String
): Boolean {
    if (value.isNullOrBlank()) return false

    val target = normalizeForSearch(value)

    // Recherche exacte après normalisation.
    if (target.contains(query)) return true

    // Évite les faux positifs pour les recherches courtes.
    if (query.length < 4) return false

    return containsWithOneError(target, query)
}

private fun containsWithOneError(
    target: String,
    query: String
): Boolean {
    val minLength = (query.length - 1).coerceAtLeast(1)
    val maxLength = query.length + 1

    for (length in minLength..maxLength) {
        if (length > target.length) continue

        for (start in 0..(target.length - length)) {
            if (
                matchesWithAtMostOneError(
                    target = target,
                    start = start,
                    length = length,
                    query = query
                )
            ) {
                return true
            }
        }
    }

    return false
}

/**
 * Vérifie si une portion du texte correspond à la recherche
 * avec au maximum une insertion, suppression ou substitution.
 *
 * Aucune création de sous-chaîne ou de matrice.
 */
private fun matchesWithAtMostOneError(
    target: String,
    start: Int,
    length: Int,
    query: String
): Boolean {
    var targetIndex = start
    var queryIndex = 0
    var errors = 0

    val targetEnd = start + length

    while (
        targetIndex < targetEnd &&
        queryIndex < query.length
    ) {
        if (target[targetIndex] == query[queryIndex]) {
            targetIndex++
            queryIndex++
            continue
        }

        errors++

        if (errors > 1) return false

        when {
            length > query.length -> {
                targetIndex++
            }

            length < query.length -> {
                queryIndex++
            }

            else -> {
                targetIndex++
                queryIndex++
            }
        }
    }

    errors += targetEnd - targetIndex
    errors += query.length - queryIndex

    return errors <= 1
}

fun updateArtistMap(
    list: List<Music>
): Map<String, List<Music>> {
    return list
        .filter { !it.artist.isNullOrBlank() }
        .flatMap { music ->
            extractArtists(music.artist!!).map { artist ->
                artist to music
            }
        }
        .groupBy(
            keySelector = { it.first },
            valueTransform = { it.second }
        )
}

private fun extractArtists(
    artist: String
): List<String> {
    val parts = artist.split(
        Regex("(?i)\\s+(ft\\.?|feat\\.?|featuring)\\s+")
    )

    val mainArtist = parts.first().trim()

    val feats = parts
        .drop(1)
        .flatMap { it.split("&") }
        .map { it.trim() }
        .filter { it.isNotBlank() }

    return listOf(mainArtist) + feats
}

fun updateAlbumMap(
    list: List<Music>
): Map<String, List<Music>> {
    return list
        .filter { !it.album.isNullOrBlank() }
        .groupBy { it.album!! }
}