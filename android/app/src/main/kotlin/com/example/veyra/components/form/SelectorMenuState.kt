package com.example.veyra.components.form

import androidx.compose.runtime.*
import kotlinx.coroutines.delay

@Stable
class SelectorMenuState(
    private val defaultMinCharacters: Int = 3
) {
    var expanded by mutableStateOf(false)
        private set

    var appliedQuery by mutableStateOf<String?>(null)
        private set

    internal var pendingInput by mutableStateOf<String?>(null)
        private set

    internal var openedForValue by mutableStateOf<String?>(null)
        private set

    fun open(value: String) {
        pendingInput = null
        appliedQuery = value.trim()
        openedForValue = value
        expanded = true
    }

    fun close() {
        expanded = false
        appliedQuery = null
        pendingInput = null
        openedForValue = null
    }

    fun onUserInput(
        value: String,
        minCharacters: Int = defaultMinCharacters
    ) {
        if (value.trim().length < minCharacters) {
            close()
            return
        }

        pendingInput = value
    }
}

@Composable
fun rememberSelectorMenuState(
    value: String,
    enabled: Boolean = true,
    minCharacters: Int = 3,
    debounceMillis: Long = 250L
): SelectorMenuState {

    val menu = remember(minCharacters) {
        SelectorMenuState(
            defaultMinCharacters = minCharacters
        )
    }

    LaunchedEffect(
        menu,
        value,
        enabled,
        menu.pendingInput,
        debounceMillis
    ) {
        if (!enabled) {
            menu.close()
            return@LaunchedEffect
        }

        val pendingInput = menu.pendingInput

        if (pendingInput == null) {
            if (
                menu.expanded &&
                menu.openedForValue != value
            ) {
                menu.close()
            }

            return@LaunchedEffect
        }

        if (pendingInput != value) {
            menu.close()
            return@LaunchedEffect
        }

        delay(debounceMillis)

        menu.open(pendingInput)
    }

    return menu
}