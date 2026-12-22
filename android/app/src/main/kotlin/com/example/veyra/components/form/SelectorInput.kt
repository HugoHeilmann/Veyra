package com.example.veyra.components.form

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.delay

/**
 * API historique.
 */
@Composable
fun SelectorInput(
    list: List<String>,
    placeholder: String,
    enabled: Boolean = true,
    onValueChange: (String) -> Unit = {},
    onRefCreated: ((() -> Unit) -> Unit)? = null
) {
    var value by remember { mutableStateOf("") }
    var resetVersion by remember { mutableIntStateOf(0) }

    val latestOnValueChange by rememberUpdatedState(onValueChange)

    LaunchedEffect(Unit) {
        onRefCreated?.invoke {
            value = ""
            resetVersion++
            latestOnValueChange("")
        }
    }

    key(resetVersion) {
        SelectorInput(
            list = list,
            placeholder = placeholder,
            value = value,
            enabled = enabled,
            onValueChange = {
                value = it
                latestOnValueChange(it)
            }
        )
    }
}

/**
 * API contrôlée.
 */
@Composable
fun SelectorInput(
    list: List<String>,
    placeholder: String,
    value: String,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onValueChange: (String) -> Unit
) {
    SelectorInput(
        list = list,
        placeholder = placeholder,
        value = value,
        enabled = enabled,
        modifier = modifier,
        onSuggestionSelected = onValueChange,
        onValueChange = onValueChange
    )
}

/**
 * API contrôlée avec distinction entre saisie et sélection.
 */
@Composable
fun SelectorInput(
    list: List<String>,
    placeholder: String,
    value: String,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onSuggestionSelected: (String) -> Unit,
    onValueChange: (String) -> Unit
) {
    var expanded by remember {
        mutableStateOf(false)
    }

    var pendingInput by remember {
        mutableStateOf<String?>(null)
    }

    var searchQuery by remember {
        mutableStateOf<String?>(null)
    }

    var openedForValue by remember {
        mutableStateOf<String?>(null)
    }

    var fieldWidth by remember {
        mutableIntStateOf(0)
    }

    val density = LocalDensity.current

    // ==================================
    // GESTION DU MENU
    // ==================================

    fun closeMenu() {
        expanded = false
        pendingInput = null
        searchQuery = null
        openedForValue = null
    }

    fun openMenu(currentValue: String) {
        pendingInput = null
        searchQuery = currentValue.trim()
        openedForValue = currentValue
        expanded = true
    }

    // ==================================
    // DEBOUNCE
    // ==================================

    LaunchedEffect(value, pendingInput, enabled) {
        if (!enabled) {
            closeMenu()
            return@LaunchedEffect
        }

        val input = pendingInput

        if (input == null) {
            if (expanded && openedForValue != value) {
                closeMenu()
            }

            return@LaunchedEffect
        }

        if (input != value || input.trim().length < 3) {
            closeMenu()
            return@LaunchedEffect
        }

        delay(250L)

        openMenu(input)
    }

    // ==================================
    // FILTRAGE DES RÉSULTATS
    // ==================================

    val activeQuery = if (
        expanded &&
        enabled &&
        pendingInput == null &&
        openedForValue == value
    ) {
        searchQuery
    } else {
        null
    }

    val filteredItems = remember(list, activeQuery) {
        if (activeQuery == null) {
            emptyList()
        } else {
            list.asSequence()
                .filter {
                    activeQuery.isBlank() ||
                            it.contains(
                                activeQuery,
                                ignoreCase = true
                            )
                }
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinctBy { it.lowercase() }
                .toList()
        }
    }

    val menuVisible = activeQuery != null

    val arrowRotation by animateFloatAsState(
        targetValue = if (menuVisible) 180f else 0f,
        label = "selectorArrowRotation"
    )

    // ==================================
    // INTERFACE
    // ==================================

    Box(
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = value,

            onValueChange = { newValue ->
                closeMenu()

                if (newValue.trim().length >= 3) {
                    pendingInput = newValue
                }

                onValueChange(newValue)
            },

            enabled = enabled,
            singleLine = true,

            placeholder = {
                Text(placeholder)
            },

            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words
            ),

            trailingIcon = {
                IconButton(
                    enabled = enabled && value.trim().length >= 3,
                    onClick = {
                        if (expanded) {
                            closeMenu()
                        } else {
                            openMenu(value)
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = if (menuVisible) {
                            "Fermer la liste"
                        } else {
                            "Ouvrir la liste"
                        },
                        modifier = Modifier.rotate(arrowRotation)
                    )
                }
            },

            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged {
                    fieldWidth = it.width
                }
        )

        val menuModifier = if (fieldWidth > 0) {
            Modifier.width(
                with(density) {
                    fieldWidth.toDp()
                }
            )
        } else {
            Modifier
        }

        // ==================================
        // DROPDOWN
        // ==================================

        DropdownMenu(
            expanded = menuVisible,

            onDismissRequest = {
                closeMenu()
            },

            properties = PopupProperties(
                focusable = false,
                dismissOnClickOutside = false
            ),

            modifier = menuModifier.heightIn(
                max = 300.dp
            )
        ) {
            if (activeQuery != null) {
                if (filteredItems.isEmpty()) {
                    DropdownMenuItem(
                        text = {
                            Text("Aucun résultat")
                        },
                        onClick = {},
                        enabled = false
                    )
                } else {
                    filteredItems.forEach { item ->
                        DropdownMenuItem(
                            text = {
                                Text(item)
                            },

                            onClick = {
                                if (
                                    expanded &&
                                    enabled &&
                                    pendingInput == null &&
                                    openedForValue == value &&
                                    searchQuery == activeQuery
                                ) {
                                    closeMenu()
                                    onSuggestionSelected(item)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}