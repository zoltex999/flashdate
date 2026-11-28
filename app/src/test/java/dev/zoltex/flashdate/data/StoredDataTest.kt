package dev.zoltex.flashdate.data

import dev.zoltex.flashdate.ui.theme.Language
import java.io.File
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StoredDataTest {
    private val schemas = File("schemas/dev.zoltex.flashdate.data.FlashdateDatabase")

    @Test
    fun preferencesWrittenByVersion1AreReadBack() {
        val stored = mapOf(
            "minAgeStep" to 3,
            "vibrations" to false,
            "hints" to false,
            "excludedBuckets" to setOf("12", "-40"),
            "asked" to true,
            "limitedAccepted" to true,
            "language" to "DE",
            "languageChosen" to true,
        )
        assertEquals(
            Prefs(3, false, false, setOf(12L, -40L), true, true, Language.DE, true),
            Prefs.from(stored),
        )
    }

    @Test
    fun missingUnknownOrBrokenPreferencesFallBackToDefaults() {
        val stored = mapOf("minAgeStep" to 99, "hints" to "oui", "language" to "IT", "removedKey" to 4L)
        assertEquals(Prefs(minAgeStep = Prefs.MIN_AGE_MONTHS.lastIndex), Prefs.from(stored))
        assertEquals(Prefs(), Prefs.from(emptyMap<String, Any>()))
    }

    @Test
    fun gameRowOfVersion1IsReadBack() {
        val row = GameEntity(7, 42, LocalDate.of(2019, 8, 14).toEpochDay(), "18416,18099", 2, 80, 23, 1_700_000_000_000)
        val game = row.toDomain()
        assertEquals(listOf(LocalDate.of(2020, 6, 3), LocalDate.of(2019, 7, 22)), game.guesses)
        assertEquals(LocalDate.of(2019, 8, 14), game.trueDate)
        assertEquals(row.copy(id = 0), game.toEntity())
    }

    @Test
    fun everyDatabaseVersionHasAnExportedSchema() {
        val versions = schemas.listFiles().orEmpty().map { it.nameWithoutExtension.toInt() }.sorted()
        assertEquals((1..versions.max()).toList(), versions)
    }

    @Test
    fun latestSchemaMatchesEntities() {
        val latest = schemas.listFiles().orEmpty().maxBy { it.nameWithoutExtension.toInt() }.readText()
        listOf(PhotoEntity::class.java to "photos", GameEntity::class.java to "games").forEach { (entity, table) ->
            val start = latest.indexOf("\"tableName\": \"$table\"")
            assertTrue("table $table absente du schéma", start >= 0)
            val columns = Regex("\"columnName\": \"(\\w+)\"").findAll(latest.substring(start, latest.indexOf("\"primaryKey\"", start)))
                .map { it.groupValues[1] }.toSet()
            assertEquals(entity.declaredFields.map { it.name }.filterNot { it.startsWith("$") }.toSet(), columns)
        }
    }
}
