package com.greencare.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.greencare.R
import com.greencare.data.local.room.entity.PlantEntity
import com.greencare.ui.theme.CreamBackground
import com.greencare.ui.theme.CreamInnerCard
import com.greencare.ui.theme.CreamInput
import com.greencare.ui.theme.ForestGreen
import com.greencare.ui.theme.InkPrimary
import com.greencare.ui.theme.InkSecondary
import com.greencare.ui.theme.SageBorder
import com.greencare.ui.theme.SageCard

@Composable
fun GreenCareLogo(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.greencare_logo),
        contentDescription = stringResource(R.string.app_name),
        modifier = modifier
    )
}

@Composable
fun GreenCareTopBar(
    title: String? = null,
    showBrand: Boolean = false,
    onBackClick: (() -> Unit)? = null,
    onMenuClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Surface(color = ForestGreen, contentColor = Color.White) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(56.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when {
                onBackClick != null -> IconButton(onClick = onBackClick) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Retour", tint = Color.White)
                }
                onMenuClick != null -> IconButton(onClick = onMenuClick) {
                    Icon(Icons.Rounded.Menu, "Menu", tint = Color.White)
                }
                else -> Spacer(Modifier.width(12.dp))
            }

            if (showBrand && title == null) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    GreenCareLogo(
                        Modifier
                            .background(CreamBackground, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                            .width(148.dp)
                            .height(32.dp)
                    )
                }
            } else {
                Text(
                    text = title.orEmpty(),
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(start = 4.dp)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, content = actions)
        }
    }
}

@Composable
fun GreenCarePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    cornerRadius: Dp = 14.dp
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(cornerRadius),
        colors = ButtonDefaults.buttonColors(
            containerColor = ForestGreen,
            contentColor = Color.White,
            disabledContainerColor = ForestGreen.copy(alpha = 0.45f),
            disabledContentColor = Color.White.copy(alpha = 0.85f)
        )
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun GreenCareOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    cornerRadius: Dp = 14.dp
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(cornerRadius),
        border = BorderStroke(1.2.dp, SageBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = CreamInput,
            contentColor = ForestGreen
        )
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(19.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Champ de saisie simple utilisant OutlinedTextField de Material3. */
@Composable
fun GreenCareLabeledInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    minLines: Int = 1,
    readOnly: Boolean = false,
    onClick: (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null
) {
    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = if (label.isNotBlank()) ({ Text(label) }) else null,
            placeholder = if (placeholder.isNotEmpty()) ({ Text(placeholder, color = InkSecondary.copy(alpha = 0.7f)) }) else null,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            readOnly = readOnly,
            singleLine = singleLine,
            minLines = minLines,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CreamInput,
                unfocusedContainerColor = CreamInput,
                focusedBorderColor = ForestGreen,
                unfocusedBorderColor = SageBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )
        // Couche transparente cliquable pour les champs en lecture seule (date, menu déroulant)
        if (readOnly && onClick != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(onClick = onClick)
            )
        }
    }
}

@Composable
fun PlantSelectorPill(
    plants: List<PlantEntity>,
    selectedPlant: PlantEntity?,
    includeAllOption: Boolean = false,
    onSelectPlant: (PlantEntity?) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        Surface(
            onClick = { expanded = true },
            shape = RoundedCornerShape(16.dp),
            color = SageCard,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlantPhotoView(
                    photoUri = selectedPlant?.photoUri,
                    contentDescription = selectedPlant?.name ?: "Toutes les plantes",
                    speciesHint = selectedPlant?.species.orEmpty(),
                    modifier = Modifier.size(38.dp),
                    shape = CircleShape
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = selectedPlant?.name ?: "Toutes les plantes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = InkPrimary,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(Icons.Rounded.KeyboardArrowDown, "Changer de plante", tint = InkPrimary)
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = CreamInnerCard
        ) {
            if (includeAllOption) {
                DropdownMenuItem(
                    text = { Text("Toutes les plantes") },
                    onClick = { onSelectPlant(null); expanded = false }
                )
            }
            plants.forEach { plant ->
                DropdownMenuItem(
                    text = { Text("${plant.name} (${plant.species})") },
                    onClick = { onSelectPlant(plant); expanded = false }
                )
            }
        }
    }
}
