package com.amansonkar.smartplantdoctor

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class ResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        val disease = intent.getStringExtra("disease") ?: "Unknown"
        val confidenceStr = intent.getStringExtra("confidence") ?: "0%"
        val imageUriString = intent.getStringExtra("image_uri")

        // Parse confidence percentage (e.g., "94.5%" -> 94)
        val confidenceInt = try {
            confidenceStr.replace("%", "").toFloat().toInt()
        } catch (e: Exception) { 0 }

        findViewById<TextView>(R.id.tvDisease).text = disease
        findViewById<TextView>(R.id.tvConfidenceValue).text = "$confidenceInt%"
        findViewById<ProgressBar>(R.id.pbConfidence).progress = confidenceInt

        imageUriString?.let {
            val uri = Uri.parse(it)
            findViewById<ImageView>(R.id.ivScannedImage).setImageURI(uri)
        }

        findViewById<MaterialButton>(R.id.btnAskAI).setOnClickListener {
            val intent = Intent(this, ChatbotActivity::class.java)
            intent.putExtra("initial_query", "Tell me more about $disease in plants and how to treat it.")
            startActivity(intent)
        }

        findViewById<MaterialButton>(R.id.btnDone).setOnClickListener {
            finish()
        }
    }
}
