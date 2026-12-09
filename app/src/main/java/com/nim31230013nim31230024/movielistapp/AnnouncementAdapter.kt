package com.nim31230013nim31230024.movielistapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AnnouncementAdapter(
    val listAnnouncement: List<Announcement>,
    val onDelete: ((Announcement) -> Unit)? = null
) : RecyclerView.Adapter<AnnouncementAdapter.AnnouncementViewHolder>() {

    class AnnouncementViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle = itemView.findViewById<TextView>(R.id.tvTitle)
        val tvContent = itemView.findViewById<TextView>(R.id.tvContent)
        val tvDate = itemView.findViewById<TextView>(R.id.tvDate)
        val btnDelete = itemView.findViewById<Button>(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AnnouncementViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_announcement, parent, false)
        return AnnouncementViewHolder(view)
    }

    override fun getItemCount(): Int {
        return listAnnouncement.size
    }

    override fun onBindViewHolder(holder: AnnouncementViewHolder, position: Int) {
        val item = listAnnouncement[position]
        holder.tvTitle.text = item.title
        holder.tvContent.text = item.content
        holder.tvDate.text = item.createdAt
        if (onDelete != null) {
            holder.btnDelete.visibility = View.VISIBLE
            holder.btnDelete.setOnClickListener { onDelete.invoke(item) }
        } else {
            holder.btnDelete.visibility = View.GONE
        }
    }
}