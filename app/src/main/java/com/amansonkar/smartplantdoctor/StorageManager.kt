package com.amansonkar.smartplantdoctor

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class StorageManager(context: Context) {
    private val sharedPreferences = context.getSharedPreferences("SmartPlantDoctorPrefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    // --- History Storage ---
    fun saveHistory(historyItems: List<HistoryItem>) {
        val json = gson.toJson(historyItems)
        sharedPreferences.edit().putString("history_list", json).apply()
    }

    fun getHistory(): List<HistoryItem> {
        val json = sharedPreferences.getString("history_list", null) ?: return emptyList()
        val type = object : TypeToken<List<HistoryItem>>() {}.type
        return gson.fromJson(json, type)
    }

    fun addHistoryItem(item: HistoryItem) {
        val currentHistory = getHistory().toMutableList()
        currentHistory.add(0, item) // Add to top
        saveHistory(currentHistory)
    }

    fun deleteHistoryItem(position: Int) {
        val currentHistory = getHistory().toMutableList()
        if (position in currentHistory.indices) {
            currentHistory.removeAt(position)
            saveHistory(currentHistory)
        }
    }

    // --- Garden Storage ---
    fun saveGarden(plants: List<GardenPlant>) {
        val json = gson.toJson(plants)
        sharedPreferences.edit().putString("garden_list", json).apply()
    }

    fun getGarden(): List<GardenPlant> {
        val json = sharedPreferences.getString("garden_list", null) ?: return emptyList()
        val type = object : TypeToken<List<GardenPlant>>() {}.type
        return gson.fromJson(json, type)
    }

    fun addPlant(plant: GardenPlant) {
        val currentGarden = getGarden().toMutableList()
        currentGarden.add(plant)
        saveGarden(currentGarden)
    }

    fun deletePlant(id: String) {
        val currentGarden = getGarden().toMutableList()
        currentGarden.removeAll { it.id == id }
        saveGarden(currentGarden)
    }
}
