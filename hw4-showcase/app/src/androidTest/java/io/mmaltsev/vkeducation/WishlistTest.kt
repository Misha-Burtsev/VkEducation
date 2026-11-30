package io.mmaltsev.vkeducation

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.mmaltsev.vkeducation.data.database.AppDatabase
import io.mmaltsev.vkeducation.data.mapper.AppDetailsEntityMapper
import io.mmaltsev.vkeducation.data.mapper.AppMapper
import io.mmaltsev.vkeducation.data.repository.AppDetailsRepositoryImpl
import io.mmaltsev.vkeducation.data.repository.LocalAppsRepository
import io.mmaltsev.vkeducation.data.source.LocalAppsDataSource
import io.mmaltsev.vkeducation.domain.model.CatalogApp
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class WishlistTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val first = CatalogApp("notes", "Notes", "Write notes", "Apps", "")
    private val second = CatalogApp("game", "Quest", "Play a game", "Games", "")

    @Test
    fun roomEmitsBothWishlistChangesAndKeepsAppsIndependent() = runBlocking {
        withTimeout(10_000) {
            Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build().useDatabase { database ->
                val repository = repository(database)
                repository.refreshAppDetails(first)
                repository.refreshAppDetails(second)
                val states = Channel<Boolean>()
                val observation = launch(start = CoroutineStart.UNDISPATCHED) {
                    repository.observeAppDetails(first.id).take(3).collect {
                        states.send(it.isInWishlist)
                    }
                }

                assertFalse(states.receive())
                repository.toggleWishlist(first.id)
                assertTrue(states.receive())
                assertFalse(repository.observeAppDetails(second.id).first().isInWishlist)
                repository.toggleWishlist(first.id)
                assertFalse(states.receive())
                observation.join()
            }
        }
    }

    @Test
    fun savedStatusSurvivesReopeningDatabaseAndRefreshingDetails() = runBlocking {
        withTimeout(10_000) {
            val databaseName = "wishlist-test-${UUID.randomUUID()}.db"
            try {
                Room.databaseBuilder(context, AppDatabase::class.java, databaseName).build().useDatabase { database ->
                    val repository = repository(database)
                    repository.refreshAppDetails(first)
                    repository.toggleWishlist(first.id)
                }
                Room.databaseBuilder(context, AppDatabase::class.java, databaseName).build().useDatabase { database ->
                    val repository = repository(database)
                    repository.refreshAppDetails(first.copy(description = "Updated description"))
                    val details = repository.observeAppDetails(first.id).first()
                    assertTrue(details.isInWishlist)
                    assertEquals("Updated description", details.description)
                }
            } finally {
                context.deleteDatabase(databaseName)
            }
        }
    }

    @Test
    fun concurrentTogglesDoNotLoseUpdates() = runBlocking {
        withTimeout(10_000) {
            Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build().useDatabase { database ->
                val repository = repository(database)
                repository.refreshAppDetails(first)

                val one = async { repository.toggleWishlist(first.id) }
                val two = async { repository.toggleWishlist(first.id) }
                one.await()
                two.await()

                assertFalse(repository.observeAppDetails(first.id).first().isInWishlist)
            }
        }
    }

    private inline fun AppDatabase.useDatabase(block: (AppDatabase) -> Unit) {
        try {
            block(this)
        } finally {
            close()
        }
    }

    private fun repository(database: AppDatabase) = AppDetailsRepositoryImpl(
        database.appDetailsDao(),
        AppDetailsEntityMapper(),
        LocalAppsRepository(LocalAppsDataSource(), AppMapper()),
    )
}
