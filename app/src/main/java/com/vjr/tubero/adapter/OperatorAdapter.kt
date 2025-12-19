package com.vjr.tubero.adapter

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.vjr.tubero.R
import com.vjr.tubero.data.Operator

class OperatorAdapter(
    private val operatorList: List<Operator>,
    private val onCallInitiated: (Operator) -> Unit
) : RecyclerView.Adapter<OperatorAdapter.OperatorViewHolder>() {

    inner class OperatorViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val name: TextView = itemView.findViewById(R.id.tvOperatorName)
        val phone: TextView = itemView.findViewById(R.id.tvOperatorPhone)
        val location: TextView = itemView.findViewById(R.id.tvOperatorLocation)

        fun bind(operator: Operator) {
            name.text = operator.name
            phone.text = operator.phone
            location.text = "Lat: ${operator.lat}, Lng: ${operator.lng}"

            // Make phone clickable to initiate call
            phone.setOnClickListener {
                // Notify activity to log the call
                onCallInitiated(operator)
                
                // Open dialer
                val intent = Intent(Intent.ACTION_DIAL)
                intent.data = Uri.parse("tel:${operator.phone}")
                itemView.context.startActivity(intent)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OperatorViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_operator, parent, false)
        return OperatorViewHolder(view)
    }

    override fun onBindViewHolder(holder: OperatorViewHolder, position: Int) {
        holder.bind(operatorList[position])
    }

    override fun getItemCount(): Int = operatorList.size
}
