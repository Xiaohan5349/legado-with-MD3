package io.legado.app.data.repository

import android.app.Application
import android.content.Context
import androidx.room.Room
import io.legado.app.data.AppDatabase
import io.legado.app.data.entities.BookSource
import io.legado.app.domain.model.SourceFailureKind
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [26, 35])
class SourceHealthRepositoryTest {
    @Test fun `a failed check preserves the last success and survives reopening`() = runBlocking {
        val context = RuntimeEnvironment.getApplication() as Context
        val name = "source-health-persistence"
        context.deleteDatabase(name)
        var db = Room.databaseBuilder(context, AppDatabase::class.java, name).allowMainThreadQueries().build()
        try {
            db.bookSourceDao.insert(BookSource(bookSourceUrl = "https://example.test", bookSourceName = "Source"))
            db.bookSourceHealthDao.record("https://example.test", 1000, 50, null)
            db.bookSourceHealthDao.record("https://example.test", 2000, 150, SourceFailureKind.Timeout.name)
            db.close()
            db = Room.databaseBuilder(context, AppDatabase::class.java, name).allowMainThreadQueries().build()
            val health = SourceHealthRepository(db.bookSourceHealthDao).observeAll().first().getValue("https://example.test")
            assertEquals(1000L, health.lastSuccessAt)
            assertEquals(2000L, health.checkedAt)
            assertEquals(150L, health.elapsedMs)
            assertEquals(SourceFailureKind.Timeout, health.failureKind)
            db.bookSourceHealthDao.record("https://example.test", 3000, 30, null)
            val recovered = SourceHealthRepository(db.bookSourceHealthDao).observeAll().first().getValue("https://example.test")
            assertEquals(3000L, recovered.lastSuccessAt)
            assertNull(recovered.failureKind)
        } finally {
            db.close()
            context.deleteDatabase(name)
        }
    }

    @Test fun `deleted sources cannot acquire orphan health records`() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), AppDatabase::class.java)
            .allowMainThreadQueries().build()
        try {
            val source = BookSource(bookSourceUrl = "https://example.test", bookSourceName = "Source")
            db.bookSourceDao.insert(source)
            db.bookSourceHealthDao.record(source.bookSourceUrl, 1000, 50, null)
            db.bookSourceDao.delete(source)
            db.bookSourceHealthDao.record(source.bookSourceUrl, 2000, 60, SourceFailureKind.Timeout.name)
            assertTrue(db.bookSourceHealthDao.observeAll().first().isEmpty())
        } finally { db.close() }
    }
}
