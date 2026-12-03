package com.example

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.PreferencesManager
import com.example.data.local.ZaytounDatabase
import com.example.data.repository.ZaytounRepository
import com.example.ui.screens.ArticlesScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CartCheckoutScreen
import com.example.ui.screens.OrdersTrackingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.StoreScreen
import com.example.ui.screens.WilayaPickerSheet
import com.example.ui.theme.LiquidGlassBackdrop
import com.example.ui.theme.ZaytounBladiTheme
import com.example.ui.theme.liquidBouncyClick
import com.example.ui.theme.liquidGlass
import com.example.ui.viewmodel.AppUiState
import com.example.ui.viewmodel.ZaytounViewModel

enum class MainTab(
    val labelAr: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    STORE("المتجر", Icons.Filled.Storefront, Icons.Outlined.Storefront),
    ARTICLES("المقالات", Icons.AutoMirrored.Filled.Article, Icons.AutoMirrored.Outlined.Article),
    CART("السلة", Icons.Filled.ShoppingCart, Icons.Outlined.ShoppingCart),
    ORDERS("طلباتي", Icons.Filled.LocalShipping, Icons.Outlined.LocalShipping),
    PROFILE("حسابي", Icons.Filled.Person, Icons.Outlined.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        enableHighRefreshRate()
        setContent {
            ZaytounApp()
        }
    }

    @Suppress("DEPRECATION")
    private fun enableHighRefreshRate() {
        runCatching {
            val activeDisplay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                display ?: windowManager.defaultDisplay
            } else {
                windowManager.defaultDisplay
            } ?: return
            val currentMode = activeDisplay.mode ?: return
            val modes = activeDisplay.supportedModes ?: return
            val bestMode = modes
                .filter {
                    it.physicalWidth == currentMode.physicalWidth &&
                        it.physicalHeight == currentMode.physicalHeight
                }
                .maxByOrNull { it.refreshRate }
                ?: modes.maxByOrNull { it.refreshRate }

            if (bestMode != null && bestMode.refreshRate > currentMode.refreshRate) {
                window.attributes = window.attributes.apply {
                    preferredDisplayModeId = bestMode.modeId
                    preferredRefreshRate = bestMode.refreshRate
                }
            }
        }
    }
}

@Composable
fun ZaytounApp() {
    val context = LocalContext.current.applicationContext
    val repository = remember {
        val db = ZaytounDatabase.getInstance(context)
        val prefs = PreferencesManager(context)
        ZaytounRepository(
            userDao = db.userDao(),
            cartDao = db.cartDao(),
            favoriteDao = db.favoriteDao(),
            orderDao = db.orderDao(),
            prefs = prefs
        )
    }
    val viewModel: ZaytounViewModel = viewModel(factory = ZaytounViewModel.factory(repository))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ZaytounBladiTheme(darkTheme = uiState.isDarkMode) {
        LiquidGlassBackdrop {
            AnimatedContent(
                targetState = uiState.activeUser == null,
                transitionSpec = {
                    (fadeIn(tween(220)) + scaleIn(
                        initialScale = 0.97f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )) togetherWith fadeOut(tween(150))
                },
                label = "authToMainTransition"
            ) { isUnauthenticated ->
                if (isUnauthenticated) {
                    AuthScreen(
                        isDarkMode = uiState.isDarkMode,
                        isLoading = uiState.isAuthLoading,
                        errorMessage = uiState.authError,
                        onToggleDarkMode = viewModel::toggleDarkMode,
                        onLogin = viewModel::login,
                        onRegister = viewModel::register,
                        onDemoLogin = viewModel::loginDemoAccount,
                        onClearError = viewModel::clearAuthError
                    )
                } else {
                    AuthenticatedMainScaffold(
                        uiState = uiState,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedMainScaffold(
    uiState: AppUiState,
    viewModel: ZaytounViewModel
) {
    var currentTab by rememberSaveable { mutableStateOf(MainTab.STORE) }
    var selectedOrderId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showWilayaPicker by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    if (showWilayaPicker) {
        WilayaPickerSheet(
            selectedWilayaCode = uiState.selectedWilaya.code,
            onWilayaSelected = { wilaya -> viewModel.selectWilaya(wilaya.code) },
            onDismiss = { showWilayaPicker = false }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            contentWindowInsets = WindowInsets.statusBars,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    LiquidGlassBottomBar(
                        currentTab = currentTab,
                        cartCount = uiState.cartCount,
                        activeOrdersCount = uiState.activeOrdersCount,
                        onSelectTab = { tab ->
                            if (tab != MainTab.ORDERS) selectedOrderId = null
                            currentTab = tab
                        }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(10.dp)
                            .liquidGlass(shape = RoundedCornerShape(28.dp), elevated = true)
                    ) {
                        MainTab.entries.forEach { tab ->
                            val badgeCount = when (tab) {
                                MainTab.CART -> uiState.cartCount
                                MainTab.ORDERS -> uiState.activeOrdersCount
                                else -> 0
                            }
                            NavigationRailItem(
                                selected = currentTab == tab,
                                onClick = {
                                    if (tab != MainTab.ORDERS) selectedOrderId = null
                                    currentTab = tab
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                ),
                                icon = {
                                    TabIconWithBadge(
                                        tab = tab,
                                        selected = currentTab == tab,
                                        badgeCount = badgeCount,
                                        tint = if (currentTab == tab) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                label = { Text(tab.labelAr) },
                                modifier = Modifier.testTag("rail_tab_${tab.name}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    AnimatedContent(
                        targetState = currentTab,
                        modifier = Modifier
                            .widthIn(max = 840.dp)
                            .fillMaxSize(),
                        transitionSpec = {
                            val forward = targetState.ordinal >= initialState.ordinal
                            val slideOffset = { fullWidth: Int -> if (forward) fullWidth / 14 else -fullWidth / 14 }
                            val slideSpring = spring<androidx.compose.ui.unit.IntOffset>(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                            (fadeIn(tween(180)) + slideInHorizontally(slideSpring, slideOffset)) togetherWith
                                (fadeOut(tween(140)) + slideOutHorizontally(slideSpring) { -slideOffset(it) })
                        },
                        label = "mainTabTransition"
                    ) { tab ->
                        when (tab) {
                            MainTab.STORE -> StoreScreen(
                                uiState = uiState,
                                onSearchChange = viewModel::updateSearchQuery,
                                onCategorySelect = viewModel::selectCategory,
                                onToggleDarkMode = viewModel::toggleDarkMode,
                                onOpenWilayaPicker = { showWilayaPicker = true },
                                onAddToCart = viewModel::addToCart,
                                onToggleFavorite = viewModel::toggleFavorite
                            )

                            MainTab.ARTICLES -> ArticlesScreen(
                                uiState = uiState,
                                onSearchChange = viewModel::updateArticleSearchQuery,
                                onCategorySelect = viewModel::selectArticleCategory,
                                onAddProductToCart = { product -> viewModel.addToCart(product, 1) }
                            )

                            MainTab.CART -> CartCheckoutScreen(
                                uiState = uiState,
                                onOpenWilayaPicker = { showWilayaPicker = true },
                                onUpdateQuantity = viewModel::updateCartQuantity,
                                onRemoveItem = viewModel::removeFromCart,
                                onBrowseStore = { currentTab = MainTab.STORE },
                                onPlaceOrder = viewModel::placeOrder,
                                onOrderCompletedNavigate = { orderId ->
                                    selectedOrderId = orderId
                                    currentTab = MainTab.ORDERS
                                }
                            )

                            MainTab.ORDERS -> OrdersTrackingScreen(
                                orders = uiState.orders,
                                selectedOrderId = selectedOrderId,
                                onSelectOrder = { selectedOrderId = it },
                                observeOrder = viewModel::observeOrder,
                                observeOrderEvents = viewModel::observeOrderEvents,
                                onAdvanceStep = viewModel::advanceOrderStep,
                                onBrowseStore = { currentTab = MainTab.STORE }
                            )

                            MainTab.PROFILE -> ProfileScreen(
                                uiState = uiState,
                                onSetDarkMode = viewModel::setDarkMode,
                                onOpenWilayaPicker = { showWilayaPicker = true },
                                onUpdateProfile = viewModel::updateProfile,
                                onAddToCart = { product -> viewModel.addToCart(product, 1) },
                                onLogout = viewModel::logout
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiquidGlassBottomBar(
    currentTab: MainTab,
    cartCount: Int,
    activeOrdersCount: Int,
    onSelectTab: (MainTab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .height(68.dp)
                .liquidGlass(shape = RoundedCornerShape(32.dp), elevated = true)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val selected = currentTab == tab
                val badgeCount = when (tab) {
                    MainTab.CART -> cartCount
                    MainTab.ORDERS -> activeOrdersCount
                    else -> 0
                }
                val pillColor by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                    } else {
                        Color.Transparent
                    },
                    animationSpec = tween(240),
                    label = "tabPillColor"
                )
                val pillBorder by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)
                    } else {
                        Color.Transparent
                    },
                    animationSpec = tween(240),
                    label = "tabPillBorder"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    animationSpec = tween(220),
                    label = "tabContentColor"
                )
                val iconScale by animateFloatAsState(
                    targetValue = if (selected) 1.15f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "tabIconScale"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(24.dp))
                        .background(pillColor)
                        .border(1.dp, pillBorder, RoundedCornerShape(24.dp))
                        .liquidBouncyClick(pressedScale = 0.92f) { onSelectTab(tab) }
                        .padding(vertical = 4.dp)
                        .testTag("nav_tab_${tab.name}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier.graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                        }
                    ) {
                        TabIconWithBadge(
                            tab = tab,
                            selected = selected,
                            badgeCount = badgeCount,
                            tint = contentColor
                        )
                    }
                    Text(
                        text = tab.labelAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun TabIconWithBadge(
    tab: MainTab,
    selected: Boolean,
    badgeCount: Int,
    tint: Color
) {
    val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
    BadgedBox(
        badge = {
            AnimatedVisibility(
                visible = badgeCount > 0,
                enter = scaleIn(
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                ) + fadeIn(),
                exit = scaleOut() + fadeOut()
            ) {
                Badge(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ) {
                    Text(badgeCount.toString())
                }
            }
        }
    ) {
        Icon(
            imageVector = icon,
            contentDescription = tab.labelAr,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
    }
}
