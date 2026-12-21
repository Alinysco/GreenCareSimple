package com.greencare.ui.fragment

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.greencare.data.remote.catalog.BotanicalPhotos
import coil.load
import com.greencare.R
import com.greencare.data.model.GalleryPhotoItem
import com.greencare.databinding.ItemGalleryPhotoBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GalleryPhotoAdapter(
    private val onPhotoClicked: (GalleryPhotoItem) -> Unit,
    private val onToggleCompare: (GalleryPhotoItem) -> Unit
) : ListAdapter<GalleryPhotoItem, GalleryPhotoAdapter.PhotoViewHolder>(DiffCallback) {

    private var selectedKeys: List<String> = emptyList()
    private val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE)

    fun updateSelection(keys: List<String>) {
        selectedKeys = keys
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PhotoViewHolder {
        val binding = ItemGalleryPhotoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PhotoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PhotoViewHolder, position: Int) {
        val item = getItem(position)
        val selectionIndex = selectedKeys.indexOf(item.key)
        holder.bind(item, selectionIndex)
    }

    inner class PhotoViewHolder(
        private val binding: ItemGalleryPhotoBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: GalleryPhotoItem, selectionIndex: Int) {
            binding.ivPlantPhoto.load(BotanicalPhotos.model(item.photoUri, item.species)) {
                crossfade(true)
                placeholder(R.drawable.photo_unavailable)
                error(R.drawable.photo_unavailable)
            }
            binding.tvPhotoDate.text = dateFormatter.format(Date(item.dateMillis))
            binding.tvPlantName.text = item.plantName
            binding.tvPhotoSource.text = buildString {
                append(item.sourceBadge)
                item.heightCm?.let { append(" • ${it} cm") }
            }
            binding.tvPhotoCaption.text = item.caption

            val isSelected = selectionIndex >= 0
            binding.tvSelectToggle.text = if (isSelected) "Photo #${selectionIndex + 1} ✓" else "Comparer +"
            binding.tvSelectToggle.setBackgroundColor(
                if (isSelected) Color.parseColor("#1B4D2E") else Color.parseColor("#B3162419")
            )

            binding.cardGalleryItem.strokeWidth = if (isSelected) 6 else 2
            binding.cardGalleryItem.strokeColor = if (isSelected) {
                Color.parseColor("#1B4D2E")
            } else {
                ContextCompat.getColor(binding.root.context, R.color.greencare_card_stroke)
            }

            binding.root.setOnClickListener { onPhotoClicked(item) }
            binding.tvSelectToggle.setOnClickListener { onToggleCompare(item) }
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<GalleryPhotoItem>() {
            override fun areItemsTheSame(oldItem: GalleryPhotoItem, newItem: GalleryPhotoItem): Boolean =
                oldItem.key == newItem.key

            override fun areContentsTheSame(oldItem: GalleryPhotoItem, newItem: GalleryPhotoItem): Boolean =
                oldItem == newItem
        }
    }
}
