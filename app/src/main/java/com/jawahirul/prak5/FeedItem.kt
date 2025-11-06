package com.jawahirul.prak5

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class FeedItem(
    val userId: String,
    // Ubah dari Int ke String untuk menangani URI
    val profileImageUrl: String,
    val postImageUrl: String,
    val caption: String
) : Parcelable
