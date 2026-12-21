package com.greencare.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.greencare.R
import com.greencare.data.remote.catalog.BotanicalPhotos

/** Affiche une photo de plante (locale, web ou image embarquée) avec Coil. */
@Composable
fun PlantPhotoView(
    photoUri: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.medium,
    speciesHint: String = ""
) {
    val model = remember(photoUri, speciesHint) {
        BotanicalPhotos.model(photoUri, speciesHint)
    }
    AsyncImage(
        model = model,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        error = painterResource(BotanicalPhotos.forSpecies(speciesHint) ?: R.drawable.photo_unavailable),
        modifier = modifier.clip(shape)
    )
}
