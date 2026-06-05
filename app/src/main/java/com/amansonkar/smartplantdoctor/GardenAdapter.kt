package com.amansonkar.smartplantdoctor

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class GardenAdapter(
    private val plants: List<GardenPlant>,
    private val onLongClick: (GardenPlant) -> Unit
) : RecyclerView.Adapter<GardenAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvPlantName: TextView = view.findViewById(R.id.tvPlantName)
        val tvReminder: TextView = view.findViewById(R.id.tvReminder)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_garden_plant, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val plant = plants[position]
        holder.tvPlantName.text = plant.name
        holder.tvReminder.text = holder.itemView.context.getString(R.string.water_reminder, plant.wateringIntervalDays)
        
        holder.itemView.setOnLongClickListener {
            onLongClick(plant)
            true
        }
    }

    override fun getItemCount() = plants.size
}
