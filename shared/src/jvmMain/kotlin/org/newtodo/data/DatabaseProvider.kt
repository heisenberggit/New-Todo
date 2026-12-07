package org.newtodo.data

import androidx.room3.Room

actual fun buildDatabase(dbPath: String, platformContext: Any?): NewTodoDatabase =
    Room.databaseBuilder<NewTodoDatabase>(name = dbPath)
        .setBundledDriver()
        .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8)
        .build()