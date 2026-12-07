package org.newtodo.data

import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection

@Database(
    entities = [TodoList::class, Task::class],
    version = 8,
    exportSchema = false,
)
abstract class NewTodoDatabase : RoomDatabase() {
    abstract fun todoListDao(): TodoListDao
    abstract fun taskDao(): TaskDao
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override suspend fun migrate(connection: SQLiteConnection) {
        val statement = connection.prepare("ALTER TABLE lists ADD COLUMN background TEXT")
        try {
            statement.step()
        } finally {
            statement.close()
        }
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override suspend fun migrate(connection: SQLiteConnection) {
        val statement = connection.prepare("ALTER TABLE lists ADD COLUMN icon TEXT")
        try {
            statement.step()
        } finally {
            statement.close()
        }
    }
}
val MIGRATION_3_4 = object : Migration(3, 4) {
    override suspend fun migrate(connection: SQLiteConnection) {
        val statement = connection.prepare("ALTER TABLE lists ADD COLUMN pinned INTEGER NOT NULL DEFAULT 0")
        try {
            statement.step()
        } finally {
            statement.close()
        }
    }
}
val MIGRATION_4_5 = object : Migration(4, 5) {
    override suspend fun migrate(connection: SQLiteConnection) {
        val statement = connection.prepare("ALTER TABLE lists ADD COLUMN themeId TEXT")
        try {
            statement.step()
        } finally {
            statement.close()
        }
    }
}
val MIGRATION_5_6 = object : Migration(5, 6) {
    override suspend fun migrate(connection: SQLiteConnection) {
        val statement = connection.prepare("ALTER TABLE lists ADD COLUMN archived INTEGER NOT NULL DEFAULT 0")
        try {
            statement.step()
        } finally {
            statement.close()
        }
    }
}
val MIGRATION_6_7 = object : Migration(6, 7) {
    override suspend fun migrate(connection: SQLiteConnection) {
        val statement = connection.prepare("ALTER TABLE lists ADD COLUMN modifiedAt INTEGER NOT NULL DEFAULT 0")
        try {
            statement.step()
        } finally {
            statement.close()
        }
    }
}
val MIGRATION_7_8 = object : Migration(7, 8) {
    override suspend fun migrate(connection: SQLiteConnection) {
        val statement = connection.prepare("ALTER TABLE lists ADD COLUMN textColor INTEGER")
        try {
            statement.step()
        } finally {
            statement.close()
        }
    }
}