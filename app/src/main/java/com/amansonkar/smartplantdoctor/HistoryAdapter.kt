package com.amansonkar.smartplantdoctor

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

data class HistoryItem(val disease: String, val date: String, val confidence: String)

class HistoryAdapter(private val items: List<HistoryItem>) : BaseAdapter() {

    override fun getCount(): Int = items.size
    override fun getItem(position: Int): HistoryItem = items[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(parent?.context).inflate(R.layout.item_history, parent, false)
        
        val item = getItem(position)
        view.findViewById<TextView>(R.id.tvDisease).text = item.disease
        view.findViewById<TextView>(R.id.tvDate).text = item.date
        view.findViewById<TextView>(R.id.tvConfidence).text = item.confidence
        
        return view
    }
}
