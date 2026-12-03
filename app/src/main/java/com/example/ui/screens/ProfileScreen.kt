package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.data.model.Product
import com.example.data.repository.CatalogDataSource
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidGlassIconOrb
import com.example.ui.theme.liquidBouncyClick
import com.example.ui.theme.liquidGlass
import com.example.ui.theme.liquidGlassTextFieldColors
import com.example.ui.viewmodel.AppUiState

@Composable
fun ProfileScreen(
    uiState: AppUiState,
    onSetDarkMode: (Boolean) -> Unit,
    onOpenWilayaPicker: () -> Unit,
    onUpdateProfile: (fullName: String, phone: String, wilayaCode: String, address: String) -> Unit,
    onAddToCart: (Product) -> Unit,
    onLogout: () -> Unit
) {
    val user = uiState.activeUser ?: return
    var fullName by remember(user.id, user.fullName) { mutableStateOf(user.fullName) }
    var phone by remember(user.id, user.phone) { mutableStateOf(user.phone) }
    var address by remember(user.id, user.defaultAddress) { mutableStateOf(user.defaultAddress) }
    val selectedWilaya = uiState.selectedWilaya

    val favorites = remember(uiState.favoriteIds) {
        CatalogDataSource.products.filter { it.id in uiState.favoriteIds }
    }

    val glassFieldColors = liquidGlassTextFieldColors()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LiquidGlassCard(
                shape = RoundedCornerShape(24.dp),
                elevated = true,
                accentTint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    LiquidGlassIconOrb(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        size = 60.dp,
                        iconSize = 30.dp,
                        elevated = true
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(user.fullName, style = MaterialTheme.typography.titleLarge)
                        Text(
                            user.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "ولاية ${selectedWilaya.code} - ${selectedWilaya.nameAr}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Dark Mode Switch Card
        item {
            LiquidGlassCard(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimatedContent(
                        targetState = uiState.isDarkMode,
                        transitionSpec = {
                            (fadeIn(tween(240)) + scaleIn(
                                initialScale = 0.6f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                            )) togetherWith (fadeOut(tween(180)) + scaleOut(targetScale = 0.6f))
                        },
                        label = "profileThemeIcon"
                    ) { dark ->
                        LiquidGlassIconOrb(
                            imageVector = if (dark) Icons.Default.DarkMode else Icons.Default.LightMode,
                            contentDescription = null,
                            size = 42.dp,
                            iconSize = 20.dp,
                            elevated = true
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("الوضع الليلي (Dark Mode)", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (uiState.isDarkMode) "مفعّل — مظهر زجاجي ليلي مريح للعين" else "غير مفعّل — مظهر زجاجي نهاري شفاف",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = uiState.isDarkMode,
                        onCheckedChange = onSetDarkMode,
                        modifier = Modifier.testTag("profile_dark_mode_switch")
                    )
                }
            }
        }

        // Edit Profile & Default Wilaya
        item {
            LiquidGlassCard(
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("بيانات الحساب والتوصيل الافتراضية", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("الاسم الكامل") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = glassFieldColors
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("رقم الهاتف") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = glassFieldColors
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidBouncyClick { onOpenWilayaPicker() }
                            .liquidGlass(shape = RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlassIconOrb(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            size = 38.dp,
                            iconSize = 18.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("الولاية الافتراضية: ${selectedWilaya.code} - ${selectedWilaya.nameAr}", style = MaterialTheme.typography.titleSmall)
                            Text("اضغط لاختيار ولاية من بين 69 ولاية", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("العنوان الافتراضي") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = glassFieldColors
                    )
                    Button(
                        onClick = { onUpdateProfile(fullName, phone, selectedWilaya.code, address) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_profile_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("حفظ التغييرات")
                    }
                }
            }
        }

        if (favorites.isNotEmpty()) {
            item {
                Text("المنتجات المفضلة (${favorites.size})", style = MaterialTheme.typography.titleMedium)
            }
            items(favorites, key = { it.id }, contentType = { "favorite_item" }) { prod ->
                LiquidGlassCard(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = prod.imageResId),
                            contentDescription = prod.nameAr,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prod.nameAr, style = MaterialTheme.typography.titleSmall)
                            Text("${prod.priceDzd} د.ج", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        LiquidGlassIconOrb(
                            imageVector = Icons.Default.AddShoppingCart,
                            contentDescription = "أضف للسلة",
                            size = 42.dp,
                            iconSize = 18.dp,
                            elevated = true,
                            onClick = { onAddToCart(prod) }
                        )
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("logout_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("تسجيل الخروج")
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
