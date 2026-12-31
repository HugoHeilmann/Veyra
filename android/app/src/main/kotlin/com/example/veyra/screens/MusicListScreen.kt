package com.example.veyra.screens

import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.veyra.AppUIViewModel
import com.example.veyra.components.AlphabeticalListWithFastScroller
import com.example.veyra.components.FullColorPickerDialog
import com.example.veyra.components.library.LibraryAlbumCard
import com.example.veyra.components.library.LibraryArtistRow
import com.example.veyra.components.library.LibraryCreateButton
import com.example.veyra.components.library.LibraryHeader
import com.example.veyra.components.library.LibraryRandomButton
import com.example.veyra.components.library.LibrarySectionHeader
import com.example.veyra.components.library.LibrarySongRow
import com.example.veyra.model.Section
import com.example.veyra.model.data.MusicHolder
import com.example.veyra.utils.rememberBulkDeleteHandler
import com.example.veyra.utils.filterResults
import com.example.veyra.utils.updateAlbumMap
import com.example.veyra.utils.updateArtistMap
import com.example.veyra.model.Music
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.text.Normalizer
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicListScreen(
    navController: NavHostController,
    onColorSelected: (Color) -> Unit,
    defaultTab: String = "Chansons"
) {
    val context = LocalContext.current

    val appUiVm: AppUIViewModel =
        viewModel(context as ComponentActivity)

    val scope = rememberCoroutineScope()

    val colors = MaterialTheme.colorScheme

    val background = lerp(
        colors.background,
        colors.primary,
        0.035f
    )

    val isSyncingLibrary = appUiVm.isSyncingLibrary
    val allMusic = appUiVm.displayedMusics

    // ==================================
    // RECHERCHE
    // ==================================

    var searchText by remember {
        mutableStateOf("")
    }

    // ==================================
    // ETATS DE L'INTERFACE
    // ==================================

    var selectedTab by rememberSaveable {
        mutableStateOf(defaultTab)
    }

    var showColorDialog by remember {
        mutableStateOf(false)
    }

    var isBulkDeleting by remember {
        mutableStateOf(false)
    }

    // ==================================
    // SUPPRESSION
    // ==================================

    val bulkDeleteHandler = rememberBulkDeleteHandler(
        context = context,
        scope = scope,
        getMusicsForArtistDeletion =
            MusicHolder::getMusicsForArtistDeletion,
        getMusicsForAlbumDeletion =
            MusicHolder::getMusicsForAlbumDeletion,
        onProcessingChanged = { processing ->

            isBulkDeleting = processing

            appUiVm.updateBottomBarEnabled(
                !processing
            )
        },
        onCompleted = {
            appUiVm.refreshDisplayedMusicsFromHolder()
        }
    )

    // ==================================
    // INITIALISATION DE LA BIBLIOTHEQUE
    // ==================================

    LaunchedEffect(Unit) {
        appUiVm.initializeLibrary(context)
    }

    // ==================================
    // ETATS DE SCROLL
    // ==================================

    val songsListState = rememberSaveable(
        saver = LazyListState.Saver
    ) {
        LazyListState()
    }

    val artistsListState = rememberSaveable(
        saver = LazyListState.Saver
    ) {
        LazyListState()
    }

    val albumsListState = rememberSaveable(
        saver = LazyListState.Saver
    ) {
        LazyListState()
    }

    // ==================================
    // FILTRAGE
    // ==================================

    val musicList by produceState<List<Music>>(
        initialValue = allMusic,
        key1 = allMusic,
        key2 = searchText
    ) {
        val query = searchText.trim()

        if (query.isBlank()) {
            value = allMusic
        } else {
            delay(500L.milliseconds)

            value = withContext(Dispatchers.Default) {
                filterResults(allMusic, query)
            }
        }
    }

    LaunchedEffect(musicList) {
        when (selectedTab) {
            "Chansons" -> songsListState.scrollToItem(0)
            "Artistes" -> artistsListState.scrollToItem(0)
            "Albums" -> albumsListState.scrollToItem(0)
        }
    }

    // ==================================
    // INTERFACE
    // ==================================

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = background,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            LibraryHeader(
                searchText = searchText,
                onSearchTextChange = {
                    if (!isBulkDeleting) {
                        searchText = it
                    }
                },
                selectedTab = selectedTab,
                onTabSelected = {
                    if (!isBulkDeleting) {
                        selectedTab = it
                    }
                },
                musicCount = allMusic.size,
                isSyncing = isSyncingLibrary,
                enabled = !isBulkDeleting,
                onAppearanceClick = {
                    if (!isBulkDeleting) {
                        showColorDialog = true
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(background)
        ) {
            when (selectedTab) {

                // ==============================
                // CHANSONS
                // ==============================

                "Chansons" -> {

                    val groupedSongs = remember(musicList) {
                        groupByFirstLetter(musicList) {
                            it.name
                        }
                    }

                    val sections = remember(groupedSongs) {
                        buildSectionsFromGroupedMap(
                            groupedSongs
                        )
                    }

                    LibraryRandomButton(
                        navController = navController,
                        enabled = !isBulkDeleting
                    )

                    AlphabeticalListWithFastScroller(
                        sections = sections,
                        listState = songsListState,
                        showAllLetters = true,
                        headerContent = { letter ->
                            LibrarySectionHeader(letter)
                        },
                        itemContent = { music ->

                            LibrarySongRow(
                                music = music,
                                enabled = !isBulkDeleting,
                                onClick = {
                                    if (!isBulkDeleting) {

                                        MusicHolder.isShuffled = true

                                        MusicHolder.setCurrentMusic(
                                            context,
                                            music,
                                            "Toutes les musiques",
                                            null
                                        )

                                        navController.navigate("player")
                                    }
                                },
                                onEditClick = {
                                    if (!isBulkDeleting) {

                                        val encodedUri =
                                            URLEncoder.encode(
                                                music.uri,
                                                StandardCharsets.UTF_8.toString()
                                            )

                                        navController.navigate(
                                            "editMusic/$encodedUri"
                                        )
                                    }
                                }
                            )
                        }
                    )
                }

                // ==============================
                // ARTISTES
                // ==============================

                "Artistes" -> {

                    val artistMap = remember(musicList) {
                        updateArtistMap(musicList)
                    }

                    val groupedArtists =
                        remember(artistMap.keys) {

                            groupByFirstLetter(
                                artistMap.keys.toList()
                            ) {
                                it
                            }
                        }

                    val sections =
                        remember(groupedArtists) {
                            buildSectionsFromGroupedMap(
                                groupedArtists
                            )
                        }

                    LibraryCreateButton(
                        navController = navController,
                        isArtistCreated = true,
                        enabled = !isBulkDeleting
                    )

                    AlphabeticalListWithFastScroller(
                        sections = sections,
                        listState = artistsListState,
                        showAllLetters = true,
                        headerContent = { letter ->
                            LibrarySectionHeader(letter)
                        },
                        itemContent = { artist ->

                            val songs = artistMap[artist]
                                ?: emptyList()

                            LibraryArtistRow(
                                artist = artist,
                                songs = songs,
                                enabled = !isBulkDeleting,
                                canBeDeleted =
                                    artist != "Unknown Artist",
                                onDeleteConfirmed =
                                    bulkDeleteHandler.handleBulkDelete,
                                onClick = {
                                    if (!isBulkDeleting) {
                                        navController.navigate(
                                            "artist_detail/${Uri.encode(artist)}"
                                        )
                                    }
                                }
                            )
                        }
                    )
                }

                // ==============================
                // ALBUMS
                // ==============================

                "Albums" -> {

                    val albumMap = remember(musicList) {
                        updateAlbumMap(musicList)
                    }

                    val groupedAlbums =
                        remember(albumMap.keys) {

                            groupByFirstLetter(
                                albumMap.keys.toList()
                            ) {
                                it
                            }
                        }

                    val sections =
                        remember(groupedAlbums) {
                            buildSectionsFromGroupedMap(
                                groupedAlbums
                            )
                        }

                    /*
                     * Transformation des sections :
                     *
                     * A : Album1, Album2, Album3
                     *
                     * devient :
                     *
                     * A : [Album1, Album2], [Album3]
                     *
                     * Le fast scroller manipule donc toujours
                     * une LazyColumn, mais chaque ligne
                     * contient jusqu'à deux albums.
                     */

                    val albumRows = remember(sections) {
                        sections.map { section ->
                            Section(
                                section.label,
                                section.items.chunked(2)
                            )
                        }
                    }

                    LibraryCreateButton(
                        navController = navController,
                        isArtistCreated = false,
                        enabled = !isBulkDeleting
                    )

                    AlphabeticalListWithFastScroller(
                        sections = albumRows,
                        listState = albumsListState,
                        showAllLetters = true,
                        headerContent = { letter ->
                            LibrarySectionHeader(letter)
                        },
                        itemContent = { albumsInRow ->

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        start = 16.dp,
                                        end = 8.dp,
                                        top = 4.dp,
                                        bottom = 10.dp
                                    ),
                                horizontalArrangement =
                                    Arrangement.spacedBy(12.dp)
                            ) {
                                albumsInRow.forEach { album ->

                                    val songs = albumMap[album]
                                        ?: emptyList()

                                    key(album) {
                                        LibraryAlbumCard(
                                            album = album,
                                            songs = songs,
                                            modifier = Modifier.weight(1f),
                                            enabled = !isBulkDeleting,
                                            canBeDeleted =
                                                album != "Unknown Album",
                                            onDeleteConfirmed =
                                                bulkDeleteHandler.handleBulkDelete,
                                            onClick = {
                                                if (!isBulkDeleting) {
                                                    navController.navigate(
                                                        "album_detail/${Uri.encode(album)}"
                                                    )
                                                }
                                            }
                                        )
                                    }
                                }

                                /*
                                 * Si la rangée ne comporte
                                 * qu'un album, on conserve
                                 * sa largeur normale.
                                 */

                                if (albumsInRow.size == 1) {
                                    Spacer(
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    // ==================================
    // PERSONNALISATION DE LA COULEUR
    // ==================================

    FullColorPickerDialog(
        show = showColorDialog && !isBulkDeleting,
        onDismiss = {
            showColorDialog = false
        },
        onConfirm = { color ->
            onColorSelected(color)
            showColorDialog = false
        }
    )
}

// ==================================
// FONCTIONS DE CLASSEMENT EXISTANTES
// ==================================

fun <T> groupByFirstLetter(
    list: List<T>,
    keySelector: (T) -> String?
): Map<Char, List<T>> {

    return list
        .filter {
            keySelector(it).isNullOrBlank().not()
        }
        .sortedBy {
            keySelector(it)?.lowercase()
        }
        .groupBy {
            keySelector(it)
                ?.firstOrNull()
                ?.uppercaseChar()
                ?: '#'
        }
        .toSortedMap()
}

private fun normalizeHeader(
    ch: Char
): Char {

    if (!ch.isLetter()) return '#'

    val base = Normalizer.normalize(
        ch.toString(),
        Normalizer.Form.NFD
    )
        .replace("\\p{Mn}+".toRegex(), "")
        .uppercase(Locale.ROOT)

    val c = base.firstOrNull() ?: return '#'

    return if (c.isLetter()) c else '#'
}

private fun <T> buildSectionsFromGroupedMap(
    grouped: Map<Char, List<T>>
): List<Section<T>> {

    val normalizedGrouped: Map<Char, List<T>> =
        grouped.entries
            .groupBy(
                { normalizeHeader(it.key) },
                { it.value }
            )
            .mapValues { (_, lists) ->
                lists.flatten()
            }

    val keys = normalizedGrouped.keys.sortedWith(
        compareBy(
            { ch -> if (ch == '#') 0 else 1 },
            { ch -> ch }
        )
    )

    return keys.map { ch ->
        Section(
            ch.toString(),
            normalizedGrouped[ch].orEmpty()
        )
    }
}