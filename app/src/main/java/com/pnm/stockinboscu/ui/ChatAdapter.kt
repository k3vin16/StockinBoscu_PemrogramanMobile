package com.pnm.stockinboscu.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.pnm.stockinboscu.R
import com.pnm.stockinboscu.data.ChatMessage

class ChatAdapter(
    private val messagesList: MutableList<ChatMessage>
) : RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {

    inner class ChatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val layoutUserContainer: LinearLayout = itemView.findViewById(R.id.layoutUserContainer)
        val tvUserMessage: TextView = itemView.findViewById(R.id.tvUserMessage)
        val tvUserTime: TextView = itemView.findViewById(R.id.tvUserTime)

        val layoutAiContainer: LinearLayout = itemView.findViewById(R.id.layoutAiContainer)
        val tvAiMessage: TextView = itemView.findViewById(R.id.tvAiMessage)
        val tvAiTime: TextView = itemView.findViewById(R.id.tvAiTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chat_message, parent, false)
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val chat = messagesList[position]

        if (chat.isUser) {
            holder.layoutUserContainer.visibility = View.VISIBLE
            holder.layoutAiContainer.visibility = View.GONE
            holder.tvUserMessage.text = chat.message
            holder.tvUserTime.text = chat.timestamp
        } else {
            holder.layoutUserContainer.visibility = View.GONE
            holder.layoutAiContainer.visibility = View.VISIBLE
            holder.tvAiMessage.text = chat.message
            holder.tvAiTime.text = chat.timestamp
        }
    }

    override fun getItemCount(): Int = messagesList.size

    fun addMessage(message: ChatMessage) {
        messagesList.add(message)
        notifyItemInserted(messagesList.size - 1)
    }

    fun updateLastAiMessage(newText: String) {
        if (messagesList.isNotEmpty()) {
            val lastIndex = messagesList.size - 1
            if (!messagesList[lastIndex].isUser) {
                val updatedMessage = messagesList[lastIndex].copy(message = newText, isLoading = false)
                messagesList[lastIndex] = updatedMessage
                notifyItemChanged(lastIndex)
            }
        }
    }
}