package com.scrolltrack.data

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.scrolltrack.data.local.ScrollTrackDatabase
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScrollTrackDatabaseMigrationTest {
    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        ScrollTrackDatabase::class.java,
    )

    @Test
    fun versionOneSchemaMatchesTheExportedSchema() {
        helper.createDatabase(TEST_DB, 1).close()
        helper.runMigrationsAndValidate(TEST_DB, 1, true, *ScrollTrackDatabase.MIGRATIONS)
    }

    private companion object {
        const val TEST_DB = "migration-test"
    }
}
