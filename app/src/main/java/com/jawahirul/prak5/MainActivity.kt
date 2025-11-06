package com.jawahirul.prak5

import android.content.ContentResolver
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.jawahirul.prak5.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity(),
    AddPostDialogFragment.OnPostUpdatedListener,
    FeedAdapter.OnFeedActionListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var feedAdapter: FeedAdapter
    private val feedList = mutableListOf<FeedItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // --- SETUP FEED RECYCLERVIEW ---
        feedList.addAll(getDummyFeedData())
        feedAdapter = FeedAdapter(feedList, this)
        binding.recyclerViewFeed.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = feedAdapter
        }

        // --- SETUP STORY RECYCLERVIEW ---
        val storyData = getDummyStoryData()
        val storyAdapter = StoryAdapter(storyData)
        binding.recyclerViewStories.apply {
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = storyAdapter
        }

        // --- SETUP FAB ---
        binding.fabAddPost.setOnClickListener {
            showAddPostDialog(null, -1)
        }
    }

    private fun showAddPostDialog(item: FeedItem?, position: Int) {
        val dialog = AddPostDialogFragment.newInstance(item, position)
        dialog.setOnPostUpdatedListener(this)
        dialog.show(supportFragmentManager, "AddPostDialog")
    }

    override fun onPostUpdated(item: FeedItem, position: Int) {
        if (position == -1) { // Mode Tambah
            feedList.add(0, item)
            feedAdapter.notifyItemInserted(0)
            binding.recyclerViewFeed.scrollToPosition(0)
            showSnackbar("Post baru ditambahkan.")
        } else { // Mode Edit
            feedList[position] = item
            feedAdapter.notifyItemChanged(position)
            showSnackbar("Post telah diperbarui.")
        }
    }

    override fun onDeletePost(item: FeedItem, position: Int) {
        if (position >= 0 && position < feedList.size) {
            val deletedUsername = feedList[position].userId
            feedList.removeAt(position)
            feedAdapter.notifyItemRemoved(position)
            showSnackbar("Post dari $deletedUsername telah dihapus.")
        }
    }

    override fun onEditPost(item: FeedItem, position: Int) {
        showAddPostDialog(item, position)
    }

    private fun getDummyFeedData(): List<FeedItem> {
        // Konversi drawable ID ke URI String
        val profileImageUri = resourceToUri(R.drawable.img).toString()
        val postImageUri = resourceToUri(R.drawable.img_1).toString()
        return listOf(
            FeedItem("intan_dwi", profileImageUri, postImageUri, "Liburan ke pantai 🌊"),
            FeedItem("minda_04", profileImageUri, postImageUri, "Hari yang menyenangkan! ☀️"),
        )
    }

    private fun getDummyStoryData(): List<StoryItem> {
         return listOf(
            StoryItem("intan_dwi", R.drawable.img),
            StoryItem("minda_04", R.drawable.img),
            StoryItem("rubi_community", R.drawable.img),
            StoryItem("rizka", R.drawable.img),
            StoryItem("amer", R.drawable.img),
            StoryItem("user_6", R.drawable.img),
        )
    }

    private fun showSnackbar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
            .setAnchorView(binding.fabAddPost)
            .show()
    }

    // Fungsi bantuan untuk mengubah drawable ID menjadi URI
    private fun resourceToUri(resourceId: Int): Uri {
        return Uri.parse(
            ContentResolver.SCHEME_ANDROID_RESOURCE +
                    "://" + resources.getResourcePackageName(resourceId)
                    + '/' + resources.getResourceTypeName(resourceId)
                    + '/' + resources.getResourceEntryName(resourceId)
        )
    }
}