package com.vjr.tubero.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.vjr.tubero.R
import com.vjr.tubero.data.MachineryType

class MachineryAdapter(
    private val machineryList: List<MachineryType>,
    private val onItemClick: (MachineryType) -> Unit
) : RecyclerView.Adapter<MachineryAdapter.MachineryViewHolder>() {

    inner class MachineryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val icon: ImageView = itemView.findViewById(R.id.ivMachineryIcon)
        val name: TextView = itemView.findViewById(R.id.tvMachineryName)

        fun bind(machinery: MachineryType) {
            name.text = machinery.name
            
            // Map machinery type ID to icon dynamically
            val resourceName = machinery.id.lowercase()
            val context = itemView.context
            val iconRes = context.resources.getIdentifier(resourceName, "drawable", context.packageName)

            if (iconRes != 0) {
                icon.setImageResource(iconRes)
            } else {
                icon.setImageResource(android.R.drawable.ic_menu_gallery) // Default fallback
            }

            itemView.setOnClickListener {
                onItemClick(machinery)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MachineryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_machinery_tile, parent, false)
        return MachineryViewHolder(view)
    }

    override fun onBindViewHolder(holder: MachineryViewHolder, position: Int) {
        holder.bind(machineryList[position])
    }

    override fun getItemCount(): Int = machineryList.size
}
