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

            // Map machinery type ID to icon using robust mapper
            val iconRes = com.vjr.tubero.utils.MachineryIconMapper.getIconRes(item.typeId)
            icon.setImageResource(iconRes)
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
