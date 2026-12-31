package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GalleryItem
import com.example.data.LoveLetter
import com.example.data.MediaStorageHelper
import com.example.data.PromiseItem
import com.example.data.StoryChapter
import com.example.data.StoryDatabase
import com.example.data.StoryProfile
import com.example.data.StorySeedData
import com.example.media.MusicPlayerController
import com.example.media.MusicPlayerState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class UiBannerMessage(
    val id: Long = System.currentTimeMillis(),
    val text: String
)

class StoryViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = StoryDatabase.getDatabase(application).storyDao()
    val musicController = MusicPlayerController()

    val profile: StateFlow<StoryProfile> = dao.observeProfile()
        .let { flow ->
            val fallback = MutableStateFlow(StoryProfile())
            viewModelScope.launch {
                flow.collect { saved ->
                    val current = saved ?: StoryProfile()
                    fallback.value = current
                    musicController.bindSavedFile(current.musicFilePath, current.musicFileName)
                }
            }
            fallback.asStateFlow()
        }

    val chapters: StateFlow<List<StoryChapter>> = dao.observeChapters()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val galleryItems: StateFlow<List<GalleryItem>> = dao.observeGallery()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val letters: StateFlow<List<LoveLetter>> = dao.observeLetters()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val promises: StateFlow<List<PromiseItem>> = dao.observePromises()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val musicState: StateFlow<MusicPlayerState> = musicController.state

    private val _isPlayerSheetOpen = MutableStateFlow(false)
    val isPlayerSheetOpen: StateFlow<Boolean> = _isPlayerSheetOpen.asStateFlow()

    private val _bannerMessage = MutableStateFlow<UiBannerMessage?>(null)
    val bannerMessage: StateFlow<UiBannerMessage?> = _bannerMessage.asStateFlow()

    init {
        viewModelScope.launch {
            StorySeedData.seedIfEmpty(dao)
        }
    }

    fun openPlayerSheet() {
        _isPlayerSheetOpen.value = true
    }

    fun closePlayerSheet() {
        _isPlayerSheetOpen.value = false
    }

    fun clearBanner() {
        _bannerMessage.value = null
    }

    private fun postMessage(text: String) {
        _bannerMessage.value = UiBannerMessage(text = text)
    }

    fun onPlayPauseTapped() {
        if (!musicState.value.isLoaded) {
            _isPlayerSheetOpen.value = true
        } else {
            musicController.togglePlayPause()
        }
    }

    fun attachMusicUri(uri: Uri) {
        viewModelScope.launch {
            val result = MediaStorageHelper.copyMusicToAssetsDir(getApplication(), uri)
            if (result != null) {
                val (savedPath, displayName) = result
                val updated = profile.value.copy(
                    musicFilePath = savedPath,
                    musicFileName = displayName
                )
                dao.upsertProfile(updated)
                musicController.bindSavedFile(savedPath, displayName)
                postMessage("Audio saved to assets/music/. Tap Play anytime.")
            } else {
                postMessage("Could not import audio file. Please try an MP3 file.")
            }
        }
    }

    fun removeMusic() {
        viewModelScope.launch {
            MediaStorageHelper.deleteLocalFile(profile.value.musicFilePath)
            val updated = profile.value.copy(musicFilePath = null, musicFileName = null)
            dao.upsertProfile(updated)
            musicController.clearAudio()
            postMessage("Audio removed.")
        }
    }

    fun updateProfile(partnerOne: String, partnerTwo: String, tagline: String, epochDay: Long) {
        viewModelScope.launch {
            dao.upsertProfile(
                profile.value.copy(
                    partnerOne = partnerOne.trim().ifBlank { "You" },
                    partnerTwo = partnerTwo.trim().ifBlank { "Me" },
                    tagline = tagline.trim().ifBlank { "You, Me & A Lifetime Together." },
                    anniversaryEpochDay = epochDay
                )
            )
            postMessage("Story details updated.")
        }
    }

    // Timeline Chapters
    fun saveChapter(
        existing: StoryChapter?,
        dateLabel: String,
        title: String,
        description: String,
        location: String,
        mediaUri: Uri?
    ) {
        viewModelScope.launch {
            val copied = if (mediaUri != null) {
                MediaStorageHelper.copyMediaToAppStorage(getApplication(), mediaUri)
            } else null

            if (existing == null) {
                val nextOrder = (chapters.value.maxOfOrNull { it.orderIndex } ?: 0) + 1
                dao.insertChapter(
                    StoryChapter(
                        orderIndex = nextOrder,
                        dateLabel = dateLabel.trim().ifBlank { "Chapter $nextOrder" },
                        title = title.trim().ifBlank { "A New Memory" },
                        description = description.trim(),
                        location = location.trim(),
                        mediaPath = copied?.path,
                        isVideo = copied?.isVideo ?: false
                    )
                )
                postMessage("Chapter added to your story.")
            } else {
                if (copied != null && existing.mediaPath != null) {
                    MediaStorageHelper.deleteLocalFile(existing.mediaPath)
                }
                dao.updateChapter(
                    existing.copy(
                        dateLabel = dateLabel.trim().ifBlank { existing.dateLabel },
                        title = title.trim().ifBlank { existing.title },
                        description = description.trim(),
                        location = location.trim(),
                        mediaPath = copied?.path ?: existing.mediaPath,
                        sampleDrawableName = if (copied != null) null else existing.sampleDrawableName,
                        isVideo = copied?.isVideo ?: existing.isVideo
                    )
                )
                postMessage("Chapter updated.")
            }
        }
    }

    fun deleteChapter(chapter: StoryChapter) {
        viewModelScope.launch {
            MediaStorageHelper.deleteLocalFile(chapter.mediaPath)
            dao.deleteChapter(chapter)
            postMessage("Chapter removed.")
        }
    }

    // Gallery Photos & Videos
    fun importGalleryMedia(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val today = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date())
            var importedCount = 0
            uris.forEach { uri ->
                val copied = MediaStorageHelper.copyMediaToAppStorage(getApplication(), uri)
                if (copied != null) {
                    dao.insertGalleryItem(
                        GalleryItem(
                            title = copied.displayName,
                            caption = "",
                            dateLabel = today,
                            mediaPath = copied.path,
                            isVideo = copied.isVideo,
                            isFavorite = false,
                            isSample = false
                        )
                    )
                    importedCount++
                }
            }
            if (importedCount > 0) {
                val noun = if (importedCount == 1) "memory" else "memories"
                postMessage("Added $importedCount $noun to your gallery.")
            } else {
                postMessage("Could not import selected media.")
            }
        }
    }

    fun toggleGalleryFavorite(item: GalleryItem) {
        viewModelScope.launch {
            dao.updateGalleryItem(item.copy(isFavorite = !item.isFavorite))
        }
    }

    fun updateGalleryDetails(item: GalleryItem, title: String, caption: String, dateLabel: String) {
        viewModelScope.launch {
            dao.updateGalleryItem(
                item.copy(
                    title = title.trim().ifBlank { item.title },
                    caption = caption.trim(),
                    dateLabel = dateLabel.trim().ifBlank { item.dateLabel }
                )
            )
            postMessage("Memory details saved.")
        }
    }

    fun deleteGalleryItem(item: GalleryItem) {
        viewModelScope.launch {
            MediaStorageHelper.deleteLocalFile(item.mediaPath)
            dao.deleteGalleryItem(item)
            postMessage("Memory removed.")
        }
    }

    // Love Letters
    fun saveLetter(
        existing: LoveLetter?,
        title: String,
        salutation: String,
        body: String,
        signOff: String
    ) {
        viewModelScope.launch {
            val today = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date())
            if (existing == null) {
                dao.insertLetter(
                    LoveLetter(
                        title = title.trim().ifBlank { "Untitled Letter" },
                        salutation = salutation.trim().ifBlank { "My Love," },
                        body = body.trim(),
                        signOff = signOff.trim().ifBlank { "Forever yours" },
                        dateLabel = today
                    )
                )
                postMessage("Love letter sealed & saved.")
            } else {
                dao.updateLetter(
                    existing.copy(
                        title = title.trim().ifBlank { existing.title },
                        salutation = salutation.trim().ifBlank { existing.salutation },
                        body = body.trim(),
                        signOff = signOff.trim().ifBlank { existing.signOff }
                    )
                )
                postMessage("Love letter updated.")
            }
        }
    }

    fun toggleLetterFavorite(letter: LoveLetter) {
        viewModelScope.launch {
            dao.updateLetter(letter.copy(isFavorite = !letter.isFavorite))
        }
    }

    fun deleteLetter(letter: LoveLetter) {
        viewModelScope.launch {
            dao.deleteLetter(letter)
            postMessage("Letter deleted.")
        }
    }

    // Promises & Lifetime Bucket List
    fun addPromise(text: String, category: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            dao.insertPromise(
                PromiseItem(
                    text = text.trim(),
                    category = category.trim().ifBlank { "Forever" },
                    isFulfilled = false
                )
            )
            postMessage("Promise added to your list.")
        }
    }

    fun togglePromise(promise: PromiseItem) {
        viewModelScope.launch {
            dao.updatePromise(promise.copy(isFulfilled = !promise.isFulfilled))
        }
    }

    fun deletePromise(promise: PromiseItem) {
        viewModelScope.launch {
            dao.deletePromise(promise)
        }
    }

    override fun onCleared() {
        super.onCleared()
        musicController.release()
    }
}
