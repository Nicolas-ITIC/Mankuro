package com.nicopaul.mankuro.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.nicopaul.mankuro.R
import com.nicopaul.mankuro.models.Work
import java.util.Locale

class LibraryAdapter(
    private var items: List<Work> = emptyList(),
    private val onItemClick: (Work, Int) -> Unit,
    private val onItemLongClick: (Work, Int) -> Unit
) : RecyclerView.Adapter<LibraryAdapter.WorkViewHolder>() {

    class WorkViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivCover: ImageView = view.findViewById(R.id.ivCover)
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvType: TextView = view.findViewById(R.id.tvType)
        val tvProgress: TextView = view.findViewById(R.id.tvProgress)
        val tvRating: TextView = view.findViewById(R.id.tvRating)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WorkViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.library_items, parent, false)
        return WorkViewHolder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: WorkViewHolder, position: Int) {
        val work = items[position]
        val context = holder.itemView.context

        holder.tvTitle.text = work.title
        holder.tvType.text = work.type
        holder.tvProgress.text = context.getString(
            R.string.library_progress_format, work.currentChapter, work.totalChapters
        )
        holder.tvRating.text = String.format(Locale.getDefault(), "%.1f", work.rating)

        holder.itemView.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) onItemClick(items[pos], pos)
        }
        holder.itemView.setOnLongClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) onItemLongClick(items[pos], pos)
            true
        }
    }

    fun submitList(newItems: List<Work>) {
        this.items = newItems
        notifyDataSetChanged()
    }
}
