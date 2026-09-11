package com.revapps.awady.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class IdMetaVersion(val id: String, val metaVersion: String)

@Dao
interface LectureDao {

    @Query("SELECT id, metaVersion FROM lectures")
    suspend fun getIdToMetaVersionRaw(): List<IdMetaVersion>

    suspend fun getIdToMetaVersion(): Map<String, String> =
        getIdToMetaVersionRaw().associate { it.id to it.metaVersion }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: LectureEntity)

    @Query(
        """
        UPDATE lectures SET
            title = :title,
            titleNormalized = :titleNormalized,
            sourceUrl = :sourceUrl,
            videoUrl = :videoUrl,
            isEnabled = :isEnabled,
            categoryBlob = :categoryBlob,
            keywordsBlob = :keywordsBlob,
            keywordsNormalized = :keywordsNormalized,
            metaVersion = :metaVersion
        WHERE id = :id
        """
    )
    suspend fun updateMetadataOnly(
        id: String,
        title: String,
        titleNormalized: String,
        sourceUrl: String,
        videoUrl: String,
        isEnabled: Boolean,
        categoryBlob: String,
        keywordsBlob: String,
        keywordsNormalized: String,
        metaVersion: String,
    )

    @Query("UPDATE lectures SET isDownloaded = 1, localPath = :localPath WHERE id = :id")
    suspend fun markDownloaded(id: String, localPath: String)

    @Query("UPDATE lectures SET lastPositionMs = :positionMs WHERE id = :id")
    suspend fun updatePosition(id: String, positionMs: Long)

    @Query("UPDATE lectures SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: String, isFavorite: Boolean)

    @Query("UPDATE lectures SET isRemoved = 1 WHERE id NOT IN (:remoteIds)")
    suspend fun markRemovedExcept(remoteIds: List<String>)

    @Query("SELECT * FROM lectures WHERE isRemoved = 0 AND isEnabled = 1 ORDER BY dateAdded DESC")
    fun observeAll(): Flow<List<LectureEntity>>

    @Query("SELECT * FROM lectures WHERE isRemoved = 0 AND isEnabled = 1 AND isFavorite = 1 ORDER BY dateAdded DESC")
    fun observeFavorites(): Flow<List<LectureEntity>>

    @Query(
        """
        SELECT * FROM lectures
        WHERE isRemoved = 0 AND isEnabled = 1
          AND (titleNormalized LIKE '%' || :q || '%' OR keywordsNormalized LIKE '%' || :q || '%')
        ORDER BY dateAdded DESC
        """
    )
    fun search(q: String): Flow<List<LectureEntity>>

    @Query("SELECT * FROM lectures WHERE id = :id")
    suspend fun getById(id: String): LectureEntity?
}
