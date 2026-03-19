package org.freelawproject.recap.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import org.freelawproject.recap.data.model.UploadEntity

@Dao
interface UploadDao {

    @Insert
    suspend fun insert(upload: UploadEntity): Long

    @Update
    suspend fun update(upload: UploadEntity)

    @Query("SELECT * FROM uploads ORDER BY created_at DESC")
    fun getAllUploads(): Flow<List<UploadEntity>>

    @Query("SELECT * FROM uploads WHERE id = :id")
    suspend fun getById(id: Long): UploadEntity?

    @Query("UPDATE uploads SET status = :status, error_message = :errorMessage, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String, errorMessage: String? = null, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM uploads WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT COUNT(*) FROM uploads WHERE status = :status")
    fun countByStatus(status: String): Flow<Int>
}
