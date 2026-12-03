package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Product
import com.example.data.model.ProductCategory
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidGlassIconOrb
import com.example.ui.theme.LiquidGlassThemeToggleButton
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.liquidBouncyClick
import com.example.ui.theme.liquidGlass
import com.example.ui.theme.liquidGlassBorderlessFieldColors
import com.example.ui.theme.liquidGlassFilterChipBorder
import com.example.ui.theme.liquidGlassFilterChipColors
import com.example.ui.viewmodel.AppUiState

@Composable
fun StoreScreen(
    uiState: AppUiState,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (ProductCategory) -> Unit,
    onToggleDarkMode: () -> Unit,
    onOpenWilayaPicker: () -> Unit,
    onAddToCart: (Product, Int) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    val filtered = remember(uiState.products, uiState.selectedCategory, uiState.searchQuery) {
        uiState.filteredProducts
    }

    selectedProduct?.let { product ->
        ProductDetailSheet(
            product = product,
            isFavorite = uiState.favoriteIds.contains(product.id),
            selectedWilayaLabel = "${uiState.selectedWilaya.code} - ${uiState.selectedWilaya.nameAr}",
            deliveryEstimate = uiState.selectedWilaya.estimatedDays,
            onToggleFavorite = { onToggleFavorite(product.id) },
            onAddToCart = { qty ->
                onAddToCart(product, qty)
                selectedProduct = null
            },
            onDismiss = { selectedProduct = null }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Editorial Top Header & Grove Hero Card
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "مرحباً ${uiState.activeUser?.fullName?.substringBefore(" ") ?: ""}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "متجر زيتون بلادي",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .liquidBouncyClick { onOpenWilayaPicker() }
                                .liquidGlass(shape = RoundedCornerShape(50.dp), elevated = true)
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                                .testTag("store_wilaya_chip"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalShipping,
                                contentDescription = "ولاية التوصيل",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${uiState.selectedWilaya.code} ${uiState.selectedWilaya.nameAr}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        LiquidGlassThemeToggleButton(
                            isDarkMode = uiState.isDarkMode,
                            onToggle = onToggleDarkMode,
                            modifier = Modifier.testTag("store_dark_mode_toggle")
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Hero Banner with Liquid Glass frame
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .liquidGlass(shape = RoundedCornerShape(26.dp), elevated = true)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_grove_1796257938823),
                        contentDescription = "موسم جني الزيتون في الجزائر",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF162107).copy(alpha = 0.86f),
                                        Color(0xFF162107).copy(alpha = 0.42f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(18.dp)
                            .fillMaxWidth(0.78f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = Color(0xFFD4A733).copy(alpha = 0.92f)
                        ) {
                            Text(
                                text = "حصاد 2025/2026 الطازج",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF1F1800),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "عصرة أولى على البارد من بساتين الجزائر",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "توصيل سريع إلى 69 ولاية • ${uiState.selectedWilaya.nameAr} (${uiState.selectedWilaya.estimatedDays})",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Glass Search bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(shape = RoundedCornerShape(18.dp))
                ) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("store_search_input"),
                        placeholder = { Text("ابحث عن زيت بكر، صابون غار، تين، أو ولاية...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = liquidGlassBorderlessFieldColors()
                    )
                }
            }
        }

        // Category Filter Row
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ProductCategory.entries, contentType = { "category_chip" }) { category ->
                    val selected = uiState.selectedCategory == category
                    val chipIcon = when (category) {
                        ProductCategory.ALL -> Icons.Default.Apps
                        ProductCategory.EXTRA_VIRGIN_OIL -> Icons.Default.WaterDrop
                        ProductCategory.ORGANIC_FLAVORED -> Icons.Default.Eco
                        ProductCategory.OLIVES_DELICACIES -> Icons.Default.Restaurant
                        ProductCategory.NATURAL_CARE -> Icons.Default.Spa
                        ProductCategory.TRADITIONAL_MIXES -> Icons.Default.AutoAwesome
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { onCategorySelect(category) },
                        leadingIcon = {
                            Icon(
                                imageVector = chipIcon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(category.labelAr) },
                        colors = liquidGlassFilterChipColors(),
                        border = liquidGlassFilterChipBorder(selected),
                        modifier = Modifier.testTag("category_chip_${category.name}")
                    )
                }
            }
        }

        // Products List
        if (filtered.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LiquidGlassIconOrb(
                        imageVector = Icons.Default.Eco,
                        contentDescription = null,
                        size = 64.dp,
                        iconSize = 30.dp,
                        elevated = true
                    )
                    Text(
                        text = "لا توجد منتجات مطابقة لبحثك",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "جرّب البحث باسم آخر أو اختر تصنيف «الكل»",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }, contentType = { "product_card" }) { product ->
                ProductCard(
                    product = product,
                    isFavorite = uiState.favoriteIds.contains(product.id),
                    onClick = { selectedProduct = product },
                    onAddToCart = { onAddToCart(product, 1) },
                    onToggleFavorite = { onToggleFavorite(product.id) },
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .animateItem()
                )
            }
        }
    }
}

@Composable
private fun ProductCard(
    product: Product,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onAddToCart: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}"),
        shape = RoundedCornerShape(24.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(112.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                Image(
                    painter = painterResource(id = product.imageResId),
                    contentDescription = product.nameAr,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                if (product.isBestSeller) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondary,
                        shape = RoundedCornerShape(bottomEnd = 10.dp),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "الأكثر طلباً",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = product.originWilaya,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    val favScale by animateFloatAsState(
                        targetValue = if (isFavorite) 1.20f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "favScale"
                    )
                    val favTint by animateColorAsState(
                        targetValue = if (isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(220),
                        label = "favTint"
                    )
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (isFavorite) "إزالة من المفضلة" else "إضافة للمفضلة",
                            tint = favTint,
                            modifier = Modifier
                                .size(20.dp)
                                .graphicsLayer {
                                    scaleX = favScale
                                    scaleY = favScale
                                }
                        )
                    }
                }

                Text(
                    text = product.nameAr,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "${product.volumeLabel}" + (product.acidityPercent?.let { " • حموضة $it" } ?: ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "${product.priceDzd} د.ج",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        product.originalPriceDzd?.let { old ->
                            Text(
                                text = "$old د.ج",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    textDecoration = TextDecoration.LineThrough
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    LiquidGlassIconOrb(
                        imageVector = Icons.Default.AddShoppingCart,
                        contentDescription = "أضف إلى السلة",
                        size = 44.dp,
                        iconSize = 20.dp,
                        elevated = true,
                        onClick = onAddToCart,
                        modifier = Modifier.testTag("add_to_cart_${product.id}")
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailSheet(
    product: Product,
    isFavorite: Boolean,
    selectedWilayaLabel: String,
    deliveryEstimate: String,
    onToggleFavorite: () -> Unit,
    onAddToCart: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var quantity by remember { mutableIntStateOf(1) }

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .liquidGlass(shape = RoundedCornerShape(22.dp), elevated = true)
            ) {
                Image(
                    painter = painterResource(id = product.imageResId),
                    contentDescription = product.nameAr,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .liquidGlass(shape = CircleShape, elevated = true)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "المفضلة",
                        tint = if (isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Verified,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = product.originWilaya,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                if (product.isOrganic) {
                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ) {
                        Text(
                            text = "طبيعي 100%",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                Icon(
                    Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFD4A733),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "${product.rating} (${product.reviewCount})",
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Text(
                text = product.nameAr,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "${product.subtitleAr} • ${product.volumeLabel}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = product.descriptionAr,
                style = MaterialTheme.typography.bodyLarge
            )

            if (product.tastingNotes.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(product.tastingNotes) { note ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ) {
                            Text(
                                text = "• $note",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(
                        shape = RoundedCornerShape(16.dp),
                        accentTint = MaterialTheme.colorScheme.primary
                    )
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocalShipping,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "التوصيل متاح إلى $selectedWilayaLabel خلال $deliveryEstimate",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .liquidGlass(shape = RoundedCornerShape(14.dp))
                        .padding(horizontal = 4.dp)
                ) {
                    IconButton(onClick = { if (quantity > 1) quantity-- }) {
                        Icon(Icons.Default.Remove, contentDescription = "إنقاص الكمية")
                    }
                    AnimatedContent(
                        targetState = quantity,
                        transitionSpec = {
                            (slideInVertically { -it / 2 } + fadeIn()) togetherWith
                                (slideOutVertically { it / 2 } + fadeOut())
                        },
                        label = "qtyCounterAnim"
                    ) { qty ->
                        Text(
                            text = qty.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                    IconButton(onClick = { if (quantity < 20) quantity++ }) {
                        Icon(Icons.Default.Add, contentDescription = "زيادة الكمية")
                    }
                }

                Button(
                    onClick = { onAddToCart(quantity) },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("detail_add_to_cart"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "أضف للسلة • ${product.priceDzd * quantity} د.ج",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
        }
    }
}
