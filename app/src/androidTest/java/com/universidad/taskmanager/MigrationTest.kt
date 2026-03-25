package com.universidad.taskmanager

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.universidad.taskmanager.data.local.AppDatabase
import com.universidad.taskmanager.data.local.MIGRATION_1_2
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java
    )

    @Test
    fun migrate1To2_preservesDataAndAddsDefaultPriority() {
        helper.createDatabase("migration-test.db", 1).apply {
            execSQL(
                "INSERT INTO tasks (title, description, isCompleted, createdAt) " +
                        "VALUES ('Tarea Test', 'Descripción', 0, 1000)"
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(
            "migration-test.db", 2, true, MIGRATION_1_2
        )

        val cursor = db.query(
            "SELECT title, priority FROM tasks WHERE title = 'Tarea Test'"
        )
        cursor.moveToFirst()
        assertEquals("Tarea Test", cursor.getString(0))
        assertEquals(1, cursor.getInt(1))
        cursor.close()
    }
}