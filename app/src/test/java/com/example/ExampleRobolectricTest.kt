package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.OfflineTranslationEngine
import com.example.data.local.ShonaDatabase
import com.example.data.local.ShonaDictionarySeed
import com.example.domain.LanguageDirection
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var database: ShonaDatabase
    private lateinit var offlineEngine: OfflineTranslationEngine

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, ShonaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        offlineEngine = OfflineTranslationEngine(database.dictionaryDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("ShonaBridge", appName)
    }

    @Test
    fun `offline dictionary translates exact shona greeting and multi-word phrase`() = runTest {
        database.dictionaryDao().insertAll(ShonaDictionarySeed.entries)

        val exactOutcome = offlineEngine.translateOffline(
            rawInput = "Mangwanani!",
            direction = LanguageDirection.SHONA_TO_ENGLISH
        )
        assertTrue(exactOutcome.isCompleteMatch)
        assertEquals("Good morning", exactOutcome.result?.translatedText)

        val multiWordOutcome = offlineEngine.translateOffline(
            rawInput = "Ndapota mvura",
            direction = LanguageDirection.SHONA_TO_ENGLISH
        )
        assertTrue(multiWordOutcome.isCompleteMatch)
        assertNotNull(multiWordOutcome.result)
        assertTrue(multiWordOutcome.result!!.translatedText.contains("Please"))
        assertTrue(multiWordOutcome.result!!.translatedText.contains("Water"))
    }

    @Test
    fun `offline dictionary translates english to shona`() = runTest {
        database.dictionaryDao().insertAll(ShonaDictionarySeed.entries)

        val outcome = offlineEngine.translateOffline(
            rawInput = "Thank you",
            direction = LanguageDirection.ENGLISH_TO_SHONA
        )
        assertTrue(outcome.isCompleteMatch)
        assertEquals("Tatenda", outcome.result?.translatedText)
    }
}
