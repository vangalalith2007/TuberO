package com.vjr.tubero.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.vjr.tubero.R
import com.vjr.tubero.data.MachineryVariant

class VariantAdapter(
    private val variants: List<MachineryVariant>,
    private val onVariantSelected: (MachineryVariant) -> Unit
) : RecyclerView.Adapter<VariantAdapter.VariantViewHolder>() {

    private var selectedPosition = -1

    inner class VariantViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardVariant: MaterialCardView = itemView.findViewById(R.id.cardVariant)
        val rbSelected: RadioButton = itemView.findViewById(R.id.rbSelected)
        val tvMakeModel: TextView = itemView.findViewById(R.id.tvMakeModel)
        val tvCapacity: TextView = itemView.findViewById(R.id.tvCapacity)

        fun bind(variant: MachineryVariant, position: Int) {
            tvMakeModel.text = "${variant.make} ${variant.model}"
            tvCapacity.text = "Capacity: ${variant.capacity_value}"

            // Handle selection state
            val isSelected = position == selectedPosition
            rbSelected.isChecked = isSelected
            
            if (isSelected) {
                cardVariant.setStrokeWidth(4) // 2dp approx
                cardVariant.setCardBackgroundColor(ContextCompat.getColor(itemView.context, R.color.green_light_bg))
            } else {
                cardVariant.setStrokeWidth(0)
                cardVariant.setCardBackgroundColor(ContextCompat.getColor(itemView.context, android.R.color.white))
            }

            // Click listener
            itemView.setOnClickListener {
                if (selectedPosition != adapterPosition) {
                    val previousPosition = selectedPosition
                    selectedPosition = adapterPosition
                    notifyItemChanged(previousPosition)
                    notifyItemChanged(selectedPosition)
                    onVariantSelected(variant)
                }
            }
            
            // Radio button click listener (pass through to item click)
            rbSelected.setOnClickListener {
                itemView.performClick()
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VariantViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_variant, parent, false)
        return VariantViewHolder(view)
    }

    override fun onBindViewHolder(holder: VariantViewHolder, position: Int) {
        holder.bind(variants[position], position)
    }

    override fun getItemCount(): Int = variants.size

    fun clearSelection() {
        val previousPosition = selectedPosition
        selectedPosition = -1
        notifyItemChanged(previousPosition)
    }
}
