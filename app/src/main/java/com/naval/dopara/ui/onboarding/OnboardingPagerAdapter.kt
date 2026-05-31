package com.naval.dopara.ui.onboarding

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.dopara.R

class OnboardingPagerAdapter(private val context: Context) :
    RecyclerView.Adapter<OnboardingPagerAdapter.PageViewHolder>() {

    companion object {
        const val NUM_PAGES = 3
    }

    private val titles = listOf(
        R.string.onboarding_title_1,
        R.string.onboarding_title_2,
        R.string.onboarding_title_3
    )
    private val descriptions = listOf(
        R.string.onboarding_desc_1,
        R.string.onboarding_desc_2,
        R.string.onboarding_desc_3
    )

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageViewHolder {
        val view = LayoutInflater.from(context)
            .inflate(R.layout.item_onboarding_page, parent, false)
        return PageViewHolder(view)
    }

    override fun onBindViewHolder(holder: PageViewHolder, position: Int) {
        holder.title.text = context.getString(titles[position])
        holder.description.text = context.getString(descriptions[position])
    }

    override fun getItemCount(): Int = NUM_PAGES

    class PageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.tv_onboarding_title)
        val description: TextView = itemView.findViewById(R.id.tv_onboarding_desc)
    }
}