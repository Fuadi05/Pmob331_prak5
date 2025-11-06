package com.jawahirul.prak5

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import com.jawahirul.prak5.databinding.ItemFeedBinding

class FeedAdapter(
    private val feedList: MutableList<FeedItem>,
    private val listener: OnFeedActionListener
) : RecyclerView.Adapter<FeedAdapter.FeedViewHolder>() {

    interface OnFeedActionListener {
        fun onEditPost(item: FeedItem, position: Int)
        fun onDeletePost(item: FeedItem, position: Int)
    }

    inner class FeedViewHolder(val binding: ItemFeedBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: FeedItem, position: Int) {
            binding.tvUsernameItem.text = item.userId
            binding.tvCaptionItem.text = item.caption
            // Menggunakan setImageURI untuk menangani String URI
            binding.ivProfileItem.setImageURI(Uri.parse(item.profileImageUrl))
            binding.ivPostImageItem.setImageURI(Uri.parse(item.postImageUrl))

            binding.ivOptionsItem.setOnClickListener {
                showPopupMenu(binding.ivOptionsItem, item, position)
            }
        }

        private fun showPopupMenu(view: View, item: FeedItem, position: Int) {
            val popup = PopupMenu(view.context, view)
            popup.menu.add(0, MENU_EDIT, 0, "Edit Post")
            popup.menu.add(0, MENU_DELETE, 1, "Hapus Post")

            popup.setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    MENU_EDIT -> {
                        listener.onEditPost(item, position)
                        true
                    }
                    MENU_DELETE -> {
                        listener.onDeletePost(item, position)
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FeedViewHolder {
        val binding = ItemFeedBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FeedViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FeedViewHolder, position: Int) {
        holder.bind(feedList[position], position)
    }

    override fun getItemCount() = feedList.size

    companion object {
        private const val MENU_EDIT = 101
        private const val MENU_DELETE = 102
    }
}
