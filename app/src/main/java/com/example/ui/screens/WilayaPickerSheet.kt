package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Wilaya
import com.example.data.model.WilayaRegion
import com.example.data.repository.CatalogDataSource
import com.example.ui.theme.LiquidGlassIconOrb
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.liquidBouncyClick
import com.example.ui.theme.liquidGlass
import com.example.ui.theme.liquidGlassBorderlessFieldColors
import com.example.ui.theme.liquidGlassFilterChipBorder
import com.example.ui.theme.liquidGlassFilterChipColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WilayaPickerSheet(
    selectedWilayaCode: String,
    onWilayaSelected: (Wilaya) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    var selectedRegion by remember { mutableStateOf<WilayaRegion?>(null) }

    val filtered = remember(query, selectedRegion) {
        CatalogDataSource.wilayas.filter { wilaya ->
            val matchesRegion = selectedRegion == null || wilaya.region == selectedRegion
            val q = query.trim()
            val matchesSearch = q.isEmpty() ||
                wilaya.nameAr.contains(q, ignoreCase = true) ||
                wilaya.code.contains(q)
            matchesRegion && matchesSearch
        }
    }

    val isDark = LocalIsDarkTheme.current
    val sheetGlassColor = if (isDark) {
        Color(0xFF171E10).copy(alpha = 0.94f)
    } else {
        Color(0xFFF5F8EE).copy(alpha = 0.95f)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sheetGlassColor,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiquidGlassIconOrb(
                    imageVector = Icons.Default.LocalShipping,
                    contentDescription = null,
                    size = 42.dp,
                    iconSize = 20.dp,
                    elevated = true
                )
                Column {
                    Text(
                        text = "اختر ولاية التوصيل (69 ولاية)",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "توصيل مبرد وآمن لجميع ولايات الوطن",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(shape = RoundedCornerShape(16.dp))
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wilaya_search_input"),
                    placeholder = { Text("ابحث باسم الولاية أو الرقم (مثال: 16، 69، تيزي وزو)") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = liquidGlassBorderlessFieldColors()
                )
            }

            Spacer(Modifier.height(10.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                item {
                    val allSelected = selectedRegion == null
                    FilterChip(
                        selected = allSelected,
                        onClick = { selectedRegion = null },
                        label = { Text("كل الولايات (69)") },
                        colors = liquidGlassFilterChipColors(),
                        border = liquidGlassFilterChipBorder(allSelected)
                    )
                }
                items(WilayaRegion.entries) { region ->
                    val regionSelected = selectedRegion == region
                    FilterChip(
                        selected = regionSelected,
                        onClick = { selectedRegion = if (regionSelected) null else region },
                        label = { Text(region.labelAr) },
                        colors = liquidGlassFilterChipColors(),
                        border = liquidGlassFilterChipBorder(regionSelected)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.code }, contentType = { "wilaya_item" }) { wilaya ->
                    val isSelected = wilaya.code == selectedWilayaCode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem()
                            .liquidBouncyClick {
                                onWilayaSelected(wilaya)
                                onDismiss()
                            }
                            .liquidGlass(
                                shape = RoundedCornerShape(16.dp),
                                elevated = isSelected,
                                accentTint = if (isSelected) MaterialTheme.colorScheme.primary else null
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("wilaya_item_${wilaya.code}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = wilaya.code,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = wilaya.nameAr,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "${wilaya.region.labelAr} • المدة: ${wilaya.estimatedDays}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "للمنزل ${wilaya.homeDeliveryFeeDzd} د.ج",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "مكتب ${wilaya.stopDeskFeeDzd} د.ج",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        if (isSelected) {
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "محدد",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
