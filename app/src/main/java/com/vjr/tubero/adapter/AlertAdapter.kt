package com.vjr.tubero.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.vjr.tubero.R
import com.vjr.tubero.data.Alert

class AlertAdapter(
    private val alerts: List<Alert>,
    private val onItemClick: (Alert) -> Unit
) : RecyclerView.Adapter<AlertAdapter.AlertViewHolder>() {

    inner class AlertViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.tvAlertTitle)
        val description: TextView = itemView.findViewById(R.id.tvAlertDescription)
        val expiry: TextView = itemView.findViewById(R.id.tvAlertExpiry)

        fun bind(alert: Alert) {
            title.text = alert.title
            description.text = alert.description
            expiry.text = "Expires: ${alert.expiryDate}"

            itemView.setOnClickListener {
                onItemClick(alert)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlertViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_alert, parent, false)
        return AlertViewHolder(view)
    }

    override fun onBindViewHolder(holder: AlertViewHolder, position: Int) {
        holder.bind(alerts[position])
    }

    override fun getItemCount(): Int = alerts.size
}
