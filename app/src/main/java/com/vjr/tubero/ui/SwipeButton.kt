package com.vjr.tubero.ui

import android.content.Context
import android.util.AttributeSet
import android.widget.SeekBar
import androidx.appcompat.widget.AppCompatSeekBar

class SwipeButton @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatSeekBar(context, attrs, defStyleAttr) {

    private var onSwipeCompleteListener: (() -> Unit)? = null

    init {
        // Set max to 100 for percentage-based logic
        max = 100
        // Remove default background to use our custom track
        // splitTrack = false // specific to newer APIs, but good to know
        
        setOnSeekBarChangeListener(object : OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (progress > 85) {
                    onSwipeCompleteListener?.invoke()
                    // Don't disable immediately here to allow animation to finish or listener to handle it
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                if (progress <= 85) {
                    // Snap back animation could be added here, but setting progress is instant
                    progress = 0 
                } else {
                    progress = 100
                }
            }
        })
    }

    fun setOnSwipeCompleteListener(listener: () -> Unit) {
        onSwipeCompleteListener = listener
    }
}
