package com.jawahirul.prak5

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.DialogFragment
import com.jawahirul.prak5.databinding.DialogAddPostBinding

class AddPostDialogFragment : DialogFragment() {

    private var _binding: DialogAddPostBinding? = null
    private val binding get() = _binding!!
    private var selectedImageUri: Uri? = null
    private var currentItem: FeedItem? = null
    private var currentPosition: Int = -1

    private var listener: OnPostUpdatedListener? = null

    interface OnPostUpdatedListener {
        fun onPostUpdated(item: FeedItem, position: Int)
    }

    fun setOnPostUpdatedListener(listener: OnPostUpdatedListener) {
        this.listener = listener
    }

    private val pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            binding.ivImagePreview.setImageURI(uri)
            binding.ivImagePreview.visibility = View.VISIBLE
            val flag = Intent.FLAG_GRANT_READ_URI_PERMISSION
            requireContext().contentResolver.takePersistableUriPermission(uri, flag)
        }
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogAddPostBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        arguments?.let {
            currentItem = it.getParcelable(ARG_ITEM)
            currentPosition = it.getInt(ARG_POSITION)
        }

        if (currentPosition != -1 && currentItem != null) { // Mode Edit
            // Sembunyikan field username
            (binding.etUsername.parent.parent as? View)?.visibility = View.GONE

            // Isi caption dan gambar yang sudah ada
            binding.etCaption.setText(currentItem?.caption)
            currentItem?.postImageUrl?.let {
                if (it.isNotEmpty()) {
                    binding.ivImagePreview.setImageURI(Uri.parse(it))
                    binding.ivImagePreview.visibility = View.VISIBLE
                }
            }
        } else { // Mode Tambah
            // Pastikan field username terlihat
            (binding.etUsername.parent.parent as? View)?.visibility = View.VISIBLE
        }

        binding.btnAddImage.setOnClickListener {
            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        binding.btnSave.setOnClickListener {
            // Saat mode edit, username diambil dari item yang ada. Saat mode tambah, diambil dari EditText.
            val username = currentItem?.userId ?: binding.etUsername.text.toString()
            val caption = binding.etCaption.text.toString()

            if (username.isEmpty() || caption.isEmpty()) {
                Toast.makeText(context, "Harap isi semua kolom.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val postImageUriString = selectedImageUri?.toString() ?: currentItem?.postImageUrl
            if (postImageUriString.isNullOrEmpty()) {
                Toast.makeText(context, "Harap pilih gambar.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val profileImageUriString = currentItem?.profileImageUrl ?: ""

            val updatedItem = FeedItem(
                userId = username,
                caption = caption,
                profileImageUrl = profileImageUriString,
                postImageUrl = postImageUriString
            )

            listener?.onPostUpdated(updatedItem, currentPosition)
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_ITEM = "arg_item"
        private const val ARG_POSITION = "arg_position"

        fun newInstance(item: FeedItem?, position: Int): AddPostDialogFragment {
            val fragment = AddPostDialogFragment()
            val args = Bundle()
            args.putParcelable(ARG_ITEM, item)
            args.putInt(ARG_POSITION, position)
            fragment.arguments = args
            return fragment
        }
    }
}