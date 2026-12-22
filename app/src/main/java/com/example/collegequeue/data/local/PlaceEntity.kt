package com.example.collegequeue.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.collegequeue.data.model.Place

@Entity(tableName = "places")
data class PlaceEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val averageServiceTime: Int,
    val openingTime: String,
    val closingTime: String,
    val queueLength: Int,
    val waitingTime: Int,
    val countersOpen: Int,
    val status: String,
    val remarks: String,
    val updatedBy: String,
    val updatedAt: Long,
    val createdAt: Long
) {
    fun toPlace(): Place = Place(
        id = id,
        name = name,
        category = category,
        description = description,
        averageServiceTime = averageServiceTime,
        openingTime = openingTime,
        closingTime = closingTime,
        queueLength = queueLength,
        waitingTime = waitingTime,
        countersOpen = countersOpen,
        status = status,
        remarks = remarks,
        updatedBy = updatedBy,
        updatedAt = updatedAt,
        createdAt = createdAt
    )

    companion object {
        fun fromPlace(place: Place): PlaceEntity = PlaceEntity(
            id = place.id,
            name = place.name,
            category = place.category,
            description = place.description,
            averageServiceTime = place.averageServiceTime,
            openingTime = place.openingTime,
            closingTime = place.closingTime,
            queueLength = place.queueLength,
            waitingTime = place.waitingTime,
            countersOpen = place.countersOpen,
            status = place.status,
            remarks = place.remarks,
            updatedBy = place.updatedBy,
            updatedAt = place.updatedAt,
            createdAt = place.createdAt
        )
    }
}
