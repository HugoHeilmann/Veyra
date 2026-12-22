package com.example.veyra.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.rotate
import com.example.veyra.components.form.rememberSelectorMenuState

@Composable
fun PlaylistSelector(
    playlists: List<String>,
    selectedPlaylists: List<String>,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onSelectionChange: (List<String>) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val density = LocalDensity.current

    var searchText by remember {
        mutableStateOf("")
    }

    var fieldWidth by remember {
        mutableIntStateOf(0)
    }

    val fieldEnabled = enabled && playlists.isNotEmpty()

    val menu = rememberSelectorMenuState(
        value = searchText,
        enabled = fieldEnabled,
        minCharacters = 1,
        debounceMillis = 250L
    )

    val arrowRotation by animateFloatAsState(
        targetValue = if (menu.expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "dropdownArrowRotation"
    )

    val query = menu.appliedQuery

    val filteredPlaylists = remember(
        query,
        playlists
    ) {
        when {
            query == null -> emptyList()

            query.isBlank() -> playlists

            else -> playlists.filter {
                it.contains(
                    query,
                    ignoreCase = true
                )
            }
        }
    }

    LaunchedEffect(fieldEnabled) {
        if (!fieldEnabled) {
            searchText = ""
            menu.close()
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = searchText,
                onValueChange = { newValue ->

                    menu.onUserInput(
                        value = newValue,
                        minCharacters = 1
                    )

                    searchText = newValue
                },
                enabled = fieldEnabled,
                singleLine = true,
                label = {
                    Text(
                        if (selectedPlaylists.isEmpty()) {
                            "Playlists"
                        } else {
                            "Playlists (${selectedPlaylists.size})"
                        }
                    )
                },
                placeholder = {
                    Text(
                        if (playlists.isEmpty()) {
                            "Aucune playlist existante"
                        } else {
                            "Rechercher ou sélectionner"
                        }
                    )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged {
                        fieldWidth = it.width
                    },
                trailingIcon = {
                    IconButton(
                        enabled = fieldEnabled,
                        onClick = {
                            if (menu.expanded) {
                                menu.close()
                            } else {
                                menu.open(searchText)
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = if (menu.expanded) {
                                "Fermer les playlists"
                            } else {
                                "Afficher les playlists"
                            },
                            modifier = Modifier.rotate(arrowRotation)
                        )
                    }
                }
            )

            DropdownMenu(
                expanded = menu.expanded && fieldEnabled,
                onDismissRequest = {
                    menu.close()
                    searchText = ""
                },
                properties = PopupProperties(
                    focusable = false,
                    dismissOnClickOutside = false
                ),
                modifier = Modifier
                    .then(
                        if (fieldWidth > 0) {
                            Modifier.width(
                                with(density) {
                                    fieldWidth.toDp()
                                }
                            )
                        } else {
                            Modifier
                        }
                    )
                    .heightIn(max = 280.dp)
            ) {
                if (filteredPlaylists.isEmpty()) {
                    DropdownMenuItem(
                        text = {
                            Text("Aucun résultat")
                        },
                        enabled = false,
                        onClick = {}
                    )
                } else {
                    filteredPlaylists.forEach { name ->

                        val checked =
                            selectedPlaylists.contains(name)

                        DropdownMenuItem(
                            text = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = checked,
                                        onCheckedChange = null
                                    )

                                    Spacer(Modifier.width(10.dp))

                                    Text(
                                        text = name,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            },
                            onClick = {

                                val newSelection = if (checked) {
                                    selectedPlaylists - name
                                } else {
                                    (selectedPlaylists + name).distinct()
                                }

                                onSelectionChange(newSelection)
                            }
                        )
                    }
                }
            }
        }

        if (selectedPlaylists.isNotEmpty()) {
            Text(
                text = selectedPlaylists.joinToString(" • "),
                color = colors.primary,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(
                    start = 12.dp,
                    top = 2.dp
                )
            )
        }
    }
}