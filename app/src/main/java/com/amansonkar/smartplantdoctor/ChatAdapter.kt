package com.amansonkar.smartplantdoctor

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

data class ChatMessage(val text: String, val isUser: Boolean)

class ChatAdapter(private val messages: List<ChatMessage>) : BaseAdapter() {

    override fun getCount(): Int = messages.size
    override fun getItem(position: Int): ChatMessage = messages[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val message = getItem(position)
        val layoutRes = if (message.isUser) R.layout.item_chat_user else R.layout.item_chat_bot
        
        val view = LayoutInflater.from(parent?.context).inflate(layoutRes, parent, false)
        val tvMessage = view.findViewById<TextView>(R.id.tvMessage)
        tvMessage.text = message.text
        
        return view
    }
}
