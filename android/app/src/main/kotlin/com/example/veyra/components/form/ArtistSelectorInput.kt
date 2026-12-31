package com.example.veyra.components.form

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(
    ExperimentalLayoutApi::class,
    ExperimentalMaterial3Api::class
)
@Composable
fun ArtistSelectorInput(
    artists: List<String>,
    artistPlaceholder: String = "Artiste",
    featPlaceholder: String = "Ajouter un feat",
    enabled: Boolean = true,
    initialArtist: String = "",
    initialFeats: List<String> = emptyList(),
    onArtistChange: (String) -> Unit = {},
    onFeatsChange: (List<String>) -> Unit = {},
    onRefCreated: ((() -> Unit) -> Unit)? = null
) {
    var artistText by remember {
        mutableStateOf(initialArtist)
    }

    var feats by remember {
        mutableStateOf(cleanFeats(initialFeats))
    }

    var featText by remember {
        mutableStateOf("")
    }

    var resetVersion by remember {
        mutableIntStateOf(0)
    }

    val latestOnArtistChange by rememberUpdatedState(onArtistChange)
    val latestOnFeatsChange by rememberUpdatedState(onFeatsChange)

    // Synchronisation avec les valeurs fournies par les écrans.
    LaunchedEffect(initialArtist) {
        artistText = initialArtist
    }

    LaunchedEffect(initialFeats) {
        feats = cleanFeats(initialFeats)
    }

    // Réinitialisation du composant après un téléchargement.
    LaunchedEffect(Unit) {
        onRefCreated?.invoke {
            artistText = ""
            feats = emptyList()
            featText = ""
            resetVersion++

            latestOnArtistChange("")
            latestOnFeatsChange(emptyList())
        }
    }

    // Exclusion de l'artiste principal et des feats déjà présents.
    val availableFeats = remember(artists, artistText, feats) {
        artists.asSequence()
            .map { it.trim() }
            .filter { candidate ->
                candidate.isNotEmpty() &&
                        !candidate.equals(
                            artistText.trim(),
                            ignoreCase = true
                        ) &&
                        feats.none {
                            it.equals(candidate, ignoreCase = true)
                        }
            }
            .distinctBy { it.lowercase() }
            .toList()
    }

    fun canAddFeat(value: String): Boolean {
        val cleaned = value.trim()

        return enabled &&
                cleaned.isNotEmpty() &&
                !cleaned.equals(
                    artistText.trim(),
                    ignoreCase = true
                ) &&
                feats.none {
                    it.equals(cleaned, ignoreCase = true)
                }
    }

    fun addFeat(value: String) {
        if (!canAddFeat(value)) return

        feats = feats + value.trim()
        featText = ""

        latestOnFeatsChange(feats)
    }

    fun removeFeat(feat: String) {
        if (!enabled) return

        feats = feats.filterNot {
            it.equals(feat, ignoreCase = true)
        }

        latestOnFeatsChange(feats)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // ==================================
        // ARTISTE PRINCIPAL
        // ==================================

        key("mainArtist", resetVersion) {
            SelectorInput(
                list = artists,
                placeholder = artistPlaceholder,
                value = artistText,
                enabled = enabled,
                onValueChange = { value ->
                    artistText = value
                    latestOnArtistChange(value)
                }
            )
        }

        // ==================================
        // FEATS SÉLECTIONNÉS
        // ==================================

        if (feats.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                feats.forEach { feat ->
                    key(feat) {
                        InputChip(
                            selected = true,
                            enabled = enabled,
                            onClick = {
                                removeFeat(feat)
                            },
                            label = {
                                Text(feat)
                            },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Supprimer $feat",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                }
            }
        }

        // ==================================
        // AJOUT D'UN FEAT
        // ==================================

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            key("featInput", resetVersion) {
                SelectorInput(
                    list = availableFeats,
                    placeholder = featPlaceholder,
                    value = featText,
                    enabled = enabled,
                    modifier = Modifier.weight(1f),

                    // Sélection : ajout immédiat du feat.
                    onSuggestionSelected = {
                        addFeat(it)
                    },

                    // Saisie libre : mise à jour du texte uniquement.
                    onValueChange = {
                        featText = it
                    }
                )
            }

            IconButton(
                enabled = canAddFeat(featText),
                onClick = {
                    addFeat(featText)
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Ajouter le feat",
                    tint = if (canAddFeat(featText)) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(
                            alpha = 0.38f
                        )
                    }
                )
            }
        }
    }
}

private fun cleanFeats(feats: List<String>): List<String> {
    return feats
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinctBy { it.lowercase() }
}