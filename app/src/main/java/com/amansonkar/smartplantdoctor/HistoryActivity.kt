package com.amansonkar.smartplantdoctor

import android.os.Bundle
import android.view.View
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class HistoryActivity : AppCompatActivity() {

    private lateinit var storageManager: StorageManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        storageManager = StorageManager(this)

        val historyList = findViewById<ListView>(R.id.historyList)
        val tvEmptyHistory = findViewById<TextView>(R.id.tvEmptyHistory)

        val historyItems = storageManager.getHistory()

        if (historyItems.isEmpty()) {
            tvEmptyHistory.visibility = View.VISIBLE
            historyList.visibility = View.GONE
        } else {
            tvEmptyHistory.visibility = View.GONE
            historyList.visibility = View.VISIBLE
            val adapter = HistoryAdapter(historyItems)
            historyList.adapter = adapter
        }
    }
}
