package org.freelawproject.recap.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import org.freelawproject.recap.data.model.UploadEntity

@Database(entities = [UploadEntity::class], version = 1, exportSchema = false)
abstract class RecapDatabase : RoomDatabase() {
    abstract fun uploadDao(): UploadDao
}
