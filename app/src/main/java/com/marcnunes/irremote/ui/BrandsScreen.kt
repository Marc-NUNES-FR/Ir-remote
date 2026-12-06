package com.marcnunes.irremote.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.marcnunes.irremote.data.BrandEntry
import com.marcnunes.irremote.data.IrRemote
import com.marcnunes.irremote.ui.theme.CardShape

@Composable
fun BrandsScreen(
    catalog: List<BrandEntry>?,
    enabledTypes: Set<String>?,
    loading: Boolean,
    error: String?,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    onOpenBrand: (deviceType: String, brand: String, file: String, remotes: List<IrRemote>) -> Unit,
    onLoadBrand: (deviceType: String, file: String, onResult: (Result<List<IrRemote>>) -> Unit) -> Unit,
    showMessage: (String) -> Unit,
) {
    var search by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<String?>(null) }
    var opening by remember { mutableStateOf(false) }

    val filteredCatalog = catalog?.filter { enabledTypes == null || it.deviceType in enabledTypes }
    val types = filteredCatalog?.map { it.deviceType }?.distinct().orEmpty()
    val effectiveType = selectedType ?: types.firstOrNull { it.contains("TV", ignoreCase = true) } ?: types.firstOrNull()

    val brands = filteredCatalog
        ?.filter { it.deviceType == effectiveType }
        ?.filter { search.isBlank() || it.brand.contains(search, ignoreCase = true) }
        .orEmpty()
        .sortedBy { it.brand.lowercase() }

    Column(Modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colorScheme.primary, modifier = Modifier.fillMaxWidth()) {
            Row(
                Modifier.padding(start = 4.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour", tint = Color.White)
                }
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.WifiTethering, null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Text(
                            "  Point & Send Ready",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    Text(
                        "Visez le capteur IR de l'appareil, puis choisissez une marque.",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Type brand (e.g. Sony, TCL)...") },
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            singleLine = true,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
        ) {
            items(types) { type ->
                FilterChip(
                    selected = type == effectiveType,
                    onClick = { selectedType = type },
                    label = { Text(type.replace('_', ' ')) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White,
                    ),
                )
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("ALL BRANDS", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.weight(1f))
            Text(
                "${brands.size} Brands",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        when {
            loading || opening -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            error != null -> Column(
                Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(error, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { onRetry() },
                ) {
                    Text(
                        "Réessayer",
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
                    )
                }
            }
            else -> LazyColumn(Modifier.fillMaxSize()) {
                items(brands, key = { it.deviceType + "/" + it.file }) { entry ->
                    BrandRow(entry) {
                        if (!opening) {
                            opening = true
                            onLoadBrand(entry.deviceType, entry.file) { result ->
                                opening = false
                                result.fold(
                                    onSuccess = { remotes ->
                                        if (remotes.isEmpty()) {
                                            showMessage("Aucun code IR pour ${entry.brand}")
                                        } else {
                                            onOpenBrand(entry.deviceType, entry.brand, entry.file, remotes)
                                        }
                                    },
                                    onFailure = { e ->
                                        showMessage(e.message ?: "Erreur de chargement")
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BrandRow(entry: BrandEntry, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(44.dp)
                .background(MaterialTheme.colorScheme.primary, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                entry.brand.take(1).uppercase(),
                color = Color.White,
                fontWeight = FontWeight.Bold,
            )
        }
        Column(
            Modifier
                .weight(1f)
                .padding(start = 14.dp),
        ) {
            Text(entry.brand, fontWeight = FontWeight.SemiBold)
            Text(
                "Tap to load IR codes",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(
            Icons.Filled.ChevronRight,
            null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
        )
    }
}
