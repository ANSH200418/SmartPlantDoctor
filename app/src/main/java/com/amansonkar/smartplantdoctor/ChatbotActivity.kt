package com.amansonkar.smartplantdoctor

import android.os.Bundle
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

class ChatbotActivity : AppCompatActivity() {

    private lateinit var chatList: ListView
    private lateinit var etMessage: EditText
    private lateinit var btnSend: MaterialButton

    private val messages = ArrayList<ChatMessage>()
    private lateinit var adapter: ChatAdapter

    // Retrofit Setup
    private val apiService: ChatApiService by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()

        Retrofit.Builder()
            .baseUrl("https://your-api-endpoint.com/") // TODO: USER TO REPLACE THIS
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
            .create(ChatApiService::class.java)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chatbot)

        chatList = findViewById(R.id.chatList)
        etMessage = findViewById(R.id.etMessage)
        btnSend = findViewById(R.id.btnSend)

        adapter = ChatAdapter(messages)
        chatList.adapter = adapter

        // Handle initial query from ResultActivity
        val initialQuery = intent.getStringExtra("initial_query")

        // Add welcome message if no initial query
        if (messages.isEmpty() && initialQuery == null) {
            messages.add(ChatMessage("Hello! I am your AI Plant Doctor 🌿. How can I help you today?", false))
            adapter.notifyDataSetChanged()
        } else if (initialQuery != null) {
            sendMessage(initialQuery)
        }

        btnSend.setOnClickListener {
            val userMsg = etMessage.text.toString().trim()

            if (userMsg.isNotEmpty()) {
                sendMessage(userMsg)
            }
        }
    }

    private fun sendMessage(userMsg: String) {
        // Add user message to UI
        messages.add(ChatMessage(userMsg, true))
        adapter.notifyDataSetChanged()
        etMessage.text.clear()
        chatList.setSelection(messages.size - 1)

        // Show "Thinking..." message
        val thinkingMsg = ChatMessage("...", false)
        messages.add(thinkingMsg)
        val thinkingPos = messages.size - 1
        adapter.notifyDataSetChanged()

        // API Call
        val request = ChatRequest(userMsg)
        apiService.getChatResponse(request).enqueue(object : Callback<ChatResponse> {
            override fun onResponse(call: Call<ChatResponse>, response: Response<ChatResponse>) {
                messages.removeAt(thinkingPos)
                if (response.isSuccessful) {
                    val botReply = response.body()?.reply ?: "I couldn't understand that. Could you rephrase?"
                    messages.add(ChatMessage(botReply, false))
                } else {
                    messages.add(ChatMessage("Sorry, I'm having trouble connecting to my brain. Please try again later.", false))
                }
                adapter.notifyDataSetChanged()
                chatList.setSelection(messages.size - 1)
            }

            override fun onFailure(call: Call<ChatResponse>, t: Throwable) {
                messages.removeAt(thinkingPos)
                
                // Fallback to local "Smart" rules if API fails/not configured
                val localReply = getLocalSmartReply(userMsg)
                messages.add(ChatMessage(localReply, false))
                
                adapter.notifyDataSetChanged()
                chatList.setSelection(messages.size - 1)
            }
        })
    }

    private fun getLocalSmartReply(query: String): String {
        val lowerQuery = query.lowercase()
        return when {
            lowerQuery.contains("leaf blight") -> "Leaf Blight is often caused by fungi or bacteria. Try removing affected leaves and improving air circulation around the plant."
            lowerQuery.contains("water") || lowerQuery.contains("watering") -> "Most indoor plants prefer the 'soak and dry' method. Water only when the top inch of soil feels dry."
            lowerQuery.contains("yellow leaves") -> "Yellow leaves can mean overwatering, underwatering, or a lack of nutrients like Nitrogen."
            lowerQuery.contains("fertilizer") -> "During the growing season (Spring/Summer), fertilize every 2-4 weeks with a balanced liquid fertilizer."
            lowerQuery.contains("sunlight") || lowerQuery.contains("light") -> "Plants like Pothos and Snake plants thrive in low light, while Succulents and Fiddle Leaf Figs need bright, indirect sunlight."
            else -> "I'm still learning about that! You can try asking about 'watering tips', 'yellow leaves', or specific diseases like 'Leaf Blight'."
        }
    }
}

// Data Classes for API
data class ChatRequest(val message: String)
data class ChatResponse(val reply: String)

// Retrofit Interface
interface ChatApiService {
    @POST("chat") // Adjust endpoint as needed
    fun getChatResponse(@Body request: ChatRequest): Call<ChatResponse>
}
