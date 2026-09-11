package com.revapps.awady.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "lecture_topics",
    foreignKeys = [ForeignKey(
        entity = LectureEntity::class,
        parentColumns = ["id"],
        childColumns = ["lectureId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("lectureId")],
)
data class LectureTopicEntity(
    @PrimaryKey(autoGenerate = true) val rowId: Long = 0,
    val lectureId: String,
    val timestampSec: Int,
    val label: String,
    val keywordsNormalized: String,
)
