package de.flowtron.sokoban.room

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1,2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE status ADD COLUMN movementStyle TEXT NOT NULL DEFAULT 'swipe'") // new in v2
        db.execSQL("ALTER TABLE status ADD COLUMN overrideDarkTheme INT NOT NULL DEFAULT 0") // new in v2
    }
}

@Database(
    entities = [
        RoomStatus::class,
        RoomLevel::class,
               ],
    version = 2,
    exportSchema = true,
    autoMigrations = [
        //AutoMigration(from = 1, to = 2) // no – this one we do manually
    ]
)
abstract class RoomDb : RoomDatabase() {
    abstract fun statusDao(): RoomStatusDao
    abstract fun levelDao(): RoomLevelDao
}