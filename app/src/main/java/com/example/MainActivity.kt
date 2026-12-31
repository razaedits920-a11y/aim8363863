package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.StoryViewModel
import com.example.ui.components.FloatingMiniMusicPlayer
import com.example.ui.components.MusicPlayerBottomSheet
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LettersScreen
import com.example.ui.screens.PromisesScreen
import com.example.ui.screens.TimelineScreen
import com.example.ui.theme.OurForeverStoryTheme

private enum class StoryDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(
        route = "home",
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Filled.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder
    ),
    TIMELINE(
        route = "timeline",
        labelRes = R.string.nav_story,
        selectedIcon = Icons.Filled.Timeline,
        unselectedIcon = Icons.Outlined.Timeline
    ),
    GALLERY(
        route = "gallery",
        labelRes = R.string.nav_gallery,
        selectedIcon = Icons.Filled.Collections,
        unselectedIcon = Icons.Outlined.Collections
    ),
    LETTERS(
        route = "letters",
        labelRes = R.string.nav_letters,
        selectedIcon = Icons.Filled.Mail,
        unselectedIcon = Icons.Outlined.MailOutline
    ),
    PROMISES(
        route = "promises",
        labelRes = R.string.nav_promises,
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OurForeverStoryTheme {
                OurForeverStoryApp()
            }
        }
    }
}

@Composable
fun OurForeverStoryApp(viewModel: StoryViewModel = viewModel()) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: StoryDestination.HOME.route

    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val chapters by viewModel.chapters.collectAsStateWithLifecycle()
    val galleryItems by viewModel.galleryItems.collectAsStateWithLifecycle()
    val letters by viewModel.letters.collectAsStateWithLifecycle()
    val promises by viewModel.promises.collectAsStateWithLifecycle()
    val musicState by viewModel.musicState.collectAsStateWithLifecycle()
    val isPlayerSheetOpen by viewModel.isPlayerSheetOpen.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(bannerMessage?.id) {
        val msg = bannerMessage?.text
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.attachMusicUri(uri)
        }
    }

    val launchAttachMp3: () -> Unit = {
        audioPicker.launch(arrayOf("audio/*", "application/ogg"))
    }

    val navigateTo: (StoryDestination) -> Unit = { dest ->
        navController.navigate(dest.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = 84.dp)
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        StoryDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(dest.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            val miniPlayerReserve = 76.dp
            val screenBottomPadding = PaddingValues(bottom = miniPlayerReserve)

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        StoryDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = StoryDestination.HOME.route,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(StoryDestination.HOME.route) {
                            HomeScreen(
                                profile = profile,
                                chapterCount = chapters.size,
                                galleryCount = galleryItems.size,
                                letterCount = letters.size,
                                fulfilledCount = promises.count { it.isFulfilled },
                                totalPromises = promises.size,
                                featuredLetter = letters.firstOrNull { it.isFavorite } ?: letters.firstOrNull(),
                                musicState = musicState,
                                onNavigateToTimeline = { navigateTo(StoryDestination.TIMELINE) },
                                onNavigateToGallery = { navigateTo(StoryDestination.GALLERY) },
                                onNavigateToLetters = { navigateTo(StoryDestination.LETTERS) },
                                onNavigateToPromises = { navigateTo(StoryDestination.PROMISES) },
                                onOpenMusicPlayer = { viewModel.openPlayerSheet() },
                                onAttachMp3 = launchAttachMp3,
                                bottomContentPadding = screenBottomPadding
                            )
                        }
                        composable(StoryDestination.TIMELINE.route) {
                            TimelineScreen(
                                chapters = chapters,
                                onSaveChapter = viewModel::saveChapter,
                                onDeleteChapter = viewModel::deleteChapter,
                                bottomContentPadding = screenBottomPadding
                            )
                        }
                        composable(StoryDestination.GALLERY.route) {
                            GalleryScreen(
                                items = galleryItems,
                                onImportMedia = viewModel::importGalleryMedia,
                                onToggleFavorite = viewModel::toggleGalleryFavorite,
                                onUpdateDetails = viewModel::updateGalleryDetails,
                                onDeleteItem = viewModel::deleteGalleryItem,
                                bottomContentPadding = screenBottomPadding
                            )
                        }
                        composable(StoryDestination.LETTERS.route) {
                            LettersScreen(
                                letters = letters,
                                onSaveLetter = viewModel::saveLetter,
                                onToggleFavorite = viewModel::toggleLetterFavorite,
                                onDeleteLetter = viewModel::deleteLetter,
                                bottomContentPadding = screenBottomPadding
                            )
                        }
                        composable(StoryDestination.PROMISES.route) {
                            PromisesScreen(
                                profile = profile,
                                promises = promises,
                                musicState = musicState,
                                onAddPromise = viewModel::addPromise,
                                onTogglePromise = viewModel::togglePromise,
                                onDeletePromise = viewModel::deletePromise,
                                onAttachMp3 = launchAttachMp3,
                                onRemoveMp3 = viewModel::removeMusic,
                                onUpdateProfile = viewModel::updateProfile,
                                bottomContentPadding = screenBottomPadding
                            )
                        }
                    }

                    // Persistent floating music player across all five pages
                    Box(
                        modifier = Modifier
                            .align(if (useRail) Alignment.BottomEnd else Alignment.BottomCenter)
                            .fillMaxWidth()
                            .widthIn(max = 460.dp)
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .then(
                                if (useRail) Modifier.windowInsetsPadding(WindowInsets.navigationBars) else Modifier
                            )
                    ) {
                        FloatingMiniMusicPlayer(
                            state = musicState,
                            onPlayPause = { viewModel.onPlayPauseTapped() },
                            onOpenSheet = { viewModel.openPlayerSheet() }
                        )
                    }
                }
            }
        }
    }

    if (isPlayerSheetOpen) {
        MusicPlayerBottomSheet(
            state = musicState,
            onDismiss = { viewModel.closePlayerSheet() },
            onPlayPause = { viewModel.onPlayPauseTapped() },
            onSeekTo = { viewModel.musicController.seekTo(it) },
            onSeekBy = { viewModel.musicController.seekBy(it) },
            onVolumeChange = { viewModel.musicController.setVolume(it) },
            onToggleMute = { viewModel.musicController.toggleMute() },
            onAttachMp3 = launchAttachMp3,
            onRemoveMp3 = { viewModel.removeMusic() }
        )
    }
}
