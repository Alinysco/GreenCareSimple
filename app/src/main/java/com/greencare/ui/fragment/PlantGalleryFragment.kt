package com.greencare.ui.fragment

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import com.greencare.data.remote.catalog.BotanicalPhotos
import coil.load
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.greencare.R
import com.greencare.data.model.GalleryPhotoItem
import com.greencare.databinding.FragmentPlantGalleryBinding
import com.greencare.ui.viewmodel.GreenCareViewModelFactory
import com.greencare.ui.viewmodel.ObservationViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Contrainte technique #7 : Fragment dédié à la consultation de la galerie
 * des photographies d'une plante (aperçu, agrandissement et sélection pour comparaison).
 */
class PlantGalleryFragment : Fragment(R.layout.fragment_plant_gallery) {

    private var _binding: FragmentPlantGalleryBinding? = null
    private val binding get() = _binding!!

    private val observationViewModel: ObservationViewModel by activityViewModels {
        GreenCareViewModelFactory(requireActivity().application)
    }

    var openComparison: (() -> Unit)? = null
    private val selectedItems = mutableListOf<GalleryPhotoItem>()
    private var currentItems: List<GalleryPhotoItem> = emptyList()
    private lateinit var adapter: GalleryPhotoAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentPlantGalleryBinding.bind(view)

        val plantId = arguments?.getLong(ARG_PLANT_ID, ALL_PLANTS_ID) ?: ALL_PLANTS_ID
        binding.tvGalleryTitle.text = if (plantId > 0L) {
            "Galerie photos de la plante"
        } else {
            "Galerie photographique"
        }

        adapter = GalleryPhotoAdapter(
            onPhotoClicked = { item -> showFullScreenPhotoDialog(item) },
            onToggleCompare = { item -> togglePhotoSelection(item) }
        )

        binding.rvPlantPhotos.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvPlantPhotos.adapter = adapter

        binding.btnClearSelection.setOnClickListener {
            selectedItems.clear()
            refreshSelectionUi()
        }

        binding.btnCompareSelected.setOnClickListener {
            if (selectedItems.size == 2) {
                observationViewModel.setComparisonPair(selectedItems[0], selectedItems[1])
                observationViewModel.selectTab(1)
                openComparison?.invoke()
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                observationViewModel.observeGalleryPhotos(plantId).collect { photos ->
                    currentItems = photos
                    adapter.submitList(photos)
                    val count = photos.size
                    binding.tvPhotoCountBadge.text = if (count <= 1) "$count photo" else "$count photos"
                    binding.rvPlantPhotos.isVisible = photos.isNotEmpty()
                    binding.tvEmptyGallery.isVisible = photos.isEmpty()

                    // Nettoyer toute sélection obsolète
                    selectedItems.retainAll { sel -> photos.any { it.key == sel.key } }
                    refreshSelectionUi()
                }
            }
        }
    }

    private fun togglePhotoSelection(item: GalleryPhotoItem) {
        val existingIndex = selectedItems.indexOfFirst { it.key == item.key }
        if (existingIndex >= 0) {
            selectedItems.removeAt(existingIndex)
        } else {
            if (selectedItems.size >= 2) {
                selectedItems.removeAt(0)
            }
            selectedItems.add(item)
        }
        refreshSelectionUi()
        if (selectedItems.size == 2) {
            observationViewModel.setComparisonPair(selectedItems[0], selectedItems[1])
        }
    }

    private fun refreshSelectionUi() {
        adapter.updateSelection(selectedItems.map { it.key })
        binding.layoutCompareBar.isVisible = selectedItems.isNotEmpty()
        binding.btnCompareSelected.isEnabled = selectedItems.size == 2
        binding.tvSelectionStatus.text = when (selectedItems.size) {
            1 -> "1 photo sélectionnée — choisissez une 2e date"
            2 -> "2 dates prêtes pour la comparaison Avant / Après"
            else -> ""
        }
    }

    private fun showFullScreenPhotoDialog(item: GalleryPhotoItem) {
        val ctx = requireContext()
        val df = SimpleDateFormat("dd MMMM yyyy", Locale.FRANCE)
        val container = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 24, 36, 12)
        }
        val imageView = ImageView(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                680
            )
            scaleType = ImageView.ScaleType.FIT_CENTER
            load(BotanicalPhotos.model(item.photoUri, item.species))
        }
        val details = TextView(ctx).apply {
            setPadding(0, 20, 0, 0)
            textSize = 14f
            text = buildString {
                appendLine("Date : ${df.format(Date(item.dateMillis))}")
                appendLine("Source : ${item.sourceBadge}")
                item.heightCm?.let { appendLine("Hauteur relevée : $it cm") }
                appendLine("État : ${item.healthLabel}")
                append("Notes : ${item.caption}")
            }
        }
        container.addView(imageView)
        container.addView(details)

        MaterialAlertDialogBuilder(ctx)
            .setTitle(item.plantName)
            .setView(container)
            .setNeutralButton("Sélectionner pour comparer") { _, _ ->
                togglePhotoSelection(item)
            }
            .setPositiveButton("Fermer", null)
            .show()
    }

    override fun onDestroyView() {
        openComparison = null
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val ARG_PLANT_ID = "plant_id"
        const val ALL_PLANTS_ID = -1L

        fun newArgs(plantId: Long): Bundle = Bundle().apply {
            putLong(ARG_PLANT_ID, plantId)
        }
    }
}
