package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StoryDao {
    @Query("SELECT * FROM story_profile WHERE id = 1")
    fun observeProfile(): Flow<StoryProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: StoryProfile)

    @Query("SELECT * FROM story_chapters ORDER BY orderIndex ASC, id ASC")
    fun observeChapters(): Flow<List<StoryChapter>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapter(chapter: StoryChapter): Long

    @Update
    suspend fun updateChapter(chapter: StoryChapter)

    @Delete
    suspend fun deleteChapter(chapter: StoryChapter)

    @Query("SELECT * FROM gallery_items ORDER BY isFavorite DESC, createdAt DESC")
    fun observeGallery(): Flow<List<GalleryItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGalleryItem(item: GalleryItem): Long

    @Update
    suspend fun updateGalleryItem(item: GalleryItem)

    @Delete
    suspend fun deleteGalleryItem(item: GalleryItem)

    @Query("SELECT * FROM love_letters ORDER BY isFavorite DESC, createdAt DESC")
    fun observeLetters(): Flow<List<LoveLetter>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLetter(letter: LoveLetter): Long

    @Update
    suspend fun updateLetter(letter: LoveLetter)

    @Delete
    suspend fun deleteLetter(letter: LoveLetter)

    @Query("SELECT * FROM promise_items ORDER BY isFulfilled ASC, createdAt DESC")
    fun observePromises(): Flow<List<PromiseItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPromise(promise: PromiseItem): Long

    @Update
    suspend fun updatePromise(promise: PromiseItem)

    @Delete
    suspend fun deletePromise(promise: PromiseItem)

    @Query("SELECT COUNT(*) FROM story_chapters")
    suspend fun countChapters(): Int
}
