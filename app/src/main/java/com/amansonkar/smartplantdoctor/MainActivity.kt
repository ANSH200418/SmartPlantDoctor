package com.amansonkar.smartplantdoctor

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val cardScan = findViewById<MaterialCardView>(R.id.cardScan)
        val cardChat = findViewById<MaterialCardView>(R.id.cardChat)
        val cardHistory = findViewById<MaterialCardView>(R.id.cardHistory)
        val cardGarden = findViewById<MaterialCardView>(R.id.cardGarden)

        cardScan.setOnClickListener {
            startActivity(Intent(this, ScanActivity::class.java))
        }

        cardChat.setOnClickListener {
            startActivity(Intent(this, ChatbotActivity::class.java))
        }

        cardHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }

        cardGarden.setOnClickListener {
            startActivity(Intent(this, GardenActivity::class.java))
        }
    }
}
