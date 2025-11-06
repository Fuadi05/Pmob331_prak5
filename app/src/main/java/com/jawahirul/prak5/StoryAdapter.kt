package com.jawahirul.prak5

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
// Pastikan binding class ini diimpor dengan benar
import com.jawahirul.prak5.databinding.ItemStoryAvatarBinding

class StoryAdapter(private val storyList: List<StoryItem>) :
    RecyclerView.Adapter<StoryAdapter.StoryViewHolder>() {

    inner class StoryViewHolder(private val binding: ItemStoryAvatarBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: StoryItem) {
            binding.tvStoryUsername.text = item.userId
            binding.ivStoryProfile.setImageResource(item.profileImageUrl)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StoryViewHolder {
        val binding = ItemStoryAvatarBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return StoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StoryViewHolder, position: Int) {
        holder.bind(storyList[position])
    }

    override fun getItemCount() = storyList.size
}