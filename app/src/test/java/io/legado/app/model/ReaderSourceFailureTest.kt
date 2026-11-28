package io.legado.app.model

import android.app.Application
import android.os.Looper
import io.legado.app.data.entities.Book
import io.legado.app.domain.model.SourceFailureKind
import io.legado.app.service.BaseReadAloudService
import io.legado.app.support.InMemoryAppDatabaseFixture
import java.net.SocketTimeoutException
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import splitties.init.injectAsAppCtx

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35])
class ReaderSourceFailureTest {
    private lateinit var fixture: InMemoryAppDatabaseFixture
    private val current = Book(bookUrl = "https://example.test/book", origin = "https://example.test")

    @Before fun setUp() {
        RuntimeEnvironment.getApplication().injectAsAppCtx()
        fixture = InMemoryAppDatabaseFixture(RuntimeEnvironment.getApplication())
        BaseReadAloudService.requestStop()
        ReadBook.replaceCurrentBook(current)
    }

    @After fun tearDown() {
        ReadBook.clearCurrentBook()
        shadowOf(Looper.getMainLooper()).idle()
        fixture.close()
    }

    @Test fun `foreground failure is durable until explicitly dismissed`() {
        val index = ReadBook.snapshot.value.chapterIndex
        ReadBook.reportSourceFailure(current.bookUrl, index, SocketTimeoutException("slow source"))
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(SourceFailureKind.Timeout, ReadBook.snapshot.value.sourceFailure?.failure?.kind)
        ReadBook.updateReadingPosition(20)
        assertNotNull(ReadBook.snapshot.value.sourceFailure)
        ReadBook.clearSourceFailure()
        ReadBook.updateReadingPosition(30)
        assertNull(ReadBook.snapshot.value.sourceFailure)
    }

    @Test fun `prefetch and previous book failures never open recovery UI`() {
        val index = ReadBook.snapshot.value.chapterIndex
        ReadBook.reportSourceFailure(current.bookUrl, index + 1, SocketTimeoutException())
        ReadBook.reportSourceFailure("https://example.test/previous-book", index, SocketTimeoutException())
        shadowOf(Looper.getMainLooper()).idle()
        assertNull(ReadBook.snapshot.value.sourceFailure)
    }

    @Test fun `changing books clears the previous recovery state`() {
        val index = ReadBook.snapshot.value.chapterIndex
        ReadBook.reportSourceFailure(current.bookUrl, index, SocketTimeoutException())
        shadowOf(Looper.getMainLooper()).idle()
        ReadBook.replaceCurrentBook(current.copy(bookUrl = "https://example.test/next-book"))
        assertNull(ReadBook.snapshot.value.sourceFailure)
        ReadBook.replaceCurrentBook(current)
        assertNull(ReadBook.snapshot.value.sourceFailure)
    }
}
