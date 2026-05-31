package com.naval.dopara.ui.home.widgets

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.LinearLayout
import com.dopara.R
import com.dopara.databinding.ViewQuickStatsCardBinding

/**
 * A quick stats card widget showing a title, value, and icon.
 */
class QuickStatsCard @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

    private val binding: ViewQuickStatsCardBinding

    init {
        binding = ViewQuickStatsCardBinding.inflate(LayoutInflater.from(context), this, true)
    }

    fun setTitle(title: String) {
        binding.tvCardTitle.text = title
    }

    fun setValue(value: String) {
        binding.tvCardValue.text = value
    }

    fun setIcon(resId: Int) {
        binding.ivCardIcon.setImageResource(resId)
    }
}