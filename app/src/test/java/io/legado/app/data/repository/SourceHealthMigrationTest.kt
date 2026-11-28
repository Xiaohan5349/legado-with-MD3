package io.legado.app.data.repository

import android.app.Application
import android.content.ContentValues
import android.content.Context
import androidx.room.Room
import com.google.gson.JsonParser
import io.legado.app.data.AppDatabase
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [26, 35])
class SourceHealthMigrationTest {
    @Test fun `137 to 138 preserves source rules and creates the health table`() {
        val context = RuntimeEnvironment.getApplication() as Context
        val name = "source-health-migration"
        context.deleteDatabase(name)
        val path = "schemas/io.legado.app.data.AppDatabase/137.json"
        val schema = File(path).takeIf { it.exists() } ?: File("app/$path")
        val old = JsonParser.parseString(schema.readText()).asJsonObject.getAsJsonObject("database")
        context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).use { sqlite ->
            old.getAsJsonArray("entities").forEach { element ->
                val entity = element.asJsonObject
                val table = entity.get("tableName").asString
                sqlite.execSQL(entity.get("createSql").asString.replace("$" + "{TABLE_NAME}", table))
                entity.getAsJsonArray("indices")?.forEach {
                    sqlite.execSQL(it.asJsonObject.get("createSql").asString.replace("$" + "{TABLE_NAME}", table))
                }
            }
            old.getAsJsonArray("views").forEach {
                val view = it.asJsonObject
                sqlite.execSQL(view.get("createSql").asString.replace("$" + "{VIEW_NAME}", view.get("viewName").asString))
            }
            old.getAsJsonArray("setupQueries").forEach { sqlite.execSQL(it.asString) }
            val source = old.getAsJsonArray("entities").first { it.asJsonObject.get("tableName").asString == "book_sources" }.asJsonObject
            val values = ContentValues()
            source.getAsJsonArray("fields").forEach { element ->
                val field = element.asJsonObject
                if (field.get("notNull")?.asBoolean == true) {
                    val column = field.get("columnName").asString
                    if (field.get("affinity").asString == "TEXT") values.put(column, "") else values.put(column, 0)
                }
            }
            values.put("bookSourceUrl", "https://example.test")
            values.put("bookSourceName", "Keep this source")
            values.put("searchUrl", "/search?key={{key}}")
            sqlite.insertOrThrow("book_sources", null, values)
            sqlite.version = 137
        }
        val db = Room.databaseBuilder(context, AppDatabase::class.java, name).allowMainThreadQueries().build()
        try {
            val source = db.bookSourceDao.getBookSource("https://example.test")
            assertEquals("Keep this source", source?.bookSourceName)
            assertEquals("/search?key={{key}}", source?.searchUrl)
            db.openHelper.writableDatabase.query("SELECT * FROM book_source_health").use {
                assertEquals(0, it.count)
            }
        } finally {
            db.close()
            context.deleteDatabase(name)
        }
    }
}
