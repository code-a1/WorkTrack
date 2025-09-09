package com.example.worktrack.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Work::class, Track::class], version = 8, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workDao(): WorkDao
    abstract fun trackDao(): TrackDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getDB(context: Context): AppDatabase {
            return instance ?: synchronized(this){
                Room.databaseBuilder(context, AppDatabase::class.java, "worktrack_database")
                    .fallbackToDestructiveMigration()
                    .fallbackToDestructiveMigrationOnDowngrade()
                    .fallbackToDestructiveMigrationFrom(1)
                    .fallbackToDestructiveMigrationFrom(3)
                    .fallbackToDestructiveMigrationFrom(5)
                    .addMigrations(MIGRATION_6_7)
                    .addMigrations(MIGRATION_7_8)
                    .build()
                    .also { instance = it }
            }
        }
    }
}

val MIGRATION_6_7 = object : Migration(6,7) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("""
            CREATE TABLE Work_new (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                hourlyRate REAL NOT NULL,
                color INTEGER NOT NULL
            )
        """.trimIndent())

        database.execSQL("""
            INSERT INTO Work_new (id, name, hourlyRate, color)
            SELECT id, name, hourlyRate, color FROM Work
        """.trimIndent())

        database.execSQL("DROP TABLE Work")
        database.execSQL("ALTER TABLE Work_new RENAME TO Work")

        database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_Work_name ON Work(name)")
    }
}
val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("""
            CREATE TABLE Track_new (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                workId INTEGER NOT NULL,
                date INTEGER NOT NULL,
                startTime INTEGER NOT NULL,
                endTime INTEGER NOT NULL,
                note TEXT,
                FOREIGN KEY(workId) REFERENCES Work(id) ON UPDATE NO ACTION ON DELETE CASCADE
            )
        """.trimIndent())

        database.execSQL("""
            INSERT INTO Track_new (id, workId, date, startTime, endTime, note)
            SELECT id, workId, date, startTime, endTime, description FROM Track
        """.trimIndent())

        database.execSQL("DROP TABLE Track")
        database.execSQL("ALTER TABLE Track_new RENAME TO Track")
    }
}