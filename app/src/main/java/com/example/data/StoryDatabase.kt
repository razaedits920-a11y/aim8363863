package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        StoryProfile::class,
        StoryChapter::class,
        GalleryItem::class,
        LoveLetter::class,
        PromiseItem::class
    ],
    version = 1,
    exportSchema = false
)
abstract class StoryDatabase : RoomDatabase() {
    abstract fun storyDao(): StoryDao

    companion object {
        @Volatile
        private var INSTANCE: StoryDatabase? = null

        fun getDatabase(context: Context): StoryDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StoryDatabase::class.java,
                    "our_forever_story.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

object StorySeedData {
    suspend fun seedIfEmpty(dao: StoryDao) {
        if (dao.countChapters() > 0) return

        dao.upsertProfile(StoryProfile())

        val chapters = listOf(
            StoryChapter(
                orderIndex = 1,
                dateLabel = "Chapter One",
                title = "The Day Everything Changed",
                description = "From our very first conversation, time slowed down and felt warmer. Edit this chapter to write your real beginning and attach your first photo together.",
                sampleDrawableName = "img_chapter_sunset",
                location = "Where it began"
            ),
            StoryChapter(
                orderIndex = 2,
                dateLabel = "Chapter Two",
                title = "Holding Onto Every Moment",
                description = "Quiet evenings, gentle laughter, and the comfort of finding home in someone's hand. Replace this placeholder scene with one of your favorite memories.",
                sampleDrawableName = "img_chapter_hands",
                location = "Golden hour"
            ),
            StoryChapter(
                orderIndex = 3,
                dateLabel = "Chapter Three",
                title = "Words Kept Close",
                description = "Every small note, late-night wish, and unspoken promise saved between us for the years to come. Add a photo or short video right from your phone.",
                sampleDrawableName = "img_chapter_letters",
                location = "Written with love"
            ),
            StoryChapter(
                orderIndex = 4,
                dateLabel = "Chapter Four",
                title = "You, Me & Forever",
                description = "This is only the start of our lifetime together — every season, every song, and every sunset waiting ahead of us.",
                sampleDrawableName = "img_hero_story",
                location = "Always"
            )
        )
        chapters.forEach { dao.insertChapter(it) }

        val gallery = listOf(
            GalleryItem(
                title = "Candlelit Twilight",
                caption = "Starter romantic scene — tap Add Photos & Videos to replace with your real photographs and clips.",
                dateLabel = "Sample Keepsake",
                sampleDrawableName = "img_hero_story",
                isFavorite = true,
                isSample = true
            ),
            GalleryItem(
                title = "Rose Gold Shoreline",
                caption = "Starter romantic scene — dreaming of every sunset walk together.",
                dateLabel = "Sample Keepsake",
                sampleDrawableName = "img_chapter_sunset",
                isFavorite = true,
                isSample = true
            ),
            GalleryItem(
                title = "Warm Hands & Soft Lights",
                caption = "Starter romantic scene — safe inside your quiet warmth.",
                dateLabel = "Sample Keepsake",
                sampleDrawableName = "img_chapter_hands",
                isFavorite = false,
                isSample = true
            ),
            GalleryItem(
                title = "Sealed Promises",
                caption = "Starter romantic scene — words meant to be reread forever.",
                dateLabel = "Sample Keepsake",
                sampleDrawableName = "img_chapter_letters",
                isFavorite = false,
                isSample = true
            )
        )
        gallery.forEach { dao.insertGalleryItem(it) }

        val letters = listOf(
            LoveLetter(
                title = "To My Favorite Person",
                salutation = "My Dearest Love,",
                body = "If I could gather every quiet smile, every late-night laugh, and every peaceful second we share, I would keep them right here so we never forget how effortlessly life blooms when we are together.\n\nThank you for being my calm, my laughter, and my favorite place to return to at the end of every day. You can edit this letter anytime or write new notes straight into our keepsake.",
                signOff = "Forever yours",
                dateLabel = "Saved Note",
                isFavorite = true
            ),
            LoveLetter(
                title = "For the Quiet Days Ahead",
                salutation = "Always & Still,",
                body = "Even on ordinary mornings when nothing dramatic happens, you turn simple moments into memories worth holding onto — warm tea, soft songs, and the peace of knowing you are beside me.\n\nHere is to a lifetime of choosing each other in all the little ways.",
                signOff = "With all my heart",
                dateLabel = "Saved Note",
                isFavorite = false
            )
        )
        letters.forEach { dao.insertLetter(it) }

        val promises = listOf(
            PromiseItem(text = "Watch a sunrise together by the ocean", category = "Adventures", isFulfilled = false),
            PromiseItem(text = "Slow dance to Seenay Say Tum Mere Aa Ke Lag Jao Na ❤️", category = "Our Song", isFulfilled = false),
            PromiseItem(text = "Keep adding our real photos and videos every season", category = "Memories", isFulfilled = true),
            PromiseItem(text = "Write a new love letter for every anniversary", category = "Traditions", isFulfilled = false),
            PromiseItem(text = "Cook a candlelit dinner together with no phones", category = "Quiet Nights", isFulfilled = false),
            PromiseItem(text = "Always listen with patience and choose kindness", category = "Vows", isFulfilled = true)
        )
        promises.forEach { dao.insertPromise(it) }
    }
}
