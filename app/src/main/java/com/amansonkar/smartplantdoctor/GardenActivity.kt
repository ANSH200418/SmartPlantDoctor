package com.amansonkar.smartplantdoctor

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.util.UUID

class GardenActivity : AppCompatActivity() {

    private lateinit var rvGarden: RecyclerView
    private lateinit var fabAddPlant: FloatingActionButton
    private val plants = mutableListOf<GardenPlant>()
    private lateinit var adapter: GardenAdapter
    private lateinit var storageManager: StorageManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_garden)

        storageManager = StorageManager(this)
        rvGarden = findViewById(R.id.rvGarden)
        fabAddPlant = findViewById(R.id.fabAddPlant)

        // Load data from storage
        plants.addAll(storageManager.getGarden())

        adapter = GardenAdapter(plants) { plant ->
            showDeleteConfirmation(plant)
        }
        rvGarden.layoutManager = LinearLayoutManager(this)
        rvGarden.adapter = adapter

        fabAddPlant.setOnClickListener {
            showAddPlantDialog()
        }
    }

    private fun showDeleteConfirmation(plant: GardenPlant) {
        AlertDialog.Builder(this)
            .setTitle("Remove Plant")
            .setMessage("Are you sure you want to remove ${plant.name} from your garden?")
            .setPositiveButton("Remove") { _, _ ->
                val position = plants.indexOf(plant)
                if (position != -1) {
                    storageManager.deletePlant(plant.id)
                    plants.removeAt(position)
                    adapter.notifyItemRemoved(position)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showAddPlantDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_plant, null)
        val etPlantName = dialogView.findViewById<EditText>(R.id.etPlantName)
        val etInterval = dialogView.findViewById<EditText>(R.id.etInterval)

        AlertDialog.Builder(this)
            .setTitle(R.string.add_plant)
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val name = etPlantName.text.toString()
                val interval = etInterval.text.toString().toIntOrNull() ?: 1
                if (name.isNotEmpty()) {
                    val newPlant = GardenPlant(UUID.randomUUID().toString(), name, interval)
                    plants.add(newPlant)
                    storageManager.saveGarden(plants) // Save updated list
                    adapter.notifyItemInserted(plants.size - 1)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
