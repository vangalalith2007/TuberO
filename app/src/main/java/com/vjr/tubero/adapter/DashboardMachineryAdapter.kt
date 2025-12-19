package com.vjr.tubero.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.vjr.tubero.R

data class MachineryDisplayItem(
    val typeId: String,
    val capacityClass: String,
    val makeModel: String
)

class DashboardMachineryAdapter(
    private val items: List<MachineryDisplayItem>
) : RecyclerView.Adapter<DashboardMachineryAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val icon: ImageView = itemView.findViewById(R.id.ivMachineryIcon)
        val capacity: TextView = itemView.findViewById(R.id.tvCapacityClass)
        val makeModel: TextView = itemView.findViewById(R.id.tvMakeModel)

        fun bind(item: MachineryDisplayItem) {
            capacity.text = item.capacityClass
            makeModel.text = item.makeModel

            // Map machinery type ID to icon dynamically
            val resourceName = item.typeId.lowercase()
            val context = itemView.context
            val iconRes = context.resources.getIdentifier(resourceName, "drawable", context.packageName)

            if (iconRes != 0) {
                icon.setImageResource(iconRes)
            } else {
                icon.setImageResource(android.R.drawable.ic_menu_gallery) // Default fallback
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_dashboard_machinery, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}
