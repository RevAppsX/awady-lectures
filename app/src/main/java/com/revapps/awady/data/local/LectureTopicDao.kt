package com.revapps.awady.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LectureTopicDao {

    @Query("DELETE FROM lecture_topics WHERE lectureId = :lectureId")
    suspend fun deleteForLecture(lectureId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(topics: List<LectureTopicEntity>)

    @Query("SELECT * FROM lecture_topics WHERE lectureId = :lectureId ORDER BY timestampSec ASC")
    fun observeForLecture(lectureId: String): Flow<List<LectureTopicEntity>>
}
