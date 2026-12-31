package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "story_profile")
data class StoryProfile(
    @PrimaryKey val id: Int = 1,
    val partnerOne: String = "You",
    val partnerTwo: String = "Me",
    val tagline: String = "You, Me & A Lifetime Together.",
    val anniversaryEpochDay: Long = 19358L, // Jan 1, 2023 default, editable in app
    val musicFilePath: String? = null,
    val musicFileName: String? = null
)

@Entity(tableName = "story_chapters")
data class StoryChapter(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderIndex: Int,
    val dateLabel: String,
    val title: String,
    val description: String,
    val mediaPath: String? = null,
    val sampleDrawableName: String? = null,
    val isVideo: Boolean = false,
    val location: String = ""
)

@Entity(tableName = "gallery_items")
data class GalleryItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val caption: String,
    val dateLabel: String,
    val mediaPath: String? = null,
    val sampleDrawableName: String? = null,
    val isVideo: Boolean = false,
    val isFavorite: Boolean = false,
    val isSample: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "love_letters")
data class LoveLetter(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val salutation: String,
    val body: String,
    val signOff: String,
    val dateLabel: String,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "promise_items")
data class PromiseItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val category: String = "Forever",
    val isFulfilled: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
