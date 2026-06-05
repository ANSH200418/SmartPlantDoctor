package com.amansonkar.smartplantdoctor

data class GardenPlant(
    val id: String,
    val name: String,
    val wateringIntervalDays: Int,
    val lastWateredDate: Long = System.currentTimeMillis()
)
